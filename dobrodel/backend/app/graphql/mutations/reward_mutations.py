import strawberry
from sqlalchemy import select, func

from app.db.database import async_session
from app.db.models import Reward as RewardModel
from app.db.models import UserReward as UserRewardModel
from app.db.models import PointTransaction as PointTransactionModel
from app.graphql.enums.transaction_enum import TransactionType
from app.graphql.types.reward_type import RewardType, RewardInput, AdminRewardType


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_reward(self, reward_input: RewardInput) -> AdminRewardType:
        async with async_session() as session:
            reward = RewardModel(**reward_input.__dict__)
            session.add(reward)
            await session.commit()
            await session.refresh(reward)
            return AdminRewardType.from_orm(reward)

    @strawberry.mutation()
    async def redeem_reward(self, user_id: int, reward_id: int) -> RewardType:
        async with async_session() as session:
            reward = await session.get(RewardModel, reward_id)
            if not reward:
                raise ValueError("Награда не найдена")

            total_points = await calculate_user_points(session, user_id)
            if total_points < reward.required_points:
                raise ValueError("Недостаточно баллов")

            if reward.count <= 0:
                raise ValueError("Награды нет в наличии")

            user_reward = UserRewardModel(
                user_id=user_id,
                reward_id=reward_id,
                redeemed_at=func.now()
            )
            session.add(user_reward)
            await session.commit()

            return RewardType(
                id=reward.id,
                name=reward.name,
                description=reward.description,
                image_url=reward.image_url,
                required_points=reward.required_points,
                is_redeemed=True,
                redeemed_at=user_reward.redeemed_at
            )

    @strawberry.mutation()
    async def update_reward(self, id: int, reward_input: RewardInput) -> AdminRewardType:
        async with async_session() as session:
            reward = await session.get(RewardModel, id)
            if not reward:
                raise ValueError("Награда не найдена")

            update_data = {
                k: v for k, v in reward_input.__dict__.items()
                if v is not None
            }

            if 'required_points' in update_data and update_data['required_points'] <= 0:
                raise ValueError("Требуемые очки должны быть больше 0")

            if 'count' in update_data and update_data['count'] < 0:
                raise ValueError("Количество не может быть отрицательным")

            for key, value in update_data.items():
                setattr(reward, key, value)

            await session.commit()
            await session.refresh(reward)
            return AdminRewardType.from_orm(reward)

async def calculate_user_points(session, user_id: int) -> int:
    result = await session.execute(
        select(func.sum(PointTransactionModel.amount))
        .where(PointTransactionModel.user_id == user_id, PointTransactionModel.type != TransactionType.REWARD)
    )
    return result.scalar() or 0