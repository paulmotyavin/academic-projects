package com.example.quasar

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

// Класс активити для ввода личной информации для регистрации
class RegActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reg)

        val surname = findViewById<EditText>(R.id.surname)
        val name = findViewById<EditText>(R.id.name)
        val dateBirth = findViewById<EditText>(R.id.birth_date)
        val email = findViewById<EditText>(R.id.email)
        val phone = findViewById<EditText>(R.id.phone_number)

        val nextBtn = findViewById<AppCompatButton>(R.id.nextButton)
        // Установка слушателя событий для обработки нажатия
        nextBtn.setOnClickListener {
            if (validateFields(surname, name, dateBirth, email, phone)) {
                // Переход к следующему активити регистрации
                val intent = Intent(this@RegActivity, RegNextActivity::class.java)
                intent.putExtra("surname", surname.text.toString().capitalize())
                intent.putExtra("name", name.text.toString().capitalize())
                intent.putExtra("dateBirth", dateBirth.text.toString())
                intent.putExtra("email", email.text.toString())
                intent.putExtra("phone", phone.text.toString())
                startActivity(intent)
            } else {
                Toast.makeText(this, "Заполните поля правильно", Toast.LENGTH_SHORT).show()
            }
        }
    }
    // Метод для валидации заполненных полей
    private fun validateFields(surname: EditText, name: EditText, dateBirth: EditText, email: EditText, phone: EditText): Boolean {
        val regexPerson = "^\\p{IsCyrillic}{2,}\$".toRegex()
        val regexEmail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\$".toRegex()

        if (!regexPerson.matches(surname.text.toString())) {
            surname.error = "Неверный формат"
            return false
        }
        if (!regexPerson.matches(name.text.toString())) {
            name.error = "Неверный формат"
            return false
        }
        if (dateBirth.text.count() != 10 || !isParsable(dateBirth.text.toString())) {
            dateBirth.error = "Неверный формат даты"
            return false
        }
        if (!regexEmail.matches(email.text)) {
            email.error = "Неверный формат почты"
            return false
        }
        if (phone.text.count() != 16) {
            phone.error = "Неверный формат телефона"
            return false
        }
        return true
    }
    // Метод для проверки даты на правильный формат
    private fun isParsable(input: String): Boolean {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        try {
            sdf.isLenient = false
            sdf.parse(input)
            return true
        } catch (e: ParseException) {
            return false
        }
    }
}
