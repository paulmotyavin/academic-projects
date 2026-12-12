from enum import Enum

import strawberry

@strawberry.enum
class ProjectStatus(Enum):
    IN_PROGRESS = "В_ПРОЦЕССЕ"
    PENDING = "ОЖИДАЕТСЯ"
    COMPLETED = "ПРОШЕЛ"
    CANCELLED = "ОТМЕНЕН"
