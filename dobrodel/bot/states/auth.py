from aiogram.fsm.state import StatesGroup, State

class AuthState(StatesGroup):
    waiting_login_admin = State()
    waiting_login_moderator = State()
    waiting_password = State()

