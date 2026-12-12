package com.example.quasar

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue

// Класс активити авторизации
class MainActivity : AppCompatActivity() {
    private val database = Firebase.database
    private val myRef = database.getReference("LoginDetails")
    private val users = database.getReference("Users")

    private lateinit var sp: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        sp = getSharedPreferences("USER", MODE_PRIVATE)

        if (!NetworkCheck.isNetworkAvailable(this@MainActivity)) {
            NetworkCheck.showInternetDialog(this@MainActivity)
        }

        // Проверка пользователя на авторизацию
        if (sp.getString("ROLE", "") != ""){
            val role: String? = sp.getString("ROLE", "")
            val activityClass = if (role == "Зритель") ViewerActivity::class.java else Check_TackerActivity::class.java
            startActivity(Intent(this@MainActivity, activityClass))
            finish()
        }

        val login = findViewById<EditText>(R.id.login)
        val password = findViewById<EditText>(R.id.password)
        val buttonEnter = findViewById<Button>(R.id.enterBtn)

        val buttonReg = findViewById<Button>(R.id.go_to_register)
        // Обработчик кнопки для входа в аккаунт
        buttonEnter.setOnClickListener {

            if (!NetworkCheck.isNetworkAvailable(this@MainActivity)) {
                NetworkCheck.showInternetDialog(this@MainActivity)
            }
            // Проверка логина и пароля в базе данных Firebase
            myRef.addValueEventListener(object: ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    val value = snapshot.getValue<HashMap<String, LoginDetails>>()
                    var isLogged = false
                    if (value != null) {
                        if (login.text.isNotEmpty() && password.text.isNotEmpty()){
                            for (data in value.values){
                                if (login.text.toString() == data.login && Hasher().hash(password.text.toString()) == data.password){
                                    saveUser    (data)
                                    isLogged = true
                                }
                            }
                            if (!isLogged)
                                Toast.makeText(this@MainActivity, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@MainActivity, "Заполните поля", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                }
            })
        }
        // Обработчик кнопки для перехода к регистрации
        buttonReg.setOnClickListener {
            val intent = Intent(this@MainActivity, RegActivity::class.java)
            startActivity(intent)
        }

    }
    // Сохранение данных пользователя в SharedPreferences
    private fun saveUser(log: LoginDetails){
        users.get().addOnSuccessListener {
            val value = it.getValue<HashMap<String, Users>>()
            if (value != null){
                for (data in value.values){
                    if (data.loginDetailsUid == log.uid){
                        editor = sp.edit()
                        editor.putString("UID", data.uid)
                        editor.putString("SURNAME", data.surname)
                        editor.putString("NAME", data.name)
                        editor.putString("DATE", data.dateBirth)
                        editor.putString("EMAIL", data.email)
                        editor.putString("PHONE", data.phone)
                        editor.putString("ROLE", log.role)
                        editor.apply()
                        val activityClass = if (log.role == "Билетёр") Check_TackerActivity::class.java else ViewerActivity::class.java
                        startActivity(Intent(this@MainActivity, activityClass))
                        finish()
                        break
                    }
                }
            }
        }
    }
}