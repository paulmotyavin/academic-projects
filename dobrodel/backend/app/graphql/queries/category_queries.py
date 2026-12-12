import strawberry
from typing import List

from sqlalchemy import select

from app.db.models import Category as CategoryModel
from app.db.database import async_session
from app.graphql.types.category_type import CategoryType


@strawberry.type
class Query:
    @strawberry.field()
    async def categories(self) -> List[CategoryType]:
        async with async_session() as session:
            result = await session.execute(select(CategoryModel))
            return result.scalars().all()
