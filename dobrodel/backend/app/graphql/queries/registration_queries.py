import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import Registration as Model
from app.db.database import async_session
from app.graphql.types.registration_type import RegistrationType


@strawberry.type
class Query:
    @strawberry.field()
    async def registrations_by_user(self, user_id: int, limit: int, offset: int) -> List[RegistrationType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.user_id == user_id)
                .options(selectinload(Model.project))
                .options(selectinload(Model.user))
                .limit(limit)
                .offset(offset)
            )
            categories = result.scalars().all()
            return [RegistrationType.from_orm(category) for category in categories]

    @strawberry.field()
    async def registrations_by_project(self, project_id: int) -> List[RegistrationType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.project_id == project_id)
                .options(selectinload(Model.project))
                .options(selectinload(Model.user))
            )
            categories = result.scalars().all()
            return [RegistrationType.from_orm(category) for category in categories]
