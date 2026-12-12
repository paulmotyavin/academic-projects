
package com.example.quasar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.quasar.databinding.ActivityViewerBinding

// Класс для главного активити зрителей
class ViewerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityViewerBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()
        replaceFragment(RepertoireFragment())
    }

    // Метод для смены фрагментов
    private fun setupBottomNavigation() {
        binding.bottomNavigationChecker1.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.repertuar_viewer -> replaceFragment(RepertoireFragment())
                R.id.tickets_viewer -> replaceFragment(TicketsFragment())
                R.id.profile_viewer -> replaceFragment(ProfileFragment())
            }
            true
        }
    }

    // Метод для функционала нижней панели навигации
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout1, fragment)
            .commit()
    }
}