from aiogram import F, Router
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery

from config import BotConfig
from filters.common import IsModerator
from keyboards.moder_inline import get_org_actions_ib, get_organizations_ib, get_moderator_start_ib
from services.api_client import APIClient
from services.session_manager import session_manager
from states.admin import AdminState

router = Router()
api_client = APIClient(BotConfig.API_URL)

# Обработчик нажатия кнопки "Начало работы для модератора"
@router.callback_query(F.data == "moderator_start", IsModerator())
async def moderator_start(callback: CallbackQuery, state: FSMContext):
    await state.set_state(AdminState.start)  # Устанавливаем состояние в начало
    await callback.message.edit_text(
        "Главное меню модератора:",
        reply_markup=get_moderator_start_ib()  # Отправляем клавиатуру модератора
    )

# Обработчик нажатия кнопки для просмотра информации об организации
@router.callback_query(F.data.startswith("view_org1_"), IsModerator())
async def view_organization(callback: CallbackQuery):
    org_id, offset = map(int, callback.data.split("_")[2:])  # Извлекаем ID и смещение

    # Запрос на получение информации об организации
    query = """
    query OrganizationById($orgId: Int!) {
        organizationById(orgId: $orgId) {
            id
            name
            description
            contactPhone
            contactEmail
            documents
            status
            createdBy { id name }
        }
    }
    """

    token = await session_manager.get_token(callback.from_user.id)  # Получаем токен пользователя
    response = await api_client.graphql_query(
        query,
        variables={"orgId": org_id},
        token=token
    )

    org = response['data']['organizationById']  # Извлекаем данные об организации

    # Формируем текст с информацией об организации
    documents = ""
    if org['documents']:
        documents = "\n\n📂 *Документы организации:*\n" + "\n".join(
            f"├─ 📄 [Документ {i}]({url})"
            for i, url in enumerate(org['documents'], 1)
        )

    verification_status = "⌛️ Ожидает проверки" if org['status'] == "PENDING" else "❌ Не подтверждена"

    text = (
        f"🔹 *Информация об организации*\n\n"
        f"🏛 *Название:* {org['name']}\n"
        f"📌 *Статус:* {verification_status}\n\n"
        f"📋 *Описание:*\n{org['description']}\n\n"
        f"📞 *Контактный телефон:* +{org['contactPhone']}\n"
        f"📧 *Email:* {org['contactEmail']}\n"
        f"👤 *Создатель:* {org['createdBy']['name']}"
        f"{documents}"
    )

    await callback.message.edit_text(
        text,
        reply_markup=get_org_actions_ib(org_id, offset),  # Отправляем клавиатуру действий с организацией
        parse_mode="Markdown",
        disable_web_page_preview=True
    )

# Обработчик нажатия кнопки "Проверить организации"
@router.callback_query(F.data == "check_organizations", IsModerator())
async def show_organizations(callback: CallbackQuery):
    await show_organizations_with_offset(callback)  # Показываем организации с учетом смещения

# Обработчик для постраничной навигации по организациям
@router.callback_query(F.data.startswith("orgs_"), IsModerator())
async def paginate_organizations(callback: CallbackQuery):
    action, offset = callback.data.split("_")[1:]  # Извлекаем действие и смещение
    offset = int(offset)

    new_offset = offset - 10 if action == "prev" else offset + 10  # Обновляем смещение

    # Запрос на получение непроверенных организаций
    query = """
    query UnverifiedOrganizations($limit: Int!, $offset: Int!) {
        unverifiedOrganizations(limit: $limit, offset: $offset) {
            id
            name
        }
    }
    """

    token = await session_manager.get_token(callback.from_user.id)  # Получаем токен пользователя
    response = await api_client.graphql_query(
        query,
        variables={"limit": 10, "offset": new_offset},
        token=token
    )

    orgs = response['data']['unverifiedOrganizations']  # Извлекаем организации
    if not orgs:
        await callback.answer("Больше нет организаций", show_alert=True)  # Уведомляем, если организаций нет
        return

    await callback.message.edit_reply_markup(
        reply_markup=get_organizations_ib(orgs, new_offset)  # Обновляем клавиатуру с организациями
    )

# Обработчик для принятия или отклонения организации
@router.callback_query(F.data.startswith(("approve_org_", "reject_org_")), IsModerator())
async def handle_org_decision(callback: CallbackQuery):
    action, org_id, offset = callback.data.split("_")[0], int(callback.data.split("_")[2]), int(callback.data.split("_")[3])  # Извлекаем данные

    status_mapping = {
        "approve": "ПОДТВЕРЖДЕНА",
        "reject": "ОТКАЗАНО"
    }

    # Запрос на подтверждение или отклонение организации
    mutation = """
    mutation VerifyOrganization($orgId: Int!, $status: String!) {
        verifyOrganization(orgId: $orgId, status: $status) {
            id
            status
        }
    }
    """

    try:
        token = await session_manager.get_token(callback.from_user.id)  # Получаем токен пользователя
        await api_client.graphql_query(
            mutation,
            variables={
                "orgId": org_id,
                "status": status_mapping[action]  # Устанавливаем статус
            },
            token=token
        )

        await callback.message.delete()  # Удаляем сообщение после действия
        await callback.message.answer(f"Организация {'подтверждена' if action == 'approve' else 'отклонена'}!")  # Уведомляем о результате

        # Запрос на получение списка непроверенных организаций
        query = """
        query UnverifiedOrganizations($limit: Int!, $offset: Int!) {
            unverifiedOrganizations(limit: $limit, offset: $offset) {
                id
                name
            }
        }
        """
        response = await api_client.graphql_query(
            query,
            variables={"limit": 10, "offset": offset},
            token=token
        )
        orgs = response['data']['unverifiedOrganizations']

        if orgs:
            await callback.message.answer(
                "Список организаций для проверки:",
                reply_markup=get_organizations_ib(orgs, offset)  # Отправляем обновленный список организаций
            )

    except Exception as e:
        await callback.answer(f"Ошибка: {str(e)}", show_alert=True)  # Обработка ошибок

# Обработчик для показа организаций с учетом смещения
@router.callback_query(F.data.startswith("check_organizations_"), IsModerator())
async def show_organizations_with_offset(callback: CallbackQuery):
    offset = int(callback.data.split("_")[2]) if len(callback.data.split("_")) > 2 else 0  # Извлекаем смещение

    # Запрос на получение непроверенных организаций
    query = """
    query UnverifiedOrganizations($limit: Int!, $offset: Int!) {
        unverifiedOrganizations(limit: $limit, offset: $offset) {
            id
            name
        }
    }
    """

    token = await session_manager.get_token(callback.from_user.id)  # Получаем токен пользователя
    response = await api_client.graphql_query(
        query,
        variables={"limit": 10, "offset": offset},
        token=token
    )

    orgs = response['data']['unverifiedOrganizations']  # Извлекаем организации
    if not orgs:
        await callback.answer("Нет организаций для проверки", show_alert=True)  # Уведомляем, если организаций нет
        return

    await callback.message.edit_text(
        "Список организаций для проверки:",
        reply_markup=get_organizations_ib(orgs, offset)  # Отправляем клавиатуру с организациями
    )
