from aiogram import Router

from routers.moderators.callback.mod_support import router as supportRouter
from routers.moderators.callback.mod_organizations import router as organizationsRouter
from routers.moderators.callback.mod_reviews import router as reviewsRouter

router = Router(name=__name__)

router.include_routers(
    supportRouter,
    reviewsRouter,
    organizationsRouter
)
