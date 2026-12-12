from enum import Enum

import strawberry

@strawberry.enum
class TransactionType(Enum):
    REGISTRATION = 'РЕГИСТРАЦИЯ'
    VISIT = 'ПОСЕЩЕНИЕ'
    REWARD = 'НАГРАДА'
    OTHER = 'ДРУГОЕ'
