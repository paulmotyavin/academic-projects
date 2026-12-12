package com.example.dobrodel.domain.use_case

import com.example.dobrodel.domain.model.*
import com.example.dobrodel.domain.network.NewUserClient
import com.example.type.*

// Класс для работы с пользователями и их данными
class NewUserUseCase(
    private val userClient: NewUserClient // Клиент для взаимодействия с API пользователей
) {
    // region Пользователи
    suspend fun getUsers(): List<SimpleUser> =
        userClient.getUsers() // Получение списка пользователей

    suspend fun registerUser(input: UserInput): SimpleUser =
        userClient.registerUser(input) // Регистрация нового пользователя

    suspend fun getCurrentUser(token: String): DetailUser =
        userClient.getCurrentUser(token) // Получение информации о текущем пользователе по токену

    suspend fun updateAvatar(userId: Int, url: String): SimpleUser =
        userClient.updateAvatar(userId, url) // Обновление аватара пользователя

    suspend fun updateEmail(userId: Int, email: String): SimpleUser =
        userClient.updateEmail(userId, email) // Обновление электронной почты пользователя

    suspend fun updatePassword(userId: Int, oldPassword: String, newPassword: String): SimpleUser =
        userClient.updatePassword(userId, oldPassword, newPassword) // Обновление пароля пользователя

    suspend fun getUserCertificates(userId: Int): List<Certificate> =
        userClient.getUserCertificates(userId) // Получение сертификатов пользователя

    suspend fun requestPasswordReset(phone: String): Boolean =
        userClient.requestPasswordReset(phone) // Запрос на сброс пароля по номеру телефона

    suspend fun verifyResetCode(phone: String, code: String): Boolean =
        userClient.verifyResetCode(phone, code) // Проверка кода сброса пароля

    suspend fun resetPassword(phone: String, code: String, newPassword: String): Boolean =
        userClient.resetPassword(phone, code, newPassword) // Сброс пароля пользователя

    // endregion

    // region Аутентификация
    suspend fun login(login: String, password: String): Token =
        userClient.login(login, password) // Вход пользователя с использованием логина и пароля

    // endregion

    // region Регистрации
    suspend fun createRegistration(input: RegistrationInput): Int =
        userClient.createRegistration(input) // Создание регистрации на проект

    suspend fun verifyRegistration(code: String, projectId: Int): String {
        val result = userClient.verifyRegistration(code, projectId) // Проверка регистрации на проект
        return when {
            result.contains("уже подтверждена") -> throw Exception(result) // Обработка ошибки: регистрация уже подтверждена
            result.contains("не найден") -> throw Exception(result) // Обработка ошибки: регистрация не найдена
            result.contains("подтверждена") -> result // Возврат успешного результата
            else -> throw Exception("Неизвестная ошибка") // Обработка неизвестной ошибки
        }
    }

    suspend fun getRegistrations(userId: Int, limit: Int, offset: Int): List<Registration> =
        userClient.getRegistrations(userId, limit, offset) // Получение регистраций пользователя с пагинацией

    suspend fun deleteRegistration(userId: Int, projectId: Int): Boolean =
        userClient.deleteRegistration(userId, projectId) // Удаление регистрации пользователя на проект
    // endregion

    suspend fun getUserReviews(volunteerId: Int): List<UserReview> =
        userClient.getUserReviews(volunteerId) // Получение отзывов о пользователе-волонтере

    suspend fun createUserReview(input: UserReviewInput): UserReview =
        userClient.createUserReview(input) // Создание отзыва о пользователе

    suspend fun getUserAchievementsWithProgress(userId: Int): List<AchievementWithProgress> =
        userClient.getUserAchievementsWithProgress(userId) // Получение достижений пользователя с прогрессом
}
