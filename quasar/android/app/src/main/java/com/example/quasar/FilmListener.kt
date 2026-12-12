package com.example.quasar

// Интерфейс для обработки нажатия на элемент списка фильмов
interface FilmListener {
    // Метод вызывается при нажатии на элемент списка фильмов
    fun onFilmClicked(film: Films?)
}