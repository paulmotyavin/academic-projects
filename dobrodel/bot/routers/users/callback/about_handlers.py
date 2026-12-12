from aiogram import types, Router, F
from aiogram.fsm.context import FSMContext
from aiogram.types import InputMediaPhoto, FSInputFile

from keyboards.user_inline import get_about_project_ib
from states.user import Menu

router = Router(name="about_router")

# Данные о проекте, которые будут отображаться пользователю
about_data = [
    {
        "text": "👋 <b>Добро пожаловать в ДоброДел!</b>\n\n"
                "«Возлюби ближнего твоего, как самого себя» (Марка 12:31)\n"
                "━━━━━━━━━━━━━━━━━━━━━━━\n"
                "Мы создали платформу, где добрые дела становятся простыми и доступными. "
                "Присоединяйтесь к сообществу, где каждый может:\n\n"
                "✅ Находить проекты по душе\n"
                "✅ Участвовать в реальных делах\n"
                "✅ Менять мир вокруг себя",
        "image": "resources/imgs/Добро пожаловать.png",  # Путь к изображению
        "emoji": "👋"  # Эмодзи для отображения
    },
    {
        "text": "🌟 <b>Любовь в действии</b>\n\n"
                "«Любите не словом или языком, но делом и истиной» (1 Иоанна 3:18)\n"
                "━━━━━━━━━━━━━━━━━━━━━━━\n"
                "У нас вы не просто ставите лайки - вы:\n\n"
                "🐾 Спасёте животных\n"
                "🌳 Посадите деревья\n"
                "🎁 Поможете нуждающимся\n"
                "Каждое действие здесь - шаг к лучшему миру!",
        "image": "resources/imgs/Любовь в действии.png",
        "emoji": "✨"
    },
    {
        "text": "⏳ <b>Добро не ждёт</b>\n\n"
                "«Всему своё время... время врачевать... время созидать» (Екклесиаст 3:1-3)\n"
                "━━━━━━━━━━━━━━━━━━━━━━━\n"
                "Не откладывайте добрые дела!\n\n"
                "🗓 Ежедневные мероприятия\n"
                "📍 Рядом с вашим домом\n"
                "🕒 Всего 1-2 часа в неделю\n"
                "Начните прямо сейчас - завтра может быть поздно!",
        "image": "resources/imgs/Добро не ждет.png",
        "emoji": "⏳"
    },
    {
        "text": "🔄 <b>Добро возвращается</b>\n\n"
                "«Давайте, и дастся вам» (Луки 6:38)\n"
                "━━━━━━━━━━━━━━━━━━━━━━━\n"
                "Наша система вознаграждений:\n\n"
                "🏆 Баллы за участие\n"
                "🎁 Призы от партнёров\n"
                "📈 Личный рейтинг добра\n"
                "Делитесь добром - получайте втрое больше!",
        "image": "resources/imgs/Добро возвращается.png",
        "emoji": "🔄"
    },
    {
        "text": "🌱 <b>Сейте добро</b>\n\n"
                "«Не унываем, делая добро» (Галатам 6:9)\n"
                "━━━━━━━━━━━━━━━━━━━━━━━\n"
                "Станьте частью вечного цикла:\n\n"
                "🌼 Ваше дело вдохновит других\n"
                "💬 Делитесь историями успеха\n"
                "👥 Приглашайте друзей\n"
                "Помните - даже маленькое дело меняет мир!",
        "image": "resources/imgs/Сейте добро.png",
        "emoji": "🌱"
    }
]

# Обработчик для отображения информации о проекте
@router.callback_query(F.data == "about_project")
async def about_project(call: types.CallbackQuery, state: FSMContext):
    await state.set_state(Menu.about_project)  # Устанавливаем состояние для меню о проекте
    await state.update_data(current_about_page=0)  # Обновляем текущее состояние страницы
    current_data = about_data[0]  # Получаем данные первой страницы

    # Обновляем медиа с изображением проекта
    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile(current_data["image"]),
    ))

    # Обновляем подпись к сообщению с текстом о проекте
    await call.message.edit_caption(
        caption=current_data["text"],
        reply_markup=get_about_project_ib(),  # Отправляем клавиатуру с кнопками
        parse_mode="HTML"  # Указываем форматирование текста
    )

# Обработчик для перехода на следующую страницу о проекте
@router.callback_query(F.data == "next_about_page")
async def next_about_page(call: types.CallbackQuery, state: FSMContext):
    data = await state.get_data()  # Получаем данные состояния
    current_page = data.get("current_about_page", 0)  # Получаем номер текущей страницы

    next_page = (current_page + 1) % len(about_data)  # Вычисляем номер следующей страницы
    await state.update_data(current_about_page=next_page)  # Обновляем состояние
    current_data = about_data[next_page]  # Получаем данные следующей страницы

    # Обновляем медиа с изображением следующей страницы
    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile(current_data["image"]),
    ))

    # Обновляем подпись к сообщению с текстом о проекте
    await call.message.edit_caption(
        caption=current_data["text"],
        reply_markup=get_about_project_ib(),  # Отправляем клавиатуру с кнопками
        parse_mode="HTML"
    )

# Обработчик для перехода на предыдущую страницу о проекте
@router.callback_query(F.data == "prev_about_page")
async def prev_about_page(call: types.CallbackQuery, state: FSMContext):
    data = await state.get_data()  # Получаем данные состояния
    current_page = data.get("current_about_page", 0)  # Получаем номер текущей страницы

    prev_page = (current_page - 1) % len(about_data)  # Вычисляем номер предыдущей страницы
    await state.update_data(current_about_page=prev_page)  # Обновляем состояние
    current_data = about_data[prev_page]  # Получаем данные предыдущей страницы

    # Обновляем медиа с изображением предыдущей страницы
    await call.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile(current_data["image"]),
    ))

    # Обновляем подпись к сообщению с текстом о проекте
    await call.message.edit_caption(
        caption=current_data["text"],
        reply_markup=get_about_project_ib(),  # Отправляем клавиатуру с кнопками
        parse_mode="HTML"
    )
