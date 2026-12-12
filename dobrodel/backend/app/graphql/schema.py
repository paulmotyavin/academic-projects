import strawberry
from app.graphql.mutations.users_mutations import Mutation as UserMutation
from app.graphql.queries.users_queries import Query as UserQuery
from app.graphql.mutations.organization_mutations import Mutation as OrganizationMutation
from app.graphql.queries.organization_queries import Query as OrganizationQuery
from app.graphql.mutations.category_mutations import Mutation as CategoryMutation
from app.graphql.queries.category_queries import Query as CategoryQuery
from app.graphql.mutations.tag_mutations import Mutation as TagMutation
from app.graphql.queries.tag_queries import Query as TagQuery
from app.graphql.mutations.location_mutations import Mutation as LocationMutation
from app.graphql.queries.location_queries import Query as LocationQuery
from app.graphql.mutations.project_mutations import Mutation as ProjectMutation
from app.graphql.queries.project_queries import Query as ProjectQuery
from app.graphql.mutations.review_mutations import Mutation as ReviewMutation
from app.graphql.queries.review_queries import Query as ReviewQuery
from app.graphql.mutations.project_tag_mutations import Mutation as ProjectTagMutation
from app.graphql.queries.project_tag_queries import Query as ProjectTagQuery
from app.graphql.mutations.user_favorite_project_mutations import Mutation as UserFavoriteProjectMutation
from app.graphql.queries.user_favorite_project_queries import Query as UserFavoriteProjectQuery
from app.graphql.mutations.registration_mutations import Mutation as RegistrationMutation
from app.graphql.queries.registration_queries import Query as RegistrationQuery
from app.graphql.mutations.achievement_mutations import Mutation as AchievementMutation
from app.graphql.queries.achievement_queries import Query as AchievementQuery
from app.graphql.mutations.user_achievement_mutations import Mutation as UserAchievementMutation
from app.graphql.queries.user_achievement_queries import Query as UserAchievementQuery
from app.graphql.mutations.reward_mutations import Mutation as RewardMutation
from app.graphql.queries.reward_queries import Query as RewardQuery
from app.graphql.mutations.user_reward_mutations import Mutation as UserRewardMutation
from app.graphql.queries.user_reward_queries import Query as UserRewardQuery
from app.graphql.mutations.point_transaction_mutations import Mutation as PointTransactionMutation
from app.graphql.queries.point_transaction_queries import Query as PointTransactionQuery
from app.graphql.mutations.tickets_mutations import Mutation as TicketsMutation
from app.graphql.queries.tickets_queries import Query as TicketsQuery


@strawberry.type
class Query(UserQuery, OrganizationQuery, CategoryQuery, TagQuery, LocationQuery, ProjectQuery, ReviewQuery,
            ProjectTagQuery, UserFavoriteProjectQuery, RegistrationQuery, AchievementQuery,
            UserAchievementQuery, RewardQuery, UserRewardQuery, PointTransactionQuery, TicketsQuery):
    pass


@strawberry.type
class Mutation(UserMutation, OrganizationMutation, CategoryMutation, TagMutation, LocationMutation, ProjectMutation,
               ReviewMutation, ProjectTagMutation, UserFavoriteProjectMutation,
               RegistrationMutation, AchievementMutation, UserAchievementMutation, RewardMutation, UserRewardMutation,
               PointTransactionMutation, TicketsMutation):
    pass

# Создание схемы GraphQL с определенными запросами и мутациями
schema = strawberry.Schema(query=Query, mutation=Mutation)
