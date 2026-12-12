# app/tasks/expiry.py
import logging
from fastapi import FastAPI
from sqlalchemy import text
import asyncio
from datetime import datetime, timedelta, timezone

from sqlalchemy.orm import selectinload

from app.db.database import async_session
from app.db.models import Certificate, Project
from app.services.certificate_service import generate_certificate

logger = logging.getLogger(__name__)


async def get_next_expiry_time() -> datetime | None:
    """Возвращает ближайшее время окончания проекта"""
    async with async_session() as session:
        result = await session.execute(text("""
            SELECT MIN(end_date)
            FROM projects 
            WHERE end_date > NOW()
            AND status NOT IN ('ПРОШЕЛ', 'ОТМЕНЕН')
        """))
        return result.scalar()


async def check_expired():
    """Обновление статусов проектов и инициирование генерации сертификатов"""
    async with async_session() as session:
        try:
            # 1. Обновляем статусы проектов и регистраций
            await session.execute(text("""
                WITH updated_projects AS (
                    UPDATE projects
                    SET status = CASE
                        WHEN NOW() BETWEEN start_date AND end_date THEN 'В_ПРОЦЕССЕ'
                        WHEN NOW() > end_date THEN 'ПРОШЕЛ'
                        ELSE status
                    END
                    WHERE status NOT IN ('ОТМЕНЕН', 'ПРОШЕЛ')
                    RETURNING id, status
                )
                UPDATE registrations r
                SET status = CASE
                    WHEN p.status = 'ПРОШЕЛ' AND r.status = 'ОЖИДАЕТСЯ' THEN 'ПРОСРОЧЕН'
                    ELSE r.status
                END
                FROM updated_projects p
                WHERE r.project_id = p.id
            """))

            # 2. Находим ВСЕ сертификаты без PDF (включая только что созданные триггером)
            certs_result = await session.execute(text("""
                SELECT id FROM certificates 
                WHERE file_url IS NULL
                ORDER BY created_at DESC
                LIMIT 100  -- Ограничиваем количество для одной итерации
            """))

            # 3. Запускаем фоновые задачи для генерации PDF
            for cert_id in certs_result.scalars():
                asyncio.create_task(generate_certificate_pdf(cert_id))

            await session.commit()

        except Exception as e:
            logger.error(f"Status update failed: {str(e)}", exc_info=True)
            await session.rollback()
            raise


async def generate_certificate_pdf(certificate_id: int):
    """Фоновая задача для генерации PDF сертификата"""
    async with async_session() as session:
        try:
            # Получаем сертификат с связанными данными через relationships
            cert = await session.get(
                Certificate,
                certificate_id,
                options=[
                    selectinload(Certificate.user),
                    selectinload(Certificate.project)
                    .selectinload(Project.category),
                    selectinload(Certificate.project)
                    .selectinload(Project.organization)
                ]
            )

            if not cert:
                logger.error(f"Certificate not found for ID: {certificate_id}")
                return

            # Проверяем, что все связанные данные загружены
            if not cert.user or not cert.project:
                logger.error(f"Incomplete data for certificate {certificate_id}")
                return

            # Используем существующие объекты из SQLAlchemy session
            file_url = await generate_certificate(cert.user, cert.project)

            if not file_url:
                raise ValueError("Failed to generate certificate PDF")

            # Обновляем запись сертификата
            cert.file_url = file_url
            await session.commit()
            logger.info(f"Successfully generated certificate {certificate_id}")

        except Exception as e:
            logger.error(f"Failed to generate certificate {certificate_id}: {str(e)}")
            if 'session' in locals():
                await session.rollback()

            # Повторная попытка через 5 минут
            await asyncio.sleep(300)
            asyncio.create_task(generate_certificate_pdf(certificate_id))

async def get_nearest_event_time() -> datetime | None:
    """Возвращает ближайшее время события (start_date или end_date)"""
    async with async_session() as session:
        result = await session.execute(text("""
            SELECT MIN(LEAST(start_date, end_date))
            FROM projects
            WHERE status NOT IN ('ОТМЕНЕН', 'ПРОШЕЛ')
            AND (start_date > NOW() OR end_date > NOW())
        """))
        return result.scalar()


async def smart_scheduler():
    """Адаптивный планировщик"""
    while True:
        try:
            now = datetime.now(timezone.utc)
            next_event = await get_nearest_event_time()

            if next_event:
                sleep_time = (next_event - now).total_seconds()
                sleep_time = max(min(sleep_time, 3600), 10)  # 10s-1h
            else:
                sleep_time = 3600  # Нет активных проектов

            logger.debug(f"Next check in {sleep_time:.1f}s")
            await asyncio.sleep(sleep_time)

            await check_expired()
            await asyncio.sleep(1)  # Добавьте эту строку
        except Exception as e:
            logger.error(f"Scheduler error: {str(e)}", exc_info=True)
            await asyncio.sleep(5)  # Перезапуск после ошибки
