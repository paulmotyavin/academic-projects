import strawberry
from app.db.database import async_session
from app.db.models import UserFavoriteProject as Model
from app.graphql.types.user_favorite_project_type import UserFavoriteProjectType, UserFavoriteProjectInput


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_favorite_project(
            self, user_favorite_project_input: UserFavoriteProjectInput) -> UserFavoriteProjectType:
        async with async_session() as session:
            project = Model(**user_favorite_project_input.__dict__)
            session.add(project)
            await session.commit()
            await session.refresh(project)
            return UserFavoriteProjectType.from_orm(project)

    @strawberry.mutation()
    async def delete_favorite_project(self, user_id: int, project_id: int) -> bool:
        async with async_session() as session:
            project = await session.get(Model, (user_id, project_id))
            if project:
                await session.delete(project)
                await session.commit()
                return True
            return False
