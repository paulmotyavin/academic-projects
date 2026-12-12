package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель билетов для БД
@IgnoreExtraProperties
data class Tickets(val uid: String, val sessionUid: String, val place: Int, val row: Int, val status: String,
                 val code: String, val userUid: String, val dateTime: String) {
    constructor() : this(uid = "", sessionUid = "", place = 0, row = 0, status = "",
        code = "", userUid = "", dateTime = "")

}