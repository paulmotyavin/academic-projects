package com.example.quasar

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        //Объявление анимации, которая будет появляться при открытии приложения
        val lottie = findViewById<LottieAnimationView>(R.id.lottie_animation)
        lottie.playAnimation()

        // После задержки в 3 секунды переход на следующее активити
        Handler().postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
           this@SplashActivity.overridePendingTransition(0, R.anim.animate_fade_exit)
            finish()
        }, 3000)

    }
}