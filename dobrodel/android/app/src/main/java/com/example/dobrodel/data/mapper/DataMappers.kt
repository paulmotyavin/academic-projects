package com.example.dobrodel.data.mapper

import com.example.*
import com.example.dobrodel.domain.model.*
import com.example.type.OrganizationStatus
import com.example.type.UserRole
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val isoFormatter = DateTimeFormatter.ISO_DATE_TIME

// Преобразования для различных сущностей из GraphQL запросов в доменные модели

// Common
fun CategoriesQuery.Category.toDomainCategory() = Category(
    id = id,
    name = name,
    description = description // Описание категории
)

fun TagsQuery.Tag.toDomainTag() = Tag(
    id = id,
    name = name // Название тега
)

fun LocationMutation.CreateLocation.toDomainLocation() = Location(
    id = id,
    address = address,
    geom = geom // Геометрические данные местоположения
)

// Organization
fun RegOrganizationMutation.CreateOrganization.toSimpleOrganization() = SimpleOrganization(
    id = id,
    name = name,
    description = "", // Описание (пока не используется)
    contactPhone = "", // Телефон (пока не используется)
    contactEmail = "", // Email (пока не используется)
    createdAt = null // Дата создания (пока не используется)
)

fun OrganizationQuery.OrganizationByUser.toDetailOrganization() = DetailOrganization(
    id = id,
    name = name,
    description = description,
    contact_phone = contactPhone, // Телефон контакта
    contact_email = contactEmail, // Email контакта
    documents = documents, // Документы организации
    status = parseOrganizationStatus(status.name), // Статус организации
    created_by = createdBy.id, // ID создателя
    created_at = createdAt // Дата создания
)

// Project
fun ProjectMutation.CreateProject.toSimpleProject() = SimpleProject(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl // URL изображения проекта
)

fun UpdateProjectMutation.UpdateProject.toSimpleProject() = SimpleProject(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl // URL изображения проекта
)

fun ProjectTagMutation.CreateProjectTag.toProjectTag() = ProjectTag(
    projectId = projectId.id, // ID проекта
    tagId = tagId.id // ID тега
)

fun ProjectsByOrganizerQuery.Item.toProjectOrganizer() = ProjectOrganizer(
    id = id,
    title = title,
    imageUrl = imageUrl,
    startDate = parseDate(startDate as String), // Парсинг даты начала проекта
    endDate = parseDate(endDate as String), // Парсинг даты окончания проекта
    status = status.rawValue, // Статус проекта
    categoryName = categoryId.name // Название категории проекта
)

// User
fun UsersQuery.User.toSimpleUser() = SimpleUser(
    id = id,
    surname = surname,
    name = name,
    phone = phone,
    email = email,
    role = parseUserRole(role.name) // Роль пользователя
)

fun RegisterMutation.Register.toSimpleUser() = SimpleUser(
    id = id,
    surname = surname,
    name = name,
    phone = phone,
    email = email ?: "", // Email (если есть)
    role = parseUserRole(role.name) // Роль пользователя
)

fun LoginMutation.Login.toToken() = Token(
    token = token, // Токен доступа
    expires_at = expiresAt // Дата истечения токена
)

fun MeQuery.Me.toDetailUser() = DetailUser(
    id = id,
    surname = surname,
    name = name,
    phone = phone,
    email = email,
    role = parseUserRole(role.name), // Роль пользователя
    birthDate = birthDate,
    points = points,
    avatarUrl = avatarUrl ?: "", // URL аватара (если есть)
    createdAt = createdAt // Дата создания пользователя
)

fun UpdateEmailMutation.UpdateUser.toSimpleUser() = SimpleUser(
    id = id,
    email = email,
    surname = "", // Фамилия (пока не используется)
    name = "", // Имя (пока не используется)
    phone = "", // Телефон (пока не используется)
    role = "" // Роль (пока не используется)
)

fun UpdateAvatarUrlMutation.UpdateUser.toSimpleUser() = SimpleUser(
    id = id,
    email = "", // Email (пока не используется)
    surname = "", // Фамилия (пока не используется)
    name = "", // Имя (пока не используется)
    phone = "", // Телефон (пока не используется)
    role = "" // Роль (пока не используется)
)

fun UpdatePasswordMutation.UpdateUser.toSimpleUser() = SimpleUser(
    id = id,
    email = "", // Email (пока не используется)
    surname = "", // Фамилия (пока не используется)
    name = "", // Имя (пока не используется)
    phone = "", // Телефон (пока не используется)
    role = "" // Роль (пока не используется)
)

fun OrganizerStatisticsQuery.OrganizerStatistics.toModel() = OrganizerStatistics(
    totalProjects = totalProjects, // Общее количество проектов
    activeProjects = activeProjects, // Количество активных проектов
    avgParticipants = avgParticipants.toFloat(), // Среднее количество участников
    statusDistribution = statusDistribution.map { it.toStatusDistribution() }, // Распределение статусов
    categoryDistribution = categoryDistribution.map { it.toCategoryDistribution() }, // Распределение категорий
    participationTrend = participationTrend.map { it.toParticipationTrend() } // Тренды участия
)

private fun OrganizerStatisticsQuery.StatusDistribution.toStatusDistribution() = StatusDistribution(
    status = status, // Статус
    count = count, // Количество
    percentage = percentage.toFloat() // Процент
)

private fun OrganizerStatisticsQuery.CategoryDistribution.toCategoryDistribution() = CategoryDistribution(
    categoryName = categoryName, // Название категории
    count = count // Количество
)

private fun OrganizerStatisticsQuery.ParticipationTrend.toParticipationTrend() = ParticipationTrend(
    date = date, // Дата
    participants = participants // Количество участников
)

fun GetUserCertificatesQuery.MyCertificate.toCertificate() = Certificate(
    id = id,
    createdAt = parseDate(createdAt as String), // Дата создания сертификата
    fileUrl = fileUrl, // URL файла сертификата
    projectTitle = project.title, // Название проекта
    projectDate = project.startDate as String, // Дата начала проекта
    organizationName = project.organization.name // Название организации
)

// Helpers
internal fun parseUserRole(role: String) = UserRole.valueOf(role).name // Парсинг роли пользователя
internal fun parseOrganizationStatus(status: String) = OrganizationStatus.valueOf(status).name // Парсинг статуса организации
internal fun parseDate(dateString: String) = LocalDateTime.parse(dateString, isoFormatter) // Парсинг даты
internal fun parseDateOrNull(dateString: String?) = dateString?.let { parseDate(it) } // Парсинг даты или null
