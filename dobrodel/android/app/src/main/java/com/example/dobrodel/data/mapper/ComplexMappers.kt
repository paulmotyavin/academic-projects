package com.example.dobrodel.data.mapper

import com.example.CategoriesQuery
import com.example.CreateProjectReviewMutation
import com.example.CreateUserReviewMutation
import com.example.DetailProjectQuery
import com.example.ProjectReviewsQuery
import com.example.RedeemRewardMutation
import com.example.RegistrationsQuery
import com.example.RewardsQuery
import com.example.TagsQuery
import com.example.UserReviewsQuery
import com.example.VolunteerProjectsQuery
import com.example.dobrodel.domain.model.CardUser
import com.example.dobrodel.domain.model.DetailProject
import com.example.dobrodel.domain.model.Location
import com.example.dobrodel.domain.model.MyProject
import com.example.dobrodel.domain.model.ParticipantsProject
import com.example.dobrodel.domain.model.PointTransaction
import com.example.dobrodel.domain.model.ProjectReview
import com.example.dobrodel.domain.model.Registration
import com.example.dobrodel.domain.model.Reward
import com.example.dobrodel.domain.model.SimpleOrganization
import com.example.dobrodel.domain.model.SimpleProject
import com.example.dobrodel.domain.model.SimpleRegistration
import com.example.dobrodel.domain.model.UserReview
import com.example.dobrodel.domain.model.VolunteerProject
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

// Расширения для преобразования данных из GraphQL запросов в доменные модели

// Преобразование VolunteerProject из GraphQL запроса в доменную модель VolunteerProject
fun VolunteerProjectsQuery.VolunteerProject.toVolunteerProject() = VolunteerProject(
    id = id,
    title = title,
    imageUrl = imageUrl,
    startDate = parseDate(startDate as String), // Парсинг даты начала
    endDate = parseDate(endDate as String), // Парсинг даты окончания
    category = CategoriesQuery.Category(
        category.id,
        category.name,
        ""
    ).toDomainCategory(), // Преобразование категории
    tags = tags.map {
        TagsQuery.Tag(it.id, it.name).toDomainTag() // Преобразование тегов
    },
    status = status.rawValue, // Статус проекта
    currentParticipants = currentParticipants, // Текущее количество участников
    maxParticipants = maxParticipants, // Максимальное количество участников
    minAge = minAge, // Минимальный возраст
    location = Location(
        id = 0, // ID местоположения
        address = location.address,
        geom = location.geom
    ),
    isFavorite = false // Избранный проект
)

// Преобразование DetailProject из GraphQL запроса в доменную модель DetailProject
fun DetailProjectQuery.Project.toDetailProject() = DetailProject(
    id = id,
    title = title,
    description = description,
    category = CategoriesQuery.Category(
        category.id,
        category.name,
        ""
    ).toDomainCategory(), // Преобразование категории
    tags = tags.map {
        TagsQuery.Tag(it.id, it.name).toDomainTag() // Преобразование тегов
    },
    location = Location(
        id = location.id,
        address = location.address,
        geom = location.geom
    ),
    startDate = parseDateZone(startDate as String), // Парсинг даты начала с учетом часового пояса
    endDate = parseDateZone(endDate as String), // Парсинг даты окончания с учетом часового пояса
    status = status.rawValue, // Статус проекта
    minAge = minAge, // Минимальный возраст
    maxParticipants = maxParticipants, // Максимальное количество участников
    imageUrl = imageUrl, // URL изображения проекта
    organization = SimpleOrganization(
        id = organization.id,
        name = organization.name,
        description = organization.description ?: "", // Описание организации
        contactPhone = organization.contactPhone ?: "", // Телефон для связи
        contactEmail = organization.contactEmail ?: "", // Email для связи
        createdAt = parseDate(organization.createdAt as String) // Дата создания организации
    ),
    organizer = CardUser(
        id = organizer.id,
        surname = organizer.surname,
        name = organizer.name,
        phone = organizer.phone,
        avatarUrl = organizer.avatarUrl ?: "", // URL аватара организатора
        email = organizer.email,
        birthDate = "" // Дата рождения организатора (пока не используется)
    ),
    registrations = registrations.map { reg ->
        SimpleRegistration(
            id = reg.id,
            projectId = ParticipantsProject(
                id = reg.projectId.id,
                status = reg.projectId.status.rawValue // Статус проекта участника
            ),
            user = CardUser(
                id = reg.userId.id,
                surname = reg.userId.surname,
                name = reg.userId.name,
                phone = "",
                avatarUrl = reg.userId.avatarUrl ?: "", // URL аватара пользователя
                email = "",
                birthDate = reg.userId.birthDate // Дата рождения пользователя
            ),
            status = reg.status.rawValue, // Статус регистрации
            code = reg.code, // Код регистрации
            registrationDate = parseDate(reg.registrationDate as String) // Дата регистрации
        )
    }
)

// Преобразование RegistrationsByUser из GraphQL запроса в доменную модель Registration
fun RegistrationsQuery.RegistrationsByUser.toRegistration() = Registration(
    id = id,
    status = status.rawValue, // Статус регистрации
    registrationDate = parseDate(registrationDate as String), // Дата регистрации
    code = code, // Код регистрации
    confirmedAt = (confirmedAt as? String)?.let { parseDate(it) }, // Дата подтверждения регистрации
    userId = userId.id, // ID пользователя
    project = MyProject(
        id = projectId.id,
        title = projectId.title,
        imageUrl = projectId.imageUrl,
        startDate = parseDate(projectId.startDate as String), // Парсинг даты начала проекта
        endDate = parseDate(projectId.endDate as String), // Парсинг даты окончания проекта
        status = projectId.status.rawValue, // Статус проекта
        category = CategoriesQuery.Category(
            projectId.categoryId.id,
            projectId.categoryId.name,
            ""
        ).toDomainCategory() // Преобразование категории проекта
    )
)

// Преобразование ProjectReview из GraphQL запроса в доменную модель ProjectReview
fun ProjectReviewsQuery.ProjectReview.toReview() = ProjectReview(
    id = id,
    user = CardUser(
        id = user.id,
        surname = user.surname,
        name = user.name,
        phone = "",
        avatarUrl = user.avatarUrl ?: "", // URL аватара пользователя
        email = "",
        birthDate = user.birthDate // Дата рождения пользователя
    ),
    rating = rating, // Рейтинг отзыва
    comment = comment, // Комментарий отзыва
    isVisible = isVisible, // Видимость отзыва
    createdAt = parseDate(createdAt as String), // Дата создания отзыва
    project = SimpleProject(
        id = project.id,
        title = project.title,
        description = project.description,
        imageUrl = project.imageUrl // URL изображения проекта
    )
)

// Преобразование CreateProjectReview из GraphQL запроса в доменную модель ProjectReview
fun CreateProjectReviewMutation.CreateProjectReview.toReview() = ProjectReview(
    id = id,
    user = CardUser(
        id = user.id,
        surname = user.surname,
        name = user.name,
        phone = "",
        avatarUrl = user.avatarUrl ?: "", // URL аватара пользователя
        email = "",
        birthDate = user.birthDate // Дата рождения пользователя
    ),
    rating = rating, // Рейтинг отзыва
    comment = comment, // Комментарий отзыва
    isVisible = isVisible, // Видимость отзыва
    createdAt = parseDate(createdAt as String), // Дата создания отзыва
    project = SimpleProject(
        id = project.id,
        title = project.title,
        description = project.description,
        imageUrl = project.imageUrl // URL изображения проекта
    )
)

// Преобразование UserReview из GraphQL запроса в доменную модель UserReview
fun UserReviewsQuery.UserReview.toReview() = UserReview(
    id = id,
    volunteer = CardUser(
        id = volunteer.id,
        surname = volunteer.surname,
        name = volunteer.name,
        phone = "",
        avatarUrl = volunteer.avatarUrl ?: "", // URL аватара волонтера
        email = "",
        birthDate = volunteer.birthDate // Дата рождения волонтера
    ),
    rating = rating, // Рейтинг отзыва
    comment = comment, // Комментарий отзыва
    isVisible = isVisible, // Видимость отзыва
    createdAt = parseDate(createdAt as String), // Дата создания отзыва
    organizer = CardUser(
        id = organizer.id,
        surname = organizer.surname,
        name = organizer.name,
        phone = "",
        avatarUrl = organizer.avatarUrl ?: "", // URL аватара организатора
        email = "",
        birthDate = organizer.birthDate // Дата рождения организатора
    )
)

// Преобразование CreateUserReview из GraphQL запроса в доменную модель UserReview
fun CreateUserReviewMutation.CreateUserReview.toReview() = UserReview(
    id = id,
    volunteer = CardUser(
        id = volunteer.id,
        surname = volunteer.surname,
        name = volunteer.name,
        phone = "",
        avatarUrl = volunteer.avatarUrl ?: "", // URL аватара волонтера
        email = "",
        birthDate = volunteer.birthDate // Дата рождения волонтера
    ),
    rating = rating, // Рейтинг отзыва
    comment = comment, // Комментарий отзыва
    isVisible = isVisible, // Видимость отзыва
    createdAt = parseDate(createdAt as String), // Дата создания отзыва
    organizer = CardUser(
        id = organizer.id,
        surname = organizer.surname,
        name = organizer.name,
        phone = "",
        avatarUrl = organizer.avatarUrl ?: "", // URL аватара организатора
        email = "",
        birthDate = organizer.birthDate // Дата рождения организатора
    )
)

// Преобразование Reward из GraphQL запроса в доменную модель Reward
fun RewardsQuery.Reward.toReward() = Reward(
    id = id,
    name = name,
    description = description,
    imageUrl = imageUrl,
    requiredPoints = requiredPoints, // Необходимое количество баллов
    isRedeemed = isRedeemed, // Статус выкупа
    count = count, // Количество доступных наград
    redeemedAt = LocalDateTime.now() // Дата выкупа
)

// Преобразование MyReward из GraphQL запроса в доменную модель Reward
fun RewardsQuery.MyReward.toMyReward() = Reward(
    id = id,
    name = name,
    description = description,
    imageUrl = imageUrl,
    requiredPoints = 0, // Не требуется баллов для уже выкупленной награды
    isRedeemed = true, // Награда выкуплена
    count = 0, // Количество выкупленных наград
    redeemedAt = redeemedAt?.let { parseDate(it as String) } // Дата выкупа
)

// Преобразование PointTransaction из GraphQL запроса в доменную модель PointTransaction
fun RewardsQuery.PointTransaction.toPointTransaction() = PointTransaction(
    id = id,
    amount = amount, // Сумма транзакции
    type = type.rawValue, // Тип транзакции
    description = description, // Описание транзакции
    createdAt = parseDate(createdAt as String) // Дата создания транзакции
)

// Преобразование RedeemReward из GraphQL запроса в доменную модель Reward
fun RedeemRewardMutation.RedeemReward.toReward() = Reward(
    id = id,
    name = "", // Имя награды (не используется)
    description = "", // Описание награды (не используется)
    imageUrl = "", // URL изображения награды (не используется)
    requiredPoints = 0, // Не требуется баллов для выкупа
    isRedeemed = isRedeemed, // Статус выкупа
    count = 0, // Количество наград (не используется)
    redeemedAt = LocalDateTime.now() // Дата выкупа
)

// Форматтер для парсинга дат с учетом часового пояса
val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

// Функция для парсинга даты с учетом часового пояса
internal fun parseDateZone(dateString: String) = ZonedDateTime.parse(dateString, formatter) // Парсинг даты
