import strawberry
from sqlalchemy import select

from app.db.database import async_session
from app.db.models import ProjectReview as ProjectReviewModel
from app.db.models import UserReview as UserReviewModel
from app.graphql.types.review_type import ProjectReviewType, ProjectReviewInput, UserReviewInput, UserReviewType


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_project_review(self, review_input: ProjectReviewInput) -> ProjectReviewType:
        async with async_session() as session:
            review = ProjectReviewModel(**review_input.__dict__)
            session.add(review)
            await session.commit()
            await session.refresh(review)
            return ProjectReviewType.from_orm(review)

    @strawberry.mutation()
    async def verify_project_review(self, review_id: int, verified: bool) -> bool:
        async with async_session() as session:
            result = await session.execute(select(ProjectReviewModel).where(ProjectReviewModel.id == review_id))
            review = result.scalars().first()
            review.is_visible = verified
            await session.commit()
            await session.refresh(review)
            return True

    @strawberry.mutation()
    async def delete_project_review(self, review_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(select(ProjectReviewModel).where(ProjectReviewModel.id == review_id))
            review = result.scalars().first()
            if review:
                await session.delete(review)
                await session.commit()
                return True

    @strawberry.mutation()
    async def create_user_review(self, review_input: UserReviewInput) -> UserReviewType:
        async with async_session() as session:
            review = UserReviewModel(**review_input.__dict__)
            session.add(review)
            await session.commit()
            await session.refresh(review)
            return UserReviewType.from_orm(review)

    @strawberry.mutation()
    async def verify_user_review(self, review_id: int, verified: bool) -> bool:
        async with async_session() as session:
            result = await session.execute(select(UserReviewModel).where(UserReviewModel.id == review_id))
            review = result.scalars().first()
            review.is_visible = verified
            await session.commit()
            await session.refresh(review)
            return True

    @strawberry.mutation()
    async def delete_user_review(self, review_id: int) -> bool:
        async with async_session() as session:
            result = await session.execute(select(UserReviewModel).where(UserReviewModel.id == review_id))
            review = result.scalars().first()
            if review:
                await session.delete(review)
                await session.commit()
                return True
