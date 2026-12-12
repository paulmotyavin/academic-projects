package com.example.quasar

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

// Класс для отображения билетов зрителя на фрагменте
class TicketsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var recyclerView1: RecyclerView
    private lateinit var activeBtn: AppCompatButton
    private lateinit var archiveBtn: AppCompatButton
    private lateinit var ticketsAdapter: TicketsAdapter
    private lateinit var archiveAdapter: TicketsAdapter
    private lateinit var listTicketActive: ArrayList<Ticket>
    private lateinit var listTicketArchive: ArrayList<Ticket>

    private val ticketsRef = Firebase.database.getReference("Tickets")
    private val sessionsRef = Firebase.database.getReference("Sessions")
    private val filmsRef = Firebase.database.getReference("Films")
    private val hallsRef = Firebase.database.getReference("Halls")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        var view = inflater.inflate(R.layout.fragment_tickets, container, false)

        recyclerView = view.findViewById(R.id.ticketsRV)
        recyclerView1 = view.findViewById(R.id.ticketsRV1)
        activeBtn = view.findViewById(R.id.activeBtn)
        archiveBtn = view.findViewById(R.id.archiveBtn)

        listTicketActive = ArrayList()
        listTicketArchive = ArrayList()

        activeBtn.setOnClickListener {
            toggleActiveTickets()
        }
        archiveBtn.setOnClickListener {
            toggleArchiveTickets()
        }

        ticketsAdapter = TicketsAdapter(recyclerView, listTicketActive)
        archiveAdapter = TicketsAdapter(recyclerView1, listTicketArchive)

        setupRecyclerView(recyclerView, ticketsAdapter)
        setupRecyclerView(recyclerView1, archiveAdapter)
        // Проверка интернет-соединения
        if (!NetworkCheck.isNetworkAvailable(requireContext())) {
            NetworkCheck.showInternetDialog(requireContext())
        }

        loadData()

        return view
    }
    // Метод для настройки выдвижной панели для активного билета
    private fun setBottomDialog(ticket: Tickets){
        val swipeToDeleteCallback = object : SwipeToDeleteCallback(){
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val dialog = BottomSheetDialog(context!!)
                val view = LayoutInflater.from(context).inflate(R.layout.bottom_return, null)
                dialog.setContentView(view)

                val deleteButton = view.findViewById<Button>(R.id.answer_yes2)
                val cancelButton = view.findViewById<Button>(R.id.answer_no2)

                // Отмена билета
                deleteButton.setOnClickListener {
                    if (!NetworkCheck.isNetworkAvailable(requireContext())) {
                        NetworkCheck.showInternetDialog(requireContext())
                        recyclerView.adapter?.notifyItemChanged(position)
                    } else {
                        listTicketActive.removeAt(position)
                        recyclerView.adapter?.notifyItemRemoved(position)
                        ticketsRef.child(ticket.uid).child("status").setValue("Отменён")
                    }

                    dialog.dismiss()
                }

                cancelButton.setOnClickListener {
                    recyclerView.adapter?.notifyItemChanged(position)
                    dialog.dismiss()
                }

                dialog.show()
            }
        }

        val itemTouchHelper = ItemTouchHelper(swipeToDeleteCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
    // Метод для отображения активных билетов
    private fun toggleActiveTickets() {
        activeBtn.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.red))
        archiveBtn.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.grey))
        recyclerView1.visibility = View.INVISIBLE
        recyclerView.visibility = View.VISIBLE
    }
    // Метод для отображения архивных билетов
    private fun toggleArchiveTickets() {
        archiveBtn.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.red))
        activeBtn.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.grey))
        recyclerView.visibility = View.INVISIBLE
        recyclerView1.visibility = View.VISIBLE
    }
    // Метод для установки RecyclerView и адаптера к нему
    private fun setupRecyclerView(recyclerView: RecyclerView, adapter: TicketsAdapter) {
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }
    // Метод для загрузки данных
    private fun loadData() {
        val sp = activity?.getSharedPreferences("USER", Context.MODE_PRIVATE)
        val userUid = sp?.getString("UID", "")

        ticketsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                // Очистка существующих листов
                listTicketActive.clear()
                listTicketArchive.clear()

                val currentTimeMillis = System.currentTimeMillis()
                for (ticketSnapshot in dataSnapshot.children) {
                    val ticket = ticketSnapshot.getValue(Tickets::class.java)
                    val number = abs(ticket?.uid.hashCode())

                    processTicket(ticket, number, currentTimeMillis, userUid)
                }

            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }
    // метод для обработки информации о билете
    private fun processTicket(ticket: Tickets?, number: Int, currentTimeMillis: Long, userUid: String?) {
        val status = ticket?.status
        when (status) {
            "Просрочен", "Успешно", "Отменён" -> {
                if (ticket?.userUid == userUid) {
                    // Вызов метода с листом архивных билетов
                    retrieveTicketDetails(ticket, number, listTicketArchive)
                }
            }
            "Куплен" -> {
                if (ticket?.userUid == userUid) {
                    val sessionUid = ticket.sessionUid
                    sessionsRef.child(sessionUid!!).get().addOnSuccessListener { sessionSnapshot ->
                        val session = sessionSnapshot.getValue(Sessions::class.java)
                        val dateSession = session?.date.toString()
                        val timeSession = session?.time.toString()

                        val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                        val dateTimeString = "$dateSession $timeSession"
                        val formattedDateTime = dateTimeFormat.parse(dateTimeString)
                        val dateMillis = formattedDateTime.time

                        if (currentTimeMillis > dateMillis + 30 * 60 * 1000) {
                            ticketsRef.child(ticket.uid).child("status").setValue("Просрочен")
                            listTicketActive.clear()
                            listTicketArchive.clear()
                        }
                        // Вызов метода с листом активных билетов
                        retrieveTicketDetails(ticket, number, listTicketActive)
                        // Настройка выдвижной панели для активного билета
                        setBottomDialog(ticket)
                    }
                }
            }
        }
    }

    // метод для получения подробной информации о билете
    private fun retrieveTicketDetails(ticket: Tickets, number: Int, list: ArrayList<Ticket>) {
        val sessionUid = ticket.sessionUid
        sessionsRef.child(sessionUid!!).get().addOnSuccessListener { sessionSnapshot ->
            val session = sessionSnapshot.getValue(Sessions::class.java)
            val dateSession = session?.date.toString()
            val timeSession = session?.time.toString()

            val filmUid = session?.filmUid
            val hallUid = session?.hallUid

            filmsRef.child(filmUid!!).get().addOnSuccessListener { filmSnapshot ->
                val film = filmSnapshot.getValue(Films::class.java)
                val nameFilm = film?.name.toString()

                hallsRef.child(hallUid!!).get().addOnSuccessListener { hallSnapshot ->
                    val hall = hallSnapshot.getValue(Halls::class.java)
                    val hallNumber = hall?.number!!

                    list.add(
                        Ticket(number, ticket.dateTime, ticket.code, ticket.status, ticket.row, ticket.place,
                            nameFilm, hallNumber, dateSession, timeSession, ticket.uid)
                    )
                    ticketsAdapter.notifyDataSetChanged()
                    archiveAdapter.notifyDataSetChanged()
                }
            }
        }
    }

}