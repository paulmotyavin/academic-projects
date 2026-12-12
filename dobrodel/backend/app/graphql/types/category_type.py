from dataclasses import fields
import strawberry
from app.db.models import Category as CategoryModel


@strawberry.type
class CategoryType:
    id: int
    name: str
    description: str

    @classmethod
    def from_orm(cls, category: CategoryModel) -> "CategoryType":
        data = {field.name: getattr(category, field.name) for field in fields(cls)}
        return cls(**data)


@strawberry.input
class CategoryInput:
    name: str
    description: str
