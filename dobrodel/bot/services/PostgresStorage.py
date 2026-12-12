import json
from typing import Any, Dict, Optional
from aiogram.fsm.storage.base import BaseStorage, StorageKey
from aiogram.fsm.state import State
from sqlalchemy.ext.asyncio import AsyncSession, create_async_engine, async_sessionmaker
from sqlalchemy.engine import URL
from sqlalchemy.future import select
from services.db import FSMState, FSMData, Base


class PostgresStorage(BaseStorage):
    """
    Хранилище состояний и данных конечного автомата в PostgreSQL.
    """
    def __init__(self, dsn: URL):
        """
        Инициализация хранилища с заданной строкой подключения.

        :param dsn: Строка подключения к базе данных.
        """
        self.engine = create_async_engine(dsn)  # Создание асинхронного движка
        self.async_session = async_sessionmaker(
            self.engine, expire_on_commit=False, class_=AsyncSession
        )  # Создание асинхронной сессии

    async def connect(self):
        """
        Подключение к базе данных и создание таблиц, если они не существуют.
        """
        async with self.engine.begin() as conn:
            await conn.run_sync(Base.metadata.create_all)  # Создание всех таблиц

    async def close(self) -> None:
        """
        Закрытие соединения с базой данных.
        """
        await self.engine.dispose()  # Освобождение ресурсов движка

    async def set_state(self, key: StorageKey, state: Optional[State] = None) -> None:
        """
        Установка состояния для заданного ключа.

        :param key: Ключ, идентифицирующий состояние.
        :param state: Новое состояние.
        """
        async with self.async_session() as session:
            query = select(FSMState).filter_by(
                bot_id=key.bot_id,
                chat_id=key.chat_id,
                user_id=key.user_id,
            )
            result = await session.execute(query)
            fsm_state = result.scalar_one_or_none()  # Получение текущего состояния
            if fsm_state is None:
                # Если состояние не найдено, создаем новое
                fsm_state = FSMState(
                    bot_id=key.bot_id, chat_id=key.chat_id, user_id=key.user_id
                )
                session.add(fsm_state)  # Добавление состояния в сессию
            fsm_state.state = state.state if state else None  # Установка нового состояния
            await session.commit()  # Сохранение изменений

    async def get_state(self, key: StorageKey) -> Optional[str]:
        """
        Получение состояния для заданного ключа.

        :param key: Ключ, идентифицирующий состояние.
        :return: Текущее состояние или None, если состояние не найдено.
        """
        async with self.async_session() as session:
            query = select(FSMState).filter_by(
                bot_id=key.bot_id,
                chat_id=key.chat_id,
                user_id=key.user_id,
            )
            result = await session.execute(query)
            fsm_state = result.scalar_one_or_none()  # Получение текущего состояния
            return fsm_state.state if fsm_state else None  # Возврат состояния

    async def set_data(self, key: StorageKey, data: Dict[str, Any]) -> None:
        """
        Установка данных для заданного ключа.

        :param key: Ключ, идентифицирующий данные.
        :param data: Данные для сохранения.
        """
        async with self.async_session() as session:
            query = select(FSMData).filter_by(
                bot_id=key.bot_id,
                chat_id=key.chat_id,
                user_id=key.user_id,
            )
            result = await session.execute(query)
            fsm_data = result.scalar_one_or_none()  # Получение текущих данных
            if fsm_data is None:
                # Если данные не найдены, создаем новые
                fsm_data = FSMData(
                    bot_id=key.bot_id, chat_id=key.chat_id, user_id=key.user_id
                )
                session.add(fsm_data)  # Добавление данных в сессию
            fsm_data.data = json.dumps(data, ensure_ascii=False)  # Сохранение данных в формате JSON
            await session.commit()  # Сохранение изменений

    async def get_data(self, key: StorageKey) -> Dict[str, Any]:
        """
        Получение данных для заданного ключа.

        :param key: Ключ, идентифицирующий данные.
        :return: Данные в виде словаря или пустой словарь, если данные не найдены.
        """
        async with self.async_session() as session:
            query = select(FSMData).filter_by(
                bot_id=key.bot_id,
                chat_id=key.chat_id,
                user_id=key.user_id,
            )
            result = await session.execute(query)
            fsm_data = result.scalar_one_or_none()  # Получение текущих данных
            return json.loads(fsm_data.data) if fsm_data else {}  # Возврат данных

    async def update_data(self, key: StorageKey, data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Обновление данных для заданного ключа.

        :param key: Ключ, идентифицирующий данные.
        :param data: Данные для обновления.
        :return: Обновленные данные.
        """
        current_data = await self.get_data(key=key)  # Получение текущих данных
        current_data.update(data)  # Обновление данных
        await self.set_data(key=key, data=current_data)  # Сохранение обновленных данных
        return current_data  # Возврат обновленных данных
