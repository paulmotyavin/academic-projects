package com.example.dobrodel.domain.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

// Менеджер для отслеживания состояния сети
@Singleton
class NetworkManager @Inject constructor(
    @ApplicationContext private val context: Context // Контекст приложения
) {
    // Получение сервиса ConnectivityManager для управления сетевыми подключениями
    private var connectivityManager: ConnectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    // Состояние сети, хранится как MutableStateFlow
    private val _networkState = MutableStateFlow(false)
    val networkState: StateFlow<Boolean> = _networkState.asStateFlow() // Публичное состояние сети

    // Проверка текущего состояния подключения
    fun isConnected() = _networkState.value

    // Поток для отслеживания статуса сети
    val networkStatus: Flow<Boolean> = callbackFlow {
        // Коллбэк для отслеживания изменений состояния сети
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true) // Отправка значения true при наличии подключения
                _networkState.value = true // Обновление состояния сети
            }

            override fun onLost(network: Network) {
                trySend(false) // Отправка значения false при потере подключения
                _networkState.value = false // Обновление состояния сети
            }

            override fun onUnavailable() {
                trySend(false) // Отправка значения false при недоступности сети
                _networkState.value = false // Обновление состояния сети
            }
        }

        // Создание запроса для отслеживания сетевых возможностей
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        // Регистрация коллбэка для отслеживания состояния сети
        connectivityManager.registerNetworkCallback(request, callback)

        // Ожидание закрытия потока
        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback) // Отмена регистрации коллбэка
        }
    }.distinctUntilChanged() // Удаление дублирующихся значений
}
