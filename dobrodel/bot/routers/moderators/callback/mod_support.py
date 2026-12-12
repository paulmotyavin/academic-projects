from aiogram import F, Router
from aiogram.types import CallbackQuery, Message
from aiogram.fsm.context import FSMContext
from typing import Union

from config import BotConfig
from services.api_client import APIClient
from keyboards.moder_inline import get_tickets_list_ib, get_ticket_actions_ib
from states.admin import AdminState

router = Router()
api_client = APIClient(BotConfig.API_URL)

# Функция для отображения открытых тикетов
async def list_tickets(source: Union[CallbackQuery, tuple], offset: int):
    if isinstance(source, CallbackQuery):
        chat_id = source.message.chat.id  # Получаем ID чата
        message_id = source.message.message_id  # Получаем ID сообщения
        bot = source.bot  # Получаем объект бота
    else:
        chat_id, message_id, bot = source  # Если источник - кортеж, извлекаем данные

    try:
        # Запрос на получение открытых тикетов
        response = await api_client.graphql_query(
            """query { openTickets(limit: 10, offset: %d) { id isOpen userId } }""" % offset
        )
        tickets = response['data']['openTickets']  # Извлекаем тикеты из ответа
        await bot.edit_message_text(
            chat_id=chat_id,
            message_id=message_id,
            text="📨 Открытые тикеты:",
            reply_markup=get_tickets_list_ib(tickets, offset)  # Отправляем список тикетов
        )
    except Exception as e:
        # Обработка ошибок
        if isinstance(source, CallbackQuery):
            await source.answer(f"Ошибка: {str(e)}", show_alert=True)  # Уведомляем об ошибке
        else:
            await bot.send_message(chat_id, f"Ошибка: {str(e)}")  # Отправляем сообщение об ошибке

# Обработчик нажатия кнопки "Управлять тикетами"
@router.callback_query(F.data == "manage_tickets")
async def show_tickets(callback: CallbackQuery):
    await list_tickets(callback, offset=0)  # Показываем тикеты с начальным смещением

# Обработчик для просмотра деталей тикета
@router.callback_query(F.data.startswith("view_ticket_"))
async def view_ticket(callback: CallbackQuery):
    ticket_id, offset = map(int, callback.data.split("_")[2:])  # Извлекаем ID тикета и смещение

    # Запрос на получение деталей тикета
    response = await api_client.graphql_query(
        """query { ticket(ticketId: %d) { id isOpen userId messages { message userId } } }""" % ticket_id
    )
    ticket = response['data']['ticket']  # Извлекаем данные о тикете
    history = "\n".join(
        f"{'👤' if msg['userId'] == ticket['userId'] else '🛡'} {msg['message']}"
        for msg in ticket['messages']  # Формируем историю сообщений
    )

    status = "🟢 Открыт" if ticket['isOpen'] else "🔴 Закрыт"  # Определяем статус тикета
    text = f"📨 Тикет #{ticket['id']}\n{status}\n\nИстория:\n{history}"

    await callback.message.edit_text(
        text,
        reply_markup=get_ticket_actions_ib(ticket['id'], offset)  # Отправляем действия для тикета
    )

# Обработчик для ответа на тикет
@router.callback_query(F.data.startswith("reply_ticket_"))
async def reply_ticket(callback: CallbackQuery, state: FSMContext):
    ticket_id, offset = map(int, callback.data.split("_")[2:])  # Извлекаем ID тикета и смещение
    await state.update_data(
        current_ticket=ticket_id,  # Сохраняем текущий тикет
        ticket_offset=offset,  # Сохраняем смещение
        original_chat_id=callback.message.chat.id,  # Сохраняем ID чата
        original_message_id=callback.message.message_id  # Сохраняем ID сообщения
    )
    await state.set_state(AdminState.waiting_moderator_data)  # Устанавливаем состояние ожидания
    await callback.message.answer("Введите ваш ответ для пользователя:")  # Запрашиваем ответ

# Обработчик для обработки ответа на тикет
@router.message(F.text, AdminState.waiting_moderator_data)
async def handle_ticket_reply(message: Message, state: FSMContext):
    data = await state.get_data()  # Получаем сохраненные данные состояния
    try:
        # Запрос на добавление сообщения в тикет
        result = await api_client.graphql_query(
            """mutation { addMessage(ticketId: %d, userId: %s, message: "%s") { id } }""" %
            (data['current_ticket'], message.from_user.id, message.text)
        )
        await message.answer("✅ Ответ отправлен!")  # Уведомляем об успешной отправке

        # Обновляем список тикетов
        await list_tickets(
            (data['original_chat_id'], data['original_message_id'], message.bot),
            data['ticket_offset']
        )
    except Exception as e:
        await message.answer(f"❌ Ошибка: {str(e)}")  # Обработка ошибок
    await state.clear()  # Очищаем состояние

# Обработчик для постраничной навигации по тикетам
@router.callback_query(F.data.startswith("list_tickets_"))
async def handle_list_tickets(callback: CallbackQuery):
    offset = int(callback.data.split("_")[2])  # Извлекаем смещение
    await list_tickets(callback, offset)  # Загружаем и показываем тикеты

# Обработчик для закрытия тикета
@router.callback_query(F.data.startswith("close_ticket_"))
async def handle_close_ticket(callback: CallbackQuery):
    try:
        _, _, ticket_id, offset = callback.data.split("_")  # Извлекаем данные
        ticket_id = int(ticket_id)  # Преобразуем ID тикета в целое число
        offset = int(offset)  # Преобразуем смещение в целое число

        # Запрос на закрытие тикета
        response = await api_client.graphql_query(
            f"""mutation {{ closeTicket(ticketId: {ticket_id}) {{ id isOpen }} }}"""
        )

        if response.get('data', {}).get('closeTicket'):  # Проверяем, успешно ли закрыт тикет
            await callback.answer("✅ Тикет успешно закрыт!", show_alert=True)  # Уведомляем об успешном закрытии
            await list_tickets(callback, offset)  # Обновляем список тикетов
        else:
            await callback.answer("❌ Не удалось закрыть тикет", show_alert=True)  # Уведомляем об ошибке

    except Exception as e:
        await callback.answer(f"🚫 Ошибка: {str(e)}", show_alert=True)  # Обработка ошибок
