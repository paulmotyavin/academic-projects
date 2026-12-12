package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель отсканированных билетов в карточке
@IgnoreExtraProperties
data class ScannedTicket(val scanned_date: String,
                  val row: Int, val place: Int, val nameFilm: String, val hallNumber: Int,
                  val dateSession: String, val timeSession: String) {
    constructor() : this(scanned_date = "", row = 0, place = 0, nameFilm = "", hallNumber = 0,
        dateSession = "", timeSession = "")

}