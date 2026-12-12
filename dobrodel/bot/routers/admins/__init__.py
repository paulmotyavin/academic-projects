from aiogram import Router

from .callback import router as admin_callback_router

router = Router(name=__name__)

router.include_routers(
    admin_callback_router,
)