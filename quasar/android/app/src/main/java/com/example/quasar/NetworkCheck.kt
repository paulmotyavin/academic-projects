package com.example.quasar

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.LayoutInflater
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialog

// Класс для проверки интернет-соединения
class NetworkCheck {
    // общие свойства и методы, которые будут общими для всех объектов этого класса
    companion object {
        // метод для проверки интернет-соединения
        fun isNetworkAvailable(context: Context): Boolean {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork
            val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
            return networkCapabilities != null && networkCapabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        // метод для отображения диалогового окна о недоступности сети
        fun showInternetDialog(context: Context) {
            val internetDialog = BottomSheetDialog(context)
            val view = LayoutInflater.from(context).inflate(R.layout.bottom_internet, null)
            internetDialog.setContentView(view)

            val checkConnectionButton = view.findViewById<Button>(R.id.answer_okay)

            checkConnectionButton.setOnClickListener {
                internetDialog.dismiss()
            }
            internetDialog.show()
        }

    }

}