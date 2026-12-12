import strawberry
from typing import List

from sqlalchemy import select

from app.db.models import Reward as RewardModel
from app.db.models import UserReward as UserRewardModel
from app.db.database import async_session
from app.graphql.types.reward_type import RewardType, AdminRewardType


@strawberry.type
class Query:
    @strawberry.field()
    async def adminRewards(self) -> List[AdminRewardType]:
        async with async_session() as session:
            result = await session.execute(select(RewardModel))
            all_rewards = result.scalars().all()
            return [AdminRewardType.from_orm(reward) for reward in all_rewards]

    @strawberry.field()
    async def reward(self, reward_id: int) -> AdminRewardType:
        async with async_session() as session:
            result = await session.execute(select(RewardModel).where(RewardModel.id == reward_id))
            reward = result.scalars().one_or_none()
            return AdminRewardType.from_orm(reward)

    @strawberry.field()
    async def rewards(self, user_id: int) -> List[RewardType]:
        async with async_session() as session:
            result = await session.execute(select(RewardModel))
            all_rewards = result.scalars().all()

            user_rewards_result = await session.execute(
                select(UserRewardModel).where(UserRewardModel.user_id == user_id))
            user_rewards = user_rewards_result.scalars().all()

            return [
                RewardType(
                    id=reward.id,
                    name=reward.name,
                    description=reward.description,
                    image_url=reward.image_url,
                    required_points=reward.required_points,
                    count=reward.count,
                    is_redeemed=any(ur.reward_id == reward.id for ur in user_rewards),
                    redeemed_at=next(
                        (ur.redeemed_at for ur in user_rewards if ur.reward_id == reward.id),
                        None
                    )
                ) for reward in all_rewards
            ]

    @strawberry.field()
    async def my_rewards(self, user_id: int) -> List[RewardType]:
        async with async_session() as session:
            result = await session.execute(
                select(RewardModel, UserRewardModel.redeemed_at)
                .join(UserRewardModel, RewardModel.id == UserRewardModel.reward_id)
                .where(UserRewardModel.user_id == user_id)
            )

            return [
                RewardType(
                    id=reward.id,
                    name=reward.name,
                    description=reward.description,
                    image_url=reward.image_url,
                    required_points=reward.required_points,
                    is_redeemed=True,
                    redeemed_at=redeemed_at,
                    count=0
                ) for reward, redeemed_at in result
            ]
