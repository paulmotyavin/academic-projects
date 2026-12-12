from aiogram import Router

from .auth_router import router as auth_router
from .about_handlers import router as about_router
from .download_handlers import router as download_router
from .main_menu_handlers import router as main_menu_router
from .organization_handlers import router as organization_router
from .project_handlers import router as project_router
from .support_handlers import router as support_router
from .filters_handlers import router as filters_router

router = Router(name=__name__)

router.include_routers(
    auth_router,
    main_menu_router,
    about_router,
    organization_router,
    project_router,
    support_router,
    download_router,
    filters_router,
)
