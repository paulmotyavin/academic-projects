import enum

import strawberry

@strawberry.enum
class AchievementType(enum.Enum):
    PROJECT_COUNT = 'КОЛИЧЕСТВО_ПРОЕКТОВ'
    POINTS_TOTAL = 'СУММА_БАЛЛОВ'
    CATEGORY_PROJECTS = 'ПРОЕКТЫ_ПО_КАТЕГОРИЯМ'
