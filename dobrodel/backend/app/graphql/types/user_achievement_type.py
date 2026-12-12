from dataclasses import fields
from datetime import datetime
import strawberry
from app.db.models import UserAchievement as Model
from app.graphql.types.achievement_type import AchievementDataType
from app.graphql.types.user_type import UserType


@strawberry.type
class UserAchievementType:
    user_id: UserType
    achievement_id: AchievementDataType
    awarded_at: datetime

    @classmethod
    def from_orm(cls, model: Model) -> "UserAchievementType":
        data = {field.name: getattr(model, field.name) for field in fields(cls)}
        data["user_id"] = UserType.from_orm(model.user)
        data["achievement_id"] = AchievementDataType.from_orm(model.achievement)
        return cls(**data)


@strawberry.input
class UserAchievementInput:
    user_id: int
    achievement_id: int
