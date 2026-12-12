from dataclasses import fields
from datetime import datetime

import strawberry
from app.db.models import UserFavoriteProject as Model
from app.graphql.types.project_type import ProjectType
from app.graphql.types.user_type import UserType


@strawberry.type
class UserFavoriteProjectType:
    user_id: UserType
    project_id: ProjectType
    created_at: datetime

    @classmethod
    def from_orm(cls, model: Model) -> "UserFavoriteProjectType":
        data = {field.name: getattr(model, field.name) for field in fields(cls)}
        data["user_id"] = UserType.from_orm(model.user)
        data["project_id"] = ProjectType.from_orm(model.project)

        return cls(**data)


@strawberry.input
class UserFavoriteProjectInput:
    user_id: int
    project_id: int
