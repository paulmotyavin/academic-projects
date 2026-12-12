import re
from io import BytesIO
from typing import Union

from aiogram import Router, F
from aiogram.exceptions import TelegramBadRequest
from aiogram.fsm.context import FSMContext
from aiogram.types import Message, CallbackQuery, InputMediaPhoto, FSInputFile

from config import BotConfig
from filters.common import IsAdmin
from keyboards.admin_inline import get_rewards_management_ib, get_reward_details_ib
from services.api_client import APIClient
from states.admin import AdminState

router = Router()
api_client = APIClient(BotConfig.API_URL)

# Обработчик нажатия кнопки "Управление наградами"
@router.callback_query(F.data == "manage_rewards", IsAdmin())
async def handle_manage_rewards(callback: CallbackQuery):
    await show_rewards_list(callback)  # Показываем список наград

# Обработчик нажатия кнопки "Назад к списку наград"
@router.callback_query(F.data == "back_to_rewards_list", IsAdmin())
async def handle_back_to_rewards(callback: CallbackQuery):
    await show_rewards_list(callback)  # Показываем список наград

# Функция для отображения списка наград
async def show_rewards_list(update: Union[CallbackQuery, Message]):
    query = """query { adminRewards { id name description imageUrl requiredPoints count } }"""  # Запрос на получение наград
    response = await api_client.graphql_query(query)
    rewards = response.get('data', {}).get('adminRewards', [])  # Извлекаем награды из ответа
    media = InputMediaPhoto(media=FSInputFile("resources/imgs/Администратор.png"))  # Загружаем изображение
    markup = get_rewards_management_ib(rewards)  # Получаем клавиатуру для управления наградами

    try:
        if isinstance(update, CallbackQuery):
            await update.message.edit_media(media=media, reply_markup=markup)  # Редактируем сообщение с наградами
        else:
            await update.answer_photo(photo=media.media, caption=media.caption, reply_markup=markup)  # Отправляем фото
    except TelegramBadRequest as e:
        if isinstance(update, CallbackQuery):
            await update.message.delete()  # Удаляем сообщение в случае ошибки
            await update.message.answer_photo(
                photo=FSInputFile("resources/imgs/Администратор.png"),
                reply_markup=markup
            )  # Отправляем фото с клавиатурой

# Обработчик нажатия кнопки для просмотра деталей награды
@router.callback_query(F.data.startswith("view_reward_"))
async def view_reward(callback: CallbackQuery):
    reward_id = int(callback.data.split("_")[2])  # Извлекаем ID награды
    query = """query Reward($rewardId: Int!) { reward(rewardId: $rewardId) { id name description imageUrl requiredPoints count } }"""  # Запрос на получение деталей награды

    response = await api_client.graphql_query(query, variables={"rewardId": reward_id})
    reward = response.get('data', {}).get('reward')  # Извлекаем награду из ответа

    if not reward:
        await callback.answer("Награда не найдена")  # Проверяем, существует ли награда
        return

    # Формируем текст с деталями награды
    text = (
        f"🏆 <b>{reward['name']}</b>\n"
        f"📝 Описание: {reward['description']}\n"
        f"🎯 Необходимо очков: {reward['requiredPoints']}\n"
        f"📦 Доступно: {reward['count']} шт"
    )

    try:
        await callback.message.edit_media(
            InputMediaPhoto(media=reward['imageUrl'], caption=text),  # Редактируем медиа с деталями награды
            reply_markup=get_reward_details_ib(reward_id)
        )
    except Exception as e:
        await callback.message.edit_caption(
            caption=text,
            reply_markup=get_reward_details_ib(reward_id)
        )  # В случае ошибки редактируем подпись

# Обработчик нажатия кнопки "Редактировать количество" награды
@router.callback_query(F.data.startswith("edit_count_"), IsAdmin())
async def start_edit_count(callback: CallbackQuery, state: FSMContext):
    await state.clear()  # Очищаем состояние
    reward_id = int(callback.data.split("_")[2])  # Извлекаем ID награды
    await state.update_data(reward_id=reward_id)  # Сохраняем ID в состоянии
    await callback.message.answer("Введите новое количество:")  # Запрашиваем новое количество
    await state.set_state(AdminState.waiting_count)  # Устанавливаем состояние ожидания количества

# Обработчик получения нового количества награды
@router.message(AdminState.waiting_count, IsAdmin())
async def process_edit_count(message: Message, state: FSMContext):
    if not re.match(r'^\d+$', message.text) or int(message.text) <= 0:  # Проверяем, что введено положительное число
        await message.answer("Введите положительное число!")
        return

    data = await state.get_data()  # Получаем данные из состояния

    mutation = """
    mutation UpdateReward($id: Int!, $input: RewardInput!) {
        updateReward(id: $id, rewardInput: $input) {
            id
        }
    }
    """  # Запрос на обновление награды

    try:
        await api_client.graphql_query(
            mutation,
            variables={
                "id": data['reward_id'],  # ID награды
                "input": {"count": int(message.text)}  # Новое количество
            }
        )
        await message.answer("✅ Количество успешно обновлено!")  # Уведомляем об успехе
        await state.clear()  # Очищаем состояние
        await show_rewards_list(update=message)  # Показываем обновленный список наград
    except Exception as e:
        await message.answer(f"❌ Ошибка: {str(e)}")  # Обработка ошибок

# Обработчик нажатия кнопки "Добавить награду"
@router.callback_query(F.data == "add_reward", IsAdmin())
async def start_add_reward(callback: CallbackQuery, state: FSMContext):
    await state.update_data(start_message_id=callback.message.message_id)  # Сохраняем ID сообщения
    await callback.message.answer("Введите название награды:")  # Запрашиваем название награды
    await state.set_state(AdminState.waiting_name)  # Устанавливаем состояние ожидания имени

# Обработчик получения названия награды
@router.message(AdminState.waiting_name, IsAdmin())
async def process_reward_name(message: Message, state: FSMContext):
    await state.update_data(name=message.text)  # Сохраняем название в состоянии
    await message.answer("Введите описание награды:")  # Запрашиваем описание
    await state.set_state(AdminState.waiting_desc)  # Устанавливаем состояние ожидания описания

# Обработчик получения описания награды
@router.message(AdminState.waiting_desc, IsAdmin())
async def process_reward_desc(message: Message, state: FSMContext):
    await state.update_data(description=message.text)  # Сохраняем описание в состоянии
    await message.answer("Отправьте изображение для награды:")  # Запрашиваем изображение
    await state.set_state(AdminState.waiting_image)  # Устанавливаем состояние ожидания изображения

# Обработчик получения изображения награды
@router.message(AdminState.waiting_image, IsAdmin(), F.photo)
async def process_reward_image(message: Message, state: FSMContext):
    try:
        photo = message.photo[-1]  # Получаем последнее изображение

        file_bytes = BytesIO()  # Создаем объект BytesIO для хранения изображения
        await message.bot.download(photo.file_id, destination=file_bytes)  # Скачиваем изображение
        file_bytes.seek(0)  # Возвращаемся в начало файла

        file_data = file_bytes.getvalue()  # Получаем данные файла

        file_url = await api_client.upload_file(  # Загружаем файл на сервер
            file_data=file_data,
            filename=f"reward_{message.message_id}.jpg"
        )
        print(file_url)  # Выводим URL загруженного файла

        await state.update_data(image_url=file_url)  # Сохраняем URL изображения в состоянии
        await message.answer("Введите необходимое количество очков:")  # Запрашиваем количество очков
        await state.set_state(AdminState.waiting_points)  # Устанавливаем состояние ожидания очков

    except Exception as e:
        await message.answer(f"❌ Ошибка загрузки изображения: {str(e)}")  # Обработка ошибок
        await state.clear()  # Очищаем состояние

# Обработчик получения необходимого количества очков для награды
@router.message(AdminState.waiting_points, IsAdmin())
async def process_reward_points(message: Message, state: FSMContext):
    if not re.match(r'^\d+$', message.text):  # Проверяем, что введено корректное число
        await message.answer("Введите корректное число!")
        return

    await state.update_data(required_points=int(message.text))  # Сохраняем количество очков в состоянии
    await message.answer("Введите доступное количество наград:")  # Запрашиваем доступное количество наград
    await state.set_state(AdminState.waiting_count_for_add)  # Устанавливаем состояние ожидания количества наград

# Обработчик получения доступного количества наград
@router.message(AdminState.waiting_count_for_add, IsAdmin())
async def process_reward_count(message: Message, state: FSMContext):
    if not re.match(r'^\d+$', message.text) or int(message.text) <= 0:  # Проверяем, что введено положительное число
        await message.answer("Введите положительное число!")
        return

    data = await state.get_data()  # Получаем данные из состояния
    start_message_id = data.get('start_message_id')  # Получаем ID начального сообщения

    if start_message_id:
        await message.bot.delete_message(message.chat.id, start_message_id)  # Удаляем начальное сообщение

    mutation = """
    mutation CreateReward($input: RewardInput!) {
        createReward(rewardInput: $input) {
            id
            name
        }
    }
    """  # Запрос на создание новой награды

    print(data)

    try:
        result = await api_client.graphql_query(
            mutation,
            variables={"input": {
                "name": data['name'],  # Название награды
                "description": data['description'],  # Описание награды
                "imageUrl": data['image_url'],  # URL изображения
                "requiredPoints": data['required_points'],  # Необходимые очки
                "count": int(message.text)  # Доступное количество
            }}
        )
        print("Запрос:",result)
        await message.delete()  # Удаляем сообщение
        await state.clear()  # Очищаем состояние
        if message.chat.type == 'private':
            await show_rewards_list(message)  # Показываем обновленный список наград
    except Exception as e:
        await message.answer(f"❌ Ошибка: {str(e)}")  # Обработка ошибок
