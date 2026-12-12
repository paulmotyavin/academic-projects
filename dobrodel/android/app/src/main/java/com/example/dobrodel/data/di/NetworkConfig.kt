package com.example.dobrodel.data.di

import com.example.dobrodel.BuildConfig

// Объект для хранения конфигурации сети
object NetworkConfig {
    // URL сервера для GraphQL API
    val serverUrl: String
        get() = "${BuildConfig.API_URL.trimEnd('/')}/graphql"

    // URL для загрузки файлов
    val uploadUrl: String
        get() = "${BuildConfig.API_URL.trimEnd('/')}/upload"
}