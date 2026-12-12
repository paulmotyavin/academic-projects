package com.example.quasar

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue

// Класс активити для завершения регистрации
class RegNextActivity : AppCompatActivity() {
    private lateinit var sp: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reg_next)

        // Инициализация SharedPreferences для хранения пользовательских данных
        sp = getSharedPreferences("USER", MODE_PRIVATE)

        val database = Firebase.database
        val loginsRef = database.getReference("LoginDetails")
        val usersRef = database.getReference("Users")

        val login = findViewById<EditText>(R.id.loginEd)
        val password = findViewById<EditText>(R.id.passwordEd)
        val passwordAgain = findViewById<EditText>(R.id.passwordAgain)
        val regButton = findViewById<AppCompatButton>(R.id.endRegButton)

        // Обработчик нажатия на кнопку регистрации
        regButton.setOnClickListener {
            if (!NetworkCheck.isNetworkAvailable(this@RegNextActivity)) {
                NetworkCheck.showInternetDialog(this@RegNextActivity)
                return@setOnClickListener
            }
            // Получение введенных пользователем значений логина и пароля
            val loginText = login.text.toString()
            val passwordText = password.text.toString()
            val passwordAgainText = passwordAgain.text.toString()

            if (loginText.isEmpty() || passwordText.isEmpty() || passwordAgainText.isEmpty()) {
                Toast.makeText(this@RegNextActivity, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val regex = Regex("[a-zA-Z0-9]{4,}")
            if (!regex.matches(loginText)) {
                login.error = "Неверный формат логина"
                return@setOnClickListener
            }

            loginsRef.get().addOnSuccessListener { data ->
                val value = data.getValue<HashMap<String, LoginDetails>>()
                if (value != null) {
                    for (loginDetails in value.values) {
                        if (loginDetails.login == loginText) {
                            login.error = "Логин занят"
                            return@addOnSuccessListener
                        }
                    }
                }

                if (!regex.matches(passwordText)) {
                    Toast.makeText(this@RegNextActivity, "Неверный формат пароля", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                if (passwordAgainText != passwordText) {
                    Toast.makeText(this@RegNextActivity, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                // После обработчика валидации переход к работе с данными
                val surname = intent.getStringExtra("surname").toString()
                val name = intent.getStringExtra("name").toString()
                val date = intent.getStringExtra("dateBirth").toString()
                val email = intent.getStringExtra("email").toString()
                val phone = intent.getStringExtra("phone").toString()

                // Генерация уникального идентификатора для пользователя и логина
                val loginUid = Hasher().hash(loginText + Hasher().hash(passwordText))
                val loginDetails = LoginDetails(loginUid, loginText, Hasher().hash(passwordText), "Зритель")
                loginsRef.child(loginUid).setValue(loginDetails)

                val userUid = Hasher().hash("$surname$name$loginText")
                val user = Users(userUid, surname, name, date, email, phone, loginUid)
                usersRef.child(userUid).setValue(user)
                // Переход к активити зрителя и сохранение данных пользователя в SharedPreferences
                goToActivityViewer(loginUid, surname, name, date, email, phone)
            }
        }
    }
    // Метод для перехода к главному активити зрителя
    private fun goToActivityViewer(uid: String, surname: String, name: String, dateBirth: String, email: String, phone: String) {
        editor = sp.edit()
        editor.putString("UID", uid)
        editor.putString("SURNAME", surname)
        editor.putString("NAME", name)
        editor.putString("DATE", dateBirth)
        editor.putString("EMAIL", email)
        editor.putString("PHONE", phone)
        editor.putString("ROLE", "Зритель")
        editor.apply()

        startActivity(Intent(this@RegNextActivity, ViewerActivity::class.java))
        finish()
    }
}