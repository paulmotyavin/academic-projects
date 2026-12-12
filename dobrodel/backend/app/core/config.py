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

class StorageConfig:
    BUCKET_NAME = os.getenv("BUCKET_NAME")
    ENDPOINT_URL = os.getenv("ENDPOINT_URL")
    REGION_NAME = os.getenv("REGION_NAME")
    AWS_ACCESS_KEY_ID = os.getenv("AWS_ACCESS_KEY_ID")
    AWS_SECRET_ACCESS_KEY = os.getenv("AWS_SECRET_ACCESS_KEY")

ALLOWED_CONTENT_TYPES = [
    "application/pdf",  # PDF
    "image/jpeg",  # JPEG images
    "image/png",  # PNG images
    "image/gif",  # GIF images
    "image/bmp",  # BMP images
    "image/webp",  # WEBP images
    "application/msword",  # DOC files
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",  # DOCX files
]

MAX_FILE_SIZE = 25 * 1024 * 1024
