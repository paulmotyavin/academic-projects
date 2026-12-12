from datetime import datetime

from aiogram import Router, F
from aiogram.exceptions import TelegramBadRequest
from aiogram.fsm.context import FSMContext
from aiogram.types import CallbackQuery, InputMediaPhoto, FSInputFile

from config import BotConfig  # Импорт конфигурации бота
from keyboards.user_inline import get_back_ib, get_project_details_ib
from routers.users.callback.filters_handlers import show_filtered_projects
from services.api_client import APIClient

# Инициализация роутера для работы с проектами
router = Router(name="project_router")

# Создание экземпляра API клиента
api_client = APIClient(BotConfig.API_URL)

# Обработка нажатия кнопки "Назад к отфильтрованным проектам"
@router.callback_query(F.data == "back_to_filtered_projects")
async def handle_back_to_filtered(callback: CallbackQuery, state: FSMContext):
    await show_filtered_projects(callback, state)  # Показ отфильтрованных проектов
    await callback.answer()  # Ответ на запрос

# Обработка нажатия на проект для просмотра его деталей
@router.callback_query(F.data.startswith("view_project_"))
async def view_project(callback: CallbackQuery, state: FSMContext):
    project_id = int(callback.data.split("_")[2])  # Получение ID проекта

    query = """
    query ProjectDetails($projectId: Int!) {
        project(projectId: $projectId) {
            id
            title
            description
            startDate
            endDate
            status
            minAge
            maxParticipants
            imageUrl
            category {
                name
            }
            location {
                address
            }
            organization {
                name
            }
            tags {
                name
            }
            registrations {
                status
            }
        }
    }
    """

    try:
        # Запрос к API для получения деталей проекта по ID
        response = await api_client.graphql_query(
            query,
            variables={"projectId": project_id}
        )
        project = response['data']['project']

        if not project:
            await callback.answer("Проект не найден")  # Уведомление, если проект не найден
            return

        data = await state.get_data()  # Получение данных состояния
        org_id = data.get("org_id")  # Получение ID организации

        # Форматирование дат начала и окончания проекта
        start_date = datetime.fromisoformat(project['startDate']).strftime("%d.%m.%Y %H:%M")
        end_date = datetime.fromisoformat(project['endDate']).strftime("%d.%m.%Y %H:%M")

        # Определение эмодзи статуса проекта
        status_emoji = {
            "ACTIVE": "🟢",
            "COMPLETED": "✅",
            "CANCELED": "❌",
            "PLANNED": "🟡",
            "PENDING": "🟠"
        }.get(project['status'], "⚪")

        # Подсчет количества подтвержденных участников
        approved_count = sum(
            1 for r in project['registrations'] if (r['status'] == "PENDING" or r['status'] == "CONFIRMED"))

        # Формирование текста с информацией о проекте
        text = (
            f"🚀 <b>{project['title']}</b> {status_emoji}\n"
            f"━━━━━━━━━━━━━━━━━━━━━━━\n"
            f"📅 <b>Даты проведения:</b>\n"
            f"{start_date} - {end_date}\n\n"
            f"📍 <b>Адрес:</b> {project['location']['address']}\n"
            f"🏷 <b>Категория:</b> {project['category']['name']}\n"
            f"👥 <b>Участники:</b> {approved_count}/{project['maxParticipants']}\n"
            f"🎂 <b>Минимальный возраст:</b> {project['minAge']}+\n\n"
            f"📝 <b>Описание:</b>\n{project['description']}\n\n"
            f"🏛 <b>Организатор:</b> {project['organization']['name']}\n"
        )

        # Добавление тегов, если они есть
        if project['tags']:
            tags = ", ".join([f"#{tag['name']}" for tag in project['tags']])
            text += f"\n🏷 <b>Теги:</b> {tags}\n"

        media = None
        if project['imageUrl']:
            media = InputMediaPhoto(
                media=project['imageUrl'],
                caption=text,
                parse_mode="HTML"
            )

        try:
            # Обновление медиа сообщения с изображением и текстом
            if media:
                await callback.message.edit_media(
                    media=media,
                    reply_markup=get_project_details_ib(project_id)  # Получение клавиатуры с деталями проекта
                )
            else:
                await callback.message.edit_media(media=InputMediaPhoto(
                    media=FSInputFile("resources/imgs/ДоброДел-Помогать просто.png"),
                ))
                await callback.message.edit_caption(
                    caption=text,
                    parse_mode="HTML",
                    reply_markup=get_project_details_ib(project_id),
                    disable_web_page_preview=True
                )
        except TelegramBadRequest:
            await callback.message.delete()  # Удаление сообщения в случае ошибки
            if media:
                await callback.message.answer_photo(
                    photo=project['imageUrl'],
                    caption=text,
                    parse_mode="HTML",
                    reply_markup=get_project_details_ib(project_id)
                )
            else:
                await callback.message.answer(
                    text=text,
                    parse_mode="HTML",
                    reply_markup=get_project_details_ib(project_id),
                    disable_web_page_preview=True
                )

    except Exception as e:
        # Обработка ошибок при загрузке проекта
        error_msg = (
            "⚠️ <b>Ошибка загрузки проекта</b>\n\n"
            f"<i>Техническая информация: {str(e)}</i>"
        )
        print(error_msg)  # Логирование ошибки
        await callback.message.edit_caption(
            caption=error_msg,
            parse_mode="HTML",
            reply_markup=get_back_ib()  # Получение клавиатуры для возврата
        )
