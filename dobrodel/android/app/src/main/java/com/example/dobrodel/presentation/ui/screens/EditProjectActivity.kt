package com.example.dobrodel.presentation.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dobrodel.domain.model.Category
import com.example.dobrodel.domain.model.Tag
import com.example.dobrodel.domain.view_model.EditProjectViewModel
import com.example.dobrodel.presentation.ui.screens.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

@AndroidEntryPoint
class EditProjectActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                var selectedLocationPoint by remember { mutableStateOf<Point?>(null) }
                var location by remember { mutableStateOf("") }
                var shouldReload by remember { mutableStateOf(false) }

                val startMapForResult = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == RESULT_OK) {
                        result.data?.let { data ->
                            val latitude = data.getDoubleExtra("latitude", 0.0)
                            val longitude = data.getDoubleExtra("longitude", 0.0)
                            val address = data.getStringExtra("address") ?: ""
                            selectedLocationPoint = Point(latitude, longitude)
                            location = address
                        }
                    }
                }

                EditProjectScreen(
                    projectId = intent.getIntExtra("PROJECT_ID", -1),
                    onMapClick = {
                        startMapForResult.launch(
                            Intent(
                                this@EditProjectActivity,
                                MapSelectionActivity::class.java
                            )
                        )
                    },
                    selectedLocationPoint = selectedLocationPoint,
                    location = location,
                    onLocationChange = { location = it },
                    onLocationSelected = { point, addr ->
                        selectedLocationPoint = point
                        location = addr
                    },
                    onBack = {
                        if (shouldReload) {
                            setResult(RESULT_OK)
                        }
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun EditProjectScreen(
    projectId: Int,
    viewModel: EditProjectViewModel = hiltViewModel(),
    onMapClick: () -> Unit,
    selectedLocationPoint: Point?,
    location: String,
    onLocationChange: (String) -> Unit,
    onLocationSelected: (Point?, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val project by viewModel.project.collectAsState()
    val scrollState = rememberScrollState()

    val categories by viewModel.categories.collectAsState()
    val tags by viewModel.tags.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf<LocalDateTime?>(null) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var minAge by remember { mutableStateOf("") }
    var maxParticipants by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var currentImageUrl by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedTags by remember { mutableStateOf<Set<Tag>>(emptySet()) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    val toastMessage by viewModel.toastMessage.collectAsState()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            delay(100)
            viewModel.clearToastMessage()
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            (context as Activity).setResult(Activity.RESULT_OK)
            onBack()
        }
    }

    LaunchedEffect(project) {
        project?.let {
            val geom = parseGeom(it.location.geom)

            title = it.title
            description = it.description

            val zonedStart = it.startDate.withZoneSameInstant(ZoneId.systemDefault())
            startDate = zonedStart.toLocalDateTime()

            val zonedEnd = it.endDate.withZoneSameInstant(ZoneId.systemDefault())
            durationMinutes = Duration.between(zonedStart, zonedEnd).toMinutes().toInt()

            minAge = it.minAge.toString()
            maxParticipants = it.maxParticipants.toString()
            currentImageUrl = it.imageUrl
            selectedCategory = it.category
            println(selectedCategory)

            selectedTags = it.tags.toSet()

            onLocationSelected(
                Point(geom.latitude, geom.longitude),
                it.location.address
            )
            onLocationChange(it.location.address)
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Lavender)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            HeaderSection("Редактирование проекта")

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (project != null) {
                        ProjectInputFields(
                            title = title,
                            description = description,
                            startDate = startDate,
                            durationMinutes = durationMinutes,
                            minAge = minAge,
                            maxParticipants = maxParticipants,
                            location = location,
                            imageUri = imageUri,
                            selectedCategory = selectedCategory,
                            selectedTags = selectedTags,
                            selectedLocationPoint = selectedLocationPoint
                                ?: parseGeom(project!!.location.geom),
                            errors = state.errors,
                            onTitleChange = {
                                title = it
                                viewModel.clearError("title")
                            },
                            onDescriptionChange = {
                                description = it
                                viewModel.clearError("description")
                            },
                            onStartDateChange = {
                                startDate = it
                                viewModel.clearError("startDate")
                            },
                            onDurationChange = {
                                durationMinutes = it
                                viewModel.clearError("duration")
                            },
                            onMinAgeChange = {
                                minAge = it
                                viewModel.clearError("minAge")
                            },
                            onMaxParticipantsChange = {
                                maxParticipants = it
                                viewModel.clearError("maxParticipants")
                            },
                            onLocationChange = {
                                onLocationChange(it)
                                viewModel.clearError("location")
                            },
                            onImageSelected = {
                                imageUri = it
                                viewModel.clearError("image")
                            },
                            onCategorySelected = {
                                selectedCategory = it
                                viewModel.clearError("category")
                            },
                            onTagSelected = { tag, selected ->
                                selectedTags =
                                    if (selected) selectedTags + tag else selectedTags - tag
                                viewModel.clearError("tags")
                            },
                            onLocationSelected = onLocationSelected,
                            onMapClick = onMapClick,
                            categories = categories,
                            tags = tags,
                            viewModel = viewModel,
                            currentImageUrl = currentImageUrl
                        )

                        CreateProjectButton(
                            isLoading = state.loading,
                            onClick = {
                                viewModel.clearError("general")
                                viewModel.updateProject(
                                    title = title,
                                    description = description,
                                    startDate = startDate,
                                    durationMinutes = durationMinutes,
                                    minAge = minAge.toIntOrNull() ?: 14,
                                    maxParticipants = maxParticipants.toIntOrNull() ?: 3,
                                    location = selectedLocationPoint,
                                    address = location,
                                    category = selectedCategory,
                                    tags = selectedTags,
                                    imageUri = imageUri,
                                    currentImageUrl = currentImageUrl
                                )
                            },
                            isEditMode = true
                        )
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(title: String) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { (context as Activity).finish() }
                    .background(VioletBlue.copy(alpha = 0.1f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIos,
                    contentDescription = "Назад",
                    tint = Brilliant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = Stolzl,
                fontWeight = FontWeight.Bold,
                color = Brilliant,
                fontSize = 28.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Text(
            text = "Обновите информацию о вашем проекте",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = Montserrat,
            color = Brilliant.copy(alpha = 0.8f),
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

fun parseGeom(geomString: String): Point {
    val pattern = """POINT\s*\(([\d.]+)\s+([\d.]+)\)""".toRegex()
    val (lat, lon) = pattern.find(geomString)?.destructured ?: return Point(0.0, 0.0)
    return Point(lat.toDouble(), lon.toDouble())
}