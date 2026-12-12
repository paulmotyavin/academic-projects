import aiohttp
from typing import Optional, Dict, Any


class APIClient:
    def __init__(self, base_url: str):
        """
        Инициализация клиента API.

        :param base_url: Базовый URL для API.
        """
        self.base_url = base_url
        self.graphql_url = f"{base_url}/graphql"  # URL для GraphQL запросов
        self.upload_url = f"{base_url}/upload"  # URL для загрузки файлов
        self.download_url = f"{base_url}/get-apk-url"  # URL для получения ссылки на APK

    async def graphql_query(
            self,
            query: str,
            variables: Optional[Dict] = None,
            token: Optional[str] = None
    ) -> Dict[str, Any]:
        """
        Выполнение GraphQL запроса.

        :param query: GraphQL запрос в виде строки.
        :param variables: Переменные для запроса (опционально).
        :param token: Токен авторизации (опционально).
        :return: Ответ от API в формате словаря.
        """
        headers = {}
        if token:
            headers["Authorization"] = f"Bearer {token}"  # Добавление токена в заголовки, если он есть

        async with aiohttp.ClientSession() as session:
            async with session.post(
                    self.graphql_url,
                    json={"query": query, "variables": variables},  # Отправка запроса с переменными
                    headers=headers
            ) as response:
                response.raise_for_status()  # Проверка на ошибки HTTP
                return await response.json()  # Возврат ответа в формате JSON

    async def upload_file(self, file_data: bytes, filename: str) -> str:
        """
        Загрузка файла на сервер.

        :param file_data: Данные файла в байтовом формате.
        :param filename: Имя файла.
        :return: URL загруженного файла.
        """
        async with aiohttp.ClientSession() as session:
            form_data = aiohttp.FormData()  # Создание формы для загрузки
            form_data.add_field('file', file_data, filename=filename)  # Добавление файла в форму

            async with session.post(self.upload_url, data=form_data) as response:
                response.raise_for_status()  # Проверка на ошибки HTTP
                return await response.text()  # Возврат ответа от сервера

    async def get_apk_url(self) -> str:
        """
        Получает URL для скачивания APK.

        :return: URL для скачивания APK.
        """
        async with aiohttp.ClientSession() as session:
            async with session.get(self.download_url) as response:
                return await response.text()  # Возврат текста ответа, содержащего URL


class APIError(Exception):
    """Кастомное исключение для ошибок API"""

    def __init__(self, message: str, status_code: Optional[int] = None):
        """
        Инициализация исключения APIError.

        :param message: Сообщение об ошибке.
        :param status_code: Код статуса HTTP (опционально).
        """
        self.status_code = status_code  # Сохранение кода статуса
        super().__init__(message)  # Вызов конструктора родительского класса
