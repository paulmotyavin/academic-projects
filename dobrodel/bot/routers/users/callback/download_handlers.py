from aiogram import types, Router, F
from aiogram.types import InputMediaPhoto, FSInputFile
from aiogram.utils import markdown

from config import BotConfig
from keyboards.user_inline import get_back_ib
from services.api_client import APIClient

router = Router(name="download_router")
api_client = APIClient(BotConfig.API_URL)

# Обработчик нажатия на кнопку для скачивания приложения
@router.callback_query(F.data == "download_app")
async def download_app(call: types.CallbackQuery) -> None:
    try:
        # Получение URL для скачивания APK
        url = await api_client.get_apk_url()

        if not url:
            raise ValueError("Не удалось получить URL для скачивания")

        # Формирование текста сообщения с преимуществами приложения и ссылкой на скачивание
        text = markdown.text(
            markdown.text("📲 *ДоброДел уже ждет тебя!*"),
            markdown.text("⠀"),
            markdown.text("✨ _Преимущества приложения:_"),
            markdown.text("✅ Личный кабинет волонтёра"),
            markdown.text("✅ Уведомления о новых проектах"),
            markdown.text("✅ Система достижений и наград"),
            markdown.text("⠀"),
            markdown.text("📥 *Скачать сейчас:*"),
            markdown.link("Нажмите здесь для скачивания", url),
            sep="\n"
        )

        # Обновление медиа-сообщения с изображением
        await call.message.edit_media(media=InputMediaPhoto(
            media=FSInputFile("resources/imgs/Скачать приложение.png"),
        ))

        # Обновление текста сообщения с преимуществами и ссылкой на скачивание
        await call.message.edit_caption(
            caption=text,
            reply_markup=get_back_ib(),
            parse_mode="Markdown"
        )

    except Exception as e:
        print(f"Ошибка: {e}")
        # Обработка ошибок и уведомление пользователя
        await call.message.answer(
            "⚠️ Не удалось получить ссылку для скачивания. Попробуйте позже.",
            reply_markup=get_back_ib()
        )