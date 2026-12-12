package com.example.dobrodel.data.di

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.network.okHttpClient
import com.example.dobrodel.data.network.ApolloContentClient
import com.example.dobrodel.data.network.ApolloNewUserClient
import com.example.dobrodel.data.network.FileUploadService
import com.example.dobrodel.domain.network.ContentClient
import com.example.dobrodel.domain.network.NetworkManager
import com.example.dobrodel.domain.network.NewUserClient
import com.example.dobrodel.domain.use_case.ContentUseCase
import com.example.dobrodel.domain.use_case.NewUserUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Провайдер для создания экземпляра OkHttpClient с логированием
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // Уровень логирования - тело запроса/ответа
            })
            .build()
    }

    // Провайдер для создания экземпляра ApolloClient с заданным URL сервера
    @Provides
    @Singleton
    fun provideApolloClient(
        okHttpClient: OkHttpClient,
        @ApplicationContext context: Context
    ): ApolloClient {
        val serverUrl = NetworkConfig.serverUrl // Получение URL сервера из конфигурации

        return ApolloClient.Builder()
            .serverUrl(serverUrl)
            .okHttpClient(okHttpClient)
            .build()
    }

    // Провайдер для создания защищенных SharedPreferences с использованием шифрования
    @Provides
    @Singleton
    fun provideSecureSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "AUTH_PREFS", // Имя файла SharedPreferences
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences("AUTH_PREFS", Context.MODE_PRIVATE) // Резервный вариант без шифрования
        }
    }

    // Провайдер для создания NewUserClient
    @Provides
    @Singleton
    fun provideNewUserClient(apolloClient: ApolloClient): NewUserClient {
        return ApolloNewUserClient(apolloClient) // Использование ApolloNewUserClient
    }

    // Провайдер для создания ContentClient
    @Provides
    @Singleton
    fun provideContentClient(apolloClient: ApolloClient): ContentClient {
        return ApolloContentClient(apolloClient) // Использование ApolloContentClient
    }

    // Провайдер для создания NewUserUseCase
    @Provides
    @Singleton
    fun provideNewUserUseCase(newUserClient: NewUserClient): NewUserUseCase {
        return NewUserUseCase(newUserClient) // Использование NewUserClient
    }

    // Провайдер для создания ContentUseCase
    @Provides
    @Singleton
    fun provideContentUseCase(contentClient: ContentClient): ContentUseCase {
        return ContentUseCase(contentClient) // Использование ContentClient
    }

    // Провайдер для создания FileUploadService
    @Provides
    fun provideFileUploadService(okHttpClient: OkHttpClient): FileUploadService {
        return FileUploadService(okHttpClient) // Использование OkHttpClient для загрузки файлов
    }

    // Провайдер для создания NetworkManager
    @Provides
    @Singleton
    fun provideNetworkManager(@ApplicationContext context: Context): NetworkManager {
        return NetworkManager(context) // Создание NetworkManager с контекстом приложения
    }
}
