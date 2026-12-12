from dataclasses import fields
from typing import Optional

import strawberry
from strawberry.scalars import JSON

from app.db.models import Achievement as AchievementModel
from app.graphql.enums.achievement_enum import AchievementType


@strawberry.type
class AchievementDataType:
    id: int
    name: str
    description: str
    image_url: str
    type: AchievementType
    criteria: JSON

    @classmethod
    def from_orm(cls, achievement: AchievementModel) -> "AchievementDataType":
        data = {field.name: getattr(achievement, field.name) for field in fields(cls)}
        return cls(**data)

@strawberry.type
class AchievementWithProgressType:
    achievement: AchievementDataType
    is_achieved: bool
    progress: int
    required_count: Optional[int]

@strawberry.input
class AchievementInput:
    name: str
    description: str
    image_url: str
    type: str
    criteria: JSON
