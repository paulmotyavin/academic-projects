from typing import Any

from fastapi import HTTPException
from strawberry.permission import BasePermission
from strawberry.types import Info

from app.core.security import get_current_user

class IsAuthenticated(BasePermission):
    message = "User is not authenticated"  # Сообщение об ошибке для неаутентифицированных пользователей

    async def has_permission(self, source: Any, info: Info, **kwargs) -> bool:
        # Метод для проверки прав доступа
        request = info.context["request"]  # Получение объекта запроса из контекста
        token = request.headers.get("Authorization")  # Извлечение токена из заголовков

        if token:
            try:
                # Проверка текущего пользователя по токену
                await get_current_user(token)
                return True  # Если пользователь аутентифицирован, возвращаем True
            except HTTPException:
                return False  # Если возникло исключение, возвращаем False

        return False  # Если токен отсутствует, возвращаем False
