package com.example.quasar

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog

// Класс для отображения профиля
class ProfileFragment : Fragment() {

    private lateinit var surname: TextView
    private lateinit var name: TextView
    private lateinit var date: TextView
    private lateinit var email: TextView
    private lateinit var phone: TextView
    private lateinit var button: AppCompatButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        // Инициализируем все необходимые элементы интерфейса
        surname = view.findViewById(R.id.surnameV)
        name = view.findViewById(R.id.nameV)
        date = view.findViewById(R.id.dateV)
        email = view.findViewById(R.id.emailV)
        phone = view.findViewById(R.id.phone_numberV)
        button = view.findViewById(R.id.exitBtn)

        sharedPreferences = requireActivity().getSharedPreferences("USER", Context.MODE_PRIVATE)

        loadDataFromSharedPreferences()

        button.setOnClickListener{
            showBottomSheetDialog()
        }

        return view
    }
    // Метод для загрузки данных пользователя
    private fun loadDataFromSharedPreferences() {
        surname.text = sharedPreferences.getString("SURNAME", "")
        name.text = sharedPreferences.getString("NAME", "")
        date.text = sharedPreferences.getString("DATE", "")
        email.text = sharedPreferences.getString("EMAIL", "")
        phone.text = sharedPreferences.getString("PHONE", "")
    }
    // Метод для отображения выдвижной панели для подтверждения выхода
    private fun showBottomSheetDialog() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_exit, null)

        val dismiss = view.findViewById<Button>(R.id.answer_no)
        val exit = view.findViewById<Button>(R.id.answer_yes)

        dismiss.setOnClickListener{
            bottomSheetDialog.dismiss()
        }

        exit.setOnClickListener{
            clearSharedPreferences()
            navigateToMainActivity()
        }

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()
    }
    // Метод для очистки сохраненных данных
    private fun clearSharedPreferences() {
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }
    // Метод перехода на активити авторизации
    private fun navigateToMainActivity() {
        startActivity(Intent(activity, MainActivity::class.java))
        activity?.finish()
    }
}