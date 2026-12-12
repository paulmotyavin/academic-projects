from aiogram import F, Router
from aiogram.exceptions import TelegramBadRequest
from aiogram.types import CallbackQuery, Message

from config import BotConfig
from filters.common import IsModerator
from keyboards.moder_inline import (
    get_reviews_main_ib,
    get_reviews_list_ib,
    get_review_actions_ib
)
from services.api_client import APIClient
from services.session_manager import session_manager

router = Router()
api_client = APIClient(BotConfig.API_URL)

# Функция для получения отзывов
async def fetch_reviews(review_type: str, offset: int, user_id: int):
    query = """
    query InvisibleReviews($limit: Int!, $offset: Int!) {
        %s(limit: $limit, offset: $offset) {
            id
            rating
            comment
            createdAt
            %s
        }
    }
    """ % (
        "projectInvisibleReviews" if review_type == "project" else "userInvisibleReviews",
        "project { title } user { name }" if review_type == "project"
        else "organizer { name } volunteer { name }"
    )

    token = await session_manager.get_token(user_id)  # Получаем токен пользователя
    response = await api_client.graphql_query(
        query,
        variables={"limit": 10, "offset": offset},
        token=token
    )
    print(response)  # Логируем ответ для отладки
    return response['data'][f"{review_type}InvisibleReviews"]  # Возвращаем отзывы

# Обработчик нажатия кнопки "Проверить отзывы"
@router.callback_query(F.data == "check_reviews", IsModerator())
async def show_reviews_menu(callback: CallbackQuery):
    await callback.message.edit_text(
        "Выберите тип отзывов для модерации:",
        reply_markup=get_reviews_main_ib()  # Отправляем меню выбора типа отзывов
    )

# Обработчик нажатия кнопок для выбора типа отзывов
@router.callback_query(F.data.startswith(("check_project_reviews", "check_user_reviews")), IsModerator())
async def show_reviews_list(callback: CallbackQuery):
    review_type = "project" if "project" in callback.data else "user"  # Определяем тип отзывов
    await load_and_show_reviews(callback, review_type, 0)  # Загружаем и показываем отзывы

# Функция для загрузки и отображения отзывов
async def load_and_show_reviews(source: CallbackQuery | Message, review_type: str, offset: int):
    user_id = source.from_user.id if isinstance(source, CallbackQuery) else source.chat.id  # Получаем ID пользователя

    reviews = await fetch_reviews(
        review_type=review_type,
        offset=offset,
        user_id=user_id
    )
    if not reviews:
        await source.answer("Нет отзывов для модерации")  # Уведомляем, если нет отзывов
        return

    await source.message.edit_text(
        f"Список отзывов ({'проекты' if review_type == 'project' else 'пользователи'}):",
        reply_markup=get_reviews_list_ib(reviews, review_type, offset)  # Отправляем список отзывов
    )

# Обработчик для постраничной навигации по отзывам
@router.callback_query(F.data.startswith(("project_reviews_", "user_reviews_")), IsModerator())
async def paginate_reviews(callback: CallbackQuery):
    parts = callback.data.split("_")
    review_type = parts[0]  # Определяем тип отзывов
    action = parts[2]  # Определяем действие (предыдущая/следующая страница)
    current_offset = int(parts[3])  # Получаем текущее смещение

    new_offset = current_offset - 10 if action == "prev" else current_offset + 10  # Обновляем смещение
    await load_and_show_reviews(callback, review_type, new_offset)  # Загружаем и показываем отзывы

# Обработчик для просмотра деталей отзыва
@router.callback_query(F.data.startswith("view1_"), IsModerator())
async def view_review_details(callback: CallbackQuery):
    parts = callback.data.split("_")
    review_type = parts[1]  # Определяем тип отзыва
    review_id = int(parts[3])  # Получаем ID отзыва
    offset = int(parts[4])  # Получаем смещение

    # Запрос на получение деталей отзыва
    query = """
    query ReviewDetails($id: Int!) {
        %s(id: $id) {
            id
            rating
            comment
            createdAt
            %s
        }
    }
    """ % (
        "projectReview" if review_type == "project" else "userReview",
        "project { title } user { name }" if review_type == "project"
        else "organizer { name } volunteer { name }"
    )
    response = await api_client.graphql_query(
        query,
        variables={"id": review_id}  # Передаем ID отзыва
    )
    if not response.get('data'):
        await callback.answer("🚫 Ошибка при получении данных")  # Ошибка при получении данных
        return

    review = response['data'][f"{review_type}Review"]  # Извлекаем данные отзыва
    if not review:
        await callback.answer("❌ Отзыв не найден")  # Уведомляем, если отзыв не найден
        return

    # Формируем текст с деталями отзыва
    if review_type == "project":
        details = f"Проект: {review['project']['title']}\nАвтор: {review['user']['name']}"
    else:
        details = f"Организатор: {review['organizer']['name']}\nВолонтер: {review['volunteer']['name']}"

    text = (
        f"📝 Отзыв #{review['id']}\n"
        f"━━━━━━━━━━━━━━━━\n"
        f"{details}\n"
        f"⭐ Рейтинг: {review['rating']}/5\n"
        f"📅 Дата: {review['createdAt']}\n\n"
        f"📋 Комментарий:\n{review['comment']}"
    )

    try:
        await callback.message.edit_text(
            text,
            reply_markup=get_review_actions_ib(review_id, review_type, offset)  # Отправляем действия для отзыва
        )
    except TelegramBadRequest:
        await callback.message.delete()  # Удаляем сообщение в случае ошибки
        await callback.message.answer(
            text,
            reply_markup=get_review_actions_ib(review_id, review_type, offset)  # Отправляем текст с действиями
        )

# Обработчик для принятия или удаления отзыва
@router.callback_query(F.data.startswith(("approve1_", "delete_")), IsModerator())
async def handle_review_action(callback: CallbackQuery):
    data_parts = callback.data.split("_")
    action = data_parts[0]  # Определяем действие (принять/удалить)
    review_type = data_parts[1]  # Определяем тип отзыва
    review_id = int(data_parts[3])  # Получаем ID отзыва
    offset = int(data_parts[4])  # Получаем смещение

    # Определяем мутацию в зависимости от действия
    if action == "approve1":
        if review_type == "project":
            mutation = """
                mutation VerifyProjectReview($reviewId: Int!) {
                    verifyProjectReview(reviewId: $reviewId, verified: true)
                }
            """
        else:
            mutation = """
                mutation VerifyUserReview($reviewId: Int!) {
                    verifyUserReview(reviewId: $reviewId, verified: true)
                }
            """
    else:
        if review_type == "project":
            mutation = """
                mutation DeleteProjectReview($reviewId: Int!) {
                    deleteProjectReview(reviewId: $reviewId)
                }
            """
        else:
            mutation = """
                mutation DeleteUserReview($reviewId: Int!) {
                    deleteUserReview(reviewId: $reviewId)
                }
            """

    try:
        response = await api_client.graphql_query(
            mutation.strip(),
            variables={"reviewId": review_id}  # Передаем ID отзыва
        )

        if 'errors' in response:  # Проверяем наличие ошибок в ответе
            error_msg = response['errors'][0]['message']
            raise Exception(f"GraphQL error: {error_msg}")

        await callback.answer("✅ Действие выполнено!")  # Уведомляем об успешном выполнении действия
        await load_and_show_reviews(callback.message, review_type, offset)  # Обновляем список отзывов

    except Exception as e:
        await callback.answer(f"❌ Ошибка: {str(e)}")  # Обработка ошибок
