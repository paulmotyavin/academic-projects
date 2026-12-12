package com.example.dobrodel.presentation.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.example.dobrodel.domain.model.VolunteerProject
import com.example.dobrodel.domain.view_model.SortDirection
import com.example.dobrodel.domain.view_model.SortState
import com.example.dobrodel.domain.view_model.SortType
import com.example.dobrodel.domain.view_model.VolunteerSearchViewModel
import com.example.dobrodel.presentation.ui.components.NetworkNotificationHost
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import dagger.hilt.android.AndroidEntryPoint
import java.time.temporal.ChronoUnit

@AndroidEntryPoint
class AllProjectsActivity : ComponentActivity() {
    private val viewModel: VolunteerSearchViewModel by viewModels()

    companion object {
        private const val KEY_CATEGORY_ID = "category_id"

        fun start(context: Context, categoryId: Int) {
            Intent(context, AllProjectsActivity::class.java).apply {
                putExtra(KEY_CATEGORY_ID, categoryId)
                context.startActivity(this)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val categoryId = intent.getIntExtra(KEY_CATEGORY_ID, -1)

        setContent {
            AllProjectsScreen(
                categoryId = categoryId,
                viewModel = viewModel,
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllProjectsScreen(
    categoryId: Int,
    viewModel: VolunteerSearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val notification by viewModel.notifications.collectAsState(null)
    var searchQuery by remember { mutableStateOf("") }
    var sortState by remember { mutableStateOf(SortState(SortType.NAME)) }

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
                            text = state.categories.find { it.id == categoryId }?.name ?: "Все проекты",
                            fontFamily = Stolzl,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                "Назад",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        SortMenu(
                            sortState = sortState,
                            onSortSelected = { newType ->
                                sortState = if (newType == sortState.type) {
                                    sortState.copy(direction = sortState.direction.reverse())
                                } else {
                                    SortState(newType)
                                }
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = VioletBlue
                    )
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(padding)) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier.padding(16.dp)
                )

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Brilliant)
                    }

                } else {
                    val filteredProjects = remember(state.allProjects, searchQuery, sortState) {
                        state.allProjects
                            .filter {
                                it.category.id == categoryId &&
                                        it.title.contains(searchQuery, ignoreCase = true)
                            }
                            .sortedWith(
                                when (sortState.type) {
                                    SortType.NAME -> {
                                        if (sortState.direction == SortDirection.ASC) {
                                            compareBy { it.title.lowercase() }
                                        } else {
                                            compareByDescending { it.title.lowercase() }
                                        }
                                    }

                                    SortType.AGE -> {
                                        if (sortState.direction == SortDirection.ASC) {
                                            compareBy { it.minAge }
                                        } else {
                                            compareByDescending { it.minAge }
                                        }
                                    }

                                    SortType.DURATION -> {
                                        val durationComparator = compareBy<VolunteerProject> {
                                            ChronoUnit.HOURS.between(it.startDate, it.endDate)
                                        }
                                        if (sortState.direction == SortDirection.ASC) {
                                            durationComparator
                                        } else {
                                            durationComparator.reversed()
                                        }
                                    }
                                }
                            )
                    }

                    if (filteredProjects.isEmpty()) {
                        EmptyProjectsState()
                    } else {
                        VerticalProjectsList(
                            projects = filteredProjects,
                            onFavoriteClick = { project -> viewModel.toggleFavorite(project.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = VioletBlue.copy(alpha = 0.6f)
            )
        },
        placeholder = {
            Text(
                "Поиск проектов...",
                color = VioletBlue.copy(alpha = 0.4f),
                fontFamily = Montserrat
            )
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun SortMenu(
    sortState: SortState,
    onSortSelected: (SortType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = "Сортировка",
                tint = Color.White
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color.White)
                .padding(8.dp)
        ) {
            SortType.values().forEach { sortType ->
                val isSelected = sortType == sortState.type
                val directionIcon = when {
                    isSelected && sortState.direction == SortDirection.ASC -> Icons.Default.ArrowUpward
                    isSelected && sortState.direction == SortDirection.DESC -> Icons.Default.ArrowDownward
                    else -> null
                }

                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = directionIcon!!,
                                    contentDescription = null,
                                    tint = VioletBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = getSortLabel(sortType),
                                color = if (isSelected) VioletBlue else Color.Black,
                                fontFamily = Montserrat,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    },
                    onClick = {
                        onSortSelected(sortType)
                        expanded = false
                    },
                    modifier = Modifier.background(
                        if (isSelected) VioletBlue.copy(alpha = 0.1f) else Color.Transparent
                    )
                )
            }
        }
    }
}

private fun getSortLabel(sortType: SortType): String {
    return when (sortType) {
        SortType.NAME -> "По названию"
        SortType.AGE -> "По возрасту"
        SortType.DURATION -> "По продолжительности"
    }
}

fun SortDirection.reverse() = when (this) {
    SortDirection.ASC -> SortDirection.DESC
    SortDirection.DESC -> SortDirection.ASC
}

@Composable
private fun VerticalProjectsList(
    projects: List<VolunteerProject>,
    onFavoriteClick: (VolunteerProject) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(projects) { project ->
            HorizontalProjectCard(
                project = project,
                onFavoriteClick = { onFavoriteClick(project) }
            )
        }
    }
}

@Composable
private fun HorizontalProjectCard(
    project: VolunteerProject,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeStatus = remember { calculateTimeStatus(project.startDate, project.endDate) }
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = VioletBlue.copy(alpha = 0.1f)
            )
            .clickable {
                val intent = Intent(context, DetailProjectActivity::class.java).apply {
                    putExtra("PROJECT_ID", project.id)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                SubcomposeAsyncImage(
                    model = project.imageUrl,
                    contentDescription = "Изображение проекта",
                    modifier = Modifier.fillMaxSize(),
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
                            contentDescription = "Ошибка загрузки изображения",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(getStatusColor(timeStatus.first))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = getStatusText(timeStatus.first).uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = project.title,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = Stolzl,
                            color = VioletBlue,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 20.sp
                        )

                        // Age badge moved here next to favorite button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(VioletBlue.copy(alpha = 0.1f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${project.minAge}+",
                                color = VioletBlue,
                                fontSize = 12.sp,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Category chip row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        CategoryChip(
                            category = project.category.name,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    InfoRow(
                        icon = Icons.Default.Schedule,
                        text = "${timeStatus.first} • ${timeStatus.second}",
                        iconColor = Brilliant
                    )

                    InfoRow(
                        icon = Icons.Default.Place,
                        text = project.location.address,
                        iconColor = VioletBlue.copy(alpha = 0.6f)
                    )
                }

                Column {
                    ParticipantsProgress(
                        current = project.currentParticipants,
                        max = project.maxParticipants,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    text: String,
    iconColor: Color = Brilliant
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
private fun EmptyProjectsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            tint = Brilliant.copy(alpha = 0.3f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Ничего не найдено",
            style = MaterialTheme.typography.titleMedium,
            color = VioletBlue
        )

        Text(
            text = "Попробуйте изменить поисковый запрос\nили параметры фильтрации",
            color = VioletBlue.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}