from aiogram import Router

from .callback import router as moderation_callback_router

router = Router(name=__name__)

router.include_routers(
    moderation_callback_router,
)