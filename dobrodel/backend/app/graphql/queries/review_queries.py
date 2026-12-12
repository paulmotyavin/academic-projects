import strawberry
from typing import List
from sqlalchemy import select
from sqlalchemy.orm import selectinload
from app.db.models import ProjectReview as ProjectReviewModel
from app.db.models import UserReview as UserReviewModel
from app.db.database import async_session
from app.graphql.types.review_type import ProjectReviewType, UserReviewType


@strawberry.type
class Query:
    @strawberry.field()
    async def project_reviews(self, project_id: int) -> List[ProjectReviewType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectReviewModel).where(
                    ProjectReviewModel.project_id == project_id,
                    ProjectReviewModel.is_visible == True
                )
                .options(selectinload(ProjectReviewModel.user))
                .options(selectinload(ProjectReviewModel.project))
            )
            reviews = result.scalars().all()
            return [ProjectReviewType.from_orm(rev) for rev in reviews]

    @strawberry.field()
    async def user_reviews(self, volunteer_id: int) -> List[UserReviewType]:
        async with async_session() as session:
            result = await session.execute(
                select(UserReviewModel).where(
                    UserReviewModel.volunteer_id == volunteer_id,
                    UserReviewModel.is_visible == True
                )
                .options(selectinload(UserReviewModel.organizer))
                .options(selectinload(UserReviewModel.volunteer))
            )
            reviews = result.scalars().all()
            return [UserReviewType.from_orm(rev) for rev in reviews]

    @strawberry.field()
    async def project_invisible_reviews(self, limit: int = 10, offset: int = 0) -> List[ProjectReviewType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectReviewModel).where(
                    ProjectReviewModel.is_visible == False
                )
                .options(selectinload(ProjectReviewModel.user))
                .options(selectinload(ProjectReviewModel.project))
                .limit(limit)
                .offset(offset)
            )
            reviews = result.scalars().all()
            return [ProjectReviewType.from_orm(rev) for rev in reviews]

    @strawberry.field()
    async def user_invisible_reviews(self, limit: int = 10, offset: int = 0) -> List[UserReviewType]:
        async with async_session() as session:
            result = await session.execute(
                select(UserReviewModel).where(
                    UserReviewModel.is_visible == False
                )
                .options(selectinload(UserReviewModel.organizer))
                .options(selectinload(UserReviewModel.volunteer))
                .limit(limit)
                .offset(offset)
            )
            reviews = result.scalars().all()
            return [UserReviewType.from_orm(rev) for rev in reviews]

    @strawberry.field()
    async def project_review(self, id: int) -> ProjectReviewType:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectReviewModel)
                .where(ProjectReviewModel.id == id)
                .options(
                    selectinload(ProjectReviewModel.project),
                    selectinload(ProjectReviewModel.user)
                )
            )
            return result.scalars().first()

    @strawberry.field()
    async def user_review(self, id: int) -> UserReviewType:
        async with async_session() as session:
            result = await session.execute(
                select(UserReviewModel)
                .where(UserReviewModel.id == id)
                .options(selectinload(UserReviewModel.organizer))
                .options(selectinload(UserReviewModel.volunteer))
            )
            return result.scalars().first()