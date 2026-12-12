package com.example.dobrodel.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

sealed class StatusNotification {
    abstract val duration: Long

    data class Error(
        val message: String,
        override val duration: Long = 3000L,
        val dismissible: Boolean = true
    ) : StatusNotification()

    data class Success(
        val message: String,
        override val duration: Long = 3000L
    ) : StatusNotification()

    data class Network(
        val connected: Boolean,
        override val duration: Long = if (connected) 3000L else Long.MAX_VALUE
    ) : StatusNotification()
}

@Composable
fun NetworkNotificationHost(
    state: StatusNotification.Network?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val systemUiController = rememberSystemUiController()
    var isVisible by remember { mutableStateOf(false) }
    val currentState = rememberUpdatedState(state)
    val defaultStatusBarColor = VioletBlue

    LaunchedEffect(state) {
        if (state != null) {
            systemUiController.setStatusBarColor(
                color = if (state.connected) Color(0xFF4CAF50) else Color(0xFFE57373),
                darkIcons = false
            )

            isVisible = true

            if (state.connected) {
                delay(2000)
                if (currentState.value == state) {
                    isVisible = false
                    onDismiss()
                    systemUiController.setStatusBarColor(
                        color = defaultStatusBarColor,
                        darkIcons = false
                    )
                }
            }
        } else {
            systemUiController.setStatusBarColor(
                color = defaultStatusBarColor,
                darkIcons = false
            )
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            initialOffsetY = { -it }
        ) + fadeIn(animationSpec = tween(300)),
        exit = slideOutVertically(
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            targetOffsetY = { -it }
        ) + fadeOut(animationSpec = tween(300)),
        modifier = modifier
    ) {
        NetworkNotification(connected = state?.connected ?: false)
    }

    DisposableEffect(Unit) {
        onDispose {
            systemUiController.setStatusBarColor(
                color = defaultStatusBarColor,
                darkIcons = false
            )
        }
    }
}

@Composable
private fun NetworkNotification(connected: Boolean) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (connected) Color(0xFF4CAF50) else Color(0xFFE57373)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (connected) Icons.Default.CheckCircle else Icons.Default.SignalWifiOff,
                contentDescription = null,
                tint = Color.White
            )
            Text(
                text = if (connected) "Соединение восстановлено" else "Нет интернет-соединения",
                color = Color.White,
                fontFamily = Montserrat,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun ErrorSuccessNotifications(
    error: StatusNotification.Error?,
    success: StatusNotification.Success?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            error?.let {
                ErrorMessage(
                    message = it.message,
                    onDismiss = { onDismiss() },
                    duration = it.duration
                )
            }
        }

        AnimatedVisibility(
            visible = success != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            success?.let {
                SuccessMessage(message = it.message)
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String, onDismiss: () -> Unit,
                         duration: Long) {
    LaunchedEffect(Unit) {
        delay(duration)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Brilliant),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )

                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SuccessMessage(message: String) {
    Surface(
        color = VioletBlue,
        tonalElevation = 8.dp,
        shadowElevation = 16.dp,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                color = Color.White,
                fontFamily = Montserrat
            )
        }
    }
}