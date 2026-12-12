package com.example.dobrodel.domain.use_case

import com.example.dobrodel.domain.model.*
import com.example.dobrodel.domain.model.OrganizerStatistics
import com.example.dobrodel.domain.network.ContentClient
import com.example.type.*

// Класс для работы с проектами и организациями
class ContentUseCase(
    private val contentClient: ContentClient
) {
    // region Проекты
    suspend fun createProject(input: ProjectInput): SimpleProject =
        contentClient.createProject(input) // Создание нового проекта

    suspend fun updateProject(projectId: Int, input: ProjectInput): SimpleProject =
        contentClient.updateProject(projectId, input) // Обновление существующего проекта

    suspend fun createProjectTag(input: ProjectTagInput): ProjectTag =
        contentClient.createProjectTag(input) // Создание тега для проекта

    suspend fun deleteProjectTag(projectId: Int, tagId: Int) {
        contentClient.deleteProjectTag(projectId, tagId) // Удаление тега из проекта
    }

    suspend fun cancelProject(projectId: Int): Boolean =
        contentClient.cancelProject(projectId) // Отмена проекта

    suspend fun getProjectReviews(projectId: Int): List<ProjectReview> =
        contentClient.getProjectReviews(projectId) // Получение отзывов о проекте

    suspend fun createProjectReview(input: ProjectReviewInput): ProjectReview =
        contentClient.createProjectReview(input) // Создание отзыва о проекте

    suspend fun createFavoriteProject(userId: Int, projectId: Int) =
        contentClient.createFavoriteProject(UserFavoriteProjectInput(userId, projectId)) // Добавление проекта в избранное

    suspend fun deleteFavoriteProject(projectId: Int, userId: Int): Boolean =
        contentClient.deleteFavoriteProject(projectId, userId) // Удаление проекта из избранного

    suspend fun getProjectsByOrganizer(organizerId: Int, limit: Int, offset: Int, statuses: List<String>): ProjectOrganizerResponse =
        contentClient.getProjectsByOrganizer(organizerId, limit, offset, statuses) // Получение проектов организатора с пагинацией

    suspend fun getVolunteerProjects(limit: Int, offset: Int): List<VolunteerProject> =
        contentClient.getVolunteerProjects(limit, offset) // Получение проектов для волонтеров

    suspend fun getDetailProject(projectId: Int): DetailProject =
        contentClient.getDetailProject(projectId) // Получение детальной информации о проекте

    suspend fun getFavoriteProjectStatus(userId: Int, projectId: Int): Boolean =
        contentClient.getFavoriteProjectStatus(userId, projectId) // Проверка статуса проекта в избранном
    // endregion

    // region Организации
    suspend fun getOrganizationDetails(userId: Int): DetailOrganization =
        contentClient.getOrganizationDetails(userId) // Получение деталей организации

    suspend fun registerOrganization(input: OrganizationInput): SimpleOrganization =
        contentClient.registerOrganization(input) // Регистрация новой организации
    // endregion

    // region Категории и теги
    suspend fun getCategories(): List<Category> =
        contentClient.getCategories() // Получение списка категорий

    suspend fun getTags(): List<Tag> =
        contentClient.getTags() // Получение списка тегов
    // endregion

    // region Локации
    suspend fun createLocation(input: LocationInput): Location =
        contentClient.createLocation(input) // Создание новой локации
    // endregion

    suspend fun getRewards(userId: Int): List<Reward> =
        contentClient.getRewards(userId) // Получение списка наград для пользователя

    suspend fun getUserRewards(userId: Int): List<Reward> =
        contentClient.getUserRewards(userId) // Получение наград, полученных пользователем

    suspend fun getPointTransactions(userId: Int): List<PointTransaction> =
        contentClient.getPointTransactions(userId) // Получение транзакций по баллам пользователя

    suspend fun redeemReward(userId: Int, rewardId: Int): Reward =
        contentClient.redeemReward(userId, rewardId) // Обмен награды на баллы

    suspend fun getStatistics(organizerId: Int): OrganizerStatistics =
        contentClient.getStatistics(organizerId) // Получение статистики организатора
}