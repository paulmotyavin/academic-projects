from aiogram import Router

from routers.admins.callback.moderators import router as admin_router
from routers.admins.callback.rewards import router as rewards_router

router = Router(name=__name__)

router.include_routers(
    admin_router,
    rewards_router
)
