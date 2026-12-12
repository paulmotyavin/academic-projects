package com.example.quasar

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.denzcoskun.imageslider.ImageSlider
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.models.SlideModel
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

// Класс фрагмента для отображения доступных киносеансов
class RepertoireFragment : Fragment() {
    private val sessions = Firebase.database.getReference("Sessions")
    private val films = Firebase.database.getReference("Films")
    private lateinit var recyclerView: RecyclerView
    private lateinit var noFilms: TextView

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_repertoire, container, false)

        var dateNow: String = ""

        recyclerView = view.findViewById(R.id.filmsRV)
        noFilms = view.findViewById(R.id.no_films)
        // Слушатель для обработки нажатия на фильм
        val filmListener = object : FilmListener {
            override fun onFilmClicked(film: Films?) {
                if (!NetworkCheck.isNetworkAvailable(requireContext())) {
                    NetworkCheck.showInternetDialog(requireContext())
                } else {
                    val intent = Intent(activity, FilmActivity::class.java).apply {
                        putExtra("UID", film?.uid)
                        putExtra("DATE", dateNow)
                    }
                    startActivity(intent)
                }
            }
        }

        val buttonList: LinearLayout = view.findViewById(R.id.buttonList)
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }

        var selectedButton: View? = null
        // Создание кнопок для выбора даты на три недели вперед
        for (i in 0 until 20) {
            val buttonLayout = layoutInflater.inflate(R.layout.card_day, null)
            val itemWeek: TextView = buttonLayout.findViewById(R.id.itemWeek)
            val itemDay: TextView = buttonLayout.findViewById(R.id.itemDay)
            val itemBG: ImageView = buttonLayout.findViewById(R.id.itemBG)
            val fullDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(calendar.time)
            itemWeek.text = SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
            itemDay.text = SimpleDateFormat("dd", Locale.getDefault()).format(calendar.time)

            if (i == 0) {
                itemBG.background = activity?.let { ContextCompat.getDrawable(it, R.drawable.card_active) }
                selectedButton = buttonLayout
                showFilms(fullDate, filmListener)
                dateNow = fullDate
            }

            buttonLayout.setOnClickListener {
                selectedButton?.findViewById<ImageView>(R.id.itemBG)?.background = activity?.let { ContextCompat.getDrawable(it, R.drawable.card) }
                itemBG.background = activity?.let { ContextCompat.getDrawable(it, R.drawable.card_active) }
                selectedButton = buttonLayout
                showFilms(fullDate, filmListener)
                dateNow = fullDate
            }

            buttonList.addView(buttonLayout)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        // Настройка слайдера для отображения изображений
        val imageList = arrayListOf(
            SlideModel(R.drawable.gift, ScaleTypes.FIT),
            SlideModel(R.drawable.happy_birthday, ScaleTypes.FIT),
            SlideModel(R.drawable.pushkin_card, ScaleTypes.FIT),
            SlideModel(R.drawable.sales, ScaleTypes.FIT),
            SlideModel(R.drawable.kinobar, ScaleTypes.FIT)
        )

        val imageSlider = view.findViewById<ImageSlider>(R.id.image_slider)
        imageSlider.setImageList(imageList)

        return view
    }
    // Метод для отображения фильмов на выбранную дату
    @RequiresApi(Build.VERSION_CODES.O)
    private fun showFilms(date: String, filmListener: FilmListener) {
        recyclerView.visibility = View.INVISIBLE
        noFilms.visibility = View.INVISIBLE

        if (!NetworkCheck.isNetworkAvailable(requireContext())) {
            NetworkCheck.showInternetDialog(requireContext())
        }

        sessions.get().addOnSuccessListener { sessionDataSnapshot ->
            val sessionData = sessionDataSnapshot.getValue<HashMap<String, Sessions>>()
            val listSessions = sessionData?.values?.filter { it.date == date && isTime(it.time, it.date) }?.map { it.filmUid } ?: emptyList()

            val cleanSessions = listSessions.toSet()
            val filmsList = arrayListOf<Films>()
            films.get().addOnSuccessListener { filmDataSnapshot ->
                val filmData = filmDataSnapshot.getValue<HashMap<String, Films>>()
                filmData?.values?.forEach { film ->
                    if (cleanSessions.contains(film.uid)) {
                        filmsList.add(film)
                    }
                }
                if (filmsList.isNotEmpty()) {
                    recyclerView.setHasFixedSize(true)
                    val adapter = activity?.let { FilmAdapter(it.applicationContext, filmsList, filmListener) }
                    recyclerView.adapter = adapter
                    recyclerView.visibility = View.VISIBLE
                } else {
                    noFilms.visibility = View.VISIBLE
                }
            }
        }
    }
    // Метод для проверки времени киносеанса на соответствие текущему времени
    @RequiresApi(Build.VERSION_CODES.O)
    private fun isTime(timeString: String?, dateString: String): Boolean {
        if (timeString == null) {
            return false
        }
        val localTime = LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm"))

        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val date = LocalDate.parse(dateString, dateFormatter)

        val localDateTime = date.atTime(localTime)

        return localDateTime.isAfter(LocalDateTime.now())
    }
}