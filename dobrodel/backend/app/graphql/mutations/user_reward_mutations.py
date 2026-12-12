import strawberry

from app.db.database import async_session
from app.db.models import UserReward as UserRewardModel
from app.graphql.types.user_reward_type import UserRewardType, UserRewardInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_user_reward(self, user_reward_input: UserRewardInput) -> UserRewardType:
        async with async_session() as session:
            user_reward = UserRewardModel(**user_reward_input.__dict__)
            session.add(user_reward)
            await session.commit()
            await session.refresh(user_reward)
            return UserRewardType.from_orm(user_reward)
