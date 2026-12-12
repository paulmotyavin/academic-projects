package com.example.dobrodel.domain.network

import com.example.dobrodel.domain.model.AchievementWithProgress
import com.example.dobrodel.domain.model.Certificate
import com.example.dobrodel.domain.model.DetailUser
import com.example.dobrodel.domain.model.Registration
import com.example.dobrodel.domain.model.SimpleUser
import com.example.dobrodel.domain.model.Token
import com.example.dobrodel.domain.model.UserReview
import com.example.type.RegistrationInput
import com.example.type.UserInput
import com.example.type.UserReviewInput

// Интерфейс для взаимодействия с пользователями и их данными
interface NewUserClient {
    // Пользователи
    suspend fun getUsers(): List<SimpleUser> // Получение списка пользователей
    suspend fun registerUser(userInput: UserInput): SimpleUser // Регистрация нового пользователя
    suspend fun login(login: String, password: String): Token // Вход пользователя с использованием логина и пароля
    suspend fun getCurrentUser(token: String): DetailUser // Получение информации о текущем пользователе по токену
    suspend fun getUserCertificates(userId: Int): List<Certificate> // Получение сертификатов пользователя
    suspend fun requestPasswordReset(phone: String): Boolean // Запрос на сброс пароля по номеру телефона
    suspend fun verifyResetCode(phone: String, code: String): Boolean // Проверка кода сброса пароля
    suspend fun resetPassword(phone: String, code: String, newPassword: String): Boolean // Сброс пароля пользователя

    // Регистрации на проекты
    suspend fun createRegistration(regInput: RegistrationInput): Int // Создание регистрации на проект
    suspend fun getRegistrations(userId: Int, limit: Int, offset: Int): List<Registration> // Получение регистраций пользователя с пагинацией
    suspend fun verifyRegistration(code: String, projectId: Int): String // Проверка регистрации на проект
    suspend fun deleteRegistration(userId: Int, projectId: Int): Boolean // Удаление регистрации пользователя на проект
    suspend fun updateAvatar(userId: Int, url: String): SimpleUser // Обновление аватара пользователя
    suspend fun updateEmail(userId: Int, email: String): SimpleUser // Обновление электронной почты пользователя
    suspend fun updatePassword(userId: Int, oldPassword: String, newPassword: String): SimpleUser // Обновление пароля пользователя
    suspend fun getUserAchievementsWithProgress(userId: Int): List<AchievementWithProgress> // Получение достижений пользователя с прогрессом

    suspend fun getUserReviews(volunteerId: Int): List<UserReview> // Получение отзывов о пользователе-волонтере
    suspend fun createUserReview(input: UserReviewInput): UserReview // Создание отзыва о пользователе
}
