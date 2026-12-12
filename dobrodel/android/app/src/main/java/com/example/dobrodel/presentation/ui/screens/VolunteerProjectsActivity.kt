package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import com.example.dobrodel.domain.model.VolunteerProject
import com.example.dobrodel.domain.view_model.VolunteerSearchState
import com.example.dobrodel.domain.view_model.VolunteerSearchViewModel
import com.example.dobrodel.presentation.ui.components.ErrorSuccessNotifications
import com.example.dobrodel.presentation.ui.components.NetworkNotificationHost
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class VolunteerProjectsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DobroDelTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    VolunteerSearchScreen()
                }
            }
        }
    }
}

@Composable
private fun ProjectCard(
    project: VolunteerProject,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageHeight = 180.dp
    val cardWidth = 300.dp
    val cardHeight = 380.dp
    val paddingMedium = 16.dp
    val paddingSmall = 8.dp

    val context = LocalContext.current
    val timeStatus = remember { calculateTimeStatus(project.startDate, project.endDate) }

    Card(
        onClick = {
            val intent = Intent(context, DetailProjectActivity::class.java).apply {
                putExtra("PROJECT_ID", project.id)
            }
            context.startActivity(intent)

        },
        modifier = modifier
            .size(width = cardWidth, height = cardHeight)
            .padding(8.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .height(imageHeight)
                    .fillMaxWidth()
            ) {
                SubcomposeAsyncImage(
                    model = project.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    contentScale = ContentScale.Crop,
                    loading = {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = Brilliant
                        )
                    },
                    error = {
                        Image(
                            imageVector = Icons.Filled.BrokenImage,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = if (project.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = Brilliant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(paddingMedium)
                    .weight(1f)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = Stolzl,
                    color = VioletBlue,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(bottom = paddingSmall)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeStatus.first,
                        color = VioletBlue,
                        fontFamily = Stolzl,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = timeStatus.second,
                        color = VioletBlue.copy(alpha = 0.6f),
                        fontFamily = Montserrat,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(paddingMedium))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InfoItem(
                        icon = Icons.Default.Person,
                        title = "${project.currentParticipants}/${project.maxParticipants}",
                        subtitle = "Участники"
                    )

                    InfoItem(
                        icon = Icons.Default.Info,
                        title = project.category.name,
                        subtitle = "Категория"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(getStatusColor(timeStatus.first))
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = getStatusText(timeStatus.first),
                    color = Color.White,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

fun calculateTimeStatus(startDate: LocalDateTime, endDate: LocalDateTime): Pair<String, String> {
    val now = LocalDateTime.now()
    val daysRemaining = ChronoUnit.DAYS.between(now, startDate)
    val hoursRemaining = ChronoUnit.HOURS.between(now, startDate)
    val minutesRemaining = ChronoUnit.MINUTES.between(now, startDate)

    return when {
        daysRemaining > 7 -> "Через ${daysRemaining}д" to startDate.format(
            DateTimeFormatter.ofPattern(
                "dd MMM"
            )
        )

        daysRemaining > 0 -> "Через ${daysRemaining}д" to startDate.format(
            DateTimeFormatter.ofPattern(
                "HH:mm"
            )
        )

        hoursRemaining > 2 -> "Через ${hoursRemaining}ч" to "Сегодня"
        minutesRemaining > 0 -> "Через ${minutesRemaining}м" to "Скоро начало"
        now.isAfter(endDate) -> "Завершён" to "Проект завершен"
        else -> "Активен" to "До ${startDate.format(DateTimeFormatter.ofPattern("HH:mm"))}"

    }
}

fun getStatusColor(status: String): Color {
    return when {
        status == "Завершён" -> Color(0xFF9E9E9E)
        status.contains("д") -> Brilliant.copy(alpha = 0.9f)
        status.contains("ч") -> Color(0xFFFFA726).copy(alpha = 0.9f)
        status.contains("м") -> Color(0xFFEF5350).copy(alpha = 0.9f)
        else -> Brilliant.copy(alpha = 0.9f)
    }
}

fun getStatusText(status: String): String {
    println(status)
    return when {
        status.contains("д") -> "Задуман"
        status.contains("ч") -> "Скоро начало"
        status.contains("м") -> "Начинается"
        status == "Завершён" -> "Завершен"
        else -> "Активный"
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brilliant,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(
                text = title,
                fontFamily = Stolzl,
                fontSize = 16.sp,
                color = VioletBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = Montserrat,
                fontSize = 12.sp,
                color = VioletBlue.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun CategoryChip(category: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(VioletBlue.copy(alpha = 0.1f))
            .border(1.dp, VioletBlue.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = category,
            color = VioletBlue,
            fontFamily = Montserrat,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ParticipantsProgress(current: Int, max: Int, modifier: Modifier = Modifier) {
    val progress = remember(current, max) { current.toFloat() / max.toFloat() }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Участники:",
                color = VioletBlue.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                color = Brilliant,
                fontSize = 16.sp,
                fontFamily = Stolzl,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Brilliant.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Brilliant,
                                Brilliant.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
        }
    }
}


@Composable
private fun AllProjectsContent(
    state: VolunteerSearchState,
    viewModel: VolunteerSearchViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        state.categories.forEach { category ->
            item {
                CategorySection(
                    title = category.name,
                    projects = state.allProjects.filter { it.category.id == category.id && it.status == "PENDING" },
                    categoryId = category.id,
                    onFavoriteClick = { project -> viewModel.toggleFavorite(project.id) }
                )
            }
        }
    }
}

@Composable
fun VolunteerSearchScreen() {
    val viewModel: VolunteerSearchViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val notification by viewModel.notifications.collectAsState(null)

    val swipeRefreshState = rememberSwipeRefreshState(
        isRefreshing = state.isLoading && state.allProjects.isNotEmpty()
    )

    Scaffold(
        topBar = {

            NetworkNotificationHost(
                state = notification as? StatusNotification.Network,
                onDismiss = viewModel::dismissNotification,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) { paddingValues ->
        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = { viewModel.loadInitialData() },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(paddingValues)
            ) {
                when {
                    state.error != null -> {
                        ErrorScreen(onRetry = { viewModel.loadInitialData() })
                    }
                    state.isLoading -> {
                        FullScreenLoading()
                    }
                    else -> {
                        MainContent(state, viewModel)
                    }
                }

                ErrorSuccessNotifications(
                    error = notification as? StatusNotification.Error,
                    success = notification as? StatusNotification.Success,
                    onDismiss = viewModel::dismissNotification,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp)
                )
            }
        }
    }
}

@Composable
private fun MainContent(
    state: VolunteerSearchState,
    viewModel: VolunteerSearchViewModel
) {
    Column {
        Text(
            text = "Проекты",
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.headlineLarge,
            fontFamily = Stolzl,
            fontSize = 34.sp,
            color = VioletBlue,
            fontWeight = FontWeight.Bold
        )

        SearchTabs(viewModel)

        when (state.selectedTab) {
            "all" -> AllProjectsContent(state, viewModel)
            "favorites" -> FavoritesContent(
                projects = state.allProjects.filter { it.isFavorite },
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun FullScreenLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Brilliant)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Загрузка проектов...",
                color = VioletBlue.copy(alpha = 0.6f),
                fontFamily = Montserrat
            )
        }
    }
}

@Composable
private fun ErrorScreen(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.WifiOff,
            contentDescription = "Нет интернета",
            tint = Color.Red.copy(alpha = 0.6f),
            modifier = Modifier.size(64.dp))

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Нет соединения с интернетом",
            style = MaterialTheme.typography.titleMedium,
            color = VioletBlue)

        Text(
            text = "Проверьте подключение и попробуйте снова",
            color = VioletBlue.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp))

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brilliant,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Попробовать снова", modifier = Modifier.padding(horizontal = 24.dp))
        }
    }
}

@Composable
private fun SearchTabs(viewModel: VolunteerSearchViewModel) {
    val state by viewModel.state.collectAsState()
    val tabs = listOf("all" to "Все", "favorites" to "Избранное")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (id, title) ->
            TabButton(
                text = title,
                selected = state.selectedTab == id,
                onClick = { viewModel.selectTab(id) }
            )
        }
    }
}

@Composable
private fun TabButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (selected) Brilliant.copy(alpha = 0.2f) else Color.Transparent
    val textColor = if (selected) Brilliant else VioletBlue.copy(alpha = 0.6f)

    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = textColor,
            disabledContentColor = textColor
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = Stolzl
        )
    }
}

@Composable
private fun FavoritesContent(
    projects: List<VolunteerProject>,
    viewModel: VolunteerSearchViewModel
) {
    if (projects.isEmpty()) {
        EmptyFavoritesPlaceholder()
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(projects) { project ->
                FavoriteProjectCard(
                    project = project,
                    onFavoriteClick = { viewModel.toggleFavorite(project.id) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun FavoriteProjectCard(
    project: VolunteerProject,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val timeStatus = remember { calculateTimeStatus(project.startDate, project.endDate) }
    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val statusColor = getStatusColor(timeStatus.first)
    val daysBetween = ChronoUnit.DAYS.between(LocalDateTime.now(), project.startDate)

    Card(
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable {
                val intent = Intent(context, DetailProjectActivity::class.java).apply {
                    putExtra("PROJECT_ID", project.id)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with image and status
            Box(
                modifier = Modifier
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                SubcomposeAsyncImage(
                    model = project.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = { CircularProgressIndicator(color = Brilliant) },
                    error = { Icon(Icons.Filled.BrokenImage, null, tint = Color.LightGray) }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(bottomEnd = 8.dp))
                        .background(statusColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = timeStatus.first.uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Favorite button
                FavoriteButton(
                    isFavorite = project.isFavorite,
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Project title and dates
            Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium,
                color = VioletBlue,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Date and time row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(16.dp)
                )

                val dateText = buildAnnotatedString {
                    append(project.startDate.format(dateFormatter))
                    append(" • ")
                    withStyle(SpanStyle(color = VioletBlue)) {
                        append(project.startDate.format(timeFormatter))
                    }
                    append(" - ")
                    append(project.endDate.format(timeFormatter))
                }

                Text(
                    text = dateText,
                    color = VioletBlue.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontFamily = Montserrat
                )
            }

            Spacer(Modifier.height(8.dp))

            // Location and category row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = project.location.address,
                    color = VioletBlue.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                CategoryChip(
                    category = project.category.name,
                    color = statusColor.copy(alpha = 0.2f),
                    textColor = statusColor
                )
            }

            Spacer(Modifier.height(8.dp))

            // Tags row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(project.tags.take(4)) { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brilliant.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#${tag.name}",
                            color = Brilliant,
                            fontSize = 12.sp,
                            fontFamily = Montserrat
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = updateTransition(isFavorite, label = "favorite_transition")
    val heartColor by transition.animateColor(label = "heart_color") { isFav ->
        if (isFav) Color(0xFFFF3860) else Color.White
    }
    val backgroundAlpha by transition.animateFloat(label = "bg_alpha") { isFav ->
        if (isFav) 0.9f else 0.6f
    }
    val iconSize by transition.animateDp(label = "icon_size") { isFav ->
        if (isFav) 28.dp else 24.dp
    }

    Box(
        modifier = modifier
            .shadow(4.dp, shape = CircleShape, spotColor = Color.Black.copy(alpha = 0.2f))
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = backgroundAlpha))
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite
            else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = heartColor,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = 1.1f
                    scaleY = 1.1f
                }
        )
    }
}

@Composable
private fun CategoryChip(
    category: String,
    color: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = category,
            color = textColor,
            fontSize = 12.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    text: String,
    iconColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = 8.dp),
            fontSize = 13.sp,
            fontFamily = Montserrat,
            color = VioletBlue.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun EmptyFavoritesPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = Brilliant.copy(alpha = 0.3f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Здесь пока пусто",
            style = MaterialTheme.typography.titleMedium,
            color = VioletBlue
        )

        Text(
            text = "Нажимайте на сердечки у проектов,\nчтобы добавить их в избранное",
            color = VioletBlue.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun SearchBarSection(viewModel: VolunteerSearchViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    OutlinedTextField(
        value = searchQuery,
        onValueChange = {
            searchQuery = it
            viewModel.setSearchQuery(it)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        leadingIcon = { Icon(Icons.Default.Search, null) },
        placeholder = { Text("Поиск проектов...") },
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
private fun CategorySection(
    title: String,
    projects: List<VolunteerProject>,
    categoryId: Int,
    onFavoriteClick: (VolunteerProject) -> Unit
) {
    val context = LocalContext.current
    print("Проекты: $projects $categoryId")
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = VioletBlue,
                modifier = Modifier.weight(1f)
            )

            if (projects.size > 5) {
                TextButton(
                    onClick = {
                        AllProjectsActivity.start(context, categoryId)
                    }
                ) {
                    Text(
                        "Ещё ${projects.size - 5}+",
                        color = Brilliant
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = projects.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects.take(5)) { project ->
                    ProjectCard(
                        project = project,
                        onFavoriteClick = { onFavoriteClick(project) },
                        modifier = Modifier.width(300.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = projects.isEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            EmptyCategoryPlaceholder()
        }
    }
}

@Composable
private fun EmptyCategoryPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    Brilliant.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .border(2.dp, Brilliant.copy(alpha = 0.2f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = Brilliant.copy(alpha = 0.3f),
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Проектов не найдено",
            color = VioletBlue.copy(alpha = 0.6f),
            fontFamily = Stolzl,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "Добавьте категорию в избранные, чтобы получить уведомление о новом проекте!",
            color = VioletBlue.copy(alpha = 0.4f),
            fontFamily = Montserrat,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}