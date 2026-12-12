package com.example.quasar

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

// Класс основного фрагмента билетёра
class HomeFragment : Fragment() {

    private val list = ArrayList<ScannedTicket>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        if (!NetworkCheck.isNetworkAvailable(requireContext())) {
            NetworkCheck.showInternetDialog(requireContext())
        }

        val scanButton = view.findViewById<AppCompatButton>(R.id.scan_button)
        //Обработчик нажатия на кнопку сканирования -> Переход к сканированию
        scanButton.setOnClickListener {
            startActivity(Intent(activity, ScanActivity::class.java))
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.scanned_recycler)
        recyclerView.layoutManager = LinearLayoutManager(context)
        // Загрузка данных для RecyclerView
        loadRecyclerView()

        return view
    }
    // Метод загрузки сканированных билетов в RecyclerView
    private fun loadRecyclerView() {
        list.clear()
        val ticketsRef = Firebase.database.getReference("Tickets")
        val scannedRef = Firebase.database.getReference("Scanned")
        val sessionsRef = Firebase.database.getReference("Sessions")
        val filmsRef = Firebase.database.getReference("Films")
        val hallsRef = Firebase.database.getReference("Halls")
        // Получение уникального идентификатора пользователя из настроек приложения
        val sp = activity?.getSharedPreferences("USER", Context.MODE_PRIVATE)
        val userUid = sp?.getString("UID", "")

        scannedRef.orderByChild("userUid").equalTo(userUid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    dataSnapshot.children.forEach { scannedSnapshot ->
                        val scanned = scannedSnapshot.getValue(Scanned::class.java)
                        val ticketUid = scanned?.ticketUid

                        ticketsRef.child(ticketUid!!).get().addOnSuccessListener { ticketSnapshot ->
                            val ticket = ticketSnapshot.getValue(Tickets::class.java)
                            val sessionUid = ticket?.sessionUid

                            sessionsRef.child(sessionUid!!).get().addOnSuccessListener { sessionSnapshot ->
                                val session = sessionSnapshot.getValue(Sessions::class.java)
                                val filmUid = session?.filmUid
                                val hallUid = session?.hallUid

                                filmsRef.child(filmUid!!).get().addOnSuccessListener { filmSnapshot ->
                                    val film = filmSnapshot.getValue(Films::class.java)

                                    hallsRef.child(hallUid!!).get().addOnSuccessListener { hallSnapshot ->
                                        val hall = hallSnapshot.getValue(Halls::class.java)
                                        // Создание объекта ScannedTicket и добавление в список
                                        val scannedTicket = ScannedTicket(scanned.scanned_time, ticket.row, ticket.place, film?.name ?: "",
                                            hall!!.number, session.date, session.time)
                                        list.add(scannedTicket)
                                        // Устанавка адаптера для RecyclerView
                                        val recyclerView = view?.findViewById<RecyclerView>(R.id.scanned_recycler)
                                        recyclerView?.adapter = ScannedAdapter(recyclerView!!, list)
                                    }
                                }
                            }
                        }
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                }
            })
    }
}
