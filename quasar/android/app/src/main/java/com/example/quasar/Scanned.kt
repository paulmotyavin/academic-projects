package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель отсканированных билетов для БД
@IgnoreExtraProperties
data class Scanned(val uid: String, val ticketUid: String, val userUid: String, val scanned_time: String) {
    constructor() : this(uid = "", ticketUid = "", userUid = "", scanned_time = "")
}