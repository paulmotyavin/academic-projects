from aiogram.types import InlineKeyboardButton, InlineKeyboardMarkup
from aiogram.utils.keyboard import InlineKeyboardBuilder

# Функция для создания клавиатуры для администратора
def get_admin_start_ib():
    builder = InlineKeyboardBuilder()
    builder.row(InlineKeyboardButton(text="👥 Управление модераторами", callback_data="users"))
    builder.row(InlineKeyboardButton(text="💎 Управление наградами", callback_data="manage_rewards"))
    return builder.as_markup()

# Функция для создания клавиатуры управления пользователями
def get_users_ib():
    builder = InlineKeyboardBuilder()
    builder.row(InlineKeyboardButton(text="➕ Добавить модератора", callback_data="create_moderator"))
    builder.row(InlineKeyboardButton(text="📋 Список модераторов", callback_data="list_moderators"))
    builder.row(InlineKeyboardButton(text="🔙 Назад", callback_data="back"))
    return builder.as_markup()

# Функция для создания клавиатуры со списком модераторов
def get_moderators_list_ib(moderators):
    builder = InlineKeyboardBuilder()
    for moderator in moderators:
        builder.row(
            InlineKeyboardButton(
                text=f"👤 {moderator['surname']} {moderator['name']}",
                callback_data=f"moderator_detail_{moderator['id']}"
            )
        )
    builder.row(InlineKeyboardButton(text="🔙 Назад", callback_data="users"))
    return builder.as_markup()

# Функция для создания клавиатуры с деталями модератора
def get_moderator_details_ib(moderator_id):
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="🗑 Удалить", callback_data=f"delete_moderator_{moderator_id}"),
            InlineKeyboardButton(text="🔙 Назад", callback_data="list_moderators")
        ]
    ])

# Функция для создания клавиатуры управления наградами
def get_rewards_management_ib(rewards):
    builder = InlineKeyboardBuilder()
    for reward in rewards:
        builder.button(
            text=f"🏆 {reward['name']} ({reward['count']} шт, {reward['requiredPoints']} pts)",
            callback_data=f"view_reward_{reward['id']}"
        )

    builder.button(text="➕ Добавить награду", callback_data="add_reward")
    builder.button(text="🔙 Назад", callback_data="back_to_admin")
    builder.adjust(1, repeat=True)
    return builder.as_markup()

# Функция для создания клавиатуры с деталями награды
def get_reward_details_ib(reward_id):
    return InlineKeyboardMarkup(inline_keyboard=[
        [
            InlineKeyboardButton(text="✏️ Изменить количество", callback_data=f"edit_count_{reward_id}")
        ],
        [InlineKeyboardButton(text="🔙 Назад", callback_data="manage_rewards")]
    ])

# Функция для создания кнопки "Назад" с заданной целью
def get_back_button(target: str) -> InlineKeyboardMarkup:
    return InlineKeyboardMarkup(
        inline_keyboard=[[InlineKeyboardButton(text="🔙 Назад", callback_data=target)]]
    )
