import enum
import strawberry

@strawberry.enum
class RegStatus(enum.Enum):
    PENDING = 'ОЖИДАЕТСЯ'
    CONFIRMED = 'ПОДТВЕРЖДЕН'
    CANCELED = 'ОТМЕНЕН'
    EXPIRED = 'ПРОСРОЧЕН'
