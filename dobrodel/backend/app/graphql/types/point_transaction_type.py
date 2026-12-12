from dataclasses import fields
from datetime import datetime

import strawberry

from app.db.models import PointTransaction as PointTransactionModel
from app.graphql.enums.transaction_enum import TransactionType


@strawberry.type
class PointTransactionType:
    id: int
    amount: int
    type: TransactionType
    description: str
    created_at: datetime

    @classmethod
    def from_orm(cls, point_transaction: PointTransactionModel) -> "PointTransactionType":
        data = {field.name: getattr(point_transaction, field.name) for field in fields(cls)}
        return cls(**data)


@strawberry.input
class PointTransactionInput:
    user_id: int
    amount: int
    type: str
    description: str
