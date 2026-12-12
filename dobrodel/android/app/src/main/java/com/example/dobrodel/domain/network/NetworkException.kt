package com.example.dobrodel.domain.network

// Класс исключения для обработки сетевых ошибок
class NetworkException(
    message: String? = null, // Сообщение об ошибке (может быть null)
    cause: Throwable? = null // Причина ошибки (может быть null)
) : Exception(message, cause) // Наследуемся от стандартного класса Exception
