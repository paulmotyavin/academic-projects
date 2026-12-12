from config import BotConfig
from aiogram.types import InlineKeyboardButton, InlineKeyboardMarkup
from aiogram.utils.keyboard import InlineKeyboardBuilder


# Функция для создания клавиатуры начала работы пользователя
def get_user_start_ib():
    search_projects_btn = InlineKeyboardButton(text="🔍 Поиск проектов", callback_data="search_projects")
    organizations_btn = InlineKeyboardButton(text="🏛 Организации", callback_data="organizations")
    support_btn = InlineKeyboardButton(text="💬 Поддержка", callback_data="support")
    download_btn = InlineKeyboardButton(text="📲 Скачать приложение", callback_data="download_app")
    about_project_btn = InlineKeyboardButton(text="🌟 О проекте", callback_data="about_project")

    # Формируем строки кнопок
    row1 = [search_projects_btn]
    row2 = [organizations_btn, support_btn]
    row3 = [download_btn]
    row4 = [about_project_btn]
    rows = [row1, row2, row3, row4]

    builder = InlineKeyboardMarkup(inline_keyboard=rows)  # Создаем клавиатуру
    return builder


# Функция для создания клавиатуры с информацией о проекте
def get_about_project_ib():
    left_arrow_button = InlineKeyboardButton(text="◀️", callback_data="prev_about_page")
    right_arrow_button = InlineKeyboardButton(text="▶️", callback_data="next_about_page")
    back_button = InlineKeyboardButton(text="Назад", callback_data="back_to_start")

    # Формируем строки кнопок
    row1 = [left_arrow_button, right_arrow_button]
    row3 = [back_button]
    rows = [row1, row3]

    builder = InlineKeyboardMarkup(inline_keyboard=rows)  # Создаем клавиатуру
    return builder


# Функция для создания кнопки "Назад"
def get_back_ib():
    back = InlineKeyboardButton(text="Назад", callback_data="back_to_start")
    row = [back]
    rows = [row]

    builder = InlineKeyboardMarkup(inline_keyboard=rows)  # Создаем клавиатуру
    return builder


# Функция для создания клавиатуры фильтров
def filters_ib():
    categories = InlineKeyboardButton(text="🎯 Категории", callback_data="filters_categories")
    locations = InlineKeyboardButton(text="📍 Рядом со мной", callback_data="filters_location")
    dates = InlineKeyboardButton(text="📅 По дате", callback_data="filters_dates")
    tags = InlineKeyboardButton(text="🏷 Тэги", callback_data="filters_tags")
    back_btn = InlineKeyboardButton(text="↩️ Назад", callback_data="back_to_start")

    # Формируем строки кнопок
    row1 = [categories, tags]
    row2 = [locations, dates]
    row3 = [back_btn]
    rows = [row1, row2, row3]

    builder = InlineKeyboardMarkup(inline_keyboard=rows)  # Создаем клавиатуру
    return builder


# Функция для создания клавиатуры поддержки
def get_support_ib():
    faq_btn = InlineKeyboardButton(text="🎓 FAQ", callback_data="faq")
    back = InlineKeyboardButton(text="Назад", callback_data="back_to_start")
    my_tickets_btn = InlineKeyboardButton(text="📨 Мои тикеты", callback_data="my_tickets")
    write_support_btn = InlineKeyboardButton(text="📝 Написать в поддержку", callback_data="write_support")

    # Формируем строки кнопок
    row1 = [write_support_btn]
    row2 = [my_tickets_btn]
    row3 = [back, faq_btn]
    rows = [row1, row2, row3]

    builder = InlineKeyboardMarkup(inline_keyboard=rows)  # Создаем клавиатуру
    return builder


# Функция для создания клавиатуры со списком организаций
def get_organizations_list_ib(organizations: list, offset: int):
    buttons = []
    for org in organizations:
        btn = InlineKeyboardButton(
            text=f"🏛 {org['name']}",
            callback_data=f"view_org_{org['id']}"
        )
        buttons.append([btn])  # Добавляем кнопку для каждой организации

    pagination_buttons = []
    if offset > 0:
        pagination_buttons.append(
            InlineKeyboardButton(
                text="◀ Назад",
                callback_data=f"orgs_prev_{offset}"
            )
        )
    if len(organizations) == 10:
        pagination_buttons.append(
            InlineKeyboardButton(
                text="Вперед ▶",
                callback_data=f"orgs_next_{offset}"
            )
        )

    if pagination_buttons:
        buttons.append(pagination_buttons)  # Добавляем кнопки навигации, если они есть

    buttons.append([InlineKeyboardButton(text="🔙 Вернуться", callback_data="back_to_start")])  # Кнопка возврата

    return InlineKeyboardMarkup(inline_keyboard=buttons)


# Функция для создания клавиатуры с деталями организации
def get_org_details_ib():
    return InlineKeyboardMarkup(
        inline_keyboard=[
            [
                InlineKeyboardButton(
                    text="🔙 К списку организаций",
                    callback_data="back_to_org_list"
                )
            ]
        ]
    )


# Функция для создания кнопки возврата к списку организаций
def get_back_to_org_list_ib():
    return InlineKeyboardMarkup(
        inline_keyboard=[
            [
                InlineKeyboardButton(
                    text="🔙 К списку организаций",
                    callback_data="back_to_org_list"
                )
            ]
        ]
    )


# Функция для создания клавиатуры с проектами организации
def get_org_projects_ib(org_id: int, has_more: bool, offset: int) -> InlineKeyboardMarkup:
    builder = InlineKeyboardBuilder()

    if offset > 0:
        builder.button(
            text="⬅ Назад",
            callback_data=f"org_projects_paginate_prev_{offset}"
        )

    if has_more:
        builder.button(
            text="Вперёд ➡",
            callback_data=f"org_projects_paginate_next_{offset}"
        )

    builder.button(
        text="🔙 К организации",
        callback_data=f"view_org_{org_id}"
    )

    builder.adjust(2)  # Настраиваем количество кнопок в строке
    return builder.as_markup()


# Функция для создания клавиатуры FAQ
def get_faq_keyboard(current_index: int, faq_data) -> InlineKeyboardMarkup:
    builder = InlineKeyboardBuilder()

    if len(faq_data) > 1:
        builder.row(
            InlineKeyboardButton(text="◀️", callback_data="prev_faq"),
            InlineKeyboardButton(text="▶️", callback_data="next_faq"),
            width=2
        )

    builder.row(InlineKeyboardButton(
        text="🔙 В поддержку",
        callback_data="back_to_support"
    ))

    return builder.as_markup()


# Функция для создания клавиатуры с деталями проекта
def get_project_details_ib(project_id: int) -> InlineKeyboardMarkup:
    return InlineKeyboardMarkup(
        inline_keyboard=[
            *([[
                InlineKeyboardButton(
                    text="📝 Участвовать",
                    url=f"{BotConfig.PROJECT_PUBLIC_URL}/{project_id}"
                )
            ]] if BotConfig.PROJECT_PUBLIC_URL else []),
            [
                InlineKeyboardButton(
                    text="🔙 К проектам",
                    callback_data="back_to_filtered_projects"
                )
            ]
        ]
    )


# Функция для создания клавиатуры с деталями тикета
def get_ticket_details_ib(ticket_id: int, is_open: bool) -> InlineKeyboardMarkup:
    buttons = []
    if is_open:
        buttons.append([
            InlineKeyboardButton(text="💬 Ответить", callback_data=f"reply_my_ticket_{ticket_id}")
        ])
    buttons.append([
        InlineKeyboardButton(text="🔙 К списку", callback_data="my_tickets")
    ])
    return InlineKeyboardMarkup(inline_keyboard=buttons)
