package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель данных для входа
@IgnoreExtraProperties
data class LoginDetails(val uid: String = "", val login: String = "", val password: String = "",
                        val role: String = "")
{
    constructor() : this(uid = "", login = "", password = "", role = "")
}