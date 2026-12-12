from datetime import datetime

from fastapi import Depends, HTTPException, status
from fastapi.security import OAuth2PasswordBearer
from sqlalchemy import select
from app.db.database import async_session
from app.db.models import User, Token

# Создание схемы OAuth2 для извлечения токена
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="token")

async def get_current_user(token: str = Depends(oauth2_scheme)):
    # Асинхронная функция для получения текущего пользователя по токену
    async with async_session() as session:
        # Выполнение запроса для проверки токена
        result = await session.execute(
            select(Token).where(
                Token.token == token,  # Проверка токена
                Token.expires_at > datetime.utcnow(),  # Проверка на истечение срока действия
            )
        )
        token_result = result.scalars().first()  # Получение первого результата

        # Если токен не найден или истек, выбросить исключение
        if not token_result:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Неверный или просроченный токен",
            )

        # Выполнение запроса для получения пользователя по ID из токена
        user_result = await session.execute(
            select(User).where(User.id == token_result.user_id)
        )
        user = user_result.scalars().first()  # Получение первого результата

        # Если пользователь не найден, выбросить исключение
        if not user:
            raise HTTPException(status_code=404, detail="Пользователь не найден")

        return user  # Возврат текущего пользователя
