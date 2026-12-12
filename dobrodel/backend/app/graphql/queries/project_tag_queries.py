import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import ProjectTag as ProjectTagModel
from app.db.database import async_session
from app.graphql.types.project_tag_type import ProjectTagType


@strawberry.type
class Query:
    @strawberry.field()
    async def projects_tag(self, limit: int = 10, offset: int = 0) -> List[ProjectTagType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectTagModel)
                .options(selectinload(ProjectTagModel.project))
                .options(selectinload(ProjectTagModel.tag))
                .limit(limit)
                .offset(offset)
            )
            projects = result.scalars().all()
            return [ProjectTagType.from_orm(project) for project in projects]
