from typing import Union
from aiogram import Router, F
from aiogram.exceptions import TelegramBadRequest
from aiogram.fsm.context import FSMContext
from aiogram.types import Message, CallbackQuery
import re
import datetime

from config import BotConfig
from filters.common import IsAdmin
from keyboards.admin_inline import (
    get_users_ib,
    get_moderators_list_ib,
    get_moderator_details_ib,
    get_admin_start_ib
)
from services.api_client import APIClient
from services.session_manager import session_manager
from states.admin import AdminState

router = Router()
api_client = APIClient(BotConfig.API_URL)


# Функция для редактирования сообщения
async def edit_message(source: Union[CallbackQuery, Message], text: str, markup=None):
    try:
        if isinstance(source, CallbackQuery):
            await source.message.edit_text(text, reply_markup=markup)
        else:
            await source.edit_text(text, reply_markup=markup)
    except TelegramBadRequest:
        await source.message.answer(text, reply_markup=markup)


# Обработчик нажатия кнопки "Управление пользователями"
@router.callback_query(F.data == "users", IsAdmin())
async def handle_manage_users(callback: CallbackQuery):
    await edit_message(callback, "Управление пользователями:", get_users_ib())


# Обработчик создания модератора
@router.callback_query(F.data == "create_moderator", IsAdmin())
async def handle_create_moderator(callback: CallbackQuery, state: FSMContext):
    await state.update_data(original_message=callback.message.message_id)  # Сохраняем ID оригинального сообщения
    instruction = (
        "Введите данные модератора в следующем формате, каждое значение с новой строки:\n"
        "▫️ Фамилия\n"
        "▫️ Имя\n"
        "▫️ Телефон (7XXX...)\n"
        "▫️ Email\n"
        "▫️ Дата рождения (DD.MM.YYYY)\n"
        "▫️ Пароль (минимум 6 символов)\n\n"
        "Пример:\n"
        "Иванов\n"
        "Иван\n"
        "+79161234567\n"
        "ivanov@example.com\n"
        "15.05.1990\n"
        "secret123"
    )
    await edit_message(callback, instruction, None)  # Отправляем инструкции пользователю
    await state.set_state(AdminState.waiting_moderator_data)  # Устанавливаем состояние ожидания данных


# Валидация телефона
def validate_phone(phone: str) -> bool:
    return re.match(r'^(7)\d{10}$', phone.strip()) is not None


# Валидация email
def validate_email(email: str) -> bool:
    return re.match(r'^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+$', email.strip()) is not None


# Валидация даты
def validate_date(date_str: str) -> bool:
    try:
        datetime.datetime.strptime(date_str.strip(), '%d.%m.%Y')
        return True
    except ValueError:
        return False


# Обработчик получения данных модератора
@router.message(AdminState.waiting_moderator_data, IsAdmin())
async def process_moderator_data(message: Message, state: FSMContext):
    lines = [line.strip() for line in message.text.split('\n') if line.strip()]  # Разделяем ввод на строки
    data = await state.get_data()
    original_message_id = data.get('original_message')

    if len(lines) != 6:
        await message.answer(
            "❌ Ошибка: должно быть ровно 6 строк с данными. Пожалуйста, проверьте формат и повторите ввод.")
        return

    surname, name, phone, email, birth_date, password = lines  # Извлекаем данные

    # Проверка на пустые значения
    if not surname:
        await message.answer("❌ Фамилия не может быть пустой")
        return

    if not name:
        await message.answer("❌ Имя не может быть пустым")
        return

    # Проверка формата телефона
    if not validate_phone(phone):
        await message.answer("❌ Неверный формат телефона. Используйте формат +7XXXXXXXXXX или 8XXXXXXXXXX")
        return

    # Проверка формата email
    if not validate_email(email):
        await message.answer("❌ Неверный формат email")
        return

    # Проверка формата даты
    if not validate_date(birth_date):
        await message.answer("❌ Неверный формат даты рождения. Используйте DD.MM.YYYY")
        return

    # Проверка длины пароля
    if len(password) < 6:
        await message.answer("❌ Пароль должен содержать минимум 6 символов")
        return

    token = await session_manager.get_token(message.from_user.id)  # Получаем токен для API
    mutation = """
    mutation RegisterModerator(
        $surname: String!
        $name: String!
        $phone: String!
        $email: String!
        $birthDate: String!
        $password: String!
        $role: String!
    ) {
        register(userInput: {
            surname: $surname
            name: $name
            phone: $phone
            email: $email
            birthDate: $birthDate
            password: $password
            role: $role
            points: 0
        }) {
            id
            email
            role
        }
    }
    """

    try:
        # Выполняем запрос на создание модератора
        response = await api_client.graphql_query(
            mutation,
            variables={
                "surname": surname,
                "name": name,
                "phone": phone,
                "email": email,
                "birthDate": birth_date,
                "password": password,
                "role": "МОДЕРАТОР",
            },
            token=token
        )

        if 'errors' in response:
            error_message = response['errors'][0]['message']
            await message.answer(f"❌ Ошибка создания: {error_message}")
        else:
            await message.delete()  # Удаляем сообщение с данными

            await message.answer("✅ Модератор успешно добавлен!")  # Уведомляем об успешном добавлении

            # Обновляем оригинальное сообщение с пользователями
            await message.bot.edit_message_text(
                chat_id=message.chat.id,
                message_id=data['original_message'],
                text="Управление пользователями:",
                reply_markup=get_users_ib()
            )
            await state.clear()  # Очищаем состояние

    except Exception as e:
        await message.answer(f"⚠️ Ошибка сервера: {str(e)}")
        await state.clear()


# Обработчик нажатия кнопки "Список модераторов"
@router.callback_query(F.data == "list_moderators", IsAdmin())
async def handle_list_moderators(callback: CallbackQuery):
    query = """query { moderators { id name surname phone email } }"""  # Запрос для получения списка модераторов
    try:
        response = await api_client.graphql_query(query)
        moderators = response.get('data', {}).get('moderators', [])

        # Формируем текст для отображения списка модераторов
        text = "📋 Список модераторов:\n\n" + "\n".join(
            f"{i + 1}. {m['surname']} {m['name']}\n"
            f"   📞 {m['phone']}\n"
            f"   📧 {m['email']}\n"
            for i, m in enumerate(moderators)
        ) if moderators else "📋 Список модераторов пуст"

        await edit_message(callback, text, get_moderators_list_ib(moderators))  # Отправляем список модераторов

    except Exception as e:
        await callback.message.edit_text(f"Ошибка: {str(e)}")


# Обработчик нажатия кнопки "Детали модератора"
@router.callback_query(F.data.startswith("moderator_detail_"))
async def handle_moderator_detail(callback: CallbackQuery):
    moderator_id = int(callback.data.split("_")[2])  # Извлекаем ID модератора
    query = """query User($userId: Int!) {
        user(userId: $userId) {
            id
            name
            surname
            phone
            email
            birthDate
            role
            createdAt
        }
    }"""

    response = await api_client.graphql_query(query, variables={"userId": moderator_id})
    moderator = response.get('data', {}).get('user')

    # Формируем текст с деталями модератора
    text = (
        f"👤 Модератор:\n"
        f"▫️ ФИО: {moderator['surname']} {moderator['name']}\n"
        f"▫️ Телефон: {moderator['phone']}\n"
        f"▫️ Email: {moderator['email']}\n"
        f"▫️ Дата рождения: {moderator['birthDate']}\n"
        f"▫️ Роль: {moderator['role']}\n"
        f"▫️ Дата регистрации: {moderator['createdAt']}"
    )

    await edit_message(callback, text, get_moderator_details_ib(moderator_id))  # Отправляем детали модератора


# Обработчик нажатия кнопки "Удалить модератора"
@router.callback_query(F.data.startswith("delete_moderator_"))
async def handle_delete_moderator(callback: CallbackQuery):
    moderator_id = int(callback.data.split("_")[2])  # Извлекаем ID модератора

    mutation = """mutation DeleteUser($userId: Int!) {
        deleteUser(userId: $userId)
    }"""

    try:
        response = await api_client.graphql_query(
            mutation,
            variables={"userId": moderator_id}
        )
        if response.get('data', {}).get('deleteUser'):
            await callback.answer("✅ Модератор удален")  # Уведомляем об успешном удалении
            await handle_list_moderators(callback)  # Обновляем список модераторов
        else:
            await callback.answer("❌ Ошибка удаления")

    except Exception as e:
        await callback.answer(f"Ошибка: {str(e)}")


# Обработчик нажатия кнопки "Назад"
@router.callback_query(F.data == "back", IsAdmin())
async def handle_back(callback: CallbackQuery):
    await edit_message(callback, "Главное меню:", get_admin_start_ib())  # Возвращаем в главное меню


# Обработчик нажатия кнопки "Назад к администратору"
@router.callback_query(F.data == "back_to_admin")
async def handle_back_to_admin(callback: CallbackQuery):
    await handle_back(callback)  # Вызываем обработчик "Назад"
