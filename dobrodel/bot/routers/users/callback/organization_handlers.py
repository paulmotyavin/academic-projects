from datetime import datetime
from aiogram import Router, F
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery, InputMediaPhoto, FSInputFile

from config import BotConfig  # Импорт конфигурации бота
from keyboards.user_inline import get_organizations_list_ib, get_org_details_ib, get_back_ib  # Импорт клавиатур
from services.api_client import APIClient  # Импорт API клиента
from states.user import Menu  # Импорт состояний пользователя

# Инициализация роутера для работы с организациями
router = Router(name="org_router")

# Создание экземпляра API клиента
api_client = APIClient(BotConfig.API_URL)

# Обработка нажатия кнопки "Организации"
@router.callback_query(F.data == "organizations")
async def show_organizations(callback: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.organizations)  # Установка состояния меню организаций
    await show_organizations_page(callback, offset=0)  # Показ первой страницы организаций

# Функция для отображения страниц организаций
async def show_organizations_page(callback: CallbackQuery, offset: int):
    query = """
    query VerifiedOrganizations($limit: Int!, $offset: Int!) {
        verifiedOrganizations(limit: $limit, offset: $offset) {
            id
            name
        }
    }
    """

    try:
        # Запрос к API для получения списка организаций
        response = await api_client.graphql_query(
            query,
            variables={"limit": 10, "offset": offset}
        )
        orgs = response['data']['verifiedOrganizations']

        # Проверка наличия организаций
        if not orgs and offset > 0:
            await callback.answer("Больше нет организаций")  # Уведомление о конце списка
            await show_organizations_page(callback, offset - 10)  # Показ предыдущей страницы
            return

        text = "🏛 Список организаций" if orgs else "📭 Пока нет организаций"  # Сообщение в зависимости от наличия организаций

        # Обновление медиа сообщения с изображением
        await callback.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Организации.png"),
        ))

        # Обновление подписи к сообщению с текстом и клавиатурой
        await callback.message.edit_caption(
            caption=text,
            reply_markup=get_organizations_list_ib(orgs, offset)  # Получение клавиатуры со списком организаций
        )

    except Exception as e:
        print(e)  # Логирование ошибки
        await callback.answer(f"Ошибка загрузки: {str(e)}", show_alert=True)  # Уведомление об ошибке

# Обработка пагинации организаций
@router.callback_query(F.data.startswith("orgs_"))
async def paginate_organizations(callback: CallbackQuery):
    action, offset = callback.data.split("_")[1:]  # Получение действия и смещения
    new_offset = int(offset) - 10 if action == "prev" else int(offset) + 10  # Вычисление нового смещения
    await show_organizations_page(callback, new_offset)  # Показ страницы с новым смещением

# Обработка нажатия на организацию для просмотра деталей
@router.callback_query(F.data.startswith("view_org_"))
async def view_organization(callback: CallbackQuery):
    org_id = int(callback.data.split("_")[2])  # Получение ID организации

    query = """
    query OrganizationById($orgId: Int!) {
        organizationById(orgId: $orgId) {
            id
            name
            description
            contactPhone
            contactEmail
            status
            createdBy {
                id
                name
                surname
            }
            createdAt
        }
    }
    """

    try:
        # Запрос к API для получения деталей организации по ID
        response = await api_client.graphql_query(
            query,
            variables={"orgId": org_id}
        )
        org = response['data']['organizationById']

        # Форматирование даты создания
        created_at = datetime.fromisoformat(org['createdAt']).strftime("%d.%m.%Y") if org.get('createdAt') else "дата не указана"

        # Определение статуса верификации
        verification_status = "✅ Верифицирована" if org.get('status') == "CONFIRMED" else "⚠️ Не верифицирована"

        # Формирование текста с информацией об организации
        text = (
            f"🏛 <b>{org['name']}</b> {verification_status}\n"
            f"━━━━━━━━━━━━━━━━━━━━━━━\n"
            f"📖 <b>Описание:</b>\n"
            f"{org['description'] or 'Нет описания'}\n\n"
            f"📞 <b>Контакты:</b>\n"
            f"☎ Телефон: {org['contactPhone'] or 'не указан'}\n"
            f"✉ Email: {org['contactEmail'] or 'не указан'}\n\n"
            f"👤 <b>Создатель:</b> {org['createdBy']['surname']} {org['createdBy']['name']}\n"
            f"📅 <b>Дата создания:</b> {created_at}\n"
            f"\n\n✨ <i>«Доброта - это язык, который глухие могут слышать, а слепые - видеть.» — Марк Твен</i>"
        )

        # Обновление медиа сообщения с изображением
        await callback.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Выбранная организация.png"),
        ))

        # Обновление подписи к сообщению с текстом и клавиатурой
        await callback.message.edit_caption(
            caption=text,
            reply_markup=get_org_details_ib(),  # Получение клавиатуры с деталями организации
            parse_mode="HTML",  # Установка режима парсинга HTML
            disable_web_page_preview=True  # Отключение предпросмотра веб-страниц
        )

    except Exception as e:
        # Обработка ошибок при загрузке данных
        error_msg = (
            "⚠️ <b>Произошла ошибка при загрузке данных</b>\n\n"
            "Попробуйте позже или обратитесь в поддержку.\n"
            f"<i>Техническая информация: {str(e)}</i>"
        )
        await callback.message.edit_caption(
            caption=error_msg,
            parse_mode="HTML",  # Установка режима парсинга HTML для сообщения об ошибке
            reply_markup=get_back_ib()  # Получение клавиатуры для возврата
        )

# Обработка нажатия кнопки "Назад к списку организаций"
@router.callback_query(F.data == "back_to_org_list")
async def back_to_organizations_list(callback: CallbackQuery, state: FSMContext):
    await state.set_state(Menu.organizations)  # Установка состояния меню организаций
    await show_organizations_page(callback, offset=0)  # Показ первой страницы организаций
