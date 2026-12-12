package com.example.quasar

import java.security.MessageDigest

// Класс для хэширования данных
class Hasher {
    // Метод возвращает хэшированное значение
    fun hash(input : String): String {
        val bytes = input.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}