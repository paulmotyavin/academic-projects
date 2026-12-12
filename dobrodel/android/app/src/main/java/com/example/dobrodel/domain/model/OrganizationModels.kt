package com.example.dobrodel.domain.model

import java.time.LocalDateTime

// Модель для детальной информации об организации
data class DetailOrganization(
    val id: Int, // Уникальный идентификатор организации
    val name: String, // Название организации
    val description: String?, // Описание организации (может быть null)
    val contact_phone: String?, // Контактный телефон (может быть null)
    val contact_email: String, // Контактный email
    val documents: List<String>?, // Список документов (может быть null)
    val status: String, // Статус организации
    val created_by: Int, // Идентификатор пользователя, создавшего организацию
    val created_at: Any // Дата и время создания (тип Any для гибкости)
)

// Модель для простой информации об организации
data class SimpleOrganization(
    val id: Int, // Уникальный идентификатор организации
    val name: String, // Название организации
    val description: String, // Описание организации
    val contactPhone: String, // Контактный телефон
    val contactEmail: String, // Контактный email
    val createdAt: LocalDateTime? // Дата и время создания (может быть null)
)
