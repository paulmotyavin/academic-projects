import strawberry
from typing import List, Optional
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.database import async_session
from app.db.models import Ticket as TicketModel
from app.graphql.types.tickets_type import TicketType, BigInt


@strawberry.type
class Query:
    @strawberry.field()
    async def tickets(self, limit: int = 10, offset: int = 0) -> List[TicketType]:
        async with async_session() as session:
            result = await session.execute(
                select(TicketModel)
                .options(selectinload(TicketModel.messages))
                .limit(limit)
                .offset(offset)
            )
            return [TicketType.from_orm(t) for t in result.scalars()]

    @strawberry.field()
    async def ticket(self, ticket_id: int) -> Optional[TicketType]:
        async with async_session() as session:
            result = await session.execute(
                select(TicketModel)
                .where(TicketModel.id == ticket_id)
                .options(selectinload(TicketModel.messages))
            )
            ticket = result.scalars().first()
            if ticket:
                return TicketType.from_orm(ticket)
            return None

    @strawberry.field()
    async def user_tickets(self, user_id: BigInt, limit: int = 10, offset: int = 0) -> List[TicketType]:
        async with async_session() as session:
            result = await session.execute(
                select(TicketModel)
                .where(TicketModel.user_id == user_id)
                .options(selectinload(TicketModel.messages))
                .limit(limit)
                .offset(offset)
            )
            return [TicketType.from_orm(t) for t in result.scalars()]

    @strawberry.field()
    async def open_tickets(self, limit: int = 10, offset: int = 0) -> List[TicketType]:
        async with async_session() as session:
            result = await session.execute(
                select(TicketModel)
                .where(TicketModel.is_open == True)
                .options(selectinload(TicketModel.messages))
                .limit(limit)
                .offset(offset)
            )
            return [TicketType.from_orm(t) for t in result.scalars()]
