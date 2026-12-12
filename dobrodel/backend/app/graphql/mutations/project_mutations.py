import strawberry
from sqlalchemy import select

from app.db.database import async_session
from app.db.models import Project as ProjectModel
from app.graphql.enums.project_status import ProjectStatus
from app.graphql.types.project_type import ProjectType, ProjectInput

@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_project(self, project_input: ProjectInput) -> ProjectType:
        async with async_session() as session:
            project = ProjectModel(**project_input.__dict__)
            session.add(project)
            await session.commit()
            await session.refresh(project)
            return ProjectType.from_orm(project)

    @strawberry.mutation()
    async def update_project(self, project_id: int, project_input: ProjectInput) -> ProjectType:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectModel).where(ProjectModel.id == project_id))
            project = result.scalars().first()

            for key, value in project_input.__dict__.items():
                setattr(project, key, value)

            await session.commit()
            await session.refresh(project)
            return ProjectType.from_orm(project)

    @strawberry.mutation()
    async def cancel_project(self, project_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(select(ProjectModel).where(ProjectModel.id == project_id))
            project = result.scalar_one_or_none()
            if project is None:
                return False
            project.status = ProjectStatus.CANCELLED
            await session.commit()
            await session.refresh(project)
            return True
