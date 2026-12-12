package com.example.dobrodel.domain.network

import com.example.dobrodel.domain.model.Category
import com.example.dobrodel.domain.model.DetailOrganization
import com.example.dobrodel.domain.model.DetailProject
import com.example.dobrodel.domain.model.Location
import com.example.dobrodel.domain.model.OrganizerStatistics
import com.example.dobrodel.domain.model.PointTransaction
import com.example.dobrodel.domain.model.ProjectOrganizerResponse
import com.example.dobrodel.domain.model.ProjectReview
import com.example.dobrodel.domain.model.ProjectTag
import com.example.dobrodel.domain.model.Reward
import com.example.dobrodel.domain.model.SimpleOrganization
import com.example.dobrodel.domain.model.SimpleProject
import com.example.dobrodel.domain.model.Tag
import com.example.dobrodel.domain.model.VolunteerProject
import com.example.type.LocationInput
import com.example.type.OrganizationInput
import com.example.type.ProjectInput
import com.example.type.ProjectReviewInput
import com.example.type.ProjectTagInput
import com.example.type.UserFavoriteProjectInput

// Интерфейс для взаимодействия с сетевыми запросами контента
interface ContentClient {
    // Проекты
    suspend fun createProject(projectInput: ProjectInput): SimpleProject // Создание нового проекта
    suspend fun updateProject(projectId: Int, input: ProjectInput): SimpleProject // Обновление существующего проекта
    suspend fun createProjectTag(projectTagInput: ProjectTagInput): ProjectTag // Создание нового тега для проекта
    suspend fun deleteProjectTag(projectId: Int, tagId: Int): Boolean // Удаление тега из проекта
    suspend fun cancelProject(projectId: Int): Boolean // Отмена проекта
    suspend fun getRewards(userId: Int): List<Reward> // Получение списка наград для пользователя
    suspend fun getUserRewards(userId: Int): List<Reward> // Получение наград пользователя
    suspend fun getPointTransactions(userId: Int): List<PointTransaction> // Получение транзакций по очкам пользователя
    suspend fun redeemReward(userId: Int, rewardId: Int): Reward // Обмен награды пользователя
    suspend fun getStatistics(organizerId: Int): OrganizerStatistics // Получение статистики организатора
    suspend fun getProjectReviews(projectId: Int): List<ProjectReview> // Получение отзывов по проекту
    suspend fun createProjectReview(input: ProjectReviewInput): ProjectReview // Создание отзыва по проекту
    suspend fun createFavoriteProject(input: UserFavoriteProjectInput): Int // Добавление проекта в избранное
    suspend fun deleteFavoriteProject(projectId: Int, userId: Int): Boolean // Удаление проекта из избранного
    suspend fun getProjectsByOrganizer(organizerId: Int, limit: Int, offset: Int, statuses: List<String>): ProjectOrganizerResponse // Получение проектов организатора с пагинацией
    suspend fun getVolunteerProjects(limit: Int, offset: Int): List<VolunteerProject> // Получение проектов для волонтеров с пагинацией
    suspend fun getDetailProject(projectId: Int): DetailProject // Получение детальной информации о проекте
    suspend fun getFavoriteProjectStatus(userId: Int, projectId: Int): Boolean // Получение статуса избранного проекта для пользователя

    // Организации
    suspend fun registerOrganization(organizationInput: OrganizationInput): SimpleOrganization // Регистрация новой организации
    suspend fun getOrganizationDetails(userId: Int): DetailOrganization // Получение детальной информации об организации

    // Категории и теги
    suspend fun getCategories(): List<Category> // Получение списка категорий
    suspend fun getTags(): List<Tag> // Получение списка тегов

    // Локации
    suspend fun createLocation(locationInput: LocationInput): Location // Создание новой локации
}
