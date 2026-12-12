from dataclasses import fields
from datetime import datetime
from typing import List, Annotated

import strawberry
from strawberry import lazy

from app.db.models import Project as ProjectModel
from app.graphql.enums.project_status import ProjectStatus
from app.graphql.enums.reg_status import RegStatus
from app.graphql.types.category_type import CategoryType
from app.graphql.types.location_type import LocationType
from app.graphql.types.organization_type import OrganizationType
from app.graphql.types.tag_type import TagType
from app.graphql.types.user_type import UserType
from typing import TYPE_CHECKING, List

if TYPE_CHECKING:
    from app.graphql.types.registration_type import RegistrationType


@strawberry.type
class ProjectType:
    id: int
    title: str
    description: str
    category_id: CategoryType
    location_id: LocationType
    start_date: datetime
    end_date: datetime
    min_age: int
    status: ProjectStatus
    organizer_id: UserType
    organization: OrganizationType
    max_participants: int
    image_url: str
    created_at: datetime

    @classmethod
    def from_orm(cls, project: ProjectModel) -> "ProjectType":
        data = {field.name: getattr(project, field.name) for field in fields(cls)}
        data["category_id"] = CategoryType.from_orm(project.category)
        data["location_id"] = LocationType.from_orm(project.location)
        data["organizer_id"] = UserType.from_orm(project.organizer)
        data["organization"] = OrganizationType.from_orm(project.organization)
        return cls(**data)


@strawberry.type
class ProjectFilterType:
    id: int
    title: str
    start_date: datetime
    category: CategoryType
    location: LocationType
    tags: List[TagType]

    @classmethod
    def from_orm(cls, project: ProjectModel):
        return cls(
            id=project.id,
            title=project.title,
            start_date=project.start_date,
            category=CategoryType.from_orm(project.category),
            location=LocationType.from_orm(project.location),
            tags=[TagType.from_orm(pt.tag) for pt in project.tags]
        )


@strawberry.type
class ProjectDetailsType:
    id: int
    title: str
    description: str
    category: CategoryType
    location: LocationType
    start_date: datetime
    end_date: datetime
    min_age: int
    status: ProjectStatus
    organizer: UserType
    organization: OrganizationType
    max_participants: int
    image_url: str
    created_at: datetime
    tags: List[TagType]
    registrations: List[Annotated["RegistrationType", lazy("app.graphql.types.registration_type")]]

    @classmethod
    def from_orm(cls, project: ProjectModel) -> "ProjectDetailsType":
        from app.graphql.types.registration_type import RegistrationType
        return cls(
            id=project.id,
            title=project.title,
            description=project.description,
            image_url=project.image_url,
            start_date=project.start_date,
            end_date=project.end_date,
            status=project.status.value,
            min_age=project.min_age,
            max_participants=project.max_participants,
            created_at=project.created_at,
            location=LocationType.from_orm(project.location),
            category=CategoryType.from_orm(project.category),
            organization=OrganizationType.from_orm(project.organization),
            organizer=UserType.from_orm(project.organizer),
            tags=[TagType.from_orm(pt.tag) for pt in project.tags],
            registrations=[
                RegistrationType.from_orm(reg)
                for reg in project.registrations
            ]
        )


@strawberry.type
class VolunteerProjectType:
    id: int
    title: str
    image_url: str
    start_date: datetime
    end_date: datetime
    status: ProjectStatus
    current_participants: int
    max_participants: int
    minAge: int
    category: "CategoryType"
    location: "LocationType"
    tags: List["TagType"]

    @classmethod
    def from_orm(cls, project: ProjectModel, pending_count: int):
        return cls(
            id=project.id,
            title=project.title,
            image_url=project.image_url,
            start_date=project.start_date,
            end_date=project.end_date,
            status=project.status.value,
            current_participants=pending_count,
            max_participants=project.max_participants,
            minAge=project.min_age,
            category=CategoryType.from_orm(project.category),
            location=LocationType.from_orm(project.location),
            tags=[TagType.from_orm(t.tag) for t in project.tags]
        )


@strawberry.input
class ProjectInput:
    title: str
    description: str
    category_id: int
    location_id: int
    start_date: datetime
    end_date: datetime
    min_age: int
    status: str
    organizer_id: int
    organization_id: int
    max_participants: int
    image_url: str
