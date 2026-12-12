from aiogram.types import Message
from sqlalchemy import Integer, String, BigInteger, MetaData
from sqlalchemy.dialects.postgresql import JSONB
from sqlalchemy.ext.asyncio import create_async_engine, AsyncAttrs, AsyncSession, async_sessionmaker
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column
from sqlalchemy.future import select

from config import PostgresConfig

# Создание асинхронного движка для подключения к базе данных PostgreSQL
engine = create_async_engine(PostgresConfig.URL)


class Base(AsyncAttrs, DeclarativeBase):
    """
    Базовый класс для моделей SQLAlchemy.
    Использует асинхронные атрибуты и декларативный стиль.
    """
    metadata = MetaData(schema=PostgresConfig.SCHEMA)  # Установка схемы базы данных


class FSMState(Base):
    """
    Модель для хранения состояний конечного автомата (FSM).
    """
    __tablename__ = 'fsm_states'  # Имя таблицы в базе данных
    id: Mapped[int] = mapped_column(Integer, primary_key=True)  # Идентификатор состояния
    bot_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID бота
    chat_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID чата
    user_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID пользователя
    state: Mapped[str] = mapped_column(String, nullable=True)  # Текущее состояние


class FSMData(Base):
    """
    Модель для хранения данных конечного автомата (FSM).
    """
    __tablename__ = 'fsm_data'  # Имя таблицы в базе данных
    id: Mapped[int] = mapped_column(Integer, primary_key=True)  # Идентификатор данных
    bot_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID бота
    chat_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID чата
    user_id: Mapped[int] = mapped_column(BigInteger, nullable=False)  # ID пользователя
    data: Mapped[JSONB] = mapped_column(JSONB, nullable=True)  # Данные в формате JSONB


# Создание асинхронной сессии для работы с базой данных
async_session = async_sessionmaker(engine, expire_on_commit=False, class_=AsyncSession)


async def get_all_user_ids(message: Message):
    """
    Получает список всех ID пользователей, связанных с ботом.

    :param message: Сообщение от пользователя, содержащего информацию о боте.
    :return: Список ID пользователей.
    """
    async with async_session() as session:
        result = await session.execute(select(FSMState.chat_id).filter_by(
            bot_id=message.bot.id  # Фильтрация по ID бота
        ))
        user_ids = result.scalars().all()  # Получение всех ID пользователей

        return user_ids


async def get_list_users_with_data(message: Message):
    """
    Получает список пользователей и их данные, связанных с ботом.

    :param message: Сообщение от пользователя, содержащего информацию о боте.
    :return: Список данных пользователей.
    """
    async with async_session() as session:
        result = await session.execute(
            select(FSMData).filter_by(
                bot_id=message.bot.id  # Фильтрация по ID бота
            )
        )
        data = result.scalars().all()  # Получение всех данных пользователей

        return data