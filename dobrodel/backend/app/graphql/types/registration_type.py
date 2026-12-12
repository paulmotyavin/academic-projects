from dataclasses import fields
from datetime import datetime
from typing import Optional
import strawberry

from app.db.database import generate_custom_code
from app.db.models import Registration as RegistrationModel
from app.graphql.enums.reg_status import RegStatus
from app.graphql.types.project_type import ProjectType
from app.graphql.types.user_type import UserType


@strawberry.type
class RegistrationType:
    id: int
    user_id: UserType
    project_id: ProjectType
    registration_date: datetime
    code: str
    status: RegStatus
    confirmed_at: Optional[datetime]

    @classmethod
    def from_orm(cls, reg: RegistrationModel) -> "RegistrationType":
        data = {field.name: getattr(reg, field.name) for field in fields(cls)}
        data["user_id"] = UserType.from_orm(reg.user)
        data["project_id"] = ProjectType.from_orm(reg.project)
        return cls(**data)


@strawberry.input
class RegistrationInput:
    user_id: int
    project_id: int
    status: RegStatus = RegStatus.PENDING
