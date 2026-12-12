package com.example.quasar

import android.content.Intent
import android.os.Bundle
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.squareup.picasso.Picasso
import net.cachapa.expandablelayout.ExpandableLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Класс активити подробной информации о фильме
class FilmActivity : AppCompatActivity() {

    private var films = Firebase.database.getReference("Films")
    private var sessions = Firebase.database.getReference("Sessions")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_film)

        val nameFilm = findViewById<TextView>(R.id.titleFilm)
        val genreFilm = findViewById<TextView>(R.id.genre)
        val durationFilm = findViewById<TextView>(R.id.duration)
        val ageLimit = findViewById<TextView>(R.id.ageLimit)
        val backImg = findViewById<ImageView>(R.id.filmImageBack)
        val posterFilm = findViewById<ImageView>(R.id.posterFilm)
        val description = findViewById<TextView>(R.id.description)
        val filmUid = intent.getStringExtra("UID")
        val fullDate = intent.getStringExtra("DATE")
        // Обработка кнопки возврата на предыдущий экран
        val backBtn = findViewById<ImageButton>(R.id.returnFromFilm)
        backBtn.setOnClickListener { finish() }

        // Инициализация YouTubePlayer
        val youtubePlayerView = findViewById<YouTubePlayerView>(R.id.youtube_player)
        lifecycle.addObserver(youtubePlayerView)

        // Получение фильма
        films.child(filmUid!!).get().addOnSuccessListener { dataSnapshot ->
            val film = dataSnapshot.getValue<Films>()
            nameFilm.text = film?.name
            description.text = film?.description
            genreFilm.text = film?.genre
            durationFilm.text = "${film?.duration} мин."
            ageLimit.text = film?.ageLimit
            Picasso.get().load(film?.poster).into(backImg)
            Picasso.get().load(film?.poster).into(posterFilm)
            // Загрузка трейлера фильма через YouTubePlayer
            youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                    val videoId = film?.trailer?.split("v=")?.get(1)
                    youTubePlayer.loadVideo(videoId.toString(), 0f)
                    youTubePlayer.pause()
                }
            })
        }
        // Получение списка сеансов для выбранного фильма и даты
        val sessionsList: GridLayout = findViewById(R.id.sessionsList)
        sessions.get().addOnSuccessListener { dataSnapshot ->
            val sessionData = dataSnapshot.getValue<HashMap<String, Sessions>>()
            val listSessions = sessionData?.values?.filter { it.filmUid == filmUid && it.date == fullDate }?.map { it.time to it.date } ?: emptyList()
            val sortedListSessions = listSessions.sortedBy { SimpleDateFormat("HH:mm", Locale.getDefault()).parse(it.first) }
            val currentDateTime = Calendar.getInstance()
            // Создание кнопок для каждого сеанса и их обработка при нажатии
            sortedListSessions.forEachIndexed { index, session ->
                val buttonLayout = layoutInflater.inflate(R.layout.session_btn, null)
                val sessionBtn = buttonLayout.findViewById<AppCompatButton>(R.id.sessionBtn)

                sessionBtn.text = session.first
                sessionBtn.tag = index

                val sessionDateTimeString = "${session.second} ${session.first}"
                val sessionDateTime = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).parse(sessionDateTimeString)

                if (currentDateTime.time.after(sessionDateTime)) {
                    sessionBtn.isEnabled = false
                    sessionBtn.backgroundTintList = ContextCompat.getColorStateList(this, R.color.grey)
                }
                // Обработка нажатия на кнопку сеанса
                sessionBtn.setOnClickListener {
                    val clickedSession = sortedListSessions[it.tag as Int]
                    val clickedSessionDateTimeString = "$fullDate ${clickedSession.first}"
                    val clickedSessionDateTime = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).parse(clickedSessionDateTimeString)

                    if (!NetworkCheck.isNetworkAvailable(this@FilmActivity)) {
                        NetworkCheck.showInternetDialog(this@FilmActivity)
                    } else {
                        if (currentDateTime.time.after(clickedSessionDateTime)) {
                            Toast.makeText(this, "Сеанс уже начался", Toast.LENGTH_SHORT).show()
                            sessionBtn.isEnabled = false
                            sessionBtn.backgroundTintList = ContextCompat.getColorStateList(this, R.color.grey)
                        }else {
                            val clickedSession = sortedListSessions[it.tag as Int]
                            val clickedUid = sessionData?.values?.find { it1 -> it1.filmUid == filmUid && it1.date == fullDate && it1.time == clickedSession.first }?.uid
                            val intent = Intent(this@FilmActivity, BookingActivity::class.java)
                            intent.putExtra("SESSION_UID", clickedUid)
                            intent.putExtra("FILM_NAME", nameFilm.text.toString())
                            startActivity(intent)
                        }
                    }
                }
                sessionsList.addView(buttonLayout)
            }
        }

        val expandBtn = findViewById<AppCompatButton>(R.id.expand_button)
        val expandableLayout = findViewById<ExpandableLayout>(R.id.expandable_layout)
        // Обработка кнопки для раскрытия/скрытия описания фильма
        expandBtn.setOnClickListener{
            if (!expandableLayout.isExpanded){
                expandableLayout.expand()
                expandBtn.text = "Скрыть"
                expandBtn.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_up, 0)
            } else {
                expandableLayout.toggle()
                expandBtn.text = "Подробнее"
                expandBtn.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_down, 0)
            }
        }
    }
}
