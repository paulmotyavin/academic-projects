package com.example.quasar

import com.google.firebase.database.IgnoreExtraProperties

// Модель билетов для карточки
@IgnoreExtraProperties
data class Ticket(val number: Int, val purchase_date: String, val promocode: String, val status: String,
                 val row: Int, val place: Int, val nameFilm: String, val hallNumber: Int,
    val dateSession: String, val timeSession: String, val uid: String) {
    constructor() : this(number = 0, purchase_date = "", promocode= "", status= "",
        row = 0, place = 0, nameFilm = "", hallNumber = 0, dateSession = "", timeSession = "", uid = "")

}