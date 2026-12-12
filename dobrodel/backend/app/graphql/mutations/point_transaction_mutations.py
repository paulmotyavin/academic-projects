import strawberry

from app.db.database import async_session
from app.db.models import PointTransaction as PointTransactionModel
from app.graphql.types.point_transaction_type import PointTransactionInput, PointTransactionType


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_point_transaction(self, point_transaction_input: PointTransactionInput) -> PointTransactionType:
        async with async_session() as session:
            point_transaction = PointTransactionModel(**point_transaction_input.__dict__)
            session.add(point_transaction)
            await session.commit()
            await session.refresh(point_transaction)
            return PointTransactionType.from_orm(point_transaction)
