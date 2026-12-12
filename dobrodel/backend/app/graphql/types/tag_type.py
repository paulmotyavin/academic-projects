from dataclasses import fields
import strawberry
from app.db.models import Tag as TagModel


@strawberry.type
class TagType:
    id: int
    name: str

    @classmethod
    def from_orm(cls, tag: TagModel) -> "TagType":
        data = {field.name: getattr(tag, field.name) for field in fields(cls)}
        return cls(**data)


@strawberry.input
class TagInput:
    name: str