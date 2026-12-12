from dataclasses import fields
import strawberry
from app.db.models import ProjectTag as ProjectTagModel
from app.graphql.types.project_type import ProjectType
from app.graphql.types.tag_type import TagType


@strawberry.type
class ProjectTagType:
    project_id: ProjectType
    tag_id: TagType

    @classmethod
    def from_orm(cls, project_tag: ProjectTagModel) -> "ProjectTagType":
        data = {field.name: getattr(project_tag, field.name) for field in fields(cls)}
        data["project_id"] = ProjectType.from_orm(project_tag.project)
        data["tag_id"] = TagType.from_orm(project_tag.tag)
        return cls(**data)


@strawberry.input
class ProjectTagInput:
    project_id: int
    tag_id: int
