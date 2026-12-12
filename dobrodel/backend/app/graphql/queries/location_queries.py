import strawberry
from typing import List
from sqlalchemy import select
from app.db.models import Location as LocationModel
from app.db.database import async_session
from app.graphql.types.location_type import LocationType


@strawberry.type
class Query:
    @strawberry.field()
    async def locations(self) -> List[LocationType]:
        async with async_session() as session:
            result = await session.execute(select(LocationModel))
            locations = result.scalars().all()
            return [LocationType.from_orm(location) for location in locations]
