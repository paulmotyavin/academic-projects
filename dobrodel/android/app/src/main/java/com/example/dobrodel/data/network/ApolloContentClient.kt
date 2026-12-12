package com.example.dobrodel.data.network

import com.apollographql.apollo3.ApolloClient
import com.example.*
import com.example.dobrodel.data.mapper.*
import com.example.dobrodel.domain.model.*
import com.example.dobrodel.domain.model.OrganizerStatistics
import com.example.dobrodel.domain.network.ContentClient
import com.example.dobrodel.domain.network.NetworkException
import com.example.type.*
import javax.inject.Inject

class ApolloContentClient @Inject constructor(
    private val apollo: ApolloClient // Apollo клиент для работы с GraphQL
) : ContentClient {

    // region Projects
    override suspend fun createProject(projectInput: ProjectInput): SimpleProject {
        return apollo.mutate(ProjectMutation(projectInput))
            .execute()
            .data?.createProject?.toSimpleProject()
            ?: throw NetworkException("Failed to create project") // Исключение при ошибке создания проекта
    }

    override suspend fun updateProject(projectId: Int, input: ProjectInput): SimpleProject {
        return apollo.mutate(UpdateProjectMutation(projectId, input))
            .execute()
            .data?.updateProject?.toSimpleProject()
            ?: throw NetworkException("Failed to update project") // Исключение при ошибке обновления проекта
    }

    override suspend fun createProjectTag(projectTagInput: ProjectTagInput): ProjectTag {
        return apollo.mutate(ProjectTagMutation(projectTagInput))
            .execute()
            .data?.createProjectTag?.toProjectTag()
            ?: throw NetworkException("Failed to create project tag") // Исключение при ошибке создания тега проекта
    }

    override suspend fun deleteProjectTag(projectId: Int, tagId: Int): Boolean {
        return apollo.mutate(DeleteProjectTagMutation(projectId, tagId))
            .execute()
            .data?.deleteProjectTag ?: false // Возвращает false, если тег не был удален
    }

    override suspend fun cancelProject(projectId: Int): Boolean {
        return apollo.mutate(CancelProjectMutation(projectId))
            .execute()
            .data?.cancelProject ?: false // Возвращает false, если проект не был отменен
    }

    override suspend fun getRewards(userId: Int): List<Reward> {
        return apollo.query(RewardsQuery(userId))
            .execute()
            .data?.rewards?.map { it.toReward() }
            ?: emptyList() // Возвращает пустой список, если награды не найдены
    }

    override suspend fun getUserRewards(userId: Int): List<Reward> {
        return apollo.query(RewardsQuery(userId))
            .execute()
            .data?.myRewards?.map { it.toMyReward() }
            ?: emptyList() // Возвращает пустой список, если пользовательские награды не найдены
    }

    override suspend fun getPointTransactions(userId: Int): List<PointTransaction> {
        return apollo.query(RewardsQuery(userId))
            .execute()
            .data?.pointTransactions?.map { it.toPointTransaction() }
            ?: emptyList() // Возвращает пустой список, если транзакции не найдены
    }

    override suspend fun redeemReward(userId: Int, rewardId: Int): Reward {
        return apollo.mutate(RedeemRewardMutation(userId, rewardId))
            .execute()
            .data?.redeemReward?.toReward()
            ?: throw NetworkException("Failed to redeem reward") // Исключение при ошибке выкупа награды
    }

    override suspend fun getStatistics(organizerId: Int): OrganizerStatistics {
        return apollo.query(OrganizerStatisticsQuery(organizerId))
            .execute()
            .data?.organizerStatistics?.toModel()
            ?: throw NetworkException("Failed to create project tag") // Исключение при ошибке получения статистики
    }

    override suspend fun getProjectReviews(projectId: Int): List<ProjectReview> {
        return apollo.query(ProjectReviewsQuery(projectId))
            .execute()
            .data?.projectReviews?.map { it.toReview() }
            ?: emptyList() // Возвращает пустой список, если отзывы не найдены
    }

    override suspend fun createProjectReview(input: ProjectReviewInput): ProjectReview {
        return apollo.mutate(CreateProjectReviewMutation(input))
            .execute()
            .data?.createProjectReview?.toReview()
            ?: throw NetworkException("Failed to create project review") // Исключение при ошибке создания отзыва
    }

    override suspend fun createFavoriteProject(input: UserFavoriteProjectInput): Int {
        return apollo.mutate(CreateFavoriteProjectMutation(input))
            .execute()
            .data?.createFavoriteProject?.projectId?.id
            ?: throw NetworkException("Failed to add favorite") // Исключение при ошибке добавления в избранное
    }

    override suspend fun deleteFavoriteProject(projectId: Int, userId: Int): Boolean {
        return apollo.mutate(DeleteFavoriteProjectMutation(projectId, userId))
            .execute()
            .data?.deleteFavoriteProject ?: false // Возвращает false, если проект не был удален из избранного
    }

    override suspend fun getProjectsByOrganizer(organizerId: Int, limit: Int, offset: Int, statuses: List<String>): ProjectOrganizerResponse {
        val response = apollo.query(ProjectsByOrganizerQuery(organizerId, limit, offset, statuses))
            .execute()

        return response.data?.projectsByOrganizer?.let { projects ->
            ProjectOrganizerResponse(
                items = projects.items.map { it.toProjectOrganizer() },
                totalCount = projects.totalCount // Общее количество проектов организатора
            )
        } ?: ProjectOrganizerResponse(emptyList(), 0) // Возвращает пустой ответ, если проекты не найдены
    }

    override suspend fun getVolunteerProjects(limit: Int, offset: Int): List<VolunteerProject> {
        return apollo.query(VolunteerProjectsQuery(limit, offset))
            .execute()
            .data?.volunteerProjects?.map { it.toVolunteerProject() }
            ?: emptyList() // Возвращает пустой список, если волонтерские проекты не найдены
    }

    override suspend fun getDetailProject(projectId: Int): DetailProject {
        return apollo.query(DetailProjectQuery(projectId))
            .execute()
            .data?.project?.toDetailProject()
            ?: throw NetworkException("Project not found") // Исключение при ошибке получения деталей проекта
    }

    override suspend fun getFavoriteProjectStatus(userId: Int, projectId: Int): Boolean {
        return apollo.query(GetFavoriteProjectQuery(userId, projectId))
            .execute()
            .data?.favoriteProject ?: false // Возвращает статус избранного проекта
    }
    // endregion

    // region Organizations
    override suspend fun registerOrganization(organizationInput: OrganizationInput): SimpleOrganization {
        return apollo.mutate(RegOrganizationMutation(organizationInput))
            .execute()
            .data?.createOrganization?.toSimpleOrganization()
            ?: throw NetworkException("Organization registration failed") // Исключение при ошибке регистрации организации
    }

    override suspend fun getOrganizationDetails(userId: Int): DetailOrganization {
        return apollo.query(OrganizationQuery(userId))
            .execute()
            .data?.organizationByUser?.toDetailOrganization()
            ?: throw NetworkException("Organization not found") // Исключение при ошибке получения деталей организации
    }
    // endregion

    // region Categories & Tags
    override suspend fun getCategories(): List<Category> {
        return apollo.query(CategoriesQuery())
            .execute()
            .data?.categories?.map { it.toDomainCategory() }
            ?: emptyList() // Возвращает пустой список, если категории не найдены
    }

    override suspend fun getTags(): List<Tag> {
        return apollo.query(TagsQuery())
            .execute()
            .data?.tags?.map { it.toDomainTag() }
            ?: emptyList() // Возвращает пустой список, если теги не найдены
    }
    // endregion

    // region Locations
    override suspend fun createLocation(locationInput: LocationInput): Location {
        return apollo.mutate(LocationMutation(locationInput))
            .execute()
            .data?.createLocation?.toDomainLocation()
            ?: throw NetworkException("Location creation failed") // Исключение при ошибке создания местоположения
    }
    // endregion
}
