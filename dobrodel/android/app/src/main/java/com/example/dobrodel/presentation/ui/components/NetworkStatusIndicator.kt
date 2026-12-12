package com.example.dobrodel.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

@Composable
fun NetworkStatusIndicator(isConnected: Boolean) {
    val systemUiController = rememberSystemUiController()
    val backgroundColor by animateColorAsState(
        targetValue = if (isConnected) Color.Transparent else Color(0xFFB00020),
        animationSpec = tween(300)
    )

    val (restoredVisible, setRestoredVisible) = remember { mutableStateOf(false) }

    LaunchedEffect(isConnected) {
        if (isConnected) {
            setRestoredVisible(true)
            delay(2000)
            setRestoredVisible(false)
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Уведомление о восстановлении соединения
        AnimatedVisibility(
            visible = restoredVisible,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            StatusMessage(
                message = "Соединение восстановлено",
                color = VioletBlue,
                icon = Icons.Default.CheckCircle
            )
        }

        // Уведомление об ошибке сети
        AnimatedVisibility(
            visible = !isConnected,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            StatusMessage(
                message = "Отсутствует интернет-соединение",
                color = Color(0xFFB00020),
                icon = Icons.Default.SignalWifiOff
            )
        }
    }

    LaunchedEffect(isConnected) {
        systemUiController.setStatusBarColor(
            color = backgroundColor,
            darkIcons = isConnected
        )
    }
}

// Общий компонент для сообщений
@Composable
fun StatusMessage(
    message: String,
    color: Color,
    icon: ImageVector
) {
    Card(
        modifier = Modifier
            .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = message,
                color = Color.White,
                fontSize = 14.sp,
                fontFamily = Montserrat
            )
        }
    }
}