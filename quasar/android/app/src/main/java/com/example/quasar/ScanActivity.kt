package com.example.quasar

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.budiyev.android.codescanner.AutoFocusMode
import com.budiyev.android.codescanner.CodeScanner
import com.budiyev.android.codescanner.CodeScannerView
import com.budiyev.android.codescanner.DecodeCallback
import com.budiyev.android.codescanner.ErrorCallback
import com.budiyev.android.codescanner.ScanMode
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

// Класс активити для сканирования билетов
class ScanActivity : AppCompatActivity() {
    private lateinit var codeScanner: CodeScanner
    private val ticketsRef = Firebase.database.getReference("Tickets")
    private val scannedRef = Firebase.database.getReference("Scanned")
    val sessionsRef = Firebase.database.getReference("Sessions")
    val filmsRef = Firebase.database.getReference("Films")
    val hallsRef = Firebase.database.getReference("Halls")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)
        // Проверка разрешение на использование камеры
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_DENIED){
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.CAMERA), 123)
        } else {
            startScanning()
        }

        val returnButton = findViewById<ImageButton>(R.id.returnBtn)

        returnButton.setOnClickListener{
            finish()
        }
    }
    // Функция для инициализации сканера QR-кода
    private fun startScanning(){
        val scannerView = findViewById<CodeScannerView>(R.id.scanner_view)
        // Настройки сканера
        codeScanner = CodeScanner(this, scannerView).apply {
            camera = CodeScanner.CAMERA_BACK
            formats = CodeScanner.ALL_FORMATS
            autoFocusMode = AutoFocusMode.SAFE
            scanMode = ScanMode.SINGLE
            isFlashEnabled = false
        }

        if (!NetworkCheck.isNetworkAvailable(this@ScanActivity)) {
            NetworkCheck.showInternetDialog(this@ScanActivity)
        }
        // Обработчик успешного результата сканирования
        codeScanner.decodeCallback = DecodeCallback {
            runOnUiThread {
                val code = it.text.toString()

                if (code.length == 7){
                    ticketScanning(code)
                }else{
                    Toast.makeText(this@ScanActivity, "Билет недействителен", Toast.LENGTH_SHORT).show()
                }
            }
        }
        // Обработчик безуспешного результата сканирования
        codeScanner.errorCallback = ErrorCallback {
            runOnUiThread {
                Toast.makeText(this, "Ошибка инициализации камеры: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }

        scannerView.setOnClickListener {
            codeScanner.startPreview()
        }
    }
    // Функция для сканирования билета
    private fun ticketScanning(code: String){

        val sp = getSharedPreferences("USER", Context.MODE_PRIVATE)
        val userUid = sp?.getString("UID", "")

        val currentTimeMillis = System.currentTimeMillis()
        // Проверка существования билета в БД
        ticketsRef.addValueEventListener(object : ValueEventListener {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                for (ticketSnapshot in dataSnapshot.children) {
                    val ticket = ticketSnapshot.getValue(Tickets::class.java)
                    val status = ticket?.status
                    val row = ticket?.row
                    val place = ticket?.place
                    val qrCode = ticket?.code
                    var nameFilm: String
                    var hallNumber: Int
                    var dateSession: String
                    var timeSession: String
                    // Если найден идентификатор и статуст соответствует
                    if (status == "Куплен" && qrCode == code){
                        val sessionUid = ticket?.sessionUid
                        sessionsRef.child(sessionUid!!).get().addOnSuccessListener { sessionSnapshot ->
                            val session = sessionSnapshot.getValue(Sessions::class.java)
                            dateSession = session?.date.toString()
                            timeSession = session?.time.toString()

                            val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                            val dateTimeString = "$dateSession $timeSession"
                            val formattedDateTime = dateTimeFormat.parse(dateTimeString)
                            val dateMillis = formattedDateTime.time

                            if (currentTimeMillis < dateMillis + 30 * 60 * 1000) {
                                val filmUid = session?.filmUid
                                val hallUid = session?.hallUid
                                filmsRef.child(filmUid!!).get().addOnSuccessListener { filmSnapshot ->
                                    val film = filmSnapshot.getValue(Films::class.java)
                                    nameFilm = film?.name.toString()
                                    hallsRef.child(hallUid!!).get().addOnSuccessListener { hallSnapshot ->
                                        val hall = hallSnapshot.getValue(Halls::class.java)
                                        hallNumber = hall?.number!!

                                        showTicketDialog(nameFilm, hallNumber, dateSession, timeSession, row.toString(), place.toString(), ticket.uid, userUid.toString())
                                    }
                                }
                            } else {
                                Toast.makeText(this@ScanActivity, "Время сеанса прошло", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }
    // Функция для отображения диалогового окна с информацией о билете
    @RequiresApi(Build.VERSION_CODES.O)
    private fun showTicketDialog(nameFilm: String, hallNumber: Int, dateSession: String, timeSession: String, row: String, place: String, ticketUid: String, userUid: String){
        val builder = Dialog(this@ScanActivity)
        val dialogView = LayoutInflater.from(this@ScanActivity).inflate(R.layout.dialog_ticketer, null)
        val nameF = dialogView.findViewById<TextView>(R.id.nameFilmCheck)
        val hallF = dialogView.findViewById<TextView>(R.id.hallNumberCheck)
        val dateF = dialogView.findViewById<TextView>(R.id.dateCheck)
        val timeF = dialogView.findViewById<TextView>(R.id.timeCheck)
        val rowF = dialogView.findViewById<TextView>(R.id.rowCheck)
        val placeF = dialogView.findViewById<TextView>(R.id.placeCheck)
        val closeF = dialogView.findViewById<AppCompatButton>(R.id.closeDialog)

        nameF.text = nameFilm
        hallF.text = "Зал №$hallNumber"

        val inputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val date: Date = inputFormat.parse(dateSession)

        val outputFormat = SimpleDateFormat("dd MMMM", Locale("ru"))
        val formattedDate: String = outputFormat.format(date)
        dateF.text = "Дата: $formattedDate"
        timeF.text = "Время: $timeSession"
        rowF.text = "Ряд: $row"
        placeF.text = "Место: $place"

        closeF.setOnClickListener {
            builder.dismiss()
            val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            val currentTime = LocalDateTime.now().format(formatter)

            val uid = Hasher().hash(nameFilm + hallNumber + row + place)
            val data = Scanned(uid, ticketUid, userUid, currentTime)
            scannedRef.child(uid).setValue(data)
            ticketsRef.child(ticketUid).child("status").setValue("Успешно")
        }
        // Отображение диалогового окна
        builder.apply {
            setContentView(dialogView)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            show()
            setFinishOnTouchOutside(false)
        }
    }
    // Обработка разрешений для камеры
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 123){
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED){
                Toast.makeText(this, "Разрешения приняты", Toast.LENGTH_SHORT).show()
                startScanning()
            }else{
                Toast.makeText(this, "Разрешения отклонены", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@ScanActivity, Check_TackerActivity::class.java))
                finish()
            }
        }
    }
    // Возобновление сканирования при возврате к активности (нажатием)
    override fun onResume() {
        super.onResume()
        if (::codeScanner.isInitialized){
            codeScanner.startPreview()
        }
    }
    // Остановка сканирования при уходе с активности
    override fun onPause() {
        if (::codeScanner.isInitialized) {
            codeScanner.releaseResources()
        }
        super.onPause()
    }

}