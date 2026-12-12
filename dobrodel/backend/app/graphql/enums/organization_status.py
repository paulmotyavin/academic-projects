import enum

import strawberry

@strawberry.enum
class OrganizationStatus(enum.Enum):
    PENDING = 'ОЖИДАЕТ'
    CONFIRMED = 'ПОДТВЕРЖДЕНА'
    CANCELED = 'ОТКАЗАНО'
