package com.example.dobrodel.presentation.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.dobrodel.BuildConfig
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.example.dobrodel.R
import com.example.dobrodel.domain.model.CardUser
import com.example.dobrodel.domain.model.DetailProject
import com.example.dobrodel.domain.model.Location
import com.example.dobrodel.domain.model.ProjectReview
import com.example.dobrodel.domain.model.SimpleOrganization
import com.example.dobrodel.domain.model.SimpleRegistration
import com.example.dobrodel.domain.model.Tag
import com.example.dobrodel.domain.view_model.DetailProjectViewModel
import com.example.dobrodel.presentation.ui.components.createVectorIconBitmap
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.example.dobrodel.presentation.ui.theme.YellowBright
import com.example.type.ProjectReviewInput
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class DetailProjectActivity : ComponentActivity() {
    @Inject
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapKitFactory.initialize(this)
        val projectId = intent.getIntExtra("PROJECT_ID", -1)
        val currentUserId = sharedPreferences.getInt("USER_ID", -1)

        if (currentUserId == -1) {
            val projectId = intent.getIntExtra("PROJECT_ID", -1)
            val authIntent = Intent(this, AuthActivity::class.java).apply {
                putExtra("PROJECT_ID", projectId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(authIntent)
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                DetailProjectScreen(
                    projectId = projectId,
                    onBack = { finish() },
                    onScanTickets = { /* Scan logic */ },
                    onShowQR = { /* QR logic */ },
                    sharedPreferences = sharedPreferences
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProjectScreen(
    projectId: Int,
    onBack: () -> Unit,
    viewModel: DetailProjectViewModel = hiltViewModel(),
    onScanTickets: () -> Unit,
    onShowQR: () -> Unit,
    sharedPreferences: SharedPreferences
) {
    var showCancelProject by remember { mutableStateOf(false) }
    var showCancelParticipation by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showQrDialog by remember { mutableStateOf(false) }
    var qrCodeContent by remember { mutableStateOf("") }

    val editProjectLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.loadProject(projectId)
        }
    }
    val toastMessage by viewModel.toastMessage.collectAsState()
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val currentUserId = sharedPreferences.getInt("USER_ID", -1)

    LaunchedEffect(toastMessage) {
        toastMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    LaunchedEffect(currentUserId) {
        if (currentUserId == -1) {
            context.startActivity(Intent(context, AuthActivity::class.java))
            (context as? Activity)?.finish()
        }
    }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    if (showQrDialog) {
        FullScreenQrDialog(
            code = qrCodeContent,
            onDismiss = { showQrDialog = false },
            onCopy = {
                clipboardManager.setText(AnnotatedString(qrCodeContent))
                scope.launch { snackbarHostState.showSnackbar("Код скопирован в буфер") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.project?.title ?: "Загрузка...",
                        fontFamily = Stolzl,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    val showQRActions = state.project?.status in listOf("PENDING", "IN_PROGRESS")

                    if (showQRActions) {
                        if (state.project?.organizer?.id == currentUserId) {
                            IconButton(onClick = {
                                val intent = Intent(context, QrScannerActivity::class.java).apply {
                                    putExtra("PROJECT_ID", projectId)
                                }
                                context.startActivity(intent)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Сканировать QR-код",
                                    tint = Color.White
                                )
                            }
                        } else {

                            val userRegistration = state.project?.registrations
                                ?.firstOrNull { it.user.id == currentUserId }
                            if (userRegistration != null) {
                                IconButton(onClick = {

                                    userRegistration?.code?.let { code ->
                                        qrCodeContent = code
                                        showQrDialog = true
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = "Показать QR-код",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (state.project?.organizer?.id == currentUserId && state.project?.status == "PENDING") {
                        IconButton(onClick = {
                            val intent = Intent(context, EditProjectActivity::class.java).apply {
                                putExtra("PROJECT_ID", projectId)
                            }
                            editProjectLauncher.launch(intent)
                        }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Редактировать",
                                tint = Color.White
                            )
                        }
                    }
                },
                modifier = Modifier.background(Brilliant),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VioletBlue
                )
            )
        }
    ) { padding ->

        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                when {
                    state.isLoading -> FullScreenLoader()
                    state.error != null -> ErrorState(message = state.error!!) {
                        viewModel.loadProject(
                            projectId
                        )
                    }

                    else -> state.project?.let { project ->
                        ProjectContent(
                            project = project,
                            viewModel = viewModel,
                            sharedPreferences = sharedPreferences,
                            onCancelProject = { showCancelProject = true },
                            onCancelParticipation = { showCancelParticipation = true },
                            modifier = Modifier
                        )
                    }
                }
            }
        }

        if (showCancelProject) {
            CancelConfirmationBottomSheet(
                title = "Отмена проекта",
                text = "Вы уверены, что хотите отменить этот проект?",
                onConfirm = {
                    viewModel.cancelProject(projectId)
                    showCancelProject = false
                },
                onDismiss = { showCancelProject = false }
            )
        }

        if (showCancelParticipation) {
            CancelConfirmationBottomSheet(
                title = "Отмена участия",
                text = "Вы уверены, что хотите отменить свое участие?",
                onConfirm = {
                    viewModel.cancelParticipation(projectId)
                    showCancelParticipation = false
                },
                onDismiss = { showCancelParticipation = false }
            )
        }
    }
}

@Composable
private fun ProjectContent(
    project: DetailProject,
    viewModel: DetailProjectViewModel,
    modifier: Modifier = Modifier,
    onCancelProject: () -> Unit,
    onCancelParticipation: () -> Unit,
    sharedPreferences: SharedPreferences
) {
    val context = LocalContext.current
    val currentUserId = sharedPreferences.getInt("USER_ID", -1)
    val isOrganizer = project.organizer.id == currentUserId
    val hasParticipation =
        project.registrations.any {
            it.user.id == currentUserId && it.status == "PENDING"
        }

    val userAge by viewModel.userAge.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    val isMaxParticipants = project.registrations.size >= project.maxParticipants
    val isAgeRestricted = userAge != null && userAge!! < project.minAge

    Column(
        modifier = modifier
            .background(Lavender)
    )
    {
        Box(modifier = Modifier.fillMaxWidth()) {
            ProjectImage(imageUrl = project.imageUrl)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 32.dp, end = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            )
            {
                if (!isOrganizer){
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally()
                    ) {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(project.id) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = Color.Black.copy(alpha = 0.15f),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite
                                else Icons.Default.FavoriteBorder,
                                contentDescription = "Избранное",
                                tint = if (isFavorite) Color.Red else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    IconButton(
                        onClick = {
                            val webLink = BuildConfig.PROJECT_PUBLIC_URL.trimEnd('/').takeIf { it.isNotBlank() }
                                ?.let { "$it/${project.id}" }
                            val quotes = listOf(
                                "🌟 Любите делами, а не словом",
                                "💫 Добро — это действие!",
                                "✨ Спешите делать добро",
                                "🌿 Кто сеет добро, пожинает радость"
                            )
                            val randomQuote = quotes.random()

                            val dateFormatter =
                                DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("ru"))

                            val shareText = buildString {
                                append("$randomQuote\n\n")
                                append("Приглашаю вас присоединиться к волонтерскому проекту \"${project.title}\"!\n\n")
                                append("📌 ${project.description.take(200)}...\n\n")
                                append("📅 Когда: ${project.startDate.format(dateFormatter)}\n")
                                append("🔖 Категория: ${project.category.name}\n")
                                append("📍 Где: ${project.location.address.replace("\n", ", ")}\n\n")
                                append("Вместе мы можем сделать мир лучше! 💙\n\n")
                                webLink?.let { append("Подробнее: $it\n") }
                                append("#ДоброДел #Волонтерство")
                            }

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Присоединяйся к доброму делу: ${project.title}"
                                )
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    "Поделиться проектом"
                                )
                            )
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = Color.Black.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Поделиться",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(
                start = 24.dp,
                bottom = 24.dp,
                end = 24.dp,
                top = 0.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp)
                ) {
                    Text(
                        text = project.title,
                        fontSize = 28.sp,
                        fontFamily = Stolzl,
                        color = VioletBlue,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Brilliant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${project.registrations.size}/${project.maxParticipants}",
                                color = VioletBlue,
                                fontFamily = Montserrat,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        StatusPill(status = project.status)
                    }
                }
            }

            LazyRow(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { InfoChip(text = project.category.name, icon = Icons.Default.Info) }
                item { InfoChip(text = "${project.minAge}+ лет", icon = Icons.Default.DateRange) }
                item { InfoChip(text = formatDuration(project), icon = Icons.Default.Schedule) }
            }

            DateCard(
                startDate = project.startDate,
                endDate = project.endDate
            )

            Divider(
                modifier = Modifier.padding(vertical = 24.dp),
                color = VioletBlue.copy(alpha = 0.1f),
                thickness = 1.dp
            )

            Text(
                text = "Описание мероприятия",
                modifier = Modifier.padding(bottom = 16.dp),
                fontFamily = Stolzl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VioletBlue
            )
            Text(
                text = project.description,
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.8f),
                lineHeight = 24.sp
            )

            TagsSection(tags = project.tags)

            ParticipantsSection(registrations = project.registrations, project)

            Text(
                text = "Место проведения",
                modifier = Modifier.padding(vertical = 16.dp),
                fontFamily = Stolzl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VioletBlue
            )
            LocationCard(location = project.location)

            Text(
                text = "Организатор",
                modifier = Modifier.padding(vertical = 16.dp),
                fontFamily = Stolzl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VioletBlue
            )
            OrganizerCard(
                organizer = project.organizer,
                organization = project.organization
            )

            if (project.status == "COMPLETED") {
                ReviewsSection(
                    projectId = project.id,
                    currentUserId = currentUserId,
                    registrations = project.registrations,
                    viewModel = viewModel,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            ActionButtons(
                isOrganizer = isOrganizer,
                hasParticipation = hasParticipation,
                projectStatus = project.status,
                isMaxParticipants = isMaxParticipants,
                isAgeRestricted = isAgeRestricted,
                minAge = project.minAge,
                onCancelProject = onCancelProject,
                onParticipate = { viewModel.participateInProject(project.id) },
                onCancelParticipation = onCancelParticipation,
                modifier = Modifier.padding(24.dp),
                currentParticipantsCount = project.registrations.size
            )
        }
    }

}

@Composable
private fun TagsSection(tags: List<Tag>) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "Теги",
            fontFamily = Stolzl,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = VioletBlue
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tags) { tag ->
                TagChip(tag = tag)
            }
        }
    }
}

@Composable
private fun TagChip(tag: Tag) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brilliant.copy(alpha = 0.1f))
            .border(1.dp, Brilliant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "#${tag.name}",
            color = Brilliant,
            fontSize = 14.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StatusPill(status: String) {
    val (text, icon, color) = when (status) {
        "IN_PROGRESS" -> Triple(
            "Идет",
            Icons.Default.PlayArrow,
            Color(0xFF00C853)
        )

        "COMPLETED" -> Triple(
            "Завершен",
            Icons.Default.DoneAll,
            Color(0xFFD32F2F)
        )

        "CANCELLED" -> Triple(
            "Отменен",
            Icons.Default.Cancel,
            Color(0xFFD32F2F)
        )

        else -> Triple(
            "Ожидается",
            Icons.Default.Schedule,
            Color(0xFFFFA000)
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .widthIn(min = 96.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = text.uppercase(),
            color = color,
            fontSize = 12.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, false)
        )
    }
}

@Composable
private fun InfoChip(text: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brilliant.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brilliant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            color = Brilliant,
            fontSize = 14.sp,
            fontFamily = Montserrat,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun DateCard(startDate: ZonedDateTime, endDate: ZonedDateTime) {
    val localFormatter = remember {
        DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))
    }
    val timeFormatter = remember {
        DateTimeFormatter.ofPattern("HH:mm")
    }

    val localStart = startDate.withZoneSameInstant(ZoneId.systemDefault())
    val localEnd = endDate.withZoneSameInstant(ZoneId.systemDefault())
    val duration = Duration.between(startDate, endDate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Brilliant.copy(alpha = 0.08f),
                            Color.White
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Дата и время проведения",
                    color = VioletBlue.copy(alpha = 0.8f),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = localStart.format(localFormatter),
                        style = MaterialTheme.typography.titleMedium,
                        color = VioletBlue,
                        fontFamily = Stolzl,
                        lineHeight = 24.sp
                    )

                    Text(
                        text = "${localStart.format(timeFormatter)} - ${localEnd.format(timeFormatter)}",
                        color = VioletBlue.copy(alpha = 0.8f),
                        fontFamily = Montserrat,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brilliant.copy(alpha = 0.15f))
                        .border(1.dp, Brilliant.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${duration.toHours()}ч ${duration.toMinutes() % 60}м",
                        color = Brilliant,
                        fontSize = 15.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationCard(location: Location) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    mapView.map.apply {
        isScrollGesturesEnabled = false
        isZoomGesturesEnabled = false
        isRotateGesturesEnabled = false
        isTiltGesturesEnabled = false

        move(CameraPosition(Point(55.751574, 37.573856), 10f, 0f, 0f))
    }

    val geom = location.geom

    val (latitude, longitude) = remember(location) {
        try {
            val cleanString = geom.replace("POINT ", "").replace("(", "").replace(")", "")
            val parts = cleanString.split(" ").filter { it.isNotBlank() }
            val lat = parts[0].toDouble()
            val lon = parts[1].toDouble()
            lat to lon
        } catch (e: Exception) {
            Log.e("LocationCard", "Error parsing coordinates: ${e.message}")
            0.0 to 0.0
        }
    }

    DisposableEffect(Unit) {
        mapView.onStart()
        onDispose { mapView.onStop() }
    }

    DisposableEffect(Unit) {
        mapView.onStart()
        onDispose {
            mapView.onStop()
            mapView.map.mapObjects.clear()
        }
    }

    LaunchedEffect(latitude, longitude) {
        if (latitude != 0.0 && longitude != 0.0) {
            val point = Point(latitude, longitude)
            mapView.map.move(
                CameraPosition(
                    point,
                    16f,
                    0f,
                    0f
                )
            )

            try {
                val icon = createSelectedLocationIcon(context)

                val placemark = mapView.map.mapObjects.addPlacemark(point)
                placemark.apply {
                    setIcon(icon)
                }
            } catch (e: Exception) {
                Log.e("LocationCard", "Error setting placemark icon: ${e.message}")
            }
        } else {
            Log.e("LocationCard", "Invalid coordinates: $latitude, $longitude")
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                AndroidView(factory = { mapView })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable {
                        val encodedAddress = Uri.encode(location.address)

                        val yandexIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("yandexmaps://maps.yandex.ru/?text=$encodedAddress")
                            `package` = "ru.yandex.yandexmaps"
                        }

                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://yandex.ru/maps/?text=$encodedAddress")
                        )

                        try {
                            if (yandexIntent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(yandexIntent)
                            } else {
                                context.startActivity(browserIntent)
                            }
                        } catch (e: Exception) {
                            context.startActivity(browserIntent)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = location.address,
                    color = VioletBlue,
                    fontFamily = Montserrat,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Копировать адрес",
                    tint = VioletBlue.copy(alpha = 0.6f),
                    modifier = Modifier
                        .clickable {
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText(
                                    "Адрес",
                                    location.address
                                )
                            )
                        }
                )
            }
        }

    }
}

@Composable
private fun ParticipantsSection(
    registrations: List<SimpleRegistration>,
    project: DetailProject
) {
    val context = LocalContext.current
    val filteredRegistrations = remember(registrations) {
        registrations.filter { it.status != "CANCELED" }
    }

    val progress = remember(project) {
        derivedStateOf {
            filteredRegistrations.size.toFloat() / project.maxParticipants.toFloat()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(32.dp))
            .clickable {
                if (filteredRegistrations.isNotEmpty()) {
                    ParticipantsActivity.start(context, project.registrations)
                }
            },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        border = BorderStroke(1.dp, Brilliant.copy(alpha = 0.2f))
    )
    {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Brilliant.copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(24.dp)
        )
        {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Участники",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = Stolzl,
                    color = VioletBlue
                )

                if (filteredRegistrations.isEmpty()) {
                    Text(
                        text = "Пока никто не присоединился",
                        fontFamily = Montserrat,
                        color = VioletBlue.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ParticipantsProgress(progress = progress.value)

                        Text(
                            text = "${filteredRegistrations.size}/${project.maxParticipants}",
                            fontFamily = Montserrat,
                            color = VioletBlue,
                            modifier = Modifier.padding(start = 12.dp),
                            fontSize = 16.sp
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = filteredRegistrations.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))

                    ParticipantCapacityIndicator(
                        filled = filteredRegistrations.size,
                        total = project.maxParticipants,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    AvatarRow(registrations = filteredRegistrations)
                }
            }
        }
    }
}

@Composable
private fun ParticipantsProgress(progress: Float) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                color = Brilliant.copy(alpha = 0.1f),
                shape = CircleShape
            )
    ) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.size(36.dp),
            color = Brilliant,
            strokeWidth = 3.dp,
            trackColor = Color.Transparent
        )

        Text(
            text = "${(progress * 100).toInt()}%",
            color = VioletBlue,
            fontSize = 10.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun ParticipantCapacityIndicator(
    filled: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val maxIcons = when {
        total <= 10 -> total
        total <= 50 -> 10
        else -> 20
    }.coerceAtMost(20)

    val filledIcons = (filled.toFloat() / total.toFloat() * maxIcons)
        .toInt()
        .coerceIn(0, maxIcons)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (total <= 50) {
            repeat(maxIcons) { index ->
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (index < filledIcons) Brilliant
                    else Brilliant.copy(alpha = 0.2f),
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Text(
                text = "$filled/$total",
                color = VioletBlue.copy(alpha = 0.8f),
                fontFamily = Montserrat,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun AvatarRow(registrations: List<SimpleRegistration>) {
    val maxVisibleAvatars = 4
    val remainingCount = registrations.size - maxVisibleAvatars
    val avatarsToShow = registrations.take(maxVisibleAvatars)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.spacedBy((-14).dp)
        ) {
            avatarsToShow.forEachIndexed { index, reg ->
                AnimatedAvatar(
                    user = reg.user,
                    modifier = Modifier
                        .size(48.dp)
                )
            }

            if (remainingCount > 0) {
                RemainingCounter(
                    count = remainingCount,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                )
            }
        }
    }
}

@Composable
private fun AnimatedAvatar(
    user: CardUser,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = user.avatarUrl,
        contentDescription = null,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(1.dp, Color.White, CircleShape),
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brilliant.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Brilliant
                )
            }
        },
        error = {
            Image(
                painter = painterResource(R.drawable.icon_app_cir),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
    )
}

@Composable
private fun RemainingCounter(
    count: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Brilliant)
            .border(1.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+$count",
            color = Color.White,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun OrganizerCard(organizer: CardUser, organization: SimpleOrganization) {
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubcomposeAsyncImage(
                    model = organizer.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.dp, Brilliant, CircleShape),
                    error = {
                        Image(
                            painter = painterResource(R.drawable.icon_app_cir),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )

                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(
                        text = "${organizer.surname} ${organizer.name}",
                        fontFamily = Stolzl,
                        fontSize = 18.sp,
                        color = VioletBlue
                    )

                    ContactRow(
                        icon = Icons.Default.Phone,
                        text = organizer.phone,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(organizer.phone))
                            scope.launch {
                                snackbarHostState.showSnackbar("Номер скопирован в буфер")
                            }
                        }
                    )

                    organizer.email?.let { email ->
                        ContactRow(
                            icon = Icons.Default.Email,
                            text = email,
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$email")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = VioletBlue.copy(alpha = 0.1f)
            )

            Text(
                text = organization.name,
                fontFamily = Stolzl,
                fontSize = 16.sp,
                color = VioletBlue,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = organization.description,
                fontFamily = Montserrat,
                fontSize = 14.sp,
                color = VioletBlue.copy(alpha = 0.8f),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OrganizationContacts(
                phone = organization.contactPhone,
                email = organization.contactEmail,
                clipboardManager = clipboardManager,
                scope = scope,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@Composable
private fun ContactRow(
    icon: ImageVector,
    text: String,
    onCopy: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clickable { onClick?.invoke() ?: onCopy?.invoke() }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brilliant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            color = VioletBlue,
            fontSize = 14.sp,
            fontFamily = Montserrat,
            modifier = Modifier.padding(start = 8.dp)
        )
        if (onCopy != null) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Копировать",
                tint = VioletBlue.copy(alpha = 0.6f),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(16.dp)
                    .clickable { onCopy.invoke() }
            )
        }
    }
}

@Composable
private fun OrganizationContacts(
    phone: String,
    email: String,
    clipboardManager: ClipboardManager,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    fun copyToClipboard(text: String, label: String) {
        val clip = ClipData.newPlainText(label, text)
        clipboardManager.setPrimaryClip(clip)
    }
    Column {
        Text(
            text = "Контакты организации:",
            fontFamily = Montserrat,
            fontSize = 14.sp,
            color = VioletBlue.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ContactRow(
            icon = Icons.Default.Phone,
            text = phone,
            onCopy = {
                clipboardManager.setText(AnnotatedString(phone))
                scope.launch {
                    snackbarHostState.showSnackbar("Номер организации скопирован")
                }
            }
        )

        ContactRow(
            icon = Icons.Default.Email,
            text = email,
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$email")
                }
                context.startActivity(intent)
            }
        )
    }
}

@Composable
private fun ReviewsSection(
    projectId: Int,
    currentUserId: Int,
    registrations: List<SimpleRegistration>,
    viewModel: DetailProjectViewModel,
    modifier: Modifier = Modifier
) {
    val reviews by viewModel.reviews.collectAsState()
    val hasParticipation =
        registrations.any { it.user.id == currentUserId && it.status == "CONFIRMED" }
    var showReviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        if (projectId != -1) {
            viewModel.loadReviews(projectId)
        }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Отзывы участников",
                fontFamily = Stolzl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VioletBlue
            )

            if (hasParticipation) {
                IconButton(
                    onClick = { showReviewDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = Brilliant.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Написать отзыв",
                        tint = Brilliant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        when {
            reviews.isEmpty() -> Text(
                text = "Пока нет отзывов",
                modifier = Modifier.padding(24.dp),
                color = VioletBlue.copy(alpha = 0.6f),
                fontFamily = Montserrat,
                textAlign = TextAlign.Center
            )

            else -> LazyColumn(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(reviews) { review ->
                    ReviewCard(review = review)
                }
            }
        }
    }

    if (showReviewDialog) {
        ReviewInputDialog(
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, comment ->
                viewModel.createReview(
                    ProjectReviewInput(
                        projectId = projectId,
                        userId = currentUserId,
                        rating = rating,
                        comment = comment
                    )
                )
            }
        )
    }
}

@Composable
private fun ReviewCard(review: ProjectReview) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Lavender)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = review.user.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(1.dp, Lavender, CircleShape),
                    error = painterResource(R.drawable.icon_app_cir)
                )

                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f)
                ) {
                    Text(
                        text = "${review.user.surname} ${review.user.name}",
                        fontFamily = Stolzl,
                        color = VioletBlue,
                        fontSize = 16.sp
                    )

                    RatingBar(
                        rating = review.rating,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Text(
                    text = review.createdAt.format(
                        DateTimeFormatter.ofPattern("dd.MM.yy", Locale("ru"))
                    ),
                    color = VioletBlue.copy(alpha = 0.6f),
                    fontFamily = Montserrat,
                    fontSize = 12.sp
                )
            }

            Text(
                text = review.comment,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.9f),
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun RatingBar(rating: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = null,
                tint = if (index < rating) YellowBright else VioletBlue.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ReviewInputDialog(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, comment: String) -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Ваш отзыв о проекте",
                fontFamily = Stolzl,
                fontSize = 20.sp,
                color = VioletBlue
            )
        },
        text = {
            Column {
                Text(
                    "Оценка:",
                    fontFamily = Montserrat,
                    color = VioletBlue.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(modifier = Modifier.padding(vertical = 8.dp)) {
                    repeat(5) { index ->
                        IconButton(
                            onClick = { rating = index + 1 },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (index < rating) Icons.Default.Star else Icons.Default.StarOutline,
                                contentDescription = "Оценка ${index + 1}",
                                tint = if (index < rating) YellowBright else VioletBlue.copy(alpha = 0.3f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = {
                        Text(
                            "Комментарий",
                            fontFamily = Montserrat,
                            color = VioletBlue.copy(alpha = 0.6f)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Brilliant,
                        unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                        focusedLabelColor = Brilliant
                    ),
                    textStyle = TextStyle(
                        fontFamily = Montserrat,
                        color = VioletBlue,
                        fontSize = 16.sp
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (rating > 0 && comment.isNotBlank()) {
                        onSubmit(rating, comment)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brilliant,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Отправить",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Отмена",
                    color = VioletBlue,
                    fontFamily = Montserrat
                )
            }
        },
        containerColor = Color.White,
        tonalElevation = 16.dp,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ProjectImage(imageUrl: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(280.dp),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp)),
            contentScale = ContentScale.Crop,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VioletBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Brilliant)
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VioletBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Brilliant,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        )
    }
}

@Composable
private fun FullScreenLoader() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Brilliant)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ошибка подключения к сети",
            color = VioletBlue,
            fontFamily = Stolzl,
            fontSize = 24.sp
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brilliant,
                contentColor = Color.White
            )
        ) {
            Text("Повторить попытку")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CancelConfirmationBottomSheet(
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        tonalElevation = 16.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Brilliant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))

            Text(
                text = title,
                fontFamily = Stolzl,
                fontSize = 20.sp,
                color = VioletBlue
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = text,
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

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
                    border = BorderStroke(1.dp, Brilliant)
                ) {
                    Text("Отмена")
                }

                Button(
                    onClick = {
                        onDismiss()
                        onConfirm()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brilliant,
                        contentColor = Color.White
                    )
                ) {
                    Text("Подтвердить")
                }
            }
        }
    }
}

@Composable
private fun ActionButtons(
    isOrganizer: Boolean,
    hasParticipation: Boolean,
    projectStatus: String,
    isMaxParticipants: Boolean,
    isAgeRestricted: Boolean,
    minAge: Int,
    currentParticipantsCount: Int,
    onCancelProject: () -> Unit,
    onParticipate: () -> Unit,
    onCancelParticipation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPending = projectStatus == "PENDING"
    val isActive = projectStatus == "IN_PROGRESS"
    val isCompleted = projectStatus == "COMPLETED"
    val isCancelled = projectStatus == "CANCELLED"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(visible = isOrganizer && isPending) {
            Button(
                onClick = onCancelProject,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, Color(0xFFB71C1C))
            )
            {
                Icon(Icons.Default.Cancel, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text("Отменить проект", fontFamily = Montserrat)
            }
        }

        AnimatedVisibility(visible = !isOrganizer) {
            when {
                isCompleted -> ProjectStatusMessage("Проект завершен")
                isCancelled -> ProjectStatusMessage("Проект отменен")
                isActive -> ProjectStatusMessage("Проект уже идет")

                // Основная логика для PENDING статуса
                isPending -> when {
                    hasParticipation -> CancelParticipationButton(onCancelParticipation)
                    isMaxParticipants -> MaxParticipantsMessage()
                    isAgeRestricted -> AgeRestrictionMessage(minAge = minAge)
                    else -> ParticipateButton(onParticipate)
                }
            }
        }
    }
}

@Composable
private fun MaxParticipantsMessage() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0), // Оранжевый фон
            contentColor = Color(0xFFE65100)   // Темно-оранжевый текст
        ),
        border = BorderStroke(1.dp, Color(0xFFFFCC80))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFE65100)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Набрано максимальное количество участников",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AgeRestrictionMessage(minAge: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9), // Зеленый фон
            contentColor = Color(0xFF2E7D32)    // Темно-зеленый текст
        ),
        border = BorderStroke(1.dp, Color(0xFFA5D6A7))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = Color(0xFF2E7D32)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Для участия в проекте нужно быть старше $minAge лет",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProjectStatusMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .background(Lavender)
            .padding(16.dp),
        textAlign = TextAlign.Center,
        color = VioletBlue,
        fontFamily = Montserrat
    )
}

@Composable
private fun ParticipateButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Brilliant,
            contentColor = Color.White
        )
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text("Участвовать", fontFamily = Montserrat, fontSize = 16.sp)
    }
}

@Composable
private fun CancelParticipationButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Lavender,
            contentColor = Brilliant
        ),
        border = BorderStroke(1.dp, Brilliant)
    ) {
        Icon(Icons.Default.Close, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text("Отменить участие", fontFamily = Montserrat, fontSize = 16.sp)
    }
}

private fun formatDuration(project: DetailProject): String {
    val duration = Duration.between(project.startDate, project.endDate)
    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60

    return when {
        hours > 0 && minutes > 0 -> "${hours} ч ${minutes} мин"
        hours > 0 -> "${hours} ч"
        minutes > 0 -> "${minutes} мин"
        else -> "0 мин"
    }
}

private fun createSelectedLocationIcon(context: Context): ImageProvider {
    return ImageProvider.fromBitmap(
        createVectorIconBitmap(
            context = context,
            drawableId = R.drawable.ic_map_pin,
            tintColor = Color.Red,
            sizeDp = 24
        )
    )
}