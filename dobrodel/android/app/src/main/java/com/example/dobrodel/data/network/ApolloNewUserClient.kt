package com.example.dobrodel.data.network

import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.exception.ApolloException
import com.example.CreateRegistrationMutation
import com.example.CreateUserReviewMutation
import com.example.DeleteRegistrationMutation
import com.example.GetUserAchievementsWithProgressQuery
import com.example.GetUserCertificatesQuery
import com.example.LoginMutation
import com.example.MeQuery
import com.example.RegisterMutation
import com.example.RegistrationsQuery
import com.example.RequestPasswordResetMutation
import com.example.ResetPasswordMutation
import com.example.UpdateAvatarUrlMutation
import com.example.UpdateEmailMutation
import com.example.UpdatePasswordMutation
import com.example.UserReviewsQuery
import com.example.UsersQuery
import com.example.VerifyRegistrationMutation
import com.example.VerifyResetCodeMutation
import com.example.dobrodel.data.mapper.toCertificate
import com.example.dobrodel.data.mapper.toDetailUser
import com.example.dobrodel.data.mapper.toRegistration
import com.example.dobrodel.data.mapper.toReview
import com.example.dobrodel.data.mapper.toSimpleUser
import com.example.dobrodel.data.mapper.toToken
import com.example.dobrodel.domain.model.AchievementWithProgress
import com.example.dobrodel.domain.model.Certificate
import com.example.dobrodel.domain.model.DetailUser
import com.example.dobrodel.domain.model.Registration
import com.example.dobrodel.domain.model.SimpleUser
import com.example.dobrodel.domain.model.Token
import com.example.dobrodel.domain.model.UserReview
import com.example.dobrodel.domain.network.NetworkException
import com.example.dobrodel.domain.network.NewUserClient
import com.example.type.RegistrationInput
import com.example.type.UserInput
import com.example.type.UserReviewInput
import java.io.IOException
import javax.inject.Inject

class ApolloNewUserClient @Inject constructor(
    private val apollo: ApolloClient // Apollo клиент для работы с GraphQL
) : NewUserClient {

    // region Users
    override suspend fun getUsers(): List<SimpleUser> {
        return apollo.query(UsersQuery())
            .execute()
            .data?.users?.map { it.toSimpleUser() }
            ?: emptyList() // Возвращает пустой список, если пользователи не найдены
    }

    override suspend fun updateAvatar(userId: Int, url: String): SimpleUser {
        return apollo.mutation(UpdateAvatarUrlMutation(userId, url))
            .execute()
            .data?.updateUser?.toSimpleUser()
            ?: throw NetworkException("Ошибка обновления аватара") // Исключение при ошибке обновления аватара
    }

    override suspend fun updateEmail(userId: Int, email: String): SimpleUser {
        return apollo.mutation(UpdateEmailMutation(userId, email))
            .execute()
            .data?.updateUser?.toSimpleUser()
            ?: throw NetworkException("Ошибка обновления почты") // Исключение при ошибке обновления почты
    }

    override suspend fun updatePassword(userId: Int, oldPassword: String, newPassword: String): SimpleUser {
        return apollo.mutation(UpdatePasswordMutation(userId, oldPassword, newPassword))
            .execute()
            .data?.updateUser?.toSimpleUser()
            ?: throw NetworkException("Ошибка обновления пароля") // Исключение при ошибке обновления пароля
    }

    override suspend fun getUserAchievementsWithProgress(userId: Int): List<AchievementWithProgress> {
        val response = apollo.query(GetUserAchievementsWithProgressQuery(userId)).execute()

        return response.data?.userAchievementsWithProgress?.map {
            AchievementWithProgress(
                id = it.achievement.id,
                name = it.achievement.name,
                description = it.achievement.description,
                imageUrl = it.achievement.imageUrl,
                type = it.achievement.type.rawValue,
                isAchieved = it.isAchieved,
                progress = it.progress,
                requiredCount = it.requiredCount,
                criteria = it.achievement.criteria.toString() // Критерии достижения
            )
        } ?: emptyList() // Возвращает пустой список, если достижения не найдены
    }

    override suspend fun getUserReviews(volunteerId: Int): List<UserReview> {
        return apollo.query(UserReviewsQuery(volunteerId))
            .execute()
            .data?.userReviews?.map { it.toReview() }
            ?: emptyList() // Возвращает пустой список, если отзывы не найдены
    }

    override suspend fun createUserReview(input: UserReviewInput): UserReview {
        return apollo.mutate(CreateUserReviewMutation(input))
            .execute()
            .data?.createUserReview?.toReview()
            ?: throw NetworkException("Failed to create user review") // Исключение при ошибке создания отзыва
    }

    override suspend fun registerUser(userInput: UserInput): SimpleUser {
        return apollo.mutate(RegisterMutation(userInput))
            .execute()
            .data?.register?.toSimpleUser()
            ?: throw NetworkException("Registration failed") // Исключение при ошибке регистрации
    }

    override suspend fun getCurrentUser(token: String): DetailUser {
        return apollo.query(MeQuery(token))
            .execute()
            .data?.me?.toDetailUser()
            ?: throw NetworkException("User not found") // Исключение при ошибке получения текущего пользователя
    }

    override suspend fun getUserCertificates(userId: Int): List<Certificate> {
        return apollo.query(GetUserCertificatesQuery(userId))
            .execute()
            .data?.myCertificates?.map { it.toCertificate() }
            ?: emptyList() // Возвращает пустой список, если сертификаты не найдены
    }

    override suspend fun requestPasswordReset(phone: String): Boolean {
        return try {
            val response = apollo.mutate(RequestPasswordResetMutation(phone)).execute()

            response.errors?.firstOrNull()?.let { error ->
                throw IOException(error.message) // Исключение при ошибке запроса сброса пароля
            }

            response.data?.requestPasswordReset ?: throw Exception("Пустой ответ от сервера") // Проверка на пустой ответ

        } catch (e: ApolloException) {
            throw IOException("Сетевая ошибка: ${e.message}") // Исключение при сетевой ошибке
        }
    }

    override suspend fun verifyResetCode(phone: String, code: String): Boolean {
        return try {
            val response = apollo.mutate(VerifyResetCodeMutation(phone, code)).execute()

            response.errors?.firstOrNull()?.let { error ->
                throw IOException(error.message) // Исключение при ошибке проверки кода
            }

            response.data?.verifyResetCode ?: throw Exception("Пустой ответ сервера") // Проверка на пустой ответ

        } catch (e: ApolloException) {
            throw IOException("Сетевая ошибка: ${e.message}") // Исключение при сетевой ошибке
        }
    }

    override suspend fun resetPassword(phone: String, code: String, newPassword: String): Boolean {
        return apollo.mutate(ResetPasswordMutation(phone, code, newPassword))
            .execute()
            .data?.resetPassword ?: false // Возвращает false, если сброс пароля не удался
    }
    // endregion

    // region Auth
    override suspend fun login(login: String, password: String): Token {
        return apollo.mutate(LoginMutation(login, password))
            .execute()
            .data?.login?.toToken()
            ?: throw NetworkException("Authentication failed") // Исключение при ошибке аутентификации
    }
    // endregion

    // region Registrations
    override suspend fun createRegistration(regInput: RegistrationInput): Int {
        return apollo.mutate(CreateRegistrationMutation(regInput))
            .execute()
            .data?.createRegistration?.id
            ?: throw NetworkException("Registration failed") // Исключение при ошибке создания регистрации
    }

    override suspend fun getRegistrations(userId: Int, limit: Int, offset: Int): List<Registration> {
        return apollo.query(RegistrationsQuery(userId, limit, offset))
            .execute()
            .data?.registrationsByUser?.map { it.toRegistration() }
            ?: emptyList() // Возвращает пустой список, если регистрации не найдены
    }

    override suspend fun verifyRegistration(code: String, projectId: Int): String {
        return apollo.mutate(VerifyRegistrationMutation(code, projectId))
            .execute()
            .data?.verifyRegistration?.toString()
            ?: throw NetworkException("Verification failed") // Исключение при ошибке верификации
    }

    override suspend fun deleteRegistration(userId: Int, projectId: Int): Boolean {
        return apollo.mutate(DeleteRegistrationMutation(userId, projectId))
            .execute()
            .data?.deleteRegistration ?: false // Возвращает false, если удаление регистрации не удалось
    }
    // endregion
}
