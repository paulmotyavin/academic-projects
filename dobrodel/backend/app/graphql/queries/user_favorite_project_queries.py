import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import UserFavoriteProject as Model
from app.db.database import async_session
from app.graphql.types.user_favorite_project_type import UserFavoriteProjectType


@strawberry.type
class Query:
    @strawberry.field()
    async def favorite_projects(self, limit: int = 10, offset: int = 0) -> List[UserFavoriteProjectType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .options(selectinload(Model.project))
                .options(selectinload(Model.user))
                .limit(limit)
                .offset(offset)
            )
            projects = result.scalars().all()
            return [UserFavoriteProjectType.from_orm(project) for project in projects]

    @strawberry.field()
    async def favorite_project(self, user_id: int, project_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.user_id == user_id)
                .where(Model.project_id == project_id)
            )
            return result.scalar() is not None

    @strawberry.field()
    async def favorite_projects_by_id(self, user_id: int, limit: int = 10, offset: int = 0) -> List[
        UserFavoriteProjectType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.user_id == user_id)
                .options(selectinload(Model.project))
                .options(selectinload(Model.user))
                .limit(limit)
                .offset(offset)
            )
            projects = result.scalars().all()
            return [UserFavoriteProjectType.from_orm(project) for project in projects]
