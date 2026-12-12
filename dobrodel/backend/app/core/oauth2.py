from datetime import datetime, timedelta
import secrets
from passlib.context import CryptContext

# Создание контекста для хэширования паролей с использованием bcrypt
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

def get_password_hash(password: str) -> str:
    """Хэширование пароля."""
    return pwd_context.hash(password)  # Возвращает хэшированный пароль

def verify_password(plain_password: str, hashed_password: str) -> bool:
    """Проверка соответствия обычного пароля и хэшированного."""
    return pwd_context.verify(plain_password, hashed_password)  # Возвращает True, если пароли совпадают

def generate_token() -> str:
    """Генерация безопасного токена."""
    return secrets.token_urlsafe(32)  # Возвращает токен длиной 32 символа

def create_token(expires_delta: timedelta = None) -> tuple[str, datetime]:
    """Создание токена с заданным временем жизни."""
    if expires_delta:
        expires_at = datetime.utcnow() + expires_delta  # Установка времени истечения токена
    else:
        expires_at = datetime.utcnow() + timedelta(hours=1)  # По умолчанию токен истекает через 1 час
    return generate_token(), expires_at  # Возвращает токен и время его истечения
