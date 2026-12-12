from dataclasses import fields
from datetime import datetime
import strawberry
from app.db.models import ProjectReview as ProjectReviewModel
from app.db.models import UserReview as UserReviewModel
from app.graphql.types.project_type import ProjectType
from app.graphql.types.user_type import UserType


@strawberry.type
class ProjectReviewType:
    id: int
    project: ProjectType
    user: UserType
    rating: int
    comment: str
    is_visible: bool
    created_at: datetime

    @classmethod
    def from_orm(cls, review: ProjectReviewModel) -> "ProjectReviewType":
        data = {field.name: getattr(review, field.name) for field in fields(cls)}
        data["project"] = ProjectType.from_orm(review.project)
        data["user"] = UserType.from_orm(review.user)
        return cls(**data)

@strawberry.type
class UserReviewType:
    id: int
    organizer: UserType
    volunteer: UserType
    rating: int
    comment: str
    is_visible: bool
    created_at: datetime

    @classmethod
    def from_orm(cls, review: UserReviewModel) -> "UserReviewType":
        data = {field.name: getattr(review, field.name) for field in fields(cls)}
        data["organizer"] = UserType.from_orm(review.organizer)
        data["volunteer"] = UserType.from_orm(review.volunteer)
        return cls(**data)

@strawberry.input
class ProjectReviewInput:
    project_id: int
    user_id: int
    rating: int
    comment: str

@strawberry.input
class UserReviewInput:
    organizer_id: int
    volunteer_id: int
    rating: int
    comment: str