package com.example.dobrodel.domain.model

import java.time.LocalDateTime

// Модель регистрации на проект
data class Registration(
    val id: Int, // Уникальный идентификатор регистрации
    val status: String, // Статус регистрации
    val registrationDate: LocalDateTime, // Дата регистрации
    val code: String, // Код регистрации
    val confirmedAt: LocalDateTime?, // Дата подтверждения (может быть null)
    val userId: Int, // Идентификатор пользователя, зарегистрировавшегося на проект
    val project: MyProject // Проект, на который зарегистрирован пользователь
)

// Модель простой регистрации на проект
data class SimpleRegistration(
    val id: Int, // Уникальный идентификатор простой регистрации
    val projectId: ParticipantsProject, // Идентификатор проекта, к которому относится регистрация
    val user: CardUser, // Пользователь, зарегистрировавшийся на проект
    val status: String, // Статус регистрации
    val code: String, // Код регистрации
    val registrationDate: LocalDateTime // Дата регистрации
)
