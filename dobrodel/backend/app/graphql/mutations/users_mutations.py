import random
from datetime import datetime, timedelta, timezone
from typing import Optional

import strawberry
from graphql import GraphQLError
from sqlalchemy import select, or_, update, delete, func

from app.core.oauth2 import create_token, get_password_hash, verify_password
from app.db.database import async_session
from app.db.models import User as UserModel, User, Token, PasswordResetCode
from app.graphql.types.token_type import TokenResponse
from app.graphql.types.user_type import UserType, UserInput
from app.services.sms_service import send_sms_code


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def register(self, user_input: UserInput) -> UserType:
        async with async_session() as session:
            hashed_password = get_password_hash(user_input.password)
            user_data = user_input.__dict__.copy()
            birth_date = datetime.strptime(user_input.birth_date, "%d.%m.%Y").date()
            user_data['birth_date'] = birth_date
            user_data['password'] = hashed_password

            result = await session.execute(select(User).where(User.phone == user_data['phone']))
            user = result.scalars().first()

            if user:
                raise GraphQLError("Пользователь с таким номером уже зарегистрирован")


            user = UserModel(**user_data)
            session.add(user)
            await session.commit()
            await session.refresh(user)
            return UserType.from_orm(user)

    @strawberry.mutation()
    async def login(self, login: str, password: str) -> TokenResponse:
        async with async_session() as session:
            result = await session.execute(select(User).where(or_(User.email == login, User.phone == login)))
            user = result.scalars().first()

            if not user or not verify_password(password, user.password):
                raise GraphQLError("Неверные данные для входа")

            token, expires_at = create_token()

            token_record = Token(
                token=token,
                user_id=user.id,
                expires_at=expires_at,
                is_revoked=False
            )
            session.add(token_record)
            await session.commit()

            return TokenResponse(
                token=token,
                expires_at=expires_at
            )

    @strawberry.mutation()
    async def logout(self, token: str) -> bool:
        async with async_session() as session:
            result = await session.execute(
                select(Token).where(
                    Token.token == token,
                    Token.expires_at > datetime.utcnow(),
                )
            )
            token_record = result.scalars().first()

            if token_record:
                token_record.is_revoked = True
                await session.commit()
                return True

            return False

    @strawberry.mutation()
    async def update_user(self,
                          user_id: int,
                          email: Optional[str] = None,
                          avatar_url: Optional[str] = None,
                          old_password: Optional[str] = None,
                          new_password: Optional[str] = None
                          ) -> UserType:
        async with async_session() as session:
            result = await session.execute(
                select(UserModel).where(UserModel.id == user_id))
            user = result.scalars().first()

            if not user:
                raise GraphQLError("Пользователь не найден")

            update_data = {}

            if email is not None:
                if email != user.email:
                    existing = await session.execute(
                        select(UserModel).where(UserModel.email == email))
                    if existing.scalars().first():
                        raise GraphQLError("Email уже используется")
                    update_data['email'] = email

            if avatar_url is not None:
                update_data['avatar_url'] = avatar_url

            if new_password is not None:
                if not old_password:
                    raise GraphQLError("Требуется старый пароль")
                if not verify_password(old_password, user.password):
                    raise GraphQLError("Неверный старый пароль")
                update_data['password'] = get_password_hash(new_password)

            if update_data:
                stmt = (
                    update(UserModel)
                    .where(UserModel.id == user_id)
                    .values(**update_data)
                )
                await session.execute(stmt)
                await session.commit()
                await session.refresh(user)

            return UserType.from_orm(user)

    @strawberry.mutation()
    async def delete_user(self, user_id: int) -> bool:
        async with async_session() as session:
            user = await session.get(UserModel, user_id)
            if not user:
                raise GraphQLError("Пользователь не найден")

            await session.execute(
                delete(Token).where(Token.user_id == user_id)
            )

            await session.delete(user)
            await session.commit()
            return True

    @strawberry.mutation()
    async def request_password_reset(self, phone: str) -> bool:
        async with async_session() as session:
            result = await session.execute(select(User).where(User.phone == phone))
            user = result.scalars().first()

            if not user:
                raise GraphQLError(f"Пользователь с таким номером не найден: {phone}")

            code = str(random.randint(100000, 999999))
            expires_at = datetime.utcnow() + timedelta(minutes=10)

            await session.execute(
                delete(PasswordResetCode).where(PasswordResetCode.phone == phone)
            )

            reset_code = PasswordResetCode(
                phone=phone,
                code=code,
                expires_at=expires_at
            )
            session.add(reset_code)
            await session.commit()

            await send_sms_code(phone, code)
            return True

    @strawberry.mutation()
    async def verify_reset_code(self, phone: str, code: str) -> bool:
        async with async_session() as session:
            result = await session.execute(
                select(PasswordResetCode)
                .where(PasswordResetCode.phone == phone)
                .where(PasswordResetCode.code == code)
                .where(PasswordResetCode.expires_at >= func.now())
                .where(PasswordResetCode.used == False)
            )
            if not result.scalars().first():
                raise GraphQLError("Неверный или просроченный код")
            return True

    @strawberry.mutation()
    async def reset_password(
            self,
            phone: str,
            code: str,
            new_password: str
    ) -> bool:
        async with async_session() as session:
            code_result = await session.execute(
                select(PasswordResetCode)
                .where(PasswordResetCode.phone == phone)
                .where(PasswordResetCode.code == code)
                .where(PasswordResetCode.expires_at >= func.now())
                .where(PasswordResetCode.used == False)
            )
            reset_code = code_result.scalars().first()

            if not reset_code:
                raise GraphQLError("Неверный или просроченный код")

            user_result = await session.execute(select(User).where(User.phone == phone))
            user = user_result.scalars().first()

            if not user:
                raise GraphQLError("Пользователь не найден")

            user.password = get_password_hash(new_password)
            reset_code.used = True

            await session.commit()
            return True
