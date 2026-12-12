package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.dobrodel.presentation.ui.components.YandexMap
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapSelectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DobroDelTheme {
                val context = LocalContext.current
                var selectedPoint by remember { mutableStateOf<Point?>(null) }
                var address by remember { mutableStateOf("") }

                YandexMap(
                    modifier = Modifier.fillMaxSize(),
                    onLocationSelected = { point, addr ->
                        selectedPoint = point
                        address = addr
                    },
                    showBackButton = true,
                    onBack = { finish() },
                    onConfirm = {
                        selectedPoint?.let {
                            val resultIntent = Intent().apply {
                                putExtra("latitude", it.latitude)
                                putExtra("longitude", it.longitude)
                                putExtra("address", address)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        }
                    }
                )
            }
        }
    }
}