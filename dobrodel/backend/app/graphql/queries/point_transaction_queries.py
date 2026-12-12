import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import PointTransaction as PointTransactionModel
from app.db.database import async_session
from app.graphql.types.point_transaction_type import PointTransactionType


@strawberry.type
class Query:
    @strawberry.field()
    async def point_transactions(self, user_id: int) -> List[PointTransactionType]:
        async with async_session() as session:
            result = await session.execute(
                select(PointTransactionModel)
                .where(PointTransactionModel.user_id == user_id)
                .order_by(PointTransactionModel.created_at.desc())
            )

            return [
                PointTransactionType.from_orm(t)
                for t in result.scalars().all()
            ]
