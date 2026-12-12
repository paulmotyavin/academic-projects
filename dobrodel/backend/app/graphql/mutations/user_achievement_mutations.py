import strawberry
from app.db.database import async_session
from app.db.models import UserAchievement as Model
from app.graphql.types.user_achievement_type import UserAchievementType, UserAchievementInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_user_achievement(self, user_achievement_input: UserAchievementInput) -> UserAchievementType:
        async with async_session() as session:
            achievement = Model(**user_achievement_input.__dict__)
            session.add(achievement)
            await session.commit()
            await session.refresh(achievement)
            return UserAchievementType.from_orm(achievement)
