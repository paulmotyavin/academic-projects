import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import UserReward as UserRewardModel
from app.db.database import async_session
from app.graphql.types.user_reward_type import UserRewardType


@strawberry.type
class Query:
    @strawberry.field()
    async def user_rewards(self, user_id: int) -> List[UserRewardType]:
        async with async_session() as session:
            result = await session.execute(
                select(UserRewardModel)
                .where(UserRewardModel.user_id == user_id)
                .options(selectinload(UserRewardModel.reward))
                .options(selectinload(UserRewardModel.user))
            )
            rewards = result.scalars().all()
            return [UserRewardType.from_orm(reward) for reward in rewards]
