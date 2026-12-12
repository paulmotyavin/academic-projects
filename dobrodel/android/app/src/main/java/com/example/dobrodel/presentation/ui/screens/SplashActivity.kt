package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.dobrodel.R
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    @Inject
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                val context = LocalContext.current
                LottieAnimation(
                    onAnimationComplete = {
                        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
                            handleDeepLink(intent)
                        } else {
                            val role = sharedPreferences.getString("USER_ROLE", null)
                            println(role)
                            val intent = when (role) {
                                "VOLUNTEER" -> Intent(context, VolunteerActivity::class.java)
                                "ORGANIZER" -> Intent(context, OrganizerActivity::class.java)
                                else -> Intent(context, AuthActivity::class.java)
                            }
                            startActivity(intent)
                            finish()
                        }
                    }
                )
            }
        }
    }

    private fun handleDeepLink(intent: Intent) {
        intent.data?.let { uri ->
            when {

                uri.scheme == "https" && uri.host == "dobrodel.fun" -> {
                    handleWebUrl(uri)
                }
            }
        }
    }

    private fun handleWebUrl(uri: Uri) {
        val pathSegments = uri.pathSegments
        if (pathSegments.size >= 2 && pathSegments[0] == "project") {
            val projectId = pathSegments[1].toIntOrNull()
            projectId?.let { openProjectDetails(it) }
        }
    }

    private fun openProjectDetails(projectId: Int) {
        val role = sharedPreferences.getString("USER_ROLE", null)
        val mainIntent = when (role) {
            "VOLUNTEER" -> Intent(this, VolunteerActivity::class.java)
            "ORGANIZER" -> Intent(this, OrganizerActivity::class.java)
            else -> Intent(this, AuthActivity::class.java)
        }.apply {
            putExtra("PROJECT_ID", projectId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(mainIntent)
        finish()
    }
}

@Composable
fun LottieAnimation(onAnimationComplete: () -> Unit) {

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.splashscreen))

    val progress by animateLottieCompositionAsState(
        isPlaying = true,
        composition = composition,
        iterations = 1,
        speed = 1f
    )

    if (progress == 1f) {
        LaunchedEffect(Unit) {
            onAnimationComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        com.airbnb.lottie.compose.LottieAnimation(
            composition = composition,
            progress = { progress }
        )
    }

}
