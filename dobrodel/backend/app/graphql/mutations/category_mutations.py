import strawberry

from app.db.database import async_session
from app.db.models import Category as CategoryModel

from app.graphql.types.category_type import CategoryType, CategoryInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_category(self, category_input: CategoryInput) -> CategoryType:
        async with async_session() as session:
            category = CategoryModel(**category_input.__dict__)
            session.add(category)
            await session.commit()
            await session.refresh(category)
            return CategoryType.from_orm(category)
