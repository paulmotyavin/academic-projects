package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель пользователей
@IgnoreExtraProperties
data class Users(val uid: String, val surname: String, val name: String, val dateBirth: String,
    val email: String, val phone: String, val loginDetailsUid: String) {
    constructor() : this(uid = "", surname = "", name = "", dateBirth = "",
        email = "", phone = "", loginDetailsUid = "")
}