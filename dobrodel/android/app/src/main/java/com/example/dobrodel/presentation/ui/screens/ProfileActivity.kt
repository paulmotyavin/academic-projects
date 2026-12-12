package com.example.dobrodel.presentation.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.dobrodel.BuildConfig
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.dobrodel.R
import com.example.dobrodel.domain.model.Certificate
import com.example.dobrodel.domain.model.DetailOrganization
import com.example.dobrodel.domain.model.DetailUser
import com.example.dobrodel.domain.view_model.AuthViewModel
import com.example.dobrodel.domain.view_model.OrganizationViewModel
import com.example.dobrodel.domain.view_model.RegistrationViewModel
import com.example.dobrodel.domain.view_model.UserViewModel
import com.example.dobrodel.presentation.ui.components.DocumentItem
import com.example.dobrodel.presentation.ui.components.ErrorSuccessNotifications
import com.example.dobrodel.presentation.ui.components.NetworkNotificationHost
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Rajah
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.image.cropview.CropType
import com.image.cropview.EdgeType
import com.image.cropview.ImageCrop
import formatPhone
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfileScreen()
        }
    }
}

@Composable
fun ProfileScreen(
    userViewModel: UserViewModel = hiltViewModel(),
    organizationViewModel: OrganizationViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    registrationViewModel: RegistrationViewModel = hiltViewModel()
) {
    val userState by userViewModel.state.collectAsState()
    val orgState by organizationViewModel.state.collectAsState()
    var showSupportDialog by remember { mutableStateOf(false) }
    val notification by userViewModel.notifications.collectAsState(null)


    val points = userState.user?.points ?: 0
    val completedEvents = registrationViewModel.completedEventsCount
    val totalHours = registrationViewModel.totalHours

    val context = LocalContext.current

    val dialogModifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .clip(RoundedCornerShape(32.dp))

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    var showCropDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val bitmap = remember { mutableStateOf<Bitmap?>(null) }
    var imageCrop by remember { mutableStateOf<ImageCrop?>(null) }

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            showCropDialog = true
            bitmap.value = loadBitmapFromUri(context, it)
            bitmap.value?.let { bmp ->
                imageCrop = ImageCrop(bmp)
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) pickImage.launch("image/*")
    }

    val checkPermissions = {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            pickImage.launch("image/*")
        } else {
            launcher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    LaunchedEffect(userState.successMessage, userState.error) {
        if (userState.successMessage != null || userState.error != null) {
            delay(3000)
            userViewModel.clearMessages()
        }
    }

    val scrollState = rememberScrollState()
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val density = LocalDensity.current

    // Рассчитываем позицию уведомления
    val notificationOffset by remember {
        derivedStateOf {
            val maxOffset = with(density) {
                (screenHeight - 100.dp).toPx() // 100.dp - примерная высота уведомления
            }
            scrollState.value.coerceIn(0, maxOffset.toInt())
        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = remember { SnackbarHostState() }) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(Lavender)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                NetworkNotificationHost(
                    state = notification as? StatusNotification.Network,
                    onDismiss = userViewModel::dismissNotification,
                    modifier = Modifier.fillMaxWidth()
                )

            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Lavender)
            ) {
                Column()
                {
                    ProfileHeader(
                        user = userState.user,
                        onAvatarClick = { checkPermissions() }
                    )
                    UserInfoSection(
                        user = userState.user,
                        onAddEmailClick = { showEmailDialog = true },
                        onChangePasswordClick = { showPasswordDialog = true }
                    )
                    Spacer(
                        modifier = Modifier
                            .height(24.dp)
                            .padding(padding)
                    )

                    when (userState.user?.role) {
                        "ORGANIZER" -> OrganizationInfoSection(organization = orgState.organization)
                        else -> VolunteerInfoSection(
                            points = points,
                            completedEvents = completedEvents,
                            totalHours = totalHours
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    LogoutButton { showLogoutDialog = true }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                ErrorSuccessNotifications(
                    modifier = Modifier
                        .offset(y = with(density) { notificationOffset.toDp() })
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    error = notification as? StatusNotification.Error,
                    success = notification as? StatusNotification.Success,
                    onDismiss = userViewModel::dismissNotification
                )

                SupportFAB(
                    onClick = { showSupportDialog = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                )
            }

            if (showCropDialog) {
                AvatarCropDialog(
                    imageCrop = imageCrop,
                    onDismiss = { showCropDialog = false },
                    onConfirm = {
                        val cropped = imageCrop!!.onCrop()
                        cropped.let { bmp ->
                            val uri = saveBitmapToCache(context, bmp)
                            uri?.let {
                                userViewModel.updateAvatar(it)
                                showCropDialog = false
                            }
                        }
                    },
                    modifier = dialogModifier
                )

            }

            if (showLogoutDialog) {
                LogoutConfirmationDialog(
                    onDismiss = { showLogoutDialog = false },
                    onConfirm = {
                        authViewModel.logout()
                        context.startActivity(Intent(context, AuthActivity::class.java))
                        (context as Activity).finish()
                    }
                )
            }

            if (showEmailDialog) {
                EmailDialog(
                    currentEmail = userState.user?.email,
                    onDismiss = { showEmailDialog = false },
                    onConfirm = { newEmail ->
                        userViewModel.updateEmail(newEmail)
                        showEmailDialog = false
                    },
                    dialogModifier = dialogModifier
                )
            }

            if (showPasswordDialog) {
                PasswordDialog(
                    onDismiss = { showPasswordDialog = false },
                    onConfirm = { oldPass, newPass ->
                        userViewModel.updatePassword(oldPass, newPass)
                        showPasswordDialog = false
                    },
                    dialogModifier = dialogModifier
                )
            }

            if (showSupportDialog) {
                SupportDialog(
                    onDismiss = { showSupportDialog = false },
                    onCopy = {
                        val clipboard = ContextCompat.getSystemService(
                            context,
                            ClipboardManager::class.java
                        )
                        clipboard?.setPrimaryClip(
                            ClipData.newPlainText(
                                "Telegram Bot",
                                "@good_del_bot"
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SupportFAB(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .size(56.dp)
            .shadow(12.dp, shape = CircleShape, clip = true)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = Brilliant,
        shape = CircleShape,
        tonalElevation = 8.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.background(Brilliant.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = "Служба поддержки",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SupportDialog(
    onDismiss: () -> Unit,
    onCopy: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Brilliant.copy(alpha = 0.1f), CircleShape)
                            .border(2.dp, Brilliant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = Brilliant,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Нужна помощь?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VioletBlue,
                    fontFamily = Stolzl,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Напишите нам в Telegram-бот, мы ответим в ближайшее время",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VioletBlue.copy(alpha = 0.8f),
                    fontFamily = Montserrat,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCopy)
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Brilliant.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Brilliant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.telegram_logo),
                            contentDescription = null,
                            tint = Brilliant,
                            modifier = Modifier.size(24.dp)
                        )

                        Column {
                            Text(
                                text = "Телеграм Бот",
                                color = VioletBlue.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                fontFamily = Montserrat
                            )
                            Text(
                                text = "@good_del_bot",
                                color = Brilliant,
                                fontSize = 16.sp,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            if (BuildConfig.TELEGRAM_URL.isBlank()) return@TextButton
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(BuildConfig.TELEGRAM_URL)
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = Brilliant.copy(alpha = 0.1f)
                        )
                    ) {
                        Text(
                            "Перейти",
                            color = Brilliant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Закрыть",
                            color = VioletBlue.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarCropDialog(
    imageCrop: ImageCrop?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier.background(Color.White),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Настройте аватар",
                    fontSize = 24.sp,
                    fontFamily = Stolzl,
                    color = VioletBlue,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                imageCrop?.ImageCropView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    cropType = CropType.PROFILE_CIRCLE,
                    edgeType = EdgeType.SQUARE,
                    guideLineColor = Color.LightGray,
                    edgeCircleSize = 8.dp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = VioletBlue
                        ),
                        border = BorderStroke(1.dp, VioletBlue.copy(alpha = 0.3f)),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text("Отмена", fontFamily = Montserrat, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Brilliant,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Сохранить", fontFamily = Montserrat, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        }
    } catch (e: Exception) {
        null
    }
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri? {
    return try {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File.createTempFile(
            "avatar_${System.currentTimeMillis()}",
            ".png",
            dir
        ).apply { deleteOnExit() }

        FileOutputStream(file).use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                throw IOException("Failed to compress bitmap")
            }
        }

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        ).also {
            Log.d("AvatarSave", "File saved: ${it.path}")
        }
    } catch (e: Exception) {
        Log.e("AvatarSave", "Error saving bitmap: ${e.message}")
        null
    }
}

@Composable
private fun ProfileHeader(user: DetailUser?, onAvatarClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.headlineLarge,
            fontFamily = Stolzl,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = VioletBlue,
            modifier = Modifier
                .padding(bottom = 24.dp)

        )

        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    onClick = { onAvatarClick() }
                )
                .shadow(16.dp, shape = CircleShape)
                .background(Brilliant.copy(alpha = 0.2f), CircleShape)
                .border(2.dp, Brilliant, CircleShape)
        ) {
            AsyncImage(
                model = user?.avatarUrl ?: R.drawable.icon_app_cir,
                contentDescription = "User Avatar",
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.icon_app_cir),
                placeholder = painterResource(R.drawable.icon_app_cir)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "${user?.surname ?: ""} ${user?.name ?: "Гость"}",
            fontFamily = Stolzl,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VioletBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        RoleBadge(role = user?.role ?: "VOLUNTEER")
    }
}

@Composable
private fun RoleBadge(role: String) {
    val (text, color) = when (role) {
        "ORGANIZER" -> "Организатор" to Rajah
        else -> "Волонтёр" to Brilliant
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = Montserrat,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun UserInfoSection(
    user: DetailUser?,
    onAddEmailClick: () -> Unit,
    onChangePasswordClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            SectionTitle("Личная информация")

            InfoRow(
                icon = Icons.Default.DateRange,
                title = "Дата рождения",
                value = user?.birthDate?.let { dateString ->
                    val date = SimpleDateFormat("yyyy-MM-dd").parse(dateString)
                    SimpleDateFormat("d MMMM yyyy", Locale("ru")).format(date)
                } ?: "Не указана"
            )

            InfoRow(
                icon = Icons.Default.Phone,
                title = "Телефон",
                value = user?.phone?.formatPhone() ?: "Не указан"
            )

            Column {
                InfoRow(
                    icon = Icons.Default.Email,
                    title = "Email",
                    value = user?.email ?: "Не указан",
                    trailingContent = if (user?.email.isNullOrEmpty()) {
                        {
                            TextButton(
                                onClick = onAddEmailClick,
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    "Добавить",
                                    color = Brilliant,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else null
                )

                SecurityActionItem(
                    icon = Icons.Default.Lock,
                    title = "Безопасность аккаунта",
                    onClick = onChangePasswordClick
                )
            }
        }
    }
}

@Composable
private fun SecurityActionItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = VioletBlue.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VioletBlue,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(16.dp))

            Text(
                text = title,
                color = VioletBlue,
                fontSize = 16.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Brilliant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun EmailDialog(
    currentEmail: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    dialogModifier: Modifier
) {
    var email by remember { mutableStateOf(currentEmail ?: "") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = dialogModifier,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = currentEmail.isNullOrEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Brilliant,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = if (currentEmail.isNullOrEmpty()) "Добавьте email" else "Изменить email",
                    style = MaterialTheme.typography.titleLarge,
                    color = VioletBlue,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                OutlinedTextField(
                    value = email,
                    singleLine = true,
                    onValueChange = {
                        email = it
                        isError = !Patterns.EMAIL_ADDRESS.matcher(it).matches()
                    },
                    label = { Text("Email") },
                    isError = isError,
                    leadingIcon = {
                        Icon(Icons.Default.Email, null, tint = VioletBlue)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorContainerColor = Color.White,
                        focusedIndicatorColor = Brilliant,
                        unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                        focusedLabelColor = Brilliant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = Montserrat,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                )

                if (isError) {
                    Text(
                        "Некорректный формат email",
                        color = Color(0xFFD32F2F),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { onConfirm(email) },
                    enabled = email.isNotBlank() && !isError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brilliant,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.2f),
                        disabledContentColor = Color.Gray
                    )
                ) {
                    Text("Подтвердить", fontFamily = Montserrat)
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отмена", color = VioletBlue)
                }
            }
        }
    }
}

@Composable
private fun PasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
    dialogModifier: Modifier
) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var oldPassVisible by remember { mutableStateOf(false) }
    var newPassVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = dialogModifier,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(40.dp)
                )

                Text(
                    text = "Смена пароля",
                    style = MaterialTheme.typography.titleLarge,
                    color = VioletBlue,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                PasswordTextField(
                    value = oldPass,
                    onValueChange = { oldPass = it },
                    label = "Текущий пароль",
                    visibility = oldPassVisible,
                    onVisibilityChange = { oldPassVisible = it }
                )

                PasswordTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = "Новый пароль",
                    visibility = newPassVisible,
                    onVisibilityChange = { newPassVisible = it }
                )

                PasswordTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = "Подтвердите пароль",
                    visibility = confirmPassVisible,
                    isError = showError,
                    onVisibilityChange = { confirmPassVisible = it }
                )

                AnimatedVisibility(
                    visible = showError,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        "Пароли не совпадают или слишком короткие",
                        color = Color(0xFFD32F2F),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        if (newPass == confirmPass && newPass.length >= 6) {
                            onConfirm(oldPass, newPass)
                        } else {
                            showError = true
                        }
                    },
                    enabled = oldPass.isNotBlank() && newPass.isNotBlank() && confirmPass.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brilliant,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.2f),
                        disabledContentColor = Color.Gray
                    )
                ) {
                    Text("Изменить пароль", fontFamily = Montserrat)
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отмена", color = VioletBlue)
                }
            }
        }
    }
}


@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visibility: Boolean,
    isError: Boolean = false,
    onVisibilityChange: (Boolean) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = isError,
        visualTransformation = if (visibility) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { onVisibilityChange(!visibility) }) {
                Icon(
                    imageVector = if (visibility) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = VioletBlue.copy(alpha = 0.6f)
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            errorContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = if (isError) Color.Red else Brilliant,
            unfocusedIndicatorColor = if (isError) Color.Red else VioletBlue.copy(
                alpha = 0.3f
            ),
            focusedLabelColor = if (isError) Color.Red else Brilliant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        textStyle = TextStyle(
            fontFamily = Montserrat,
            fontSize = 16.sp,
            color = Color.Gray
        )
    )
}

@Composable
private fun VolunteerInfoSection(
    points: Int,
    completedEvents: Int,
    totalHours: Long,
    userViewModel: UserViewModel = hiltViewModel()
) {
    val certificates by userViewModel.certificates.collectAsState(emptyList())
    val context = LocalContext.current

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        StatsCard(
            points = points,
            completedEvents = completedEvents,
            totalHours = totalHours
        )
        Spacer(modifier = Modifier.height(24.dp))
        CertificatesSection(certificates = certificates) { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
        Spacer(modifier = Modifier.height(24.dp))
        AchievementsSection()
    }
}

@Composable
private fun CertificatesSection(
    certificates: List<Certificate>,
    onCertificateClick: (String) -> Unit
) {
    val scrollState = rememberLazyListState()
    val currentIndex by remember {
        derivedStateOf { scrollState.firstVisibleItemIndex }
    }

    val pagerState = rememberPagerState(pageCount = { certificates.size })

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionTitle("Мои сертификаты")

                Text(
                    text = "${pagerState.currentPage + 1}/${certificates.size}",
                    color = VioletBlue.copy(alpha = 0.6f),
                    fontFamily = Montserrat,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (certificates.isEmpty()) {
                EmptyCertificatesPlaceholder()
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    pageSpacing = 16.dp,
                ) { page ->
                    CertificateCard(
                        certificate = certificates[page],
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        onClick = { onCertificateClick(certificates[page].fileUrl) }
                    )
                }

                PagerIndicator(
                    total = certificates.size,
                    current = pagerState.currentPage,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun CertificateCard(
    certificate: Certificate,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
)  {
    val formatter = remember {
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("ru"))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Brilliant.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, Brilliant.copy(alpha = 0.2f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = certificate.projectTitle,
                    color = VioletBlue,
                    fontFamily = Stolzl,
                    fontSize = 18.sp,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            InfoRow(
                icon = Icons.Default.Business,
                title = "Организация",
                value = certificate.organizationName,
                iconColor = VioletBlue.copy(alpha = 0.6f)
            )

            InfoRow(
                icon = Icons.Default.DateRange,
                title = "Дата получения",
                value = certificate.createdAt.format(formatter),
                iconColor = VioletBlue.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Посмотреть →",
                    color = Brilliant,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun PagerIndicator(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(total) { index ->
            val color = if (index == current) Brilliant else Brilliant.copy(alpha = 0.2f)
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
                    .padding(2.dp)
            )
            if (index < total - 1) Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

@Composable
private fun EmptyCertificatesPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AssignmentTurnedIn,
            contentDescription = null,
            tint = Brilliant.copy(alpha = 0.3f),
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Здесь будут ваши сертификаты",
            color = VioletBlue.copy(alpha = 0.6f),
            fontFamily = Montserrat,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Участвуйте в мероприятиях и получайте сертификаты",
            color = VioletBlue.copy(alpha = 0.4f),
            fontFamily = Montserrat,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

fun String.formatDate(inputPattern: String, outputPattern: String): String {
    return try {
        val inputFormat = SimpleDateFormat(inputPattern, Locale.getDefault())
        val date = inputFormat.parse(this)
        val outputFormat = SimpleDateFormat(outputPattern, Locale("ru"))
        outputFormat.format(date)
    } catch (e: Exception) {
        this
    }
}

@Composable
private fun StatsCard(
    points: Int,
    completedEvents: Int,
    totalHours: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            SectionTitle("Статистика")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    title = "Баллы",
                    value = points.toString(),
                    color = Brilliant
                )
                StatItem(
                    title = "Мероприятия",
                    value = completedEvents.toString(),
                    color = Rajah
                )
                StatItem(
                    title = "Часы",
                    value = totalHours.toString(),
                    color = VioletBlue
                )
            }
        }
    }
}

@Composable
private fun StatItem(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontSize = 22.sp,
            fontFamily = Stolzl,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = title,
            color = VioletBlue.copy(alpha = 0.6f),
            fontSize = 14.sp,
            fontFamily = Montserrat
        )
    }
}

@Composable
private fun OrganizationInfoSection(organization: DetailOrganization?) {
    var showOrgDetails by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable { showOrgDetails = true },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            SectionTitle("Организация")

            InfoRow(
                icon = Icons.Default.Business,
                title = "Название",
                value = organization?.name ?: "Не указано"
            )

            InfoRow(
                icon = when (organization?.status) {
                    "CONFIRMED" -> Icons.Default.Verified
                    "PENDING" -> Icons.Default.Schedule
                    "CANCELED" -> Icons.Default.Cancel
                    else -> Icons.Default.HelpOutline
                },
                title = "Статус",
                value = when (organization?.status) {
                    "CONFIRMED" -> "Подтверждена"
                    "PENDING" -> "На рассмотрении"
                    "CANCELED" -> "Отклонена"
                    else -> "Статус неизвестен"
                },
                iconColor = animateColorAsState(
                    when (organization?.status) {
                        "CONFIRMED" -> Color(0xFF4CAF50)
                        "PENDING" -> Color(0xFFFFC107)
                        "CANCELED" -> Color(0xFFF44336)
                        else -> Color.LightGray
                    }
                ).value
            )
        }
    }

    if (showOrgDetails) {
        OrganizationDetailsDialog(
            organization = organization,
            onDismiss = { showOrgDetails = false }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(bottom = 16.dp),
        fontFamily = Stolzl,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = VioletBlue,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    value: String,
    iconColor: Color = VioletBlue,
    trailingContent: @Composable (() -> Unit)? = null // Добавляем новый параметр
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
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

        // Добавляем trailing content
        trailingContent?.invoke()
    }
}

@Composable
private fun LogoutButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Brilliant,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(8.dp)
    ) {
        Text(
            text = "Выйти из аккаунта",
            fontFamily = Montserrat,
            fontSize = 16.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = null,
                tint = Brilliant,
                modifier = Modifier
                    .size(48.dp)
                    .padding(bottom = 16.dp)
            )

            Text(
                text = "Выйти из аккаунта?",
                fontFamily = Stolzl,
                fontSize = 24.sp,
                color = VioletBlue
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Brilliant
                    ),
                    border = BorderStroke(1.dp, Brilliant),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Text("Отмена")
                }

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brilliant,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Text("Выйти")
                }
            }
        }
    }
}

@Composable
private fun AchievementsSection() {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = {
                    val intent = Intent(context, AchievementsActivity::class.java)
                    context.startActivity(intent)
                }
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Заголовок как в других секциях
            Text(
                text = "Достижения",
                modifier = Modifier.padding(bottom = 16.dp),
                fontFamily = Stolzl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VioletBlue,
                textAlign = TextAlign.Center
            )

            // Иконка с анимацией при нажатии
            Surface(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                color = Brilliant.copy(alpha = 0.1f),
                shape = CircleShape,
                border = BorderStroke(2.dp, Brilliant.copy(alpha = 0.3f))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = Brilliant,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            // Текст-описание
            Text(
                text = "Посмотреть все достижения",
                color = VioletBlue.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 16.dp)
            )

            // Декоративные элементы
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Brilliant.copy(alpha = 0.3f))
                    )
                }
            }
        }
    }
}

@Composable
private fun OrganizationDetailsDialog(
    organization: DetailOrganization?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Информация об организации",
                    fontFamily = Stolzl,
                    fontSize = 24.sp,
                    color = VioletBlue,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    title = "Описание",
                    value = organization?.description ?: "Нет описания",
                    icon = Icons.Default.Info
                )

                InfoRow(
                    title = "Контакты",
                    value = organization?.contact_phone?.formatPhone() ?: "Не указан",
                    icon = Icons.Default.Phone
                )

                InfoRow(
                    title = "Email",
                    value = organization?.contact_email ?: "Не указан",
                    icon = Icons.Default.Email
                )

                organization?.documents?.let { urls ->
                    if (urls.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Документы",
                            fontFamily = Stolzl,
                            fontSize = 18.sp,
                            color = VioletBlue,
                            fontWeight = FontWeight.Bold
                        )

                        urls.forEach { url ->
                            DocumentItem(
                                url = url,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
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