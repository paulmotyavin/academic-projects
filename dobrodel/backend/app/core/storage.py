import boto3
from botocore.client import Config
from botocore.exceptions import NoCredentialsError, ClientError
import os

from fastapi import HTTPException

from app.core.config import StorageConfig

# Инициализация клиента S3
s3 = boto3.client(
    's3',
    endpoint_url=StorageConfig.ENDPOINT_URL,
    region_name=StorageConfig.REGION_NAME,
    aws_access_key_id=StorageConfig.AWS_ACCESS_KEY_ID,
    aws_secret_access_key=StorageConfig.AWS_SECRET_ACCESS_KEY,
    config=Config(
        s3={'addressing_style': 'path'},
        signature_version='s3v4'
    )
)

def upload_file(bucket_name, file_name, object_name=None):
    """Загрузка файла в бакет с распределением по папкам."""
    if object_name is None:
        object_name = file_name

    if not os.path.exists(file_name):
        print(f"Файл {file_name} не найден.")
        return

    file_extension = os.path.splitext(file_name)[1].lower()
    if file_extension in ['.txt', '.pdf', '.docx', '.doc', '.xlsx', '.csv']:
        folder = 'docs/'
    elif file_extension in ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp']:
        folder = 'imgs/'
    else:
        folder = 'other/'

    full_object_name = folder + os.path.basename(file_name)

    try:
        with open(file_name, 'rb') as data:
            s3.put_object(
                Bucket=StorageConfig.BUCKET_NAME,
                Key=object_name,
                Body=data,
                ACL='public-read'  # Разрешаем публичный доступ
            )
        print(f"Файл {file_name} успешно загружен в папку {folder} как {full_object_name}.")
    except NoCredentialsError:
        print("Ошибка: Не найдены учетные данные AWS.")
    except ClientError as e:
        print(f"Ошибка при загрузке файла: {e}")


def generate_presigned_url(object_name: str, expiration: int = 3600) -> str:
    """
    Генерирует временную ссылку с ограниченным сроком действия
    :param object_name: Путь к файлу в хранилище (например 'other/dobrodel_v1.apk')
    :param expiration: Время жизни ссылки в секундах (по умолчанию 1 час)
    :return: URL для скачивания файла
    """
    try:
        s3.head_object(Bucket=StorageConfig.BUCKET_NAME, Key=object_name)

        url = s3.generate_presigned_url(
            'get_object',
            Params={
                'Bucket': StorageConfig.BUCKET_NAME,
                'Key': object_name
            },
            ExpiresIn=expiration
        )
        return url
    except ClientError as e:
        error_code = e.response['Error']['Code']
        if error_code == '404':
            raise HTTPException(status_code=404, detail="File not found")
        else:
            raise HTTPException(status_code=500, detail=f"Error generating URL: {str(e)}")

def download_file(bucket_name, object_name, file_name=None):
    if file_name is None:
        file_name = os.path.basename(object_name)
    try:
        s3.download_file(bucket_name, object_name, file_name)
        print(f"Файл {object_name} скачан как {file_name}.")
    except ClientError as e:
        if e.response['Error']['Code'] == '404':
            print(f"Файл {object_name} не найден в бакете {bucket_name}.")
        else:
            print(f"Ошибка при скачивании файла: {e}")

def list_files(bucket_name):
    """Список всех файлов в бакете."""
    try:
        response = s3.list_objects_v2(Bucket=bucket_name)
        if 'Contents' in response:
            print(f"Файлы в бакете {bucket_name}:")
            for obj in response['Contents']:
                print(obj['Key'])
        else:
            print(f"Бакет {bucket_name} пуст.")
    except ClientError as e:
        print(f"Ошибка при получении списка файлов: {e}")

def delete_file(bucket_name, object_name):
    """Удаление файла из бакета."""
    try:
        s3.delete_object(Bucket=bucket_name, Key=object_name)
        print(f"Файл {object_name} удален из бакета {bucket_name}.")
    except ClientError as e:
        print(f"Ошибка при удалении файла: {e}")
