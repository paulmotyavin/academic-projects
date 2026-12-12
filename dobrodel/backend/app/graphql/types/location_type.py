from dataclasses import fields
import strawberry
from geoalchemy2.shape import to_shape

from app.db.models import Location as LocationModel


@strawberry.type
class Point:
    latitude: float
    longitude: float


@strawberry.input
class PointInput:
    latitude: float
    longitude: float


@strawberry.type
class LocationType:
    id: int
    address: str
    geom: str

    @classmethod
    def from_orm(cls, location: LocationModel) -> "LocationType":
        data = {field.name: getattr(location, field.name) for field in fields(cls)}
        data['geom'] = to_shape(location.geom).wkt if location.geom else None
        return cls(**data)


@strawberry.input
class LocationInput:
    address: str
    geom: PointInput
