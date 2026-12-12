package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.dobrodel.domain.model.ProjectOrganizer
import com.example.dobrodel.domain.view_model.ProjectOrganizerViewModel
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

val CardShape = RoundedCornerShape(20.dp)
val SectionPadding = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)

class OrganizerProjectsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectScreen()
        }
    }
}

@Composable
fun ProjectScreen(viewModel: ProjectOrganizerViewModel = hiltViewModel()) {
    val activeState by viewModel.activeState.collectAsState()
    val archiveState by viewModel.archiveState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val currentState = if (selectedTab == 0) activeState else archiveState

    LaunchedEffect(scrollState.maxValue) {
        snapshotFlow { scrollState.value }
            .collect { scroll ->
                val shouldLoadMore = scroll + 500 >= scrollState.maxValue &&
                        currentState.canLoadMore &&
                        !currentState.isLoadingMore

                if (shouldLoadMore) {
                    viewModel.loadOrganizerProjects(
                        tab = selectedTab,
                        loadMore = true
                    )
                }
            }
    }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = currentState.isLoading),
        onRefresh = {
            viewModel.loadOrganizerProjects(selectedTab, forceRefresh = true)
            viewModel.loadOrganizer()
                    },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Lavender, Color.White),
                        startY = 0f,
                        endY = 500f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = "Мои проекты",
                    modifier = Modifier
                        .padding(top = 24.dp, start = 24.dp, end = 24.dp)
                        .fillMaxWidth(),
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = Stolzl,
                    fontSize = 34.sp,
                    color = VioletBlue,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                CustomTabs(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
                Crossfade(targetState = selectedTab) { tab ->
                    val projects = when (tab) {
                        0 -> activeState.projects
                        else -> archiveState.projects
                    }

                    ProjectContent(
                        projects = projects,
                        isEmpty = projects.isEmpty(),
                        selectedTab = tab,
                        isLoadingMore = currentState.isLoadingMore,
                        error = currentState.error
                    )
                }

                Spacer(modifier = Modifier.height(72.dp))
            }
            AnimatedFloatingButton(

                onClick = {
                    if (viewModel.organization.value?.status == "CONFIRMED") {
                        context.startActivity(Intent(context, AddProjectActivity::class.java))
                    } else {
                        Toast.makeText(
                            context,
                            "Для добавления проекта необходима подтвержденная организация",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
private fun ProjectContent(
    projects: List<ProjectOrganizer>,
    isEmpty: Boolean,
    selectedTab: Int,
    isLoadingMore: Boolean,
    error: String?
) {
    AnimatedVisibility(
        visible = !isEmpty,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            projects.forEach { project ->
                ProjectCard(project = project)
                Spacer(modifier = Modifier.height(12.dp))
            }

            error?.let {
                ErrorMessage(it)
            }

            if (isLoadingMore) {
                LoadingIndicator()
            }
        }
    }

    AnimatedVisibility(
        visible = isEmpty,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        EmptyState(selectedTab = selectedTab)
    }
}

@Composable
private fun LoadingIndicator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = VioletBlue,
            strokeWidth = 2.dp,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ErrorMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.Red,
            fontSize = 14.sp,
            fontFamily = Montserrat
        )
    }
}

@Composable
private fun ProjectCard(project: ProjectOrganizer) {
    var isPressed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 2.dp,
        label = "cardElevation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation, CardShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        context.startActivity(
                            Intent(context, DetailProjectActivity::class.java).apply {
                                putExtra("PROJECT_ID", project.id)
                            }
                        )
                    }
                )
            },
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = when (project.status) {
                "IN_PROGRESS" -> Color(0xFFE1F5FE)
                "COMPLETED" -> Color(0xFFE8F5E9)
                "CANCELED" -> Color(0xFFFFEBEE)
                else -> Color.White
            }
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = project.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Brilliant, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = project.title,
                        fontFamily = Stolzl,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VioletBlue,
                        maxLines = 2
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = VioletBlue.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = project.startDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                            color = VioletBlue.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontFamily = Montserrat
                        )
                    }
                }

                StatusChip(status = project.status)
            }

            ProjectDetails(
                category = project.categoryName,
                duration = calculateDuration(project.startDate, project.endDate)
            )
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val config = remember(status) {
        when (status) {
            "PENDING" -> StatusConfig(
                icon = Icons.Default.Schedule,
                color = Brilliant.copy(alpha = 0.8f),
                text = "Ожидается",
                iconAlpha = 0.4f
            )

            "IN_PROGRESS" -> StatusConfig(
                icon = Icons.Default.PlayCircle,
                color = Brilliant,
                text = "Идет",
                iconAlpha = 0.6f
            )

            "COMPLETED" -> StatusConfig(
                icon = Icons.Default.CheckCircle,
                color = Color(0xFF4CAF50),
                text = "Завершен",
                iconAlpha = 0.4f
            )

            else -> StatusConfig(
                icon = Icons.Default.Cancel,
                color = Color(0xFFEF5350),
                text = "Отменен",
                iconAlpha = 0.4f
            )
        }
    }

    val animatedColor by animateColorAsState(
        targetValue = config.color,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "statusColor"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(animatedColor.copy(alpha = 0.12f))
            .border(
                1.dp,
                animatedColor.copy(alpha = 0.2f),
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = config.icon,
            contentDescription = null,
            tint = animatedColor.copy(alpha = config.iconAlpha),
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = config.text,
            color = animatedColor,
            fontSize = 12.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

private data class StatusConfig(
    val icon: ImageVector,
    val color: Color,
    val text: String,
    val iconAlpha: Float = 0.6f
)


@Composable
private fun ProjectDetails(category: String, duration: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        InfoItem(
            icon = Icons.Default.Category,
            label = "Категория",
            value = category,
            color = Brilliant
        )

        InfoItem(
            icon = Icons.Default.Schedule,
            label = "Длительность",
            value = duration,
            color = VioletBlue
        )
    }
}

@Composable
private fun InfoItem(icon: ImageVector, label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                color = color.copy(alpha = 0.6f),
                fontSize = 12.sp,
                fontFamily = Montserrat
            )
            Text(
                text = value,
                color = color,
                fontSize = 13.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AnimatedFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(Brilliant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

fun calculateDuration(start: LocalDateTime, end: LocalDateTime): String {
    val duration = Duration.between(start, end)
    val days = duration.toDays()
    val hours = duration.toHours() % 24
    val minutes = duration.toMinutes() % 60

    return when {
        days > 0 -> "$days д $hours ч"
        hours > 0 -> "$hours ч ${if (minutes > 0) "$minutes мин" else ""}".trim()
        minutes > 0 -> "$minutes мин"
        else -> "0 мин"
    }.trim()
}

@Composable
private fun EmptyState(selectedTab: Int) {
    val (icon, text) = when (selectedTab) {
        0 -> Icons.Default.AddCircle to "Нет активных проектов\nСоздайте свой первый проект!"
        1 -> Icons.Default.Archive to "Архив проектов пуст"
        else -> return
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VioletBlue.copy(alpha = 0.2f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = text,
            color = VioletBlue.copy(alpha = 0.4f),
            fontFamily = Stolzl,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun CustomTabs(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val tabs = listOf("Активные", "Архив")

    val selectedTextColor = Color.White
    val unselectedTextColor = VioletBlue.copy(alpha = 0.7f)
    val tabBackgroundColor = Color.White

    TabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color.Transparent)
            .background(tabBackgroundColor),
        indicator = { tabPositions ->
            Box(
                Modifier
                    .tabIndicatorOffset(tabPositions[selectedTab])
                    .fillMaxSize()
                    .padding(4.dp)
                    .background(
                        color = Brilliant,
                        shape = RoundedCornerShape(12.dp)
                    )
            )
        },
        divider = {},
        containerColor = tabBackgroundColor
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = selectedTab == index
            val textColor by animateColorAsState(
                targetValue = if (selected) selectedTextColor else unselectedTextColor,
                animationSpec = tween(300)
            )

            Tab(
                selected = selected,
                onClick = { onTabSelected(index) },
                modifier = Modifier
                    .zIndex(if (selected) 1f else 0f)
                    .padding(4.dp),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = when (index) {
                                0 -> Icons.Default.PlayCircle
                                else -> Icons.Default.Archive
                            },
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = title,
                            color = textColor,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            )
        }
    }
}