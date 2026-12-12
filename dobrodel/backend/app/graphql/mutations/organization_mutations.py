import strawberry
from sqlalchemy import select

from app.db.database import async_session
from app.db.models import Organization as OrganizationModel
from app.graphql.types.organization_type import OrganizationInput, OrganizationType


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_organization(self, organization_input: OrganizationInput) -> OrganizationType:
        async with async_session() as session:
            organization = OrganizationModel(**organization_input.__dict__)
            session.add(organization)
            await session.commit()
            await session.refresh(organization)
            return OrganizationType.from_orm(organization)

    @strawberry.mutation()
    async def verify_organization(self, org_id: int, status: str) -> OrganizationType:
        async with async_session() as session:
            result = await session.execute(select(OrganizationModel).where(OrganizationModel.id == org_id))
            organization = result.scalars().first()
            organization.status = status
            await session.commit()
            await session.refresh(organization)
            return OrganizationType.from_orm(organization)
