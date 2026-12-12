from aiogram import Router, F, types
from aiogram.filters import CommandStart
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery, InputMediaPhoto, FSInputFile
from aiogram.utils import markdown

from keyboards.user_inline import get_user_start_ib  # Импорт функции для получения клавиатуры
from states.user import Menu  # Импорт состояний пользователя

# Инициализация роутера для главного меню
router = Router(name="main_menu_router")

# Обработка нажатия кнопки "Назад к началу"
@router.callback_query(F.data == "back_to_start")
async def back_to_start(call: CallbackQuery, state: FSMContext):
    await state.clear()  # Очистка состояния пользователя
    welcome_text = markdown.text(  # Формирование приветственного текста с использованием Markdown
        markdown.text(f"👋 *Добро пожаловать, {call.from_user.first_name}!*"),
        markdown.text("⠀"),
        markdown.text("*ДоброДел* - твой проводник в мире добрых дел!"),
        markdown.text("⠀"),
        markdown.text("Здесь ты можешь:"),
        markdown.text("✅ Найти волонтерские проекты по душе"),
        markdown.text("✅ Узнать о местных НКО"),
        markdown.text("✅ Получить помощь и поддержку"),
        markdown.text("✅ Участвовать в проектах своего города"),
        markdown.text("⠀"),
        markdown.text("«Не уклоняйся делать добро, когда оно у тебя в руках» (Притчи 3:27)"),
        sep="\n",
    )

    # Обновление медиа сообщения с изображением
    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/ДоброДел-Помогать просто.png"),
    ))

    # Обновление подписи к сообщению с приветственным текстом и клавиатурой
    await call.message.edit_caption(
        caption=welcome_text,
        reply_markup=get_user_start_ib(),  # Получение клавиатуры для пользователя
        parse_mode="Markdown"  # Установка режима парсинга Markdown
    )

# Обработка команды /start
@router.message(CommandStart())
async def start(message: types.Message, state: FSMContext) -> None:
    await state.set_state(Menu.start)  # Установка состояния меню
    await state.update_data(data={"telegram_name": f'{message.from_user.first_name} {message.from_user.last_name}'})  # Сохранение имени пользователя
    welcome_text = markdown.text(  # Формирование приветственного текста с использованием Markdown
        markdown.text(f"👋 *Добро пожаловать, {message.from_user.first_name}!*"),
        markdown.text("⠀"),
        markdown.text("*ДоброДел* - твой проводник в мире добрых дел!"),
        markdown.text("⠀"),
        markdown.text("Здесь ты можешь:"),
        markdown.text("✅ Найти волонтерские проекты по душе"),
        markdown.text("✅ Узнать о местных НКО"),
        markdown.text("✅ Получить помощь и поддержку"),
        markdown.text("✅ Участвовать в проектах своего города"),
        markdown.text("⠀"),
        markdown.text("«Не уклоняйся делать добро, когда оно у тебя в руках» (Притчи 3:27)"),
        sep="\n",
    )

    # Отправка приветственного сообщения с изображением и клавиатурой
    await message.answer_photo(photo=FSInputFile("resources/imgs/ДоброДел-Помогать просто.png"), text=welcome_text,
                               reply_markup=get_user_start_ib(), parse_mode="Markdown")
