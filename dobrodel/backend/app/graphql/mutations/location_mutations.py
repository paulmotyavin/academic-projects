import strawberry
from app.db.database import async_session
from app.db.models import Location as LocationModel
from app.graphql.types.location_type import LocationType, LocationInput
from geoalchemy2.shape import from_shape
from shapely.geometry import Point


@strawberry.type
class Mutation:
    @strawberry.mutation()
    async def create_location(self, location_input: LocationInput) -> LocationType:
        async with async_session() as session:
            point = Point(location_input.geom.latitude, location_input.geom.longitude)
            location = LocationModel(
                address=location_input.address,
                geom=from_shape(point, srid=4326)
            )
            session.add(location)
            await session.commit()
            await session.refresh(location)
            return LocationType.from_orm(location)
