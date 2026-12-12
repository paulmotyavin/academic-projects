import os

from sqlalchemy.engine import URL


class PostgresConfig:
    USER = os.getenv("DB_USER")
    PASS = os.getenv("DB_PASS")
    HOST = os.getenv("DB_HOST")
    PORT = int(os.getenv("DB_PORT", "5432"))
    NAME = os.getenv("DB_NAME")
    SCHEMA = os.getenv("DB_SCHEMA", "public")

    URL = URL.create(
        "postgresql+asyncpg", username=USER, password=PASS, host=HOST, port=PORT, database=NAME
    )


class BotConfig:
    TOKEN = os.getenv("BOT_TOKEN")
    API_URL = os.getenv("API_URL", "http://127.0.0.1:8000").rstrip("/")
    PROJECT_PUBLIC_URL = os.getenv("PROJECT_PUBLIC_URL", "").rstrip("/")
    WEBHOOK_URL = os.getenv("WEBHOOK_URL")
    WEBHOOK_PATH = f"/webhook/{TOKEN}"
    WEBAPP_HOST = os.getenv("WEBAPP_HOST")
    WEBAPP_PORT = os.getenv("WEBAPP_PORT")
