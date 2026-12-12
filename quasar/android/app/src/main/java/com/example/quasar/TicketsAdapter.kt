package com.example.quasar

import android.app.Dialog
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.BarcodeFormat
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import net.cachapa.expandablelayout.ExpandableLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Класс адаптера для списка билетов в RecyclerView
class TicketsAdapter(private val recyclerView: RecyclerView, listTicket: List<Ticket>) :
    RecyclerView.Adapter<TicketsAdapter.ViewHolder>() {
    private var selectedItem = UNSELECTED
    private var list = listTicket
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.ticket_card, parent, false)
        return ViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }
    // Получение количества элементов в списке
    override fun getItemCount(): Int {
        return list.size
    }
    // Метод привязки данных к ViewHolder
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnClickListener {
        private val expandableLayout: ExpandableLayout = itemView.findViewById(R.id.expandable_layout)
        private val expandButton: AppCompatButton = itemView.findViewById(R.id.expand_button)
        private val statusTV: TextView = itemView.findViewById(R.id.statusTicket)
        private val filmTV: TextView = itemView.findViewById(R.id.nameFilmT)
        private val hallTV: TextView = itemView.findViewById(R.id.hallNumberT)
        private val dateTV: TextView = itemView.findViewById(R.id.dateTicket)
        private val timeTV: TextView = itemView.findViewById(R.id.timeTicket)
        private val rowTV: TextView = itemView.findViewById(R.id.rowValueTicket)
        private val placeTV: TextView = itemView.findViewById(R.id.placeValueTicket)
        private val identificatorTV: TextView = itemView.findViewById(R.id.promocode)
        private val numberTV: TextView = itemView.findViewById(R.id.ticketUid)
        private val purchaseDateTV: TextView = itemView.findViewById(R.id.purchaseDate)
        private val qrImage: ImageView = itemView.findViewById(R.id.qr_code)

        init {

            expandableLayout.setInterpolator(OvershootInterpolator())
            expandButton.setOnClickListener(this)
        }

        fun bind(ticket: Ticket) {
            val position = adapterPosition
            val isSelected = position == selectedItem
            expandButton.isSelected = isSelected
            expandableLayout.setExpanded(isSelected, false)
            statusTV.text = ticket.status
            filmTV.text = ticket.nameFilm
            hallTV.text = "Зал №${ticket.hallNumber}"
            timeTV.text = ticket.timeSession
            rowTV.text = ticket.row.toString()
            placeTV.text = ticket.place.toString()
            identificatorTV.text = ticket.promocode
            numberTV.text = "№ ${ticket.number}"
            purchaseDateTV.text = ticket.purchase_date
            // Изменение цвета статуса
            statusTV.setTextColor(
                when (statusTV.text) {
                    "Успешно" -> ContextCompat.getColor(statusTV.context, R.color.green)
                    "Просрочен", "Отменён" -> ContextCompat.getColor(statusTV.context, R.color.dark_red)
                    else -> ContextCompat.getColor(statusTV.context, R.color.grey)
                }
            )
            // Получение даты в определенном формате
            val sessionDate: Date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).parse(ticket.dateSession)!!
            val formattedDate = SimpleDateFormat("dd MMMM", Locale.getDefault()).format(sessionDate)
            dateTV.text = formattedDate

            val data = ticket.promocode.trim()
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 60, 60)
            qrImage.setImageBitmap(createBitmapFromBitMatrix(bitMatrix))

            qrImage.setOnClickListener {
                showQRCodeDialog(createBitmapFromBitMatrix(writer.encode(data, BarcodeFormat.QR_CODE, 1024, 1024)))
            }
        }
        // Метод нажатия на кнопку расширения/скрытия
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
        // Метод для создания изображения QR-кода
        private fun createBitmapFromBitMatrix(bitMatrix: BitMatrix): Bitmap {
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            return bmp
        }
        // Отображение диалогового окна с увеличенным изображением QR-кода
        private fun showQRCodeDialog(bmpFull: Bitmap) {
            val context = qrImage.context
            val builder = Dialog(context)
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_image, null)
            dialogView.findViewById<ImageView>(R.id.fullscreenImageQr).apply {
                setImageBitmap(bmpFull)
                setOnClickListener { builder.dismiss() }
            }

            builder.apply {
                setContentView(dialogView)
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                show()
            }
        }


    }

    companion object {
        private const val UNSELECTED = -1
    }

}
