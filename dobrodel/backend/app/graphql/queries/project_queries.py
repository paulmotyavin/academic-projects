from datetime import datetime, date
from typing import List, Optional

import strawberry
from sqlalchemy import select, func, Float, text
from sqlalchemy.orm import selectinload

from app.db.database import async_session
from app.db.models import Project as ProjectModel, ProjectTag, Registration, Location, Category
from app.graphql.enums.project_status import ProjectStatus
from app.graphql.types.location_type import PointInput
from app.graphql.types.project_type import ProjectType, ProjectDetailsType, VolunteerProjectType, ProjectFilterType
from app.graphql.types.stats_type import OrganizerStatistics, ProjectStatusDistribution, CategoryDistribution, \
    ParticipationTrend


@strawberry.input
class NearFilter:
    point: PointInput
    radius: float

@strawberry.type
class ProjectsResponse:
    items: List[ProjectType]
    total_count: int

@strawberry.input
class ProjectFilter:
    categories: Optional[List[int]] = None
    tags: Optional[List[int]] = None
    start_date: Optional[datetime] = None
    near: NearFilter


@strawberry.type
class Query:
    @strawberry.field()
    async def projects(self, limit: int = 10, offset: int = 0) -> List[ProjectType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectModel)
                .options(selectinload(ProjectModel.category))
                .options(selectinload(ProjectModel.organizer))
                .options(selectinload(ProjectModel.location))
                .options(selectinload(ProjectModel.organization))
                .limit(limit)
                .offset(offset)
            )
            projects = result.scalars().all()
            return [ProjectType.from_orm(project) for project in projects]

    @strawberry.field()
    async def filtered_projects(
            self,
            category_id: int | None = None,
            tags: list[int] | None = None,
            start_date: date | None = None,
            near: NearFilter | None = None,
            limit: int = 10,
            offset: int = 0
    ) -> List[ProjectFilterType]:
        async with async_session() as session:
            query = select(ProjectModel).where(
                ProjectModel.status.in_([ProjectStatus.IN_PROGRESS, ProjectStatus.PENDING])
            ).options(
                selectinload(ProjectModel.category),
                selectinload(ProjectModel.location),
                selectinload(ProjectModel.tags).selectinload(ProjectTag.tag),
            )
            result = await session.execute(query)
            print(result)
            if category_id:
                query = query.where(ProjectModel.category_id == category_id)

            if tags:
                # Фильтрация по всем указанным тегам
                for tag_id in tags:
                    print(tag_id)
                    query = query.filter(ProjectModel.tags.any(tag_id=tag_id))
                    print(query)

            if start_date:
                start_datetime = datetime.combine(start_date, datetime.min.time())
                end_datetime = datetime.combine(start_date, datetime.max.time())
                query = query.where(
                    (ProjectModel.start_date >= start_datetime) &
                    (ProjectModel.start_date <= end_datetime)
                )

            if near:
                from geoalchemy2.functions import ST_DWithin
                from geoalchemy2.elements import WKTElement

                query = query.join(ProjectModel.location).where(
                    ST_DWithin(
                        Location.geom,
                        WKTElement(
                            f'POINT({near.point.longitude} {near.point.latitude})',
                            srid=4326
                        ),
                        near.radius * 1000
                    )
                )

            query = query.limit(limit).offset(offset)
            result = await session.execute(query)
            projects = result.scalars().all()
            return [ProjectFilterType.from_orm(project) for project in projects]

    @strawberry.field()
    async def volunteer_projects(self, limit: int = 10, offset: int = 0) -> List[VolunteerProjectType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectModel)
                .options(selectinload(ProjectModel.category))
                .options(selectinload(ProjectModel.organizer))
                .options(selectinload(ProjectModel.location))
                .options(selectinload(ProjectModel.organization))
                .limit(limit)
                .offset(offset)

            )
            projects = result.scalars().all()
            return [VolunteerProjectType.from_orm(project, pending_count=project.pending_count) for project in projects]

    @strawberry.field()
    async def projectsByOrganizer(self, organizer_id: int, statuses: Optional[List[str]] = None, limit: int = 10,
                                  offset: int = 0) -> ProjectsResponse:
        async with async_session() as session:
            count_query = select(func.count(ProjectModel.id)).where(
                ProjectModel.organizer_id == organizer_id
            )

            projects_query = (
                select(ProjectModel)
                .where(ProjectModel.organizer_id == organizer_id)
                .options(
                    selectinload(ProjectModel.category),
                    selectinload(ProjectModel.organizer),
                    selectinload(ProjectModel.location),
                    selectinload(ProjectModel.organization)
                )
                .limit(limit)
                .offset(offset)
            )

            if statuses:
                count_query = count_query.where(ProjectModel.status.in_(statuses))
                projects_query = projects_query.where(ProjectModel.status.in_(statuses))

            total_count = (await session.execute(count_query)).scalar_one()
            projects = (await session.execute(projects_query)).scalars().all()

            return ProjectsResponse(
                items=[ProjectType.from_orm(p) for p in projects],
                total_count=total_count
            )

    @strawberry.field()
    async def projectsByOrganizerBot(self, organizer_id: int, limit: int = 10, offset: int = 0) -> List[ProjectType]:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectModel).where(ProjectModel.organizer_id == organizer_id)
                .options(selectinload(ProjectModel.category))
                .options(selectinload(ProjectModel.organizer))
                .options(selectinload(ProjectModel.location))
                .options(selectinload(ProjectModel.organization))
                .limit(limit)
                .offset(offset)
            )
            projects = result.scalars().all()
            return [ProjectType.from_orm(project) for project in projects]

    @strawberry.field()
    async def project(self, project_id: int) -> ProjectDetailsType:
        async with async_session() as session:
            result = await session.execute(
                select(ProjectModel)
                .where(ProjectModel.id == project_id)
                .options(
                    selectinload(ProjectModel.category),
                    selectinload(ProjectModel.organizer),
                    selectinload(ProjectModel.location),
                    selectinload(ProjectModel.organization),
                    selectinload(ProjectModel.tags).selectinload(ProjectTag.tag),
                    selectinload(ProjectModel.registrations).selectinload(Registration.user)
                )
            )
            project = result.scalars().one_or_none()
            return ProjectDetailsType.from_orm(project)

    @strawberry.field()
    async def organizer_statistics(self, organizer_id: int) -> OrganizerStatistics:
        async with async_session() as session:
            # Общая статистика проектов
            total_projects_result = await session.execute(
                select(func.count(ProjectModel.id))
                .where(ProjectModel.organizer_id == organizer_id)
            )
            total_projects = total_projects_result.scalar() or 0

            # Активные проекты
            active_projects_result = await session.execute(
                select(func.count(ProjectModel.id))
                .where(
                    ProjectModel.organizer_id == organizer_id,
                    ProjectModel.status.in_([ProjectStatus.IN_PROGRESS, ProjectStatus.PENDING])
                )
            )
            active_projects = active_projects_result.scalar() or 0

            # Распределение по статусам
            status_distribution = []
            if total_projects > 0:
                status_query = (
                    select(
                        ProjectModel.status,
                        func.count(ProjectModel.id),
                        (func.count(ProjectModel.id).cast(Float) / total_projects * 100).label('percentage')
                    )
                    .where(ProjectModel.organizer_id == organizer_id)
                    .group_by(ProjectModel.status)
                )
                status_result = await session.execute(status_query)
                status_distribution = [
                    ProjectStatusDistribution(
                        status=status.value,
                        count=count,
                        percentage=float(percentage)
                    )
                    for status, count, percentage in status_result
                ]

            # Распределение по категориям
            category_query = (
                select(
                    Category.name,
                    func.count(ProjectModel.id)
                )
                .select_from(ProjectModel)
                .join(Category, ProjectModel.category_id == Category.id)
                .where(ProjectModel.organizer_id == organizer_id)
                .group_by(Category.name)
            )
            category_result = await session.execute(category_query)
            category_distribution = [
                CategoryDistribution(
                    category_name=name,
                    count=count
                )
                for name, count in category_result
            ]

            # Тренд участия
            trend_query = (
                select(
                    func.date_trunc('day', Registration.registration_date).label('date'),
                    func.count(Registration.id)
                )
                .select_from(Registration)
                .join(ProjectModel, Registration.project_id == ProjectModel.id)
                .where(
                    ProjectModel.organizer_id == organizer_id,
                    Registration.registration_date >= func.now() - text("interval '30 days'")
                )
                .group_by('date')
            )
            trend_result = await session.execute(trend_query)
            participation_trend = [
                ParticipationTrend(
                    date=date.strftime("%Y-%m-%d"),
                    participants=count
                )
                for date, count in trend_result
            ]

            # Среднее количество участников
            avg_subquery = (
                select(
                    ProjectModel.id,
                    func.count(Registration.id).label('reg_count')
                )
                .outerjoin(Registration, ProjectModel.id == Registration.project_id)
                .where(ProjectModel.organizer_id == organizer_id)
                .group_by(ProjectModel.id)
                .subquery()
            )

            avg_query = select(func.avg(avg_subquery.c.reg_count))
            avg_result = await session.execute(avg_query)
            avg_scalar = avg_result.scalar() or 0.0
            avg_participants = round(float(avg_scalar), 1)

            # Общее количество участников
            total_participants_result = await session.execute(
                select(func.count(Registration.id))
                .join(ProjectModel, Registration.project_id == ProjectModel.id)
                .where(ProjectModel.organizer_id == organizer_id)
            )
            total_participants = total_participants_result.scalar() or 0

            # Процент завершенных проектов
            completed_projects_result = await session.execute(
                select(func.count(ProjectModel.id))
                .where(
                    ProjectModel.organizer_id == organizer_id,
                    ProjectModel.status == ProjectStatus.COMPLETED
                )
            )
            completed_projects = completed_projects_result.scalar() or 0
            completion_rate = (
                (completed_projects / total_projects * 100)
                if total_projects > 0
                else 0.0
            )

            # Предстоящие проекты
            upcoming_projects_result = await session.execute(
                select(func.count(ProjectModel.id))
                .where(
                    ProjectModel.organizer_id == organizer_id,
                    ProjectModel.status == ProjectStatus.PENDING,
                    ProjectModel.start_date > func.now()
                )
            )
            upcoming_projects = upcoming_projects_result.scalar() or 0

            return OrganizerStatistics(
                total_projects=total_projects,
                active_projects=active_projects,
                total_participants=total_participants,
                avg_participants=avg_participants,
                status_distribution=status_distribution,
                category_distribution=category_distribution,
                participation_trend=participation_trend,
                completion_rate=completion_rate,
                upcoming_projects=upcoming_projects
            )
