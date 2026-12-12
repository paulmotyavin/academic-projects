package com.example.dobrodel.domain.model

import java.time.LocalDateTime

// Модель пользователя с карточкой
data class CardUser(
    val id: Int, // Уникальный идентификатор пользователя
    val surname: String, // Фамилия пользователя
    val name: String, // Имя пользователя
    val phone: String, // Телефон пользователя
    val avatarUrl: String, // URL изображения аватара пользователя
    val email: String?, // Электронная почта пользователя (может быть null)
    val birthDate: String // Дата рождения пользователя
)

// Модель детальной информации о пользователе
data class DetailUser(
    val id: Int, // Уникальный идентификатор пользователя
    val name: String, // Имя пользователя
    val surname: String, // Фамилия пользователя
    val phone: String, // Телефон пользователя
    val email: String?, // Электронная почта пользователя (может быть null)
    val role: String, // Роль пользователя
    val birthDate: String, // Дата рождения пользователя
    val points: Int, // Количество очков пользователя
    val avatarUrl: String?, // URL изображения аватара пользователя (может быть null)
    val createdAt: Any // Дата создания пользователя
)

// Модель простой информации о пользователе
data class SimpleUser(
    val id: Int, // Уникальный идентификатор пользователя
    val surname: String, // Фамилия пользователя
    val name: String, // Имя пользователя
    val phone: String, // Телефон пользователя
    val email: String?, // Электронная почта пользователя (может быть null)
    val role: String // Роль пользователя
)

// Модель токена для аутентификации
data class Token(
    val token: String, // Токен
    val expires_at: Any // Дата истечения токена
)

// Модель отзыва пользователя
data class UserReview(
    val id: Int, // Уникальный идентификатор отзыва
    val organizer: CardUser, // Организатор, оставивший отзыв
    val volunteer: CardUser, // Волонтер, о котором оставлен отзыв
    val comment: String, // Комментарий к отзыву
    val rating: Int, // Оценка (например, от 1 до 5)
    val createdAt: LocalDateTime, // Дата создания отзыва
    val isVisible: Boolean // Видимость отзыва
)

// Модель достижения с прогрессом
data class AchievementWithProgress(
    val id: Int, // Уникальный идентификатор достижения
    val name: String, // Название достижения
    val description: String, // Описание достижения
    val imageUrl: String, // URL изображения достижения
    val type: String, // Тип достижения
    val isAchieved: Boolean, // Достигнуто ли достижение
    val progress: Int, // Текущий прогресс
    val requiredCount: Int?, // Необходимое количество для достижения (может быть null)
    val criteria: String // Критерии достижения
)

// Модель сертификата
data class Certificate(
    val id: Int, // Уникальный идентификатор сертификата
    val createdAt: LocalDateTime, // Дата создания сертификата
    val fileUrl: String, // URL файла сертификата
    val projectTitle: String, // Название проекта, к которому относится сертификат
    val projectDate: String, // Дата проекта
    val organizationName: String // Название организации, выдавшей сертификат
)