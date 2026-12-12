from aiogram.filters import BaseFilter
from aiogram.types import Message, CallbackQuery
from services.api_client import APIClient
from services.session_manager import session_manager
from config import BotConfig

api_client = APIClient(BotConfig.API_URL)

class IsAdmin(BaseFilter):
    async def __call__(self, update: Message | CallbackQuery) -> bool:
        telegram_id = update.from_user.id
        token = await session_manager.get_token(telegram_id)
        if not token:
            return False

        try:
            result = await api_client.graphql_query(
                """query GetMe($token: String!) { me(token: $token) { role } }""",
                variables={"token": token}
            )
            return result['data']['me']['role'] == 'ADMINISTRATOR'
        except Exception:
            return False


class IsModerator(BaseFilter):
    async def __call__(self, update: Message | CallbackQuery) -> bool:
        telegram_id = update.from_user.id
        token = await session_manager.get_token(telegram_id)
        if not token:
            return False

        try:
            result = await api_client.graphql_query(
                """query GetMe($token: String!) { me(token: $token) { role } }""",
                variables={"token": token}
            )
            return result['data']['me']['role'] == 'MODERATOR'
        except Exception:
            return False