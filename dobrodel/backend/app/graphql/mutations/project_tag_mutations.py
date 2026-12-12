import strawberry
from sqlalchemy import delete

from app.db.database import async_session
from app.db.models import ProjectTag as ProjectTagModel
from app.graphql.types.project_tag_type import ProjectTagType, ProjectTagInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_project_tag(self, project_tag_input: ProjectTagInput) -> ProjectTagType:
        async with async_session() as session:
            project = ProjectTagModel(**project_tag_input.__dict__)
            session.add(project)
            await session.commit()
            await session.refresh(project)
            return ProjectTagType.from_orm(project)

    @strawberry.mutation()
    async def delete_project_tag(self, project_id: int, tag_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(
                delete(ProjectTagModel)
                .where(ProjectTagModel.project_id == project_id)
                .where(ProjectTagModel.tag_id == tag_id)
            )
            await session.commit()
            return result.rowcount > 0