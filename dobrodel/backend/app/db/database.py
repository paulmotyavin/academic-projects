from sqlalchemy import text
from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession, async_sessionmaker

from app.core.config import PostgresConfig

# Создание асинхронного движка SQLAlchemy для подключения к базе данных PostgreSQL
engine = create_async_engine(PostgresConfig.URL)

# Создание асинхронной сессии с отключением истечения при коммите
async_session = async_sessionmaker(engine, expire_on_commit=False, class_=AsyncSession)

async def generate_custom_code():
    """Генерация пользовательского кода с использованием SQL функции."""
    async with async_session() as session:  # Открытие асинхронной сессии
        result = await session.execute(text("SELECT generate_custom_code()"))  # Выполнение SQL-запроса
        return result.scalar()  # Возврат первого результата запроса
