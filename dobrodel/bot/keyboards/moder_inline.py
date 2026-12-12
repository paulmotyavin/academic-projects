from aiogram.types import InlineKeyboardButton, InlineKeyboardMarkup

# Функция для создания клавиатуры начала работы модератора
def get_moderator_start_ib():
    return InlineKeyboardMarkup(inline_keyboard=[
        [InlineKeyboardButton(text="🕵️ Проверка организаций", callback_data="check_organizations")],
        [InlineKeyboardButton(text="📨 Управление тикетами", callback_data="manage_tickets")],
        [InlineKeyboardButton(text="📝 Модерация отзывов", callback_data="check_reviews")],
    ])

# Функция для создания клавиатуры со списком организаций
def get_organizations_ib(organizations: list, offset: int = 0):
    buttons = []
    for org in organizations:
        btn = InlineKeyboardButton(
            text=f"🏢 {org['name']}",
            callback_data=f"view_org1_{org['id']}_{offset}"
        )
        buttons.append([btn])  # Добавляем кнопку для каждой организации

    nav_buttons = []
    if offset > 0:
        nav_buttons.append(InlineKeyboardButton(text="⬅️ Назад", callback_data=f"orgs_prev_{offset}"))
    if len(organizations) == 10:
        nav_buttons.append(InlineKeyboardButton(text="Вперед ➡️", callback_data=f"orgs_next_{offset}"))

    footer_buttons = [
        InlineKeyboardButton(
            text="🏠 В главное меню",
            callback_data="moderator_start"
        )
    ]

    if nav_buttons:
        buttons.append(nav_buttons)  # Добавляем кнопки навигации, если они есть
    buttons.append(footer_buttons)  # Добавляем кнопку для возврата в главное меню

    return InlineKeyboardMarkup(inline_keyboard=buttons)

# Функция для создания клавиатуры с действиями для организации
def get_org_actions_ib(org_id: int, offset: int):
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="✅ Подтвердить", callback_data=f"approve_org_{org_id}_{offset}"),
            InlineKeyboardButton(text="❌ Отклонить", callback_data=f"reject_org_{org_id}_{offset}")
        ],
        [InlineKeyboardButton(text="🔙 К списку организаций", callback_data=f"check_organizations_{offset}")]
    ])

# Функция для создания клавиатуры со списком тикетов
def get_tickets_list_ib(tickets: list, offset: int) -> InlineKeyboardMarkup:
    buttons = []
    for ticket in tickets:
        btn = InlineKeyboardButton(
            text=f"🆔{ticket['id']} | {'✅' if ticket['isOpen'] else '❌'}",
            callback_data=f"view_ticket_{ticket['id']}_{offset}"
        )
        buttons.append([btn])  # Добавляем кнопку для каждого тикета

    pagination = []
    if offset > 0:
        pagination.append(InlineKeyboardButton(text="⬅️", callback_data=f"tickets_prev_{offset}"))
    if len(tickets) == 10:
        pagination.append(InlineKeyboardButton(text="➡️", callback_data=f"tickets_next_{offset}"))

    if pagination:
        buttons.append(pagination)  # Добавляем кнопки навигации, если они есть

    buttons.append([InlineKeyboardButton(text="🏠 В главное меню", callback_data="moderator_start")])

    return InlineKeyboardMarkup(inline_keyboard=buttons)

# Функция для создания клавиатуры с действиями для тикета
def get_ticket_actions_ib(ticket_id: int, offset: int) -> InlineKeyboardMarkup:
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="💬 Ответить", callback_data=f"reply_ticket_{ticket_id}_{offset}"),
            InlineKeyboardButton(text="🔒 Закрыть", callback_data=f"close_ticket_{ticket_id}_{offset}")
        ],
        [InlineKeyboardButton(text="🔙 К списку тикетов", callback_data=f"list_tickets_{offset}")]
    ])

# Функция для создания клавиатуры с основными действиями по отзывам
def get_reviews_main_ib():
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="📝 Отзывы о проектах", callback_data="check_project_reviews"),
            InlineKeyboardButton(text="👤 Отзывы о пользователях", callback_data="check_user_reviews")
        ],
        [InlineKeyboardButton(text="🏠 В главное меню", callback_data="moderator_start")]
    ])

# Функция для создания клавиатуры со списком отзывов
def get_reviews_list_ib(reviews: list, review_type: str, offset: int):
    buttons = []
    for review in reviews:
        btn_text = f"📌 {review['id']} | {'⭐' * review['rating']}"
        buttons.append([InlineKeyboardButton(
            text=btn_text,
            callback_data=f"view1_{review_type}_review_{review['id']}_{offset}"
        )])

    pagination = []
    if offset > 0:
        pagination.append(InlineKeyboardButton(
            text="⬅️ Назад",
            callback_data=f"{review_type}_reviews_prev_{offset}"
        ))
    if len(reviews) == 10:
        pagination.append(InlineKeyboardButton(
            text="Вперед ➡️",
            callback_data=f"{review_type}_reviews_next_{offset + 10}"
        ))

    if pagination:
        buttons.append(pagination)  # Добавляем кнопки навигации, если они есть

    buttons.append([InlineKeyboardButton(
        text="🏠 В главное меню",
        callback_data="moderator_start"
    )])

    return InlineKeyboardMarkup(inline_keyboard=buttons)

# Функция для создания клавиатуры с действиями для отзыва
def get_review_actions_ib(review_id: int, review_type: str, offset: int):
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(
                text="✅ Одобрить",
                callback_data=f"approve1_{review_type}_review_{review_id}_{offset}"
            ),
            InlineKeyboardButton(
                text="❌ Удалить",
                callback_data=f"delete_{review_type}_review_{review_id}_{offset}"
            )
        ],
        [InlineKeyboardButton(
            text="🔙 К списку",
            callback_data=f"check_{review_type}_reviews_{offset}"
        )]
    ])
