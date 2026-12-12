package com.example.dobrodel.data.di

import android.app.Application
import com.example.dobrodel.BuildConfig
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.HiltAndroidApp

// Аннотация для интеграции Hilt в приложение
@HiltAndroidApp
class DobrodelApp : Application() {
    // Метод, вызываемый при создании приложения
    override fun onCreate() {
        super.onCreate()

        // Установка API-ключа для Yandex MapKit
        if (BuildConfig.MAPKIT_API_KEY.isNotBlank()) {
            MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY)
            MapKitFactory.initialize(this)
        }

    }
}
