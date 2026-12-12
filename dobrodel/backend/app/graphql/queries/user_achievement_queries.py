from typing import List

import strawberry
from sqlalchemy import select
from sqlalchemy.orm import selectinload

from app.db.database import async_session
from app.db.models import UserAchievement as Model
from app.graphql.types.user_achievement_type import UserAchievementType


@strawberry.type
class Query:
    @strawberry.field()
    async def user_achievements(self) -> List[UserAchievementType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .options(selectinload(Model.achievement))
                .options(selectinload(Model.user))
            )
            achievements = result.scalars().all()
            return [UserAchievementType.from_orm(achievement) for achievement in achievements]

    @strawberry.field()
    async def user_achievements_by_user_id(self, user_id: int) -> List[UserAchievementType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.user_id == user_id)
                .options(selectinload(Model.achievement))
                .options(selectinload(Model.user))
            )
            achievements = result.scalars().all()
            return [UserAchievementType.from_orm(achievement) for achievement in achievements]

    @strawberry.field()
    async def user_achievements_by_achievement_id(self, achievement_id: int) -> List[UserAchievementType]:
        async with async_session() as session:
            result = await session.execute(
                select(Model)
                .where(Model.achievement_id == achievement_id)
                .options(selectinload(Model.achievement))
                .options(selectinload(Model.user))
            )
            achievements = result.scalars().all()
            return [UserAchievementType.from_orm(achievement) for achievement in achievements]
