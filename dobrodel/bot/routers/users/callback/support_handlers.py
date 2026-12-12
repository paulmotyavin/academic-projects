from datetime import datetime, timezone, timedelta

from aiogram import Router, F
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery, Message, InlineKeyboardMarkup, InlineKeyboardButton, InputMediaPhoto, FSInputFile

from config import BotConfig  # Импорт конфигурации бота
from keyboards.user_inline import get_support_ib, get_faq_keyboard, get_back_ib, get_ticket_details_ib  # Импорт клавиатур
from services.api_client import APIClient  # Импорт API клиента
from states.user import Menu  # Импорт состояний пользователя

# Инициализация роутера для работы с поддержкой
router = Router(name="support_router")

# Создание экземпляра API клиента
api_client = APIClient(BotConfig.API_URL)

# Данные для часто задаваемых вопросов (FAQ)
faq_data = [
    {
        "question": "❓ Как скачать приложение?",
        "answer": "📲 Перейдите в раздел «Скачать приложение» в главном меню. Там вы найдете актуальную ссылку для скачивания."
    },
    {
        "question": "❓ Как зарегистрироваться?",
        "answer": "1. Скачайте приложение\n2. Откройте его и нажмите «Зарегистрироваться»\n3. Заполните основные данные"
    },
    {
        "question": "❓ Как найти проекты рядом?",
        "answer": "В приложении:\n1. Откройте «Поиск проектов»\n2. Включите геолокацию\n3. Используйте фильтр «Рядом со мной»"
    },
    {
        "question": "❓ Как зарегистрироваться на проект?",
        "answer": "1. Найдите проект в поиске\n2. Откройте его карточку\n3. Нажмите «Участвовать»"
    },
    {
        "question": "❓ Как отменить участие?",
        "answer": "В приложении:\n1. Откройте «Мои проекты»\n2. Выберите нужный проект\n3. Нажмите «Отменить участие»\n4. Подтвердите отмену"
    }
]

# Обработка нажатия кнопки "Поддержка"
@router.callback_query(F.data == "support")
async def show_support(call: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.support)  # Установка состояния поддержки

    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Поддержка.png"),
    ))

    await call.message.edit_caption(
        caption="🛠 Центр поддержки",
        reply_markup=get_support_ib()  # Получение клавиатуры поддержки
    )

# Обработка нажатия кнопки "FAQ"
@router.callback_query(F.data == "faq")
async def show_faq(call: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.faq)  # Установка состояния FAQ
    await state.update_data(faq_index=0)  # Сброс индекса FAQ
    await show_faq_page(call, 0)  # Показ первой страницы FAQ

# Функция для отображения страницы FAQ
async def show_faq_page(call: CallbackQuery, index: int):
    faq = faq_data[index]  # Получение текущего FAQ
    text = f"{faq['question']}\n\n{faq['answer']}"

    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Ответы на вопросы.png"),
    ))

    await call.message.edit_caption(
        caption=text,
        reply_markup=get_faq_keyboard(index, faq_data),  # Получение клавиатуры для навигации по FAQ
        parse_mode="Markdown"
    )

# Обработка навигации по FAQ
@router.callback_query(F.data.startswith(("prev_faq", "next_faq")))
async def handle_faq_pagination(call: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    current_index = data.get("faq_index", 0)

    # Обновление индекса в зависимости от нажатой кнопки
    if call.data == "prev_faq":
        new_index = (current_index - 1) % len(faq_data)
    else:
        new_index = (current_index + 1) % len(faq_data)

    await state.update_data(faq_index=new_index)  # Обновление состояния
    await show_faq_page(call, new_index)  # Показ новой страницы FAQ

# Обработка нажатия кнопки "Написать в поддержку"
@router.callback_query(F.data == "write_support")
async def request_support_message(call: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.waiting_support_message)  # Установка состояния ожидания сообщения

    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Написать в поддержку.png"),
    ))

    await call.message.edit_caption(
        caption="✍️ *Напишите ваше сообщение поддержке*\n\n"
                "Опишите подробно вашу проблему или вопрос. "
                "Мы ответим в течение 24 часов.\n\n"
                "_Для отмены нажмите кнопку ниже_",
        parse_mode="Markdown",
        reply_markup=InlineKeyboardMarkup(inline_keyboard=[
            [InlineKeyboardButton(text="❌ Отменить", callback_data="cancel_support")]
        ])
    )

# Обработка нажатия кнопки "Отменить" в поддержке
@router.callback_query(F.data == "cancel_support")
async def cancel_support(call: CallbackQuery, state: FSMContext):
    await state.clear()  # Очистка состояния

    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Поддержка.png"),
    ))

    await call.message.edit_caption(
        caption="💬 Поддержка",
        reply_markup=get_support_ib()  # Возврат к клавиатуре поддержки
    )

# Обработка сообщения от пользователя для поддержки
@router.message(Menu.waiting_support_message)
async def handle_support_message(message: Message, state: FSMContext):
    try:
        mutation = """
        mutation CreateTicket($userId: BigInt!, $message: String!) {
            createTicket(userId: $userId, message: $message) {
                id
                isOpen
                messages {
                    message
                }
            }
        }
        """

        variables = {
            "userId": message.from_user.id,  # ID пользователя
            "message": message.text  # Сообщение от пользователя
        }

        response = await api_client.graphql_query(
            query=mutation,
            variables=variables
        )

        if response.get('errors'):
            error_msg = "\n".join([e['message'] for e in response['errors']])
            raise Exception(f"GraphQL Error: {error_msg}")

        await message.answer(
            text="✅ *Ваше сообщение успешно отправлено!*\n\n"
                 "Спасибо за обращение. Мы ответим вам в ближайшее время.",
            parse_mode="Markdown",
            reply_markup=get_back_ib()  # Клавиатура для возврата
        )
    except Exception as e:
        await message.answer(
            text=f"⚠️ *Ошибка отправки:* {str(e)}",
            parse_mode="Markdown",
            reply_markup=get_back_ib()  # Клавиатура для возврата
        )
    await state.clear()  # Очистка состояния

# Обработка нажатия кнопки "Назад в поддержку"
@router.callback_query(F.data == "back_to_support")
async def back_to_support(call: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.support)  # Установка состояния поддержки

    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Поддержка.png"),
    ))
    await call.message.edit_caption(
        caption="💬 Поддержка",
        reply_markup=get_support_ib()  # Возврат к клавиатуре поддержки
    )

# Обработка нажатия кнопки "Мои тикеты"
@router.callback_query(F.data == "my_tickets")
async def show_user_tickets(call: CallbackQuery):
    try:
        query = """
        query UserTickets($userId: BigInt!) {
            userTickets(userId: $userId) {
                id
                isOpen
            }
        }
        """

        variables = {"userId": call.from_user.id}  # ID пользователя

        response = await api_client.graphql_query(
            query=query,
            variables=variables
        )

        if response.get('errors'):
            error_msg = "\n".join([e['message'] for e in response['errors']])
            return await call.answer(f"Ошибка: {error_msg}", show_alert=True)

        tickets = response['data']['userTickets']  # Получение тикетов пользователя

        if not tickets:
            await call.message.edit_caption(
                caption="📭 У вас пока нет созданных тикетов",
                reply_markup=InlineKeyboardMarkup(inline_keyboard=[
                    [InlineKeyboardButton(text="📝 Создать тикет", callback_data="write_support")],
                    [InlineKeyboardButton(text="🔙 Назад", callback_data="back_to_support")]
                ])
            )
            return

        buttons = []
        for ticket in tickets:
            status = '✅' if ticket['isOpen'] else '❌'
            buttons.append([InlineKeyboardButton(
                text=f"📨 #{ticket['id']} {status}",
                callback_data=f"view_my_ticket_{ticket['id']}"
            )])

        buttons.append([
            InlineKeyboardButton(
                text="🔙 Назад в поддержку",
                callback_data="back_to_support"
            )
        ])

        await call.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Мои тикеты.png"),
        ))

        await call.message.edit_caption(
            caption="📨 Ваши тикеты:",
            reply_markup=InlineKeyboardMarkup(inline_keyboard=buttons)  # Клавиатура с тикетами
        )

    except Exception as e:
        await call.answer(f"Ошибка: {str(e)}", show_alert=True)

# Обработка нажатия на тикет для просмотра его деталей
@router.callback_query(F.data.startswith("view_my_ticket_"))
async def view_my_ticket(callback: CallbackQuery, state: FSMContext):
    try:
        ticket_id = int(callback.data.split("_")[-1])  # Получение ID тикета

        response = await api_client.graphql_query(
            f"""query {{
                ticket(ticketId: {ticket_id}) {{
                    id
                    isOpen
                    messages {{ message userId createdAt }}
                }}
            }}"""
        )

        ticket = response['data']['ticket']  # Получение данных тикета
        if not ticket:
            return await callback.answer("❌ Тикет не найден", show_alert=True)

        months = {
            1: "января", 2: "февраля", 3: "марта", 4: "апреля",
            5: "мая", 6: "июня", 7: "июля", 8: "августа",
            9: "сентября", 10: "октября", 11: "ноября", 12: "декабря"
        }

        formatted_messages = []
        current_date = None
        moscow_tz = timezone(timedelta(hours=3))  # Московское время

        for msg in ticket['messages']:
            dt = datetime.fromisoformat(msg['createdAt']).astimezone(moscow_tz)
            date_str = f"{dt.day} {months[dt.month]} {dt.year} г."
            time_str = f"{dt.hour:02}:{dt.minute:02}"

            if date_str != current_date:
                formatted_messages.append(f"\n📅 {date_str}")
                current_date = date_str

            sender = "👤 Вы" if msg['userId'] == callback.from_user.id else "🛎 Поддержка"
            formatted_msg = (
                f"\n{sender} ({time_str}):\n"
                f"┃ {msg['message']}\n"
                f"┗━━━━━━━━━━━━━━━━"
            )
            formatted_messages.append(formatted_msg)

        history = "".join(formatted_messages)  # Форматирование истории сообщений

        status = "🟢 Открыт" if ticket['isOpen'] else "🔴 Закрыт"
        text = (
            f"📨 Тикет <b>#{ticket['id']}</b> | {status}\n"
            f"{history}"
        )

        await callback.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Мои тикеты.png"),
        ))

        await callback.message.edit_caption(
            caption=text,
            reply_markup=get_ticket_details_ib(ticket_id, ticket['isOpen']),  # Получение клавиатуры для деталей тикета
            parse_mode="HTML"
        )
        await state.update_data(ticket_message_id=callback.message.message_id)  # Сохранение ID сообщения

    except Exception as e:
        await callback.answer(f"Ошибка: {str(e)}", show_alert=True)

# Обработка нажатия кнопки "Ответить на тикет"
@router.callback_query(F.data.startswith("reply_my_ticket_"))
async def start_ticket_reply(callback: CallbackQuery, state: FSMContext):
    try:
        ticket_id = int(callback.data.split("_")[-1])  # Получение ID тикета
        await state.update_data(current_ticket=ticket_id)  # Сохранение текущего тикета
        await state.set_state(Menu.waiting_ticket_reply)  # Установка состояния ожидания ответа

        await callback.message.edit_caption(
            caption="✍️ Введите ваш ответ:",
            reply_markup=InlineKeyboardMarkup(inline_keyboard=[
                [InlineKeyboardButton(text="❌ Отмена", callback_data=f"view_my_ticket_{ticket_id}")]
            ]))
    except Exception as e:
        await callback.answer(f"Ошибка: {str(e)}", show_alert=True)

# Обработка сообщения от пользователя в ответ на тикет
@router.message(Menu.waiting_ticket_reply)
async def handle_ticket_reply(message: Message, state: FSMContext):
    try:
        data = await state.get_data()
        ticket_id = data['current_ticket']  # Получение ID тикета
        original_message_id = data.get('ticket_message_id')  # Получение ID оригинального сообщения

        response = await api_client.graphql_query(
            f"""mutation {{
                addMessage(
                    ticketId: {ticket_id},
                    userId: {message.from_user.id},
                    message: "{message.text}"
                ) {{ id }}
            }}"""
        )

        if response.get('errors'):
            error = response['errors'][0]['message']
            raise Exception(error)

        await message.answer("✅ Ответ добавлен!")  # Уведомление об успешном ответе

        # Получение обновленных данных тикета
        ticket_response = await api_client.graphql_query(
            f"""query {{
                ticket(ticketId: {ticket_id}) {{
                    id
                    isOpen
                    messages {{ message userId createdAt }}
                }}
            }}"""
        )
        ticket = ticket_response['data']['ticket']

        months = {
            1: "января", 2: "февраля", 3: "марта", 4: "апреля",
            5: "мая", 6: "июня", 7: "июля", 8: "августа",
            9: "сентября", 10: "октября", 11: "ноября", 12: "декабря"
        }

        formatted_messages = []
        current_date = None
        moscow_tz = timezone(timedelta(hours=3))  # Московское время

        for msg in ticket['messages']:
            dt = datetime.fromisoformat(msg['createdAt']).astimezone(moscow_tz)
            date_str = f"{dt.day} {months[dt.month]} {dt.year} г."
            time_str = f"{dt.hour:02}:{dt.minute:02}"
            if date_str != current_date:
                formatted_messages.append(f"\n📅 {date_str}")
                current_date = date_str
            sender = "👤 Вы" if msg['userId'] == message.from_user.id else "🛎 Поддержка"
            formatted_msg = (
                f"\n{sender} ({time_str}):\n"
                f"┃ {msg['message']}\n"
                f"┗━━━━━━━━━━━━━━━━"
            )
            formatted_messages.append(formatted_msg)

        history = "".join(formatted_messages)  # Форматирование истории сообщений
        status = "🟢 Открыт" if ticket['isOpen'] else "🔴 Закрыт"
        text = f"📨 Тикет <b>#{ticket['id']}</b> | {status}\n{history}"

        # Обновление оригинального сообщения с новым текстом
        if original_message_id:
            await message.bot.edit_message_caption(
                chat_id=message.chat.id,
                message_id=original_message_id,
                caption=text,
                reply_markup=get_ticket_details_ib(ticket_id, ticket['isOpen']),  # Обновление клавиатуры
                parse_mode="HTML"
            )
        else:
            await message.answer("✅ Ответ добавлен! Обновите просмотр тикета.")  # Уведомление об успешном добавлении ответа

    except Exception as e:
        await message.answer(f"❌ Ошибка: {str(e)}")  # Уведомление об ошибке
    finally:
        await state.clear()  # Очистка состояния
