package com.example.dobrodel.domain.model

import java.time.LocalDateTime
import java.time.ZonedDateTime

// Модель категории проекта
data class Category(
    val id: Int, // Уникальный идентификатор категории
    val name: String, // Название категории
    val description: String // Описание категории
)

// Модель детальной информации о проекте
data class DetailProject(
    val id: Int, // Уникальный идентификатор проекта
    val title: String, // Название проекта
    val description: String, // Описание проекта
    val category: Category, // Категория проекта
    val tags: List<Tag>, // Список тегов проекта
    val location: Location, // Местоположение проекта
    val startDate: ZonedDateTime, // Дата начала проекта
    val endDate: ZonedDateTime, // Дата окончания проекта
    val minAge: Int, // Минимальный возраст участников
    val status: String, // Статус проекта
    val organizer: CardUser, // Организатор проекта
    val organization: SimpleOrganization, // Организация, связанная с проектом
    val maxParticipants: Int, // Максимальное количество участников
    val imageUrl: String, // URL изображения проекта
    val registrations: List<SimpleRegistration> // Список регистраций на проект
)

// Модель проекта для пользователя
data class MyProject(
    val id: Int, // Уникальный идентификатор проекта
    val title: String, // Название проекта
    val imageUrl: String, // URL изображения проекта
    val startDate: LocalDateTime, // Дата начала проекта
    val endDate: LocalDateTime, // Дата окончания проекта
    val status: String, // Статус проекта
    val category: Category // Категория проекта
)

// Модель организатора проекта
data class ProjectOrganizer(
    val id: Int, // Уникальный идентификатор
    val title: String, // Название проекта
    val imageUrl: String, // URL изображения проекта
    val startDate: LocalDateTime, // Дата начала проекта
    val endDate: LocalDateTime, // Дата окончания проекта
    val status: String, // Статус проекта
    val categoryName: String // Название категории
)

// Ответ с информацией об организаторах проектов
data class ProjectOrganizerResponse(
    val items: List<ProjectOrganizer>, // Список организаторов проектов
    val totalCount: Int // Общее количество организаторов
)

// Модель связи между проектом и тегом
data class ProjectTag(
    val projectId: Int, // Идентификатор проекта
    val tagId: Int // Идентификатор тега
)

// Модель простого проекта
data class SimpleProject(
    val id: Int, // Уникальный идентификатор проекта
    val title: String, // Название проекта
    val description: String, // Описание проекта
    val imageUrl: String // URL изображения проекта
)

// Модель участников проекта
data class ParticipantsProject(
    val id: Int, // Уникальный идентификатор участника
    val status: String // Статус участника
)

// Модель волонтерского проекта
data class VolunteerProject(
    val id: Int, // Уникальный идентификатор проекта
    val title: String, // Название проекта
    val imageUrl: String, // URL изображения проекта
    val startDate: LocalDateTime, // Дата начала проекта
    val endDate: LocalDateTime, // Дата окончания проекта
    val status: String, // Статус проекта
    val currentParticipants: Int, // Текущее количество участников
    val maxParticipants: Int, // Максимальное количество участников
    val minAge: Int, // Минимальный возраст участников
    val isFavorite: Boolean, // Является ли проект избранным
    val location: Location, // Местоположение проекта
    val category: Category, // Категория проекта
    val tags: List<Tag> // Список тегов проекта
)

// Модель тега
data class Tag(
    val id: Int, // Уникальный идентификатор тега
    val name: String // Название тега
)

// Модель местоположения
data class Location(
    val id: Int, // Уникальный идентификатор местоположения
    val address: String, // Адрес
    val geom: String // Геометрическая информация
)

// Модель отзыва о проекте
data class ProjectReview(
    val id: Int, // Уникальный идентификатор отзыва
    val user: CardUser, // Пользователь, оставивший отзыв
    val project: SimpleProject, // Проект, к которому относится отзыв
    val rating: Int, // Оценка проекта
    val comment: String, // Комментарий к отзыву
    val isVisible: Boolean, // Видимость отзыва
    val createdAt: LocalDateTime // Дата создания отзыва
)

// Модель награды
data class Reward(
    val id: Int, // Уникальный идентификатор награды
    val name: String, // Название награды
    val description: String, // Описание награды
    val imageUrl: String, // URL изображения награды
    val requiredPoints: Int, // Необходимое количество очков для получения награды
    val isRedeemed: Boolean = false, // Статус получения награды
    val count: Int, // Количество доступных наград
    val redeemedAt: LocalDateTime? = null // Дата получения награды (может быть null)
)

// Модель транзакции очков
data class PointTransaction(
    val id: Int, // Уникальный идентификатор транзакции
    val amount: Int, // Сумма транзакции
    val type: String, // Тип транзакции
    val description: String, // Описание транзакции
    val createdAt: LocalDateTime // Дата создания транзакции
)

// Модель статистики организатора
data class OrganizerStatistics(
    val totalProjects: Int, // Общее количество проектов
    val activeProjects: Int, // Количество активных проектов
    val avgParticipants: Float, // Среднее количество участников
    val statusDistribution: List<StatusDistribution>, // Распределение по статусам
    val categoryDistribution: List<CategoryDistribution>, // Распределение по категориям
    val participationTrend: List<ParticipationTrend> // Тренд участия
)

// Модель распределения по статусам
data class StatusDistribution(
    val status: String, // Статус
    val count: Int, // Количество проектов с данным статусом
    val percentage: Float // Процент от общего количества
)

// Модель распределения по категориям
data class CategoryDistribution(
    val categoryName: String, // Название категории
    val count: Int // Количество проектов в данной категории
)

// Модель тренда участия
data class ParticipationTrend(
    val date: String, // Дата
    val participants: Int // Количество участников в эту дату
)
