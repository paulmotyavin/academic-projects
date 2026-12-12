import strawberry
from typing import List

from sqlalchemy import select
from sqlalchemy.orm import selectinload

from app.db.models import Organization as OrganizationModel
from app.db.database import async_session
from app.graphql.enums.organization_status import OrganizationStatus
from app.graphql.mutations.organization_mutations import OrganizationType


@strawberry.type
class Query:
    @strawberry.field()
    async def organizations(self, limit: int = 10, offset: int = 0) -> List[OrganizationType]:
        async with async_session() as session:
            result = await session.execute(
                select(OrganizationModel)
                .options(selectinload(OrganizationModel.user))
                .limit(limit)
                .offset(offset)
            )
            organizations = result.scalars().all()
            return [OrganizationType.from_orm(org) for org in organizations]

    @strawberry.field()
    async def unverified_organizations(self, limit: int = 10, offset: int = 0) -> List[OrganizationType]:
        async with async_session() as session:
            result = await session.execute(
                select(OrganizationModel)
                .where(OrganizationModel.status == OrganizationStatus.PENDING)
                .options(selectinload(OrganizationModel.user))
                .limit(limit)
                .offset(offset)
            )
            organizations = result.scalars().all()
            return [OrganizationType.from_orm(org) for org in organizations]

    @strawberry.field()
    async def verified_organizations(self, limit: int = 10, offset: int = 0) -> List[OrganizationType]:
        async with async_session() as session:
            result = await session.execute(
                select(OrganizationModel)
                .where(OrganizationModel.status == OrganizationStatus.CONFIRMED)
                .options(selectinload(OrganizationModel.user))
                .limit(limit)
                .offset(offset)
            )
            organizations = result.scalars().all()
            return [OrganizationType.from_orm(org) for org in organizations]

    @strawberry.field()
    async def organization_by_id(self, org_id: int) -> OrganizationType:
        async with async_session() as session:
            result = await session.execute(select(OrganizationModel)
                                           .where(OrganizationModel.id == org_id))
            organization = result.scalars().first()
            return OrganizationType.from_orm(organization)

    @strawberry.field()
    async def organization_by_user(self, user_id: int) -> OrganizationType:
        async with async_session() as session:
            result = await session.execute(select(OrganizationModel)
                                           .where(OrganizationModel.created_by == user_id))
            organization = result.scalars().first()
            return OrganizationType.from_orm(organization)
