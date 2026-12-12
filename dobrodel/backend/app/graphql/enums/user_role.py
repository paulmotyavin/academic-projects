import enum

import strawberry

@strawberry.enum
class UserRole(enum.Enum):
    VOLUNTEER = 'ВОЛОНТЕР'
    ORGANIZER = 'ОРГАНИЗАТОР'
    MODERATOR = 'МОДЕРАТОР'
    ADMINISTRATOR = 'АДМИНИСТРАТОР'
