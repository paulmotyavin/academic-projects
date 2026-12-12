from dataclasses import fields
from datetime import datetime
from typing import Optional

import strawberry

from app.db.models import Reward as RewardModel


@strawberry.type
class AdminRewardType:
    id: int
    name: str
    description: str
    image_url: str
    required_points: int
    count: int

    @classmethod
    def from_orm(cls, reward: RewardModel) -> "AdminRewardType":
        data = {field.name: getattr(reward, field.name) for field in fields(cls)}
        return cls(**data)

@strawberry.type
class RewardType:
    id: int
    name: str
    description: str
    image_url: str
    required_points: int
    is_redeemed: bool
    count: int
    redeemed_at: Optional[datetime] = None

    @classmethod
    def from_orm(cls, reward: RewardModel) -> "RewardType":
        data = {field.name: getattr(reward, field.name) for field in fields(cls)}
        return cls(**data)


@strawberry.input
class RewardInput:
    name: Optional[str] = None
    description: Optional[str] = None
    image_url: Optional[str] = None
    required_points: Optional[int] = None
    count: Optional[int] = None
