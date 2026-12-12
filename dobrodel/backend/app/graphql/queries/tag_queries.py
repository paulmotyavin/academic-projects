import strawberry
from typing import List

from sqlalchemy import select

from app.db.models import Tag as TagModel
from app.db.database import async_session
from app.graphql.types.tag_type import TagType


@strawberry.type
class Query:
    @strawberry.field()
    async def tags(self) -> List[TagType]:
        async with async_session() as session:
            result = await session.execute(select(TagModel))
            return result.scalars().all()
