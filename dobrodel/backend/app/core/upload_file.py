import uuid
from io import BytesIO
from pathlib import Path
import filetype
from fastapi import HTTPException
from app.core.config import StorageConfig
from app.core.storage import s3
from app.core.config import ALLOWED_CONTENT_TYPES, MAX_FILE_SIZE

async def upload_file(file):
    try:
        # Чтение содержимого файла
        file_content = await file.read()
        file_size = len(file_content)

        # Проверка размера файла
        if file_size > MAX_FILE_SIZE:
            raise HTTPException(status_code=400, detail="File size exceeds 10MB limit")

        # Определение типа файла
        kind = filetype.guess(file_content)
        if kind is None or kind.mime not in ALLOWED_CONTENT_TYPES:
            raise HTTPException(status_code=400, detail="Unsupported file type")

        # Получение расширения файла
        file_extension = Path(file.filename).suffix.lower()
        if not file_extension:
            file_extension = "." + kind.extension

        # Определение папки для загрузки
        folder = get_upload_folder(kind.mime)
        object_name = f"{folder}/{uuid.uuid4()}{file_extension}"

        # Загрузка файла в S3
        s3.upload_fileobj(
            BytesIO(file_content),
            StorageConfig.BUCKET_NAME,
            object_name,
            ExtraArgs={'ACL': 'public-read', 'ContentType': kind.mime or 'application/octet-stream'}
        )

        # Формирование URL загруженного файла
        file_url = f"{StorageConfig.ENDPOINT_URL}/{StorageConfig.BUCKET_NAME}/{object_name}"
        print(file_url)
        return file_url

    except Exception as e:
        print(f"Error: {e}")
        raise HTTPException(status_code=500, detail="File upload failed")


async def upload_file_from_buffer(
        buffer: BytesIO,
        filename: str,
        content_type: str = "application/octet-stream"
) -> str:
    try:
        buffer.seek(0)  # Установка указателя на начало буфера

        # Получение расширения файла
        file_extension = Path(filename).suffix.lower()
        if not file_extension:
            header = buffer.read(1024)  # Чтение первых 1024 байт для определения типа
            buffer.seek(0)  # Возврат указателя на начало
            kind = filetype.guess(header)
            file_extension = f".{kind.extension}" if kind else ""

        folder = "certificates"  # Задание папки для загрузки
        object_name = f"{folder}/{uuid.uuid4()}{file_extension}"

        # Проверка конфигурации имени S3 bucket
        if not hasattr(StorageConfig, 'BUCKET_NAME') or not StorageConfig.BUCKET_NAME:
            raise ValueError("S3 bucket name not configured")

        buffer.seek(0)  # Установка указателя на начало буфера
        # Загрузка файла в S3
        s3.upload_fileobj(
            Fileobj=buffer,
            Bucket=StorageConfig.BUCKET_NAME,
            Key=object_name,
            ExtraArgs={
                'ACL': 'public-read',
                'ContentType': content_type
            }
        )

        # Формирование URL загруженного файла
        return f"{StorageConfig.ENDPOINT_URL}/{StorageConfig.BUCKET_NAME}/{object_name}"

    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"Failed to upload certificate: {str(e)}"
        )

def get_upload_folder(file_type: str) -> str:
    # Определение папки для загрузки в зависимости от типа файла
    if file_type == "application/pdf":
        return "docs"
    elif file_type.startswith("image/"):
        return "imgs"
    else:
        return "other"