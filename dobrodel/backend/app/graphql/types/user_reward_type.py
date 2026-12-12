from dataclasses import fields
from datetime import datetime
import strawberry
from app.db.models import UserReward as UserRewardModel
from app.graphql.types.reward_type import RewardType
from app.graphql.types.user_type import UserType


@strawberry.type
class UserRewardType:
    user_id: UserType
    reward_id: RewardType
    redeemed_at: datetime

    @classmethod
    def from_orm(cls, user_reward: UserRewardModel) -> "UserRewardType":
        data = {field.name: getattr(user_reward, field.name) for field in fields(cls)}
        data["user_id"] = UserType.from_orm(user_reward.user)
        data["reward_id"] = RewardType.from_orm(user_reward.reward)
        return cls(**data)


@strawberry.input
class UserRewardInput:
    user_id: int
    reward_id: int
