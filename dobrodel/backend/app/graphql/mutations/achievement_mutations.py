import strawberry

from app.db.database import async_session
from app.db.models import Achievement as AchievementModel

from app.graphql.types.achievement_type import AchievementDataType, AchievementInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_achievement(self, achievement_input: AchievementInput) -> AchievementDataType:
        async with async_session() as session:
            achievement = AchievementModel(**achievement_input.__dict__)
            session.add(achievement)
            await session.commit()
            await session.refresh(achievement)
            return AchievementDataType.from_orm(achievement)
