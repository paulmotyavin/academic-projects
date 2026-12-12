from aiogram import Router
from aiogram.fsm.context import FSMContext
from aiogram.types import Message
from aiogram.filters import Command

from keyboards.admin_inline import get_admin_start_ib
from keyboards.moder_inline import get_moderator_start_ib
from services.api_client import APIClient
from services.session_manager import session_manager
from config import BotConfig
from states.auth import AuthState

router = Router(name=__name__)
api_client = APIClient(BotConfig.API_URL)

# Обработчик команды для доступа к админ-панели
@router.message(Command("admin"))
async def admin_panel(message: Message, state: FSMContext):
    await handle_panel_access(message, state, 'admin')

# Обработчик команды для доступа к панели модератора
@router.message(Command("moderator"))
async def moderator_panel(message: Message, state: FSMContext):
    await handle_panel_access(message, state, 'moderator')

# Проверка доступа к панели в зависимости от роли
async def handle_panel_access(message: Message, state: FSMContext, role: str):
    token = await session_manager.get_token(message.from_user.id)
    if not token:
        await message.answer("Введите логин:")
        await state.set_state(AuthState.waiting_login_admin if role == 'admin' else AuthState.waiting_login_moderator)
    else:
        await check_auth(message, token, role)

# Проверка авторизации пользователя
async def check_auth(message: Message, token: str, required_role: str):
    try:
        result = await api_client.graphql_query(
            """query GetMe($token: String!) { me(token: $token) { role } }""",
            variables={"token": token}
        )
        role = result['data']['me']['role']
        print("Результат", result)

        # Проверка роли пользователя
        if (required_role == 'admin' and role != 'ADMINISTRATOR') or (role not in ['ADMINISTRATOR', 'MODERATOR']):
            await message.answer("Доступ запрещен!")
            return

        # Отправка приветственного сообщения с соответствующей клавиатурой
        markup = get_admin_start_ib() if role == 'ADMINISTRATOR' else get_moderator_start_ib()
        await message.answer(f"Добро пожаловать, {role}!", reply_markup=markup)

    except Exception as e:
        await message.answer(f"Ошибка авторизации: {str(e)}")
        await session_manager.delete_session(message.from_user.id)

# Обработчик для ввода логина администратора
@router.message(AuthState.waiting_login_admin)
async def process_admin_login(message: Message, state: FSMContext):
    await process_login(message, state, 'admin')

# Обработчик для ввода логина модератора
@router.message(AuthState.waiting_login_moderator)
async def process_moderator_login(message: Message, state: FSMContext):
    await process_login(message, state, 'moderator')

# Обработка ввода логина и переход к вводу пароля
async def process_login(message: Message, state: FSMContext, login_type: str):
    await state.update_data(login_type=login_type)
    await state.update_data(login=message.text)
    await message.answer("Введите пароль:")
    await state.set_state(AuthState.waiting_password)

# Обработка ввода пароля и выполнение аутентификации
@router.message(AuthState.waiting_password)
async def process_password(message: Message, state: FSMContext):
    user_data = await state.get_data()
    login = user_data['login']
    password = message.text

    try:
        result = await api_client.graphql_query(
            """mutation Login($login: String!, $password: String!) {
                login(login: $login, password: $password) {
                    token
                }
            }""",
            variables={"login": login, "password": password}
        )

        # Проверка на ошибки аутентификации
        if result.get('errors'):
            errors = "\n".join([e.get('message', 'Unknown error') for e in result['errors']])
            await message.answer(f"Ошибка аутентификации:\n{errors}")
            return

        token = result['data']['login']['token']
        await session_manager.save_token(message.from_user.id, token)

        # Проверка роли после успешной аутентификации
        role_result = await api_client.graphql_query(
            """query GetMe($token: String!) { me(token: $token) { role } }""",
            variables={"token": token}
        )

        if role_result.get('errors'):
            errors = "\n".join([e.get('message', 'Unknown error') for e in role_result['errors']])
            await message.answer(f"Ошибка при проверке роли:\n{errors}")
            return

        role = role_result['data']['me']['role']
        if (user_data['login_type'] == 'admin' and role != 'ADMINISTRATOR') or (
                role not in ['ADMINISTRATOR', 'MODERATOR']):
            await message.answer("Доступ запрещен!")
        else:
            await message.answer("Авторизация успешна!")
            markup = get_admin_start_ib() if role == 'ADMINISTRATOR' else get_moderator_start_ib()
            await message.answer(f"Добро пожаловать, {role}!", reply_markup=markup)

    except Exception as e:
        await message.answer(f"Ошибка: {str(e)}")

    finally:
        await state.clear()  # Очистка состояния после завершения процесса
