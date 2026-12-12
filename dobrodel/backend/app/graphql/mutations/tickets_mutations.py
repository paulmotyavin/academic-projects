import strawberry
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.database import async_session
from app.db.models import Ticket as TicketModel, TicketMessage as TicketMessageModel
from app.graphql.types.tickets_type import TicketType, TicketMessageType, BigInt


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_ticket(self, user_id: BigInt, message: str) -> TicketType:
        async with async_session() as session:
            ticket = TicketModel(user_id=user_id)
            session.add(ticket)
            await session.flush()

            ticket_message = TicketMessageModel(
                ticket_id=ticket.id,
                user_id=user_id,
                message=message
            )
            session.add(ticket_message)
            await session.commit()

            result = await session.execute(
                select(TicketModel)
                .where(TicketModel.id == ticket.id)
                .options(selectinload(TicketModel.messages))
            )
            return TicketType.from_orm(result.scalars().first())

    @strawberry.mutation()
    async def add_message(self, ticket_id: int, user_id: BigInt, message: str) -> TicketMessageType:
        async with async_session() as session:
            ticket = (await session.execute(
                select(TicketModel).where(TicketModel.id == ticket_id)
            )).scalars().first()

            if not ticket or not ticket.is_open:
                raise ValueError("Ticket not found or closed")

            msg = TicketMessageModel(
                ticket_id=ticket_id,
                user_id=user_id,
                message=message
            )
            session.add(msg)
            await session.commit()
            await session.refresh(msg)
            return TicketMessageType.from_orm(msg)

    @strawberry.mutation()
    async def close_ticket(self, ticket_id: int) -> TicketType:
        async with async_session() as session:
            ticket = (await session.execute(
                select(TicketModel).where(TicketModel.id == ticket_id)
            )).scalars().first()

            if not ticket:
                raise ValueError("Ticket not found")

            ticket.is_open = False
            await session.commit()

            result = await session.execute(
                select(TicketModel)
                .where(TicketModel.id == ticket_id)
                .options(selectinload(TicketModel.messages))
            )
            return TicketType.from_orm(result.scalars().first())
