from dataclasses import fields
from datetime import datetime
from typing import Optional

import strawberry

from app.db.models import User as UserModel

from app.graphql.enums.user_role import UserRole


@strawberry.type
class UserType:
    id: int
    name: str
    surname: str
    email: Optional[str] = strawberry.UNSET
    phone: str
    birth_date: str
    role: UserRole
    points: int
    avatar_url: Optional[str] = strawberry.UNSET
    created_at: datetime

    @classmethod
    def from_orm(cls, user: UserModel) -> "UserType":
        data = {field.name: getattr(user, field.name) for field in fields(cls)}
        return cls(**data)


@strawberry.input
class UserInput:
    name: str
    surname: str
    email: Optional[str] = None
    phone: str
    birth_date: str
    password: str
    role: str
    points: int
