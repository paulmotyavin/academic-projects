package com.example.quasar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.quasar.databinding.ActivityCheckTackerBinding

// Класс для основного активити билтёров
class Check_TackerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckTackerBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckTackerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()
        replaceFragment(HomeFragment())
    }
    // Метод для смены фрагментов
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout, fragment)
            .commit()
    }

    // Метод для функционала нижней панели навигации
    private fun setupBottomNavigation() {
        binding.bottomNavigationChecker.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home_ticket -> replaceFragment(HomeFragment())
                R.id.profile_ticket -> replaceFragment(ProfileFragment())
            }
            true
        }
    }
}