package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.dobrodel.domain.model.Registration
import com.example.dobrodel.domain.view_model.RegistrationViewModel
import com.example.dobrodel.presentation.ui.components.NetworkNotificationHost
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class RegistrationsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RegistrationsScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationsScreen(
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedRegistrationId by remember { mutableStateOf<Int?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    var qrCodeContent by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val notification by viewModel.notifications.collectAsState(null)

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(VioletBlue)) {
                NetworkNotificationHost(
                    state = notification as? StatusNotification.Network,
                    onDismiss = viewModel::dismissNotification,
                    modifier = Modifier.fillMaxWidth()
                )

                TopAppBar(
                    title = {
                        Text(
                            text = "Мои участия",
                            fontFamily = Stolzl,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = VioletBlue
                    ),
                    modifier = Modifier.shadow(8.dp)
                )
            }
        },
        containerColor = Lavender

    ) { innerPadding ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = state.isLoading),
            onRefresh = { viewModel.loadRegistrations() },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    CustomTabs(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )

                    Crossfade(
                        targetState = selectedTab,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            0 -> RegistrationList(
                                registrations = state.registrations.filter {
                                    it.project.status in listOf(
                                        "PENDING",
                                        "IN_PROGRESS"
                                    )
                                },
                                expandedRegistrationId = expandedRegistrationId,
                                onExpandClick = { id ->
                                    expandedRegistrationId =
                                        if (expandedRegistrationId == id) null else id
                                },
                                onQrClick = { code ->
                                    qrCodeContent = code
                                    showQrDialog = true
                                }
                            )

                            1 -> RegistrationList(
                                registrations = state.registrations.filter {
                                    it.project.status in listOf(
                                        "CANCELED",
                                        "COMPLETED"
                                    )
                                },
                                expandedRegistrationId = expandedRegistrationId,
                                onExpandClick = { id ->
                                    expandedRegistrationId =
                                        if (expandedRegistrationId == id) null else id
                                },
                                onQrClick = { code ->
                                    qrCodeContent = code
                                    showQrDialog = true
                                }
                            )
                        }
                    }
                }

                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Brilliant
                    )
                }

                if (showQrDialog) {
                    FullScreenQrDialog(
                        code = qrCodeContent,
                        onDismiss = { showQrDialog = false },
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(qrCodeContent))
                            scope.launch {
                                snackbarHostState.showSnackbar("Код скопирован в буфер")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RegistrationList(
    registrations: List<Registration>,
    expandedRegistrationId: Int?,
    onExpandClick: (Int) -> Unit,
    onQrClick: (String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (registrations.isEmpty()) {
            item {
                EmptyState(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp)
                )
            }
        }

        items(items = registrations,
            key = { it.id }) { registration ->
            RegistrationCard(
                registration = registration,
                isExpanded = registration.id == expandedRegistrationId,
                onExpandClick = { onExpandClick(registration.id) },
                onQrClick = onQrClick,
                onCardClick = {
                    val intent = Intent(context, DetailProjectActivity::class.java).apply {
                        putExtra("PROJECT_ID", registration.project.id)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = VioletBlue.copy(alpha = 0.6f),
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Нет записей",
            color = VioletBlue.copy(alpha = 0.8f),
            fontFamily = Montserrat,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun RegistrationCard(
    registration: Registration,
    isExpanded: Boolean,
    onExpandClick: () -> Unit,
    onCardClick: () -> Unit,
    onQrClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (registration.status) {
                "CONFIRMED" -> Color(0xFFE8F5E9)
                "CANCELED" -> Color(0xFFFFEBEE)
                "EXPIRED" -> Color(0xFFFFF3E0)
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCardClick() }
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = registration.project.imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        ) {
                            Text(
                                text = registration.project.title,
                                fontFamily = Stolzl,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = VioletBlue,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(Modifier.height(8.dp))

                            StatusChip(status = registration.status)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    ProjectInfoRow(
                        startDate = registration.project.startDate,
                        endDate = registration.project.endDate,
                        category = registration.project.category.name
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(
                        color = VioletBlue.copy(alpha = 0.1f),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegistrationDetailItem(
                        icon = Icons.Default.DateRange,
                        label = "Дата регистрации",
                        value = registration.registrationDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                    )

                    registration.confirmedAt?.let { confirmedAt ->
                        RegistrationDetailItem(
                            icon = Icons.Default.CheckCircle,
                            label = "Подтверждено",
                            value = confirmedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    QrCodeSection(
                        code = registration.code,
                        onClick = { onQrClick(registration.code) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isExpanded) 16.dp else 8.dp)
                    .clickable { onExpandClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Свернуть" else "Развернуть",
                    tint = VioletBlue.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ProjectInfoRow(
    startDate: LocalDateTime,
    endDate: LocalDateTime,
    category: String
) {
    val duration = Duration.between(startDate, endDate)
    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    val durationText = when {
        hours > 0 -> "$hours ч ${minutes} мин"
        minutes > 0 -> "$minutes мин"
        else -> "Менее минуты"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        InfoItem(
            icon = Icons.Default.Schedule,
            title = "Начало",
            value = startDate.format(
                DateTimeFormatter.ofPattern("d MMMM yyyy • HH:mm")
                    .withLocale(Locale("ru"))
            )
        )

        InfoItem(
            icon = Icons.Default.Timer,
            title = "Длительность",
            value = durationText
        )

        InfoItem(
            icon = Icons.Default.Category,
            title = "Категория",
            value = category.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
            }
        )
    }
}

@Composable
private fun InfoItem(icon: ImageVector, title: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(24.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VioletBlue.copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                color = VioletBlue.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = VioletBlue,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QrCodeSection(code: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Brilliant.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            )
            .padding(16.dp)
    ) {
        Text(
            text = "QR-код для входа",
            color = VioletBlue,
            fontFamily = Stolzl,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Brilliant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onClick)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                val qrBitmap = remember {
                    generateQrCodeBitmap(code, 200, 200)
                }

                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier.size(64.dp)
                )

            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = "Код:",
                    color = VioletBlue.copy(alpha = 0.6f),
                    fontFamily = Montserrat,
                    fontSize = 14.sp
                )
                Text(
                    text = code,
                    color = VioletBlue,
                    fontFamily = Montserrat,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(
                onClick = onClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(Brilliant.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = "Показать QR-код",
                    tint = Brilliant,
                    modifier = Modifier.size(24.dp)
                )

            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (icon, text, color) = when (status) {
        "PENDING" -> Triple(Icons.Default.Schedule, "Ожидает подтверждения", Brilliant)
        "CONFIRMED" -> Triple(Icons.Default.Check, "Подтверждено", Color(0xFF4CAF50))
        "CANCELED" -> Triple(Icons.Default.Cancel, "Отменено", Color(0xFFEF5350))
        else -> Triple(Icons.Default.Info, "Просрочено", Color(0xFFFFA726))
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )

        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RegistrationDetailItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VioletBlue.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                color = VioletBlue.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontFamily = Montserrat
            )
            Text(
                text = value,
                color = VioletBlue,
                fontSize = 16.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun FullScreenQrDialog(
    code: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ваш QR-код",
                    fontFamily = Stolzl,
                    fontSize = 24.sp,
                    color = VioletBlue,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                val qrBitmap = remember { generateQrCodeBitmap(code, 400, 400) }
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier.size(250.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Код:",
                            color = VioletBlue.copy(alpha = 0.6f),
                            fontFamily = Montserrat,
                            fontSize = 14.sp
                        )
                        Text(
                            text = code,
                            color = VioletBlue,
                            fontFamily = Montserrat,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Brilliant.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Копировать код",
                            tint = Brilliant,
                            modifier = Modifier.size(24.dp)
                        )

                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brilliant,
                        contentColor = Color.White
                    )
                ) {
                    Text("Закрыть", fontFamily = Montserrat)
                }
            }
        }
    }
}

@Composable
private fun CustomTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf("Активные", "Архив")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEachIndexed { index, title ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selectedTab == index) Brilliant.copy(alpha = 0.2f)
                        else Color.Transparent
                    )
                    .border(
                        1.dp,
                        if (selectedTab == index) Brilliant
                        else Color.Transparent,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = if (selectedTab == index) Brilliant else VioletBlue.copy(alpha = 0.6f),
                    fontFamily = Montserrat,
                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

fun generateQrCodeBitmap(content: String, width: Int, height: Int): Bitmap {
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
    for (x in 0 until width) {
        for (y in 0 until height) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            )
        }
    }
    return bitmap
}