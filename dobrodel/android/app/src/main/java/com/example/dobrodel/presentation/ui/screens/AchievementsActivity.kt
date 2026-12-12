package com.example.dobrodel.presentation.ui.screens

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.dobrodel.domain.model.AchievementWithProgress
import com.example.dobrodel.domain.view_model.AchievementsUiState
import com.example.dobrodel.domain.view_model.AchievementsViewModel
import com.example.dobrodel.presentation.ui.screens.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AchievementsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AchievementsScreen(viewModel = hiltViewModel())
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    modifier: Modifier = Modifier,
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val selectedAchievement = remember { mutableStateOf<AchievementWithProgress?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAchievements()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Достижения",
                        fontFamily = Stolzl,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VioletBlue,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { (context as Activity).finish() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = uiState) {
                is AchievementsUiState.Loading -> LoadingScreen()
                is AchievementsUiState.Error -> ErrorScreen(
                    message = state.message,
                    onRetry = viewModel::loadAchievements
                )

                is AchievementsUiState.Success -> {
                    AchievementsGrid(
                        achievements = state.achievements,
                        modifier = Modifier.padding(16.dp),
                        onItemClick = {
                            selectedAchievement.value = it
                            showDialog = true
                        }
                    )

                    selectedAchievement.value?.let { achievement ->
                        AchievementDialog(
                            achievement = achievement,
                            onDismiss = {
                                showDialog = false
                                selectedAchievement.value = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementDialog(
    achievement: AchievementWithProgress,
    onDismiss: () -> Unit
) {
    val progress = remember(achievement) {
        if (achievement.requiredCount == null) 0f
        else achievement.progress.toFloat() / achievement.requiredCount
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(Brilliant))
                {
                    Text("Закрыть")
                }
        },
        title = {
            Text(
                text = achievement.name,
                fontFamily = Stolzl,
                color = VioletBlue,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = achievement.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = achievement.description,
                    fontFamily = Montserrat,
                    color = VioletBlue.copy(alpha = 0.8f)
                )

                if (!achievement.isAchieved && achievement.requiredCount != null) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Brilliant,
                        trackColor = VioletBlue.copy(alpha = 0.1f)
                    )
                    Text(
                        text = "Прогресс: ${achievement.progress}/${achievement.requiredCount}",
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 12.sp,
                        color = VioletBlue.copy(alpha = 0.6f)
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AchievementsGrid(
    achievements: List<AchievementWithProgress>,
    modifier: Modifier = Modifier,
    onItemClick: (AchievementWithProgress) -> Unit
) {
    val grouped = achievements.groupBy { it.type }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        grouped.forEach { (type, items) ->
            item(key = type, span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(getRussianCategory(type))
            }

            items(items, key = { it.id }) { achievement ->
                AchievementCard(
                    achievement = achievement,
                    modifier = Modifier
                        .animateItemPlacement()
                        .clickable { onItemClick(achievement) }
                )
            }
        }
    }
}

private fun getRussianCategory(type: String): String = when(type) {
    "PROJECT_COUNT" -> "Все проекты"
    "CATEGORY_PROJECTS" -> "Категории проектов"
    else -> type
}

@Composable
private fun AchievementCard(achievement: AchievementWithProgress, modifier: Modifier) {
    val borderColor = if (achievement.isAchieved) Brilliant else VioletBlue.copy(alpha = 0.1f)
    val progress = remember(achievement) {
        if (achievement.requiredCount == null) 0f
        else achievement.progress.toFloat() / achievement.requiredCount
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(VioletBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = achievement.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )


                if (achievement.isAchieved) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brilliant.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = achievement.name,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = Stolzl,
                maxLines = 2,
                color = VioletBlue,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.6f),
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            if (!achievement.isAchieved && achievement.requiredCount != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Brilliant,
                        trackColor = VioletBlue.copy(alpha = 0.1f)
                    )

                    Text(
                        text = "${achievement.progress}/${achievement.requiredCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletBlue.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        fontFamily = Stolzl,
        fontWeight = FontWeight.Bold,
        color = VioletBlue.copy(alpha = 0.8f))
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = Brilliant,
            strokeWidth = 2.dp)
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = Brilliant,
            modifier = Modifier.size(48.dp)
        )

        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = VioletBlue,
            fontFamily = Montserrat,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brilliant,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Попробовать снова")
        }
    }
}