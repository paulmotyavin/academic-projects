from datetime import datetime

import strawberry
from sqlalchemy import and_, select

from app.db.database import async_session
from app.db.models import Registration as RegistrationModel
from app.graphql.enums.reg_status import RegStatus
from app.graphql.types.registration_type import RegistrationType, RegistrationInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_registration(self, reg_input: RegistrationInput) -> RegistrationType:
        async with async_session() as session:
            registration = RegistrationModel(**reg_input.__dict__)
            session.add(registration)
            await session.commit()
            await session.refresh(registration)
            return RegistrationType.from_orm(registration)

    @strawberry.mutation()
    async def verify_registration(self, code: str, project_id: int) -> str:
        async with async_session() as session:
            result = await session.execute(
                select(RegistrationModel).where(
                    and_(
                        RegistrationModel.code == code,
                        RegistrationModel.project_id == project_id
                    )
                )
            )
            registration = result.scalars().first()
            if not registration:
                return "Регистрация не найдена"

            if registration.status == RegStatus.CONFIRMED:
                return "Регистрация уже подтверждена"

            elif registration.status == RegStatus.PENDING:
                registration.status = RegStatus.CONFIRMED
                registration.confirmed_at = datetime.now()
                await session.commit()
                await session.refresh(registration)
                return "Регистрация подтверждена"

    @strawberry.mutation()
    async def delete_registration(self, user_id: int, project_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(select(RegistrationModel).where(
                and_(RegistrationModel.user_id == user_id, RegistrationModel.project_id == project_id)))
            registration = result.scalar_one_or_none()
            if registration:
                await session.delete(registration)
                await session.commit()
                return True
            return False
