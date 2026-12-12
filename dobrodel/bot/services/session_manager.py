from typing import Dict, Optional

class SessionManager:
    def __init__(self):
        # Инициализация словаря для хранения сессий
        self.sessions: Dict[int, str] = {}

    async def save_token(self, telegram_id: int, token: str):
        # Сохранение токена для указанного Telegram ID
        self.sessions[telegram_id] = token

    async def get_token(self, telegram_id: int) -> Optional[str]:
        # Получение токена для указанного Telegram ID, если он существует
        return self.sessions.get(telegram_id)

    async def delete_session(self, telegram_id: int):
        # Удаление сессии для указанного Telegram ID, если она существует
        if telegram_id in self.sessions:
            del self.sessions[telegram_id]

# Создание экземпляра менеджера сессий
session_manager = SessionManager()
