import strawberry
from typing import List, Optional

from sqlalchemy import select, and_
from sqlalchemy.orm import selectinload

from app.db.models import Achievement as AchievementModel, AchievementProgress
from app.db.database import async_session
from app.graphql.types.achievement_type import AchievementDataType, AchievementWithProgressType


@strawberry.type
class Query:
    @strawberry.field()
    async def achievements(self) -> List[AchievementDataType]:
        async with async_session() as session:
            result = await session.execute(select(AchievementModel))
            return result.scalars().all()

    @strawberry.field()
    async def achievement(self, achievement_id: int) -> Optional[AchievementDataType]:
        async with async_session() as session:
            result = await session.execute(
                select(AchievementModel)
                .where(AchievementModel.id == achievement_id)
            )
            return result.scalars().first()

    @strawberry.field()
    async def user_achievements_with_progress(
            self,
            user_id: int
    ) -> List[AchievementWithProgressType]:
        async with async_session() as session:
            # Получаем все достижения пользователя с прогрессом
            achievements = await session.execute(
                select(AchievementModel, AchievementProgress.current_count)
                .join(
                    AchievementProgress,
                    and_(
                        AchievementProgress.achievement_id == AchievementModel.id,
                        AchievementProgress.user_id == user_id
                    ),
                    isouter=True
                )
                .options(selectinload(AchievementModel.users)))

            return [
                AchievementWithProgressType(
                    achievement=achievement,
                    is_achieved=achievement in [ua.achievement for ua in achievement.users if ua.user_id == user_id],
                    progress=progress or 0,
                    required_count=(
                        achievement.criteria.get('required_count')
                        if achievement.type == 'ПРОЕКТЫ_ПО_КАТЕГОРИЯМ'
                        else achievement.criteria.get('total_required', 0)
                    ))
                for achievement, progress in achievements
            ]
