import strawberry

from app.db.database import async_session
from app.db.models import Tag as TagModel
from app.graphql.types.tag_type import TagType, TagInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_tag(self, tag_input: TagInput) -> TagType:
        async with async_session() as session:
            tag = TagModel(**tag_input.__dict__)
            session.add(tag)
            await session.commit()
            await session.refresh(tag)
            return TagType.from_orm(tag)
