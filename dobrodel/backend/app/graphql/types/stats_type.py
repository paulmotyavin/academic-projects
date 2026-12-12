from typing import List
import strawberry

@strawberry.type
class ProjectStatusDistribution:
    status: str
    count: int
    percentage: float

@strawberry.type
class CategoryDistribution:
    category_name: str
    count: int

@strawberry.type
class ParticipationTrend:
    date: str
    participants: int

@strawberry.type
class OrganizerStatistics:
    total_projects: int
    active_projects: int
    total_participants: int
    avg_participants: float
    status_distribution: List[ProjectStatusDistribution]
    category_distribution: List[CategoryDistribution]
    participation_trend: List[ParticipationTrend]
    completion_rate: float
    upcoming_projects: int