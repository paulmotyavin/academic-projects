from aiogram import Router

from .callback import router as user_callback_router

router = Router(name=__name__)

router.include_routers(
    user_callback_router
)
