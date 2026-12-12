package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель сеансов
@IgnoreExtraProperties
data class Sessions(val uid: String, val filmUid: String, val hallUid: String, val date: String,
                 val time: String) {
    constructor() : this(uid = "", filmUid = "", hallUid = "", date = "",
        time = "")
}