from datetime import datetime
from typing import List

import strawberry
from sqlalchemy import select
from sqlalchemy.orm import selectinload

from app.db.database import async_session
from app.db.models import User as UserModel, Token, Certificate, Project
from app.graphql.enums.user_role import UserRole
from app.graphql.types.project_type import ProjectType
from app.graphql.types.user_type import UserType
from app.services.certificate_service import generate_certificate


@strawberry.type
class CertificateType:
    id: int
    file_url: str
    created_at: datetime
    project: ProjectType
    user: "UserType"


@strawberry.type
class Query:
    @strawberry.field()
    async def users(self) -> List[UserType]:
        async with async_session() as session:
            result = await session.execute(select(UserModel))
            users = result.scalars().all()

            return users

    @strawberry.field()
    async def moderators(self) -> List[UserType]:
        async with async_session() as session:
            result = await session.execute(select(UserModel).where(UserModel.role == UserRole.MODERATOR))
            users = result.scalars().all()

            return users

    @strawberry.field()
    async def user(self, user_id: int) -> UserType:
        async with async_session() as session:
            result_user = await session.execute(select(UserModel).where(UserModel.id == user_id))
            user = result_user.scalars().first()
            return UserType.from_orm(user)

    @strawberry.field()
    async def me(self, token: str) -> UserType:
        async with async_session() as session:
            result = await session.execute(select(Token).where(Token.token == token))
            token = result.scalars().first()

            result_user = await session.execute(select(UserModel).where(UserModel.id == token.user_id))
            user = result_user.scalars().first()
            return UserType.from_orm(user)

    @strawberry.field()
    async def my_certificates(self, user_id: int) -> List[CertificateType]:
        async with async_session() as session:
            result = await session.execute(
                select(Certificate)
                .where(Certificate.user_id == user_id)
                .options(
                    selectinload(Certificate.project),
                    selectinload(Certificate.user),
                )
            )
            return result.scalars().all()