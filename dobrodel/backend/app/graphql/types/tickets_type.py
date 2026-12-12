from datetime import datetime
from typing import List, Optional
import strawberry
from app.db.models import Ticket as TicketModel, TicketMessage as TicketMessageModel

BigInt = strawberry.scalar(
    int,
    name="BigInt",
    description="64-bit integer",
    serialize=lambda v: int(v),
    parse_value=lambda v: int(v),
)

@strawberry.type
class TicketMessageType:
    id: int
    ticket_id: int
    user_id: BigInt
    message: str
    created_at: datetime

    @classmethod
    def from_orm(cls, message: TicketMessageModel):
        return cls(
            id=message.id,
            ticket_id=message.ticket_id,
            user_id=message.user_id,
            message=message.message,
            created_at=message.created_at
        )

@strawberry.type
class TicketType:
    id: int
    user_id: BigInt
    is_open: bool
    created_at: datetime
    updated_at: Optional[datetime]
    messages: List[TicketMessageType]

    @classmethod
    def from_orm(cls, ticket: TicketModel):
        return cls(
            id=ticket.id,
            user_id=ticket.user_id,
            is_open=ticket.is_open,
            created_at=ticket.created_at,
            updated_at=ticket.updated_at,
            messages=[TicketMessageType.from_orm(msg) for msg in ticket.messages]
        )