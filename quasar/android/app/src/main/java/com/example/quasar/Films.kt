package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель фильмов
@IgnoreExtraProperties
data class Films(val uid: String, val name: String, val description: String, val genre: String,
                 val poster: String, val duration: Int, val ageLimit: String, val trailer: String) {
    constructor() : this(uid = "", name = "", description = "", genre = "",
        poster = "", duration = 0, ageLimit = "", trailer = "")

}