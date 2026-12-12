from dataclasses import dataclass, fields
from datetime import datetime
from typing import Optional, List

import strawberry

from app.db.models import Organization as OrganizationModel
from app.graphql.enums.organization_status import OrganizationStatus
from app.graphql.types.user_type import UserType


@strawberry.type
@dataclass
class OrganizationType:
    id: int
    name: str
    description: Optional[str]
    contact_phone: Optional[str]
    contact_email: str
    documents: Optional[List[str]]
    status: OrganizationStatus
    created_by: UserType
    created_at: datetime

    @classmethod
    def from_orm(cls, organization: OrganizationModel) -> "OrganizationType":
        data = {field.name: getattr(organization, field.name) for field in fields(cls)}
        data["created_by"] = UserType.from_orm(organization.user)
        return cls(**data)


@strawberry.input
class OrganizationInput:
    name: str
    description: str
    contact_phone: Optional[str]
    contact_email: str
    documents: List[str]
    status: str
    created_by: int
