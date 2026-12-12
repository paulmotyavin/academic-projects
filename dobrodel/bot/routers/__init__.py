__all__ = ("router")

from aiogram import Router

from .admins import router as admins_router
from .moderators import router as moderators_router
from .users import router as users_router

router = Router(name=__name__)

router.include_routers(
    users_router,
    admins_router,
    moderators_router
)
