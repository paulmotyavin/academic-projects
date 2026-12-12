from datetime import datetime
from aiogram import Router, F
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery, Message, InlineKeyboardButton, InlineKeyboardMarkup, KeyboardButton, \
    ReplyKeyboardMarkup, FSInputFile, InputMediaPhoto
from aiogram.utils.keyboard import InlineKeyboardBuilder
from config import BotConfig
from keyboards.user_inline import filters_ib
from services.api_client import APIClient
from states.user import Menu

# Инициализация роутера и API клиента
router = Router(name="projects_router")
api_client = APIClient(BotConfig.API_URL)

# Константы для пагинации
PAGE_LIMIT = 5  # Лимит проектов на странице
TAGS_PER_PAGE = 6  # Количество тегов на странице


# Обработчик начала поиска проектов
@router.callback_query(F.data == "search_projects")
async def start_search_projects(callback: CallbackQuery, state: FSMContext):
    """Инициализация состояния поиска и сброс фильтров"""
    await state.set_state(Menu.search_projects)
    await state.update_data(
        current_filter=None,
        category_id=None,
        tags=[],
        start_date=None,
        location=None,
        pending_category=None,
        pending_tags=[],
        pending_date=None,
        pending_location=None,
        page_offset=0
    )

    # Обновление медиа и интерфейса
    await callback.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Поиск проектов.png"),
    ))
    await callback.message.edit_caption(
        caption="🔍 Выберите фильтры для поиска:",
        reply_markup=filters_ib()
    )


# Меню категорий
@router.callback_query(F.data == "filters_categories")
async def show_categories_menu(callback: CallbackQuery, state: FSMContext):
    """Отображение категорий с интерактивными кнопками"""
    await state.update_data(
        current_filter=None,
        pending_category=None,
        pending_tags=[],
        pending_date=None,
        pending_location=None
    )

    # Создание клавиатуры категорий
    categories_markup = InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="🐾 Животные", callback_data="category_1"),
            InlineKeyboardButton(text="🌿 Экология", callback_data="category_3")
        ],
        [
            InlineKeyboardButton(text="🎓 Образование", callback_data="category_4"),
            InlineKeyboardButton(text="🙏 Религия", callback_data="category_5")
        ],
        [
            InlineKeyboardButton(text="🤝 Социальная помощь", callback_data="category_2")
        ],
        [
            InlineKeyboardButton(text="🔍 Применить", callback_data="apply_category"),
            InlineKeyboardButton(text="🔙 Назад", callback_data="search_projects")
        ]
    ])

    # Обновление интерфейса
    await callback.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Категории.png"),
    ))
    await callback.message.edit_caption(
        caption="🏷 Выберите категорию:",
        reply_markup=categories_markup
    )


# Обработчик выбора категории
@router.callback_query(F.data.startswith("category_"))
async def select_category(callback: CallbackQuery, state: FSMContext):
    """Обновление состояния выбранной категории"""
    data = await state.get_data()
    current_pending = data.get('pending_category')
    category_id = int(callback.data.split("_")[1])

    # Переключение состояния выбора
    new_pending = category_id if current_pending != category_id else None
    await state.update_data(pending_category=new_pending)

    # Список доступных категорий
    categories = [
        {"id": 1, "name": "🐾 Животные"},
        {"id": 3, "name": "🌿 Экология"},
        {"id": 4, "name": "🎓 Образование"},
        {"id": 5, "name": "🙏 Религия"},
        {"id": 2, "name": "🤝 Социальная помощь"}
    ]

    # Динамическое обновление кнопок
    keyboard = []
    for i in range(0, len(categories), 2):
        row = []
        for cat in categories[i:i + 2]:
            selected = new_pending == cat['id']
            btn_text = f"✅ {cat['name']}" if selected else cat['name']
            row.append(InlineKeyboardButton(text=btn_text, callback_data=f"category_{cat['id']}"))
        keyboard.append(row)

    keyboard.append([
        InlineKeyboardButton(text="🔍 Применить", callback_data="apply_category"),
        InlineKeyboardButton(text="🔙 Назад", callback_data="search_projects")
    ])

    await callback.message.edit_reply_markup(
        reply_markup=InlineKeyboardMarkup(inline_keyboard=keyboard)
    )
    await callback.answer()


# Обработчик применения фильтра категорий
@router.callback_query(F.data == "apply_category")
async def apply_category_filter(callback: CallbackQuery, state: FSMContext):
    """Применение выбранной категории к фильтру"""
    data = await state.get_data()
    category_id = data.get('pending_category')
    if not category_id:
        await callback.answer("ℹ️ Сначала выберите категорию")
        return

    # Обновление глобальных параметров фильтра
    await state.update_data(
        current_filter='category',
        category_id=category_id,
        pending_category=None,
        tags=[],
        start_date=None,
        location=None,
        page_offset=0
    )
    await callback.answer("✅ Фильтр по категории применен")
    await show_filtered_projects(callback, state)


# Обработчик тегов
@router.callback_query(F.data == "filters_tags")
async def show_tags_menu(callback: CallbackQuery, state: FSMContext):
    """Инициализация меню выбора тегов"""
    await state.update_data(
        current_filter=None,
        pending_tags=[],
        pending_category=None,
        pending_date=None,
        pending_location=None,
        tags_page=0
    )
    await _show_tags_page(callback, state)


async def _show_tags_page(callback: CallbackQuery, state: FSMContext):
    """Отображение пагинированного списка тегов"""
    data = await state.get_data()
    current_page = data.get("tags_page", 0)
    selected_tags = data.get("pending_tags", [])

    # Получение тегов через GraphQL
    response = await api_client.graphql_query("query { tags { id name } }")
    all_tags = [{"id": int(tag['id']), "name": tag['name']} for tag in response['data']['tags']]

    # Пагинация
    start_idx = current_page * TAGS_PER_PAGE
    end_idx = start_idx + TAGS_PER_PAGE
    page_tags = all_tags[start_idx:end_idx]

    # Построение клавиатуры
    builder = InlineKeyboardBuilder()
    for tag in page_tags:
        is_selected = tag['id'] in selected_tags
        builder.button(
            text=f"{'✅ ' if is_selected else ''}#{tag['name']}",
            callback_data=f"tag_{tag['id']}"
        )

    # Кнопки пагинации
    pagination_buttons = []
    if current_page > 0:
        pagination_buttons.append(InlineKeyboardButton(text="⬅", callback_data="page_tags_prev"))
    if end_idx < len(all_tags):
        pagination_buttons.append(InlineKeyboardButton(text="➡", callback_data="page_tags_next"))

    builder.row(*pagination_buttons)
    builder.row(
        InlineKeyboardButton(text="🔍 Применить", callback_data="apply_tags"),
        InlineKeyboardButton(text="🔙 Назад", callback_data="search_projects")
    )
    builder.adjust(2, repeat=True)

    # Обновление интерфейса
    await callback.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/Тэги.png"),
    ))
    await callback.message.edit_caption(
        caption=f"🏷 Выберите теги (страница {current_page + 1}/{(len(all_tags) - 1) // TAGS_PER_PAGE + 1}):",
        reply_markup=builder.as_markup()
    )


# Обработчик пагинации тегов
@router.callback_query(F.data.in_(["page_tags_prev", "page_tags_next"]))
async def handle_tags_pagination(callback: CallbackQuery, state: FSMContext):
    """Навигация по страницам тегов"""
    data = await state.get_data()
    current_page = data.get("tags_page", 0)

    # Расчет новой страницы
    new_page = current_page - 1 if callback.data == "page_tags_prev" else current_page + 1
    await state.update_data(tags_page=new_page)
    await _show_tags_page(callback, state)
    await callback.answer()


# Обработчик выбора тега
@router.callback_query(F.data.startswith("tag_"))
async def select_tag(callback: CallbackQuery, state: FSMContext):
    """Обновление списка выбранных тегов"""
    tag_id = int(callback.data.split("_")[1])
    data = await state.get_data()
    selected_tags = data.get("pending_tags", [].copy())

    # Добавление/удаление тега
    if tag_id in selected_tags:
        selected_tags.remove(tag_id)
    else:
        selected_tags.append(tag_id)

    await state.update_data(pending_tags=selected_tags)
    await _show_tags_page(callback, state)
    await callback.answer()


# Обработчик применения фильтра тегов
@router.callback_query(F.data == "apply_tags")
async def apply_tags_filter(callback: CallbackQuery, state: FSMContext):
    """Активация фильтра по тегам"""
    data = await state.get_data()
    selected_tags = data.get('pending_tags', [])
    if not selected_tags:
        await callback.answer("ℹ️ Сначала выберите теги")
        return

    await state.update_data(
        current_filter='tags',
        tags=selected_tags,
        pending_tags=None,
        category_id=None,
        start_date=None,
        location=None,
        page_offset=0
    )
    await callback.answer("✅ Фильтр по тегам применен")
    await show_filtered_projects(callback, state)


# Обработчик фильтра по датам
@router.callback_query(F.data == "filters_dates")
async def show_dates_menu(callback: CallbackQuery, state: FSMContext):
    """Инициализация меню выбора дат"""
    await state.update_data(
        current_filter=None,
        pending_date=None,
        pending_category=None,
        pending_tags=[],
        pending_location=None
    )

    # Получение доступных дат из API
    response = await api_client.graphql_query("""query { projects(limit: 100) { startDate } }""")
    current_date = datetime.now().date()

    # Фильтрация будущих дат
    dates = sorted({
        datetime.fromisoformat(p['startDate']).date()
        for p in response['data']['projects']
        if datetime.fromisoformat(p['startDate']).date() > current_date
    })

    # Построение клавиатуры с датами
    builder = InlineKeyboardBuilder()
    for date in dates:
        builder.button(text=date.strftime("%d.%m.%Y"), callback_data=f"date_{date.isoformat()}")
    builder.button(text="🔍 Применить", callback_data="apply_date")
    builder.button(text="🔙 Назад", callback_data="search_projects")
    builder.adjust(2, 1)

    # Обновление интерфейса
    await callback.message.edit_media(media=InputMediaPhoto(
        media=FSInputFile("resources/imgs/По дате.png"),
    ))
    await callback.message.edit_caption(
        caption="📅 Выберите дату:",
        reply_markup=builder.as_markup()
    )


# Обработчик выбора даты
@router.callback_query(F.data.startswith("date_"))
async def select_date(callback: CallbackQuery, state: FSMContext):
    """Обновление выбранной даты"""
    data = await state.get_data()
    current_pending = data.get('pending_date')
    selected_date = callback.data.split("_")[1]

    new_pending = selected_date if current_pending != selected_date else None
    await state.update_data(pending_date=new_pending)

    # Обновление клавиатуры с выделением выбранной даты
    response = await api_client.graphql_query("""query { projects(limit: 100) { startDate } }""")
    current_date = datetime.now().date()
    dates = sorted({
        datetime.fromisoformat(p['startDate']).date()
        for p in response['data']['projects']
        if datetime.fromisoformat(p['startDate']).date() > current_date
    })

    builder = InlineKeyboardBuilder()
    for date in dates:
        date_str = date.isoformat()
        selected = new_pending == date_str
        emoji = "✅ " if selected else ""
        builder.button(
            text=f"{emoji}{date.strftime('%d.%m.%Y')}",
            callback_data=f"date_{date_str}"
        )

    builder.button(text="🔍 Применить", callback_data="apply_date")
    builder.button(text="🔙 Назад", callback_data="search_projects")
    builder.adjust(2, 1)

    await callback.message.edit_reply_markup(reply_markup=builder.as_markup())
    await callback.answer()


# Обработчик применения фильтра даты
@router.callback_query(F.data == "apply_date")
async def apply_date_filter(callback: CallbackQuery, state: FSMContext):
    """Активация фильтра по дате"""
    data = await state.get_data()
    selected_date = data.get('pending_date')
    if not selected_date:
        await callback.answer("ℹ️ Сначала выберите дату")
        return

    await state.update_data(
        current_filter='date',
        start_date=selected_date,
        pending_date=None,
        category_id=None,
        tags=[],
        location=None,
        page_offset=0
    )
    await callback.answer("✅ Фильтр по дате применен")
    await show_filtered_projects(callback, state)


# Обработчик фильтра по локации
@router.callback_query(F.data == "filters_location")
async def request_location(callback: CallbackQuery, state: FSMContext):
    """Запрос геолокации пользователя"""
    await state.update_data(
        current_filter=None,
        pending_location=None,
        pending_category=None,
        pending_tags=[],
        pending_date=None
    )

    # Отправка запроса на геопозицию
    await callback.message.answer(
        "📍 Пожалуйста, отправьте вашу геопозицию:",
        reply_markup=ReplyKeyboardMarkup(
            keyboard=[[KeyboardButton(text="📍 Отправить локацию", request_location=True)]],
            resize_keyboard=True,
            one_time_keyboard=True
        )
    )
    await state.set_state(Menu.waiting_location)


# Обработчик получения локации
@router.message(F.location, Menu.waiting_location)
async def handle_location(message: Message, state: FSMContext):
    """Сохранение полученной геопозиции"""
    location = message.location
    await state.update_data(
        pending_location={
            'latitude': location.latitude,
            'longitude': location.longitude
        }
    )

    # Подтверждение получения локации
    await message.answer_photo(
        photo=FSInputFile("resources/imgs/ДоброДел-Помогать просто.png"),
        caption="📍 Локация получена. Нажмите «Применить» для использования.",
        reply_markup=InlineKeyboardMarkup(inline_keyboard=[
            [InlineKeyboardButton(text="🔍 Применить", callback_data="apply_location")],
            [InlineKeyboardButton(text="🔙 Назад", callback_data="search_projects")]
        ])
    )


# Обработчик применения фильтра локации
@router.callback_query(F.data == "apply_location")
async def apply_location_filter(callback: CallbackQuery, state: FSMContext):
    """Активация фильтра по геопозиции"""
    data = await state.get_data()
    location = data.get('pending_location')
    if not location:
        await callback.answer("ℹ️ Сначала отправьте локацию")
        return

    await state.update_data(
        current_filter='location',
        location=location,
        pending_location=None,
        category_id=None,
        tags=[],
        start_date=None,
        page_offset=0
    )
    await callback.answer("✅ Фильтр по локации применен")
    await show_filtered_projects(callback, state)


# Формирование GraphQL запроса
async def build_project_query(filters: dict) -> str:
    """Динамическое построение запроса на основе фильтров"""
    query_params = []
    current_filter = filters.get('current_filter')

    # Добавление параметров в зависимости от активного фильтра
    if current_filter == 'category' and filters.get('category_id'):
        query_params.append(f"categoryId: {filters['category_id']}")
    elif current_filter == 'tags' and filters.get('tags'):
        query_params.append(f"tags: {filters['tags']}")
    elif current_filter == 'date' and filters.get('start_date'):
        query_params.append(f'startDate: "{filters["start_date"]}"')
    elif current_filter == 'location' and filters.get('location'):
        lat = filters['location']['latitude']
        lon = filters['location']['longitude']
        query_params.append(f'near: {{point: {{latitude: {lat}, longitude: {lon}}}, radius: 10}}')

    # Добавление пагинации
    limit = PAGE_LIMIT
    offset = filters.get('page_offset', 0)
    query_params.append(f"limit: {limit}")
    query_params.append(f"offset: {offset}")

    return f"""query {{
        filteredProjects({', '.join(query_params)}) {{
            id
            title
            startDate
            category {{ name }}
            location {{ address }}
            tags {{ id name }}
        }}
    }}"""


# Отображение результатов поиска
async def show_filtered_projects(source: CallbackQuery | Message, state: FSMContext):
    """Отображение отфильтрованных проектов с пагинацией"""
    data = await state.get_data()
    query = await build_project_query(data)

    try:
        response = await api_client.graphql_query(query)
        projects = response.get('data', {}).get('filteredProjects', [])
    except Exception as e:
        await source.answer("⚠️ Ошибка при загрузке проектов")
        return

    if not projects:
        await source.answer("🚫 По вашему запросу ничего не найдено")
        return

    # Форматирование списка проектов
    text = "🔍 Найденные проекты:\n\n"
    for project in projects:
        tags = ", ".join([f"#{t['name']}" for t in project['tags']])
        date = datetime.fromisoformat(project['startDate']).strftime('%d.%m.%Y %H:%M')
        text += (
            f"📌 {project['title']}\n"
            f"📅 {date}\n"
            f"🏷 {tags}\n"
            f"📍 {project['location']['address']}\n\n"
        )

    # Построение клавиатуры с пагинацией
    builder = InlineKeyboardBuilder()
    for project in projects:
        builder.button(
            text=f"{project['title'][:15]}...",
            callback_data=f"view_project_{project['id']}"
        )

    current_offset = data.get('page_offset', 0)
    if current_offset > 0:
        builder.button(text="⬅ Назад", callback_data="page_prev")
    if len(projects) == PAGE_LIMIT:
        builder.button(text="Вперёд ➡", callback_data="page_next")

    builder.button(text="🔙 К фильтрам", callback_data="search_projects")
    builder.adjust(1, 2)

    # Обновление интерфейса
    if isinstance(source, CallbackQuery):
        await source.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Проекты.png"),
        ))
        await source.message.edit_caption(
            caption=text,
            reply_markup=builder.as_markup()
        )
    else:
        await source.answer(text, reply_markup=builder.as_markup())


# Обработчик пагинации результатов
@router.callback_query(F.data.startswith("page_"))
async def handle_pagination(callback: CallbackQuery, state: FSMContext):
    """Навигация по страницам результатов"""
    data = await state.get_data()
    current_offset = data.get('page_offset', 0)
    page_size = PAGE_LIMIT

    # Расчет нового смещения
    new_offset = max(0, current_offset - page_size) if callback.data == "page_prev" else current_offset + page_size
    await state.update_data(page_offset=new_offset)

    await show_filtered_projects(callback, state)
    await callback.answer()
