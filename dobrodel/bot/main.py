import asyncio

from aiogram import Dispatcher, Bot
from aiogram.client.default import DefaultBotProperties
from aiogram.enums import ParseMode

from config import BotConfig, PostgresConfig
from routers import router as main_router
from services.PostgresStorage import PostgresStorage
from services.logging_config import logger

# Инициализация хранилища PostgreSQL с использованием DSN из конфигурации
storage = PostgresStorage(dsn=PostgresConfig.URL)


async def on_startup() -> None:
    # Подключение к хранилищу при старте бота
    await storage.connect()


async def main() -> None:
    # Создание экземпляра бота с токеном и настройками по умолчанию
    bot = Bot(token=BotConfig.TOKEN, default=DefaultBotProperties(parse_mode=ParseMode.HTML))

    # Инициализация диспетчера с хранилищем
    dp = Dispatcher(storage=storage)

    # Регистрация функции on_startup для выполнения при запуске
    dp.startup.register(on_startup)

    # Подключение основного маршрутизатора
    dp.include_router(router=main_router)

    try:
        # Запуск опроса обновлений от Telegram
        await dp.start_polling(bot)
        logger.info('Bot starting')  # Логирование информации о запуске бота
    finally:
        # Закрытие хранилища при завершении работы
        await dp.storage.close()


if __name__ == '__main__':
    # Запуск основного асинхронного цикла
    asyncio.run(main())