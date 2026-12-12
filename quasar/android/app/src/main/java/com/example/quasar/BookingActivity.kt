package com.example.quasar

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import dev.jahidhasanco.seatbookview.SeatBookView
import dev.jahidhasanco.seatbookview.SeatClickListener
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Класс для окна бронирования места в зале
class BookingActivity : AppCompatActivity() {

    private val ticketsRef = Firebase.database.getReference("Tickets")

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)
        // объявляем все необходимые элементы разметки и для бронирования
        var row = 0
        var place = 0
        var listSessions: List<Pair<Int, Int>>
        val backBtn = findViewById<ImageButton>(R.id.go_back)
        val nameTV = findViewById<TextView>(R.id.film_name)
        val dateTV = findViewById<TextView>(R.id.info_date)
        val hallTV = findViewById<TextView>(R.id.info_hall)
        val seatBookView = findViewById<SeatBookView>(R.id.layout_seat)
        val purchase = findViewById<AppCompatButton>(R.id.purchaseBtn)
        // получение данных с перехода
        val sessionUid = intent.getStringExtra("SESSION_UID")
        val nameFilm = intent.getStringExtra("FILM_NAME")
        // объявление переменных для получения данных о сеансах и залах с БД
        backBtn.setOnClickListener { finish() }
        val sessionRef = Firebase.database.getReference("Sessions")
        val hallsRef = Firebase.database.getReference("Halls")

        if (sessionUid != null) {
            sessionRef.child(sessionUid).get().addOnSuccessListener { sessionSnapshot ->
                val session = sessionSnapshot.getValue<Sessions>()
                nameTV.text = nameFilm
                val hallUid = session?.hallUid.toString()
                val inputFormat = SimpleDateFormat("dd.MM.yyyy")
                val outputFormat = SimpleDateFormat("dd MMMM")
                val date = inputFormat.parse(session?.date)
                dateTV.text = "${date?.let { outputFormat.format(it).toString() }} ${session?.time}"
                // получение билетов с БД
                ticketsRef.get().addOnSuccessListener { ticketSnapshot ->
                    val sessionData = ticketSnapshot.getValue<HashMap<String, Tickets>>()
                    listSessions = sessionData?.values?.filter { it.sessionUid == sessionUid && (it.status == "Успешно" || it.status == "Куплен") }?.map { it.place to it.row } ?: emptyList()

                    hallsRef.child(hallUid).get().addOnSuccessListener { hallSnapshot ->
                        val hall = hallSnapshot.getValue<Halls>()
                        hallTV.text = "Зал №${hall?.number} ${hall?.type}"
                        // Устанавливаем схему зала
                        val seats = showHall(hall!!.number, listSessions)
                        seatBookView.setSeatsLayoutString(seats)
                        seatBookView.show()
                        // при нажатии на место высчитывается место и ряд
                        seatBookView.setSeatClickListener(object: SeatClickListener{
                            override fun onAvailableSeatClick(selectedIdList: List<Int>, view: View) {
                                row = 0
                                if (selectedIdList.isNotEmpty()) {
                                    place = selectedIdList[0]
                                    val totalSeatsInRow = hall.places
                                    row = (selectedIdList[0] - 1) / totalSeatsInRow + 1
                                }
                            }

                            override fun onBookedSeatClick(view: View) {}
                            override fun onReservedSeatClick(view: View) {}
                        })
                    }
                }
            }
        }

        // при нажатии на кнопку будет открываться нижняя панель
        purchase.setOnClickListener {
            if (!NetworkCheck.isNetworkAvailable(this@BookingActivity)) {
                NetworkCheck.showInternetDialog(this@BookingActivity)
            } else {
                if (sessionUid != null) {
                    if (row != 0) {
                        showBottomSheetDialog(row, place, sessionUid)
                    } else Toast.makeText(this, "Выберите место", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
    // Метод генерации промокода (идентификатора)
    private fun generatePromoCode(length: Int): String {
        val charPool: List<Char> = ('A'..'Z') + ('0'..'9')
        return (1..length)
            .map { charPool.random() }
            .joinToString("")
    }
    // метод отображения выдвижной панели для подтверждения покупки
    @RequiresApi(Build.VERSION_CODES.O)
    private fun showBottomSheetDialog(row: Int, place: Int, sessionUid: String) {
        val bottomSheetDialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_purchase, null)

        val dismiss = view.findViewById<Button>(R.id.answer_no1)
        val returnBtn = view.findViewById<Button>(R.id.answer_yes1)

        dismiss.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        returnBtn.setOnClickListener {
            val promoCode = generatePromoCode(7)
            val sp = getSharedPreferences("USER", MODE_PRIVATE)
            val userUid = sp.getString("UID", "")

            if (!NetworkCheck.isNetworkAvailable(this@BookingActivity)) {
                NetworkCheck.showInternetDialog(this@BookingActivity)
            } else {
                val currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                val ticketUid = Hasher().hash("$userUid$sessionUid$promoCode")

                ticketsRef.child(ticketUid).setValue(Tickets(ticketUid, sessionUid, place, row, "Куплен", promoCode, userUid!!, currentTime))
                startActivity(Intent(this@BookingActivity, ViewerActivity::class.java))
                finish()
            }
        }

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()
    }

    // метод выбора зала
    private fun showHall(
        number: Int,
        sessionsList: List<Pair<Int, Int>>
    ): String {
        var seats = ""

        when (number) {
            1 -> seats = "/_____________________" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/__AAAA_AAAAAAA_AAAA__" +
                    "/_____________________"

            2 -> seats = "/______________" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/______________"

            3 -> seats = "/__________________" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__AAAAAAAAAAAAAA__" +
                    "/__________________"

            4 -> seats = "/______________" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/__AAAAAAAAAA__" +
                    "/______________"

            5 -> seats = "/________________" +
                    "/__AAAAA__AAAAA__" +
                    "/__AAAAA__AAAAA__" +
                    "/__AAA_AAAA_AAA__" +
                    "/__AAA_AAAA_AAA__" +
                    "/________________"

            6 -> seats = "/____________" +
                    "/__AA_AA_AA__" +
                    "/__AA_AA_AA__" +
                    "/__AA_AA_AA__" +
                    "/__AA_AA_AA__" +
                    "/__AA_AA_AA__" +
                    "/__AA_AA_AA__" +
                    "/____________"
        }

        return returnHall(seats, sessionsList)
    }
    // метод определения забронированных мест в выбранном зале
    private fun returnHall(hall: String, listSessions: List<Pair<Int, Int>>): String {
        var hallReturn = hall

        var newHall = StringBuilder(hallReturn)
        listSessions.forEach {
            val place = it.first
            var number = 0
            // для каждого свободного места определяются занятые места
            hallReturn.forEachIndexed { index, _ ->
                if (hallReturn[index] == 'A' || hallReturn[index] == 'R') {
                    number++
                    if (number == place) newHall.setCharAt(index, 'R')
                }
            }
        }

        return newHall.toString()
    }
}