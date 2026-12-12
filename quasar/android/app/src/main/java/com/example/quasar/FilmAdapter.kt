package com.example.quasar

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

// класс адаптера для RecyclerView с фильмами
class FilmAdapter(private val context: Context, list: ArrayList<Films>, listener: FilmListener) :
    RecyclerView.Adapter<FilmAdapter.ViewHolder>() {
    private val list: ArrayList<Films>
    private val listener: FilmListener

    init {
        this.list = list
        this.listener = listener
    }
    // Создание нового ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view: View = LayoutInflater.from(context).inflate(R.layout.film_card, parent, false)
        return ViewHolder(view)
    }
    // Привязка данных
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val film: Films = list[position]
        holder.name.text = film.name
        Picasso.get().load(film.poster).into(holder.poster)

        holder.cardView.setOnClickListener { listener.onFilmClicked(list[position]) }
    }
    // Возвращение количество элементов в списке
    override fun getItemCount(): Int {
        return list.size
    }
    // Отображение элементов списка
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var name: TextView
        var poster: ImageView
        var cardView: CardView

        init {
            name = itemView.findViewById(R.id.nameFilm)
            poster = itemView.findViewById(R.id.posterFilm)
            cardView = itemView.findViewById(R.id.film_card)
        }
    }
}