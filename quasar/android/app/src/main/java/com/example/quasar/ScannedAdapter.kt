package com.example.quasar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import net.cachapa.expandablelayout.ExpandableLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Адаптер для отображения списка отсканированных билетов в RecyclerView
class ScannedAdapter(private val recyclerView: RecyclerView, private val listTicket: ArrayList<ScannedTicket>) :
    RecyclerView.Adapter<ScannedAdapter.ViewHolder>() {
    private var selectedItem = UNSELECTED

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.scanned_card, parent, false)
        return ViewHolder(itemView)
    }
    // Привязка данных к ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listTicket[position])
    }
    // Получение общего количества элементов
    override fun getItemCount(): Int = listTicket.size
    // ViewHolder для отображения элемента списка
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {
        private val expandableLayout: ExpandableLayout = itemView.findViewById(R.id.expandable_layout)
        private val expandButton: AppCompatButton = itemView.findViewById(R.id.expand_button)
        private val filmTV: TextView = itemView.findViewById(R.id.nameFilmS)
        private val hallTV: TextView = itemView.findViewById(R.id.hallNumberS)
        private val dateTV: TextView = itemView.findViewById(R.id.dateScan)
        private val timeTV: TextView = itemView.findViewById(R.id.timeScan)
        private val rowTV: TextView = itemView.findViewById(R.id.rowValueScan)
        private val placeTV: TextView = itemView.findViewById(R.id.placeValueScan)
        private val scannedTV: TextView = itemView.findViewById(R.id.scannedDate)

        init {
            expandableLayout.setInterpolator(OvershootInterpolator())
            expandButton.setOnClickListener(this)
        }
        // Привязка данных к элементу списка
        fun bind(ticket: ScannedTicket) {
            val isSelected = adapterPosition == selectedItem
            expandButton.isSelected = isSelected
            expandableLayout.setExpanded(isSelected, false)
            filmTV.text = ticket.nameFilm
            hallTV.text = "Зал №${ticket.hallNumber}"
            timeTV.text = ticket.timeSession
            rowTV.text = ticket.row.toString()
            placeTV.text = ticket.place.toString()
            scannedTV.text = ticket.scanned_date

            val sessionDate: Date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).parse(ticket.dateSession)
            val formattedDate: String = SimpleDateFormat("dd MMMM", Locale.getDefault()).format(sessionDate)
            dateTV.text = formattedDate
        }
        // Обработка нажатия на элемент списка
        override fun onClick(view: View) {
            val holder = recyclerView.findViewHolderForAdapterPosition(selectedItem) as ViewHolder?
            holder?.let {
                it.expandButton.isSelected = false
                it.expandableLayout.collapse()
            }
            if (adapterPosition == selectedItem) {
                selectedItem = UNSELECTED
            } else {
                expandButton.isSelected = true
                expandableLayout.expand()
                selectedItem = adapterPosition
            }
            expandButton.setBackgroundResource(if (expandButton.isSelected) R.drawable.ic_up else R.drawable.ic_down)
        }
    }

    companion object {
        private const val UNSELECTED = -1
    }
    // Очистка списка
    fun clear() {
        val size: Int = listTicket.size
        listTicket.clear()
        notifyItemRangeRemoved(0, size)
    }
}
