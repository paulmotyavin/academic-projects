package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель залов
@IgnoreExtraProperties
data class Halls(val uid: String, val number: Int, val rows: Int, val places: Int,
                 val type: String) {
    constructor() : this(uid = "", number = 0, rows = 0, places = 0,
        type = "")

}