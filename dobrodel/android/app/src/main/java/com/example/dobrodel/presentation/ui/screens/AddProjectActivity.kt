package com.example.dobrodel.presentation.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.rememberAsyncImagePainter
import com.example.dobrodel.domain.model.Category
import com.example.dobrodel.domain.model.Tag
import com.example.dobrodel.domain.view_model.CreateProjectViewModel
import com.example.dobrodel.domain.view_model.EditProjectViewModel
import com.example.dobrodel.presentation.ui.components.DateTimeField
import com.example.dobrodel.presentation.ui.components.ErrorIconWithTooltip
import com.example.dobrodel.presentation.ui.components.SuggestionItem
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.example.dobrodel.presentation.ui.theme.YellowBright
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.BoundingBox
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.search.Response
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManager
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.Session
import com.yandex.mapkit.search.SuggestItem
import com.yandex.mapkit.search.SuggestOptions
import com.yandex.mapkit.search.SuggestResponse
import com.yandex.mapkit.search.SuggestSession
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@AndroidEntryPoint
class AddProjectActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                var selectedLocationPoint by remember { mutableStateOf<Point?>(null) }
                var location by remember { mutableStateOf("") }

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

                AddProjectScreen(
                    onMapClick = {
                        startMapForResult.launch(
                            Intent(
                                this@AddProjectActivity,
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
                    }
                )
            }
        }
    }
}

@Composable
fun AddProjectScreen(
    viewModel: CreateProjectViewModel = hiltViewModel(),
    onMapClick: () -> Unit,
    selectedLocationPoint: Point?,
    location: String,
    onLocationChange: (String) -> Unit,
    onLocationSelected: (Point?, String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()

    val categories by viewModel.categories.collectAsState()
    val tags by viewModel.tags.collectAsState()

    var isLocationSelected by remember { mutableStateOf(false) }

    LaunchedEffect(selectedLocationPoint) {
        isLocationSelected = selectedLocationPoint != null
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf<LocalDateTime?>(null) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var minAge by remember { mutableStateOf("") }
    var maxParticipants by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedTags by remember { mutableStateOf<Set<Tag>>(emptySet()) }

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
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Lavender)
    )
    {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 15.dp)
        ) {
            HeaderSection()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize()
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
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
                        selectedLocationPoint = selectedLocationPoint,
                        errors = state.errors,
                        onTitleChange = { title = it },
                        onDescriptionChange = { description = it },
                        onStartDateChange = { startDate = it },
                        onDurationChange = { durationMinutes = it },
                        onMinAgeChange = { minAge = it },
                        onMaxParticipantsChange = { maxParticipants = it },
                        onLocationChange = {
                            onLocationChange(it)
                            isLocationSelected = it.isNotEmpty()
                        },
                        onImageSelected = { imageUri = it },
                        onCategorySelected = { selectedCategory = it },
                        onTagSelected = { tag, selected ->
                            selectedTags = if (selected) selectedTags + tag else selectedTags - tag
                        },
                        onLocationSelected = { point, address ->
                            onLocationSelected(point, address)
                        },
                        onMapClick = {
                            if (isLocationSelected) {
                                onLocationSelected(null, "")
                                onLocationChange("")
                            } else {
                                onMapClick()
                            }
                        },
                        categories = categories,
                        tags = tags,
                        viewModel = viewModel
                    )

                    CreateProjectButton(
                        isLoading = state.loading,
                        onClick = {
                            viewModel.clearError("general")
                            viewModel.createProject(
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
                                imageUri = imageUri
                            )
                        }
                    )
                }
            }

        }
    }
}

@Composable
fun HeaderSection() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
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
                text = "Новый проект",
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
            text = "Расскажите о вашем проекте",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = Montserrat,
            color = Brilliant.copy(alpha = 0.8f),
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
fun ProjectInputFields(
    title: String,
    description: String,
    startDate: LocalDateTime?,
    durationMinutes: Int,
    minAge: String,
    maxParticipants: String,
    location: String,
    imageUri: Uri?,
    selectedCategory: Category?,
    selectedTags: Set<Tag>,
    errors: Map<String, String>,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStartDateChange: (LocalDateTime?) -> Unit,
    onDurationChange: (Int) -> Unit,
    onMinAgeChange: (String) -> Unit,
    onMaxParticipantsChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onImageSelected: (Uri?) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onTagSelected: (Tag, Boolean) -> Unit,
    selectedLocationPoint: Point?,
    onLocationSelected: (Point?, String) -> Unit,
    onMapClick: () -> Unit,
    categories: List<Category>,
    tags: List<Tag>,
    currentImageUrl: String? = null,
    viewModel: Any
) {
    // Приводим к нужному типу внутри компонента
    val createVm = viewModel as? CreateProjectViewModel
    val editVm = viewModel as? EditProjectViewModel

    // Общие методы
    fun clearError(key: String) {
        createVm?.clearError(key) ?: editVm?.clearError(key)
    }

    // Получаем категории и теги
    val categories by remember(createVm, editVm) {
        createVm?.categories ?: editVm!!.categories
    }.collectAsState()

    val tags by remember(createVm, editVm) {
        createVm?.tags ?: editVm!!.tags
    }.collectAsState()

    SectionTitle("Основная информация")

    StyledTextField(
        value = title,
        label = "Название проекта",
        onValueChange = {
            onTitleChange(it)
            clearError("title")
        },
        error = errors["title"]
    )

    StyledTextField(
        value = description,
        label = "Описание проекта",
        onValueChange = {
            onDescriptionChange(it)
            clearError("description")
        },
        modifier = Modifier.height(120.dp),
        error = errors["description"],
        singleLine = false
    )

    DateTimeField(
        label = "Дата и время начала",
        value = startDate,
        onValueChange = {
            onStartDateChange(it)
            clearError("startDate")
        },
        error = errors["startDate"]
    )

    SectionTitle("Детали мероприятия")

    DurationPickerSection(
        durationMinutes = durationMinutes,
        onDurationChange = {
            onDurationChange(it)
            clearError("duration")
        },
        error = errors["duration"]
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        NumberInputSection(
            title = "Мин. возраст",
            value = minAge,
            range = 14..100,
            onValueChange = {
                onMinAgeChange(it)
                clearError("minAge")
            },
            error = errors["minAge"],
            modifier = Modifier.weight(1f)
        )

        NumberInputSection(
            title = "Макс. участников",
            value = maxParticipants,
            range = 1..999,
            onValueChange = {
                onMaxParticipantsChange(it)
                clearError("maxParticipants")
            },
            error = errors["maxParticipants"],
            modifier = Modifier.weight(1f)
        )
    }

    SectionTitle("Местоположение")

    LocationSection(
        address = location,
        selectedLocationPoint = selectedLocationPoint,
        onAddressChange = {
            onLocationChange(it)
            clearError("location")
        },
        onLocationSelected = { point, addr ->
            onLocationSelected(point, addr)
        },
        onMapClick = onMapClick,
        error = errors["location"]
    )

    SectionTitle("Изображение")

    ImageUploadSection(
        imageUri = imageUri,
        onImageSelected = {
            onImageSelected(it)
            clearError("image")
        },
        error = errors["image"],
        currentImageUrl = currentImageUrl
    )

    SectionTitle("Категория")

    CategorySection(
        categories = categories,
        selectedCategory = selectedCategory,
        onCategorySelected = {
            onCategorySelected(it)
            clearError("category")
        },
        error = errors["category"]
    )

    SectionTitle("Тэги")

    TagSection(
        tags = tags,
        selectedTags = selectedTags,
        onTagSelected = { tag, selected ->
            onTagSelected(tag, selected)
            clearError("tags")
        },
        error = errors["tags"]
    )
}

@Composable
private fun StyledTextField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontFamily = Montserrat) },
            modifier = modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (error != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = if (error != null) Color.Red else VioletBlue.copy(alpha = 0.3f),
                focusedLabelColor = if (error != null) Color.Red else Brilliant
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            singleLine = singleLine,
            trailingIcon = { error?.let { ErrorIconWithTooltip(it) } }
        )
    }
}

@Composable
private fun DurationPickerSection(
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    error: String?
) {
    var hours by remember(durationMinutes) { mutableIntStateOf(durationMinutes / 60) }
    var minutes by remember(durationMinutes) { mutableIntStateOf(durationMinutes % 60) }

    LaunchedEffect(durationMinutes) {
        hours = durationMinutes / 60
        minutes = durationMinutes % 60
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DurationPickerItem(
            label = "Часы",
            value = hours,
            range = 0..24,
            onValueChange = { newHours ->
                onDurationChange(newHours * 60 + minutes)
            }
        )

        DurationPickerItem(
            label = "Минуты",
            value = minutes,
            range = 0..59,
            onValueChange = { newMinutes ->
                onDurationChange(hours * 60 + newMinutes)
            }
        )
    }
    error?.let {
        Text(
            text = it,
            color = Color.Red,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
    }
}

@Composable
private fun DurationPickerItem(
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = VioletBlue.copy(alpha = 0.6f),
                fontFamily = Montserrat
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { if (value > range.first) onValueChange(value - 1) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Уменьшить",
                        tint = Brilliant
                    )
                }

                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleLarge,
                    color = Brilliant,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Stolzl
                )

                IconButton(
                    onClick = { if (value < range.last) onValueChange(value + 1) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Увеличить",
                        tint = Brilliant
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberInputSection(
    title: String,
    value: String,
    range: IntRange,
    onValueChange: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(value) }

    LaunchedEffect(value) {
        text = value
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = VioletBlue.copy(alpha = 0.6f),
            fontFamily = Montserrat
        )

        CompactNumberInput(
            value = text,
            onValueChange = {
                text = it
                onValueChange(it)
            },
            range = range,
            error = error,
            modifier = Modifier
                .padding(top = 8.dp)
                .width(120.dp)
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CompactNumberInput(
    value: String,
    onValueChange: (String) -> Unit,
    range: IntRange,
    error: String?,
    modifier: Modifier = Modifier
) {
    var textValue by remember(value) { mutableStateOf(value) }
    var validatedValue by remember(value.toIntOrNull() ?: range.first) {
        mutableIntStateOf(value.toIntOrNull() ?: range.first)
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    // Обновляем состояние при изменении внешнего значения
    LaunchedEffect(value) {
        textValue = value
        validatedValue = value.toIntOrNull() ?: range.first
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = if (error != null) Color.Red else VioletBlue.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            IconButton(
                onClick = {  },
                modifier = Modifier
                    .size(32.dp)
                    .pointerInteropFilter { event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                coroutineScope.launch {
                                    while (true) {
                                        val newValue =
                                            (validatedValue - 1).coerceAtLeast(range.first)
                                        validatedValue = newValue
                                        textValue = newValue.toString()
                                        onValueChange(newValue.toString())
                                        delay(100)
                                    }
                                }
                                true
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                coroutineScope.coroutineContext.cancelChildren()
                                true
                            }

                            else -> false
                        }
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = if (validatedValue == range.first) Color.LightGray else Brilliant
                )
            }
            BasicTextField(
                value = textValue,
                onValueChange = { newText ->
                    textValue = newText.filter { it.isDigit() }
                },
                modifier = Modifier
                    .width(48.dp)
                    .padding(horizontal = 4.dp)
                    .onFocusChanged { focusState ->
                        if (!focusState.isFocused) {
                            keyboardController?.hide()
                            val newValue = textValue.toIntOrNull()?.coerceIn(range) ?: range.first
                            validatedValue = newValue
                            textValue = newValue.toString()
                            onValueChange(newValue.toString())
                        }
                    },
                textStyle = TextStyle(
                    color = VioletBlue,
                    fontFamily = Stolzl,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            IconButton(
                onClick = { /* Пустой */ },
                modifier = Modifier
                    .size(32.dp)
                    .pointerInteropFilter { event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                coroutineScope.launch {
                                    while (true) {
                                        val newValue = (validatedValue + 1).coerceAtMost(range.last)
                                        validatedValue = newValue
                                        textValue = newValue.toString()
                                        onValueChange(newValue.toString())
                                        delay(100)
                                    }
                                }
                                true
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                coroutineScope.coroutineContext.cancelChildren()
                                true
                            }

                            else -> false
                        }
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = if (validatedValue == range.last) Color.LightGray else Brilliant
                )
            }
        }

        if (error != null) {
            Box(modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = (-4).dp, end = (-4).dp)) {
                ErrorIconWithTooltip(error)
            }
        }
    }
}

@Composable
private fun LocationSection(
    address: String,
    selectedLocationPoint: Point?,
    onAddressChange: (String) -> Unit,
    onLocationSelected: (Point?, String) -> Unit,
    onMapClick: () -> Unit,
    error: String?
) {
    Column {
        AddressAutocompleteField(
            address = address,
            selectedLocationPoint = selectedLocationPoint,
            onAddressChange = onAddressChange,
            onLocationSelected = onLocationSelected,
            onMapClick = onMapClick,
            error = error
        )
    }
}

@Composable
private fun ImageUploadSection(
    imageUri: Uri?,
    onImageSelected: (Uri?) -> Unit,
    error: String?,
    currentImageUrl: String?
) {
    val shape = RoundedCornerShape(16.dp)
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            if (context.contentResolver.getType(it)?.startsWith("image/") == true) {
                onImageSelected(it)
            } else {
                Toast.makeText(context, "Выберите изображение", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column {
        if (imageUri != null || currentImageUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = rememberAsyncImagePainter(model = imageUri ?: currentImageUrl),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = { onImageSelected(null) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Удалить изображение",
                        tint = Color.White
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .clip(shape)
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable { launcher.launch("image/*") },
                shape = shape,
                colors = CardDefaults.cardColors(
                    containerColor = Cornflower.copy(alpha = 0.1f)
                ),
                border = BorderStroke(1.dp, Cornflower)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить изображение",
                        tint = Cornflower,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Добавить обложку",
                        color = Cornflower,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium
                    )
                }

            }
            error?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp, start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CategorySection(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category) -> Unit,
    error: String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                CategoryChip(
                    name = category.name,
                    selected = selectedCategory?.id == category.id,
                    onClick = { onCategorySelected(category) }
                )
            }
        }
        error?.let {
            Text(
                text = it,
                color = Color.Red,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun CategoryChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Card(
        modifier = Modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .height(40.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Brilliant else Color.White
        ),
        shape = shape,
        border = BorderStroke(1.dp, Brilliant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                color = if (selected) Color.White else Brilliant,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TagSection(
    tags: List<Tag>,
    selectedTags: Set<Tag>,
    onTagSelected: (Tag, Boolean) -> Unit,
    error: String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(tags) { tag ->
                TagChip(
                    name = tag.name,
                    selected = selectedTags.contains(tag),
                    onClick = { onTagSelected(tag, !selectedTags.contains(tag)) }
                )
            }
        }
        error?.let {
            Text(
                text = it,
                color = Color.Red,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun TagChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Card(
        modifier = Modifier
            .clip(shape)
            .height(40.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) YellowBright else Color.White
        ),
        shape = shape,
        border = BorderStroke(1.dp, YellowBright)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                color = if (selected) Color.White else YellowBright,
                fontFamily = Montserrat,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = Stolzl,
        color = VioletBlue,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
fun CreateProjectButton(
    onClick: () -> Unit,
    isLoading: Boolean,
    isEditMode: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Brilliant,
            contentColor = Color.White,
            disabledContainerColor = Brilliant.copy(alpha = 0.8f),
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        enabled = !isLoading
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.background(Color.Transparent)
            ) {
                CircularProgressIndicator(
                    color = Brilliant,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Загрузка",
                    fontSize = 18.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        } else {
            Text(
                text = if (isEditMode) "Изменить проект" else "Создать проект",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun AddressAutocompleteField(
    address: String,
    selectedLocationPoint: Point?,
    onAddressChange: (String) -> Unit,
    onLocationSelected: (Point?, String) -> Unit,
    onMapClick: () -> Unit,
    error: String?
) {
    val context = LocalContext.current
    val searchManager =
        remember { SearchFactory.getInstance().createSearchManager(SearchManagerType.COMBINED) }
    var suggestions by remember { mutableStateOf<List<SuggestItem>>(emptyList()) }
    var showSuggestions by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        MapKitFactory.initialize(context)
        MapKitFactory.getInstance().onStart()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = address,
            onValueChange = {
                onAddressChange(it)
                showSuggestions = true
                if (it.length >= 2) {
                    isLoading = true
                    fetchSuggestions(it, searchManager) { items ->
                        suggestions = items.filter { it.center != null }
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Адрес", fontFamily = Montserrat) },
            trailingIcon = {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Brilliant,
                            strokeWidth = 2.dp
                        )
                    }
                    IconButton(onClick = onMapClick) {
                        Icon(
                            imageVector = if (selectedLocationPoint != null) Icons.Default.Close else Icons.Default.Map,
                            contentDescription = if (selectedLocationPoint != null) "Удалить адрес" else "Выбрать на карте",
                            tint = Brilliant
                        )
                    }
                    error?.let {
                        ErrorIconWithTooltip(errorMessage = it)
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if(error != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = if(error != null) Color.Red else VioletBlue.copy(alpha = 0.3f),
                focusedLabelColor = if(error != null) Color.Red else Brilliant,
                disabledContainerColor = Color.White,
                disabledIndicatorColor = Brilliant,
                disabledTextColor = Color.Gray.copy(alpha = 0.9f),
                disabledLabelColor = Brilliant
            ),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            enabled = selectedLocationPoint == null
        )

        AnimatedVisibility(
            visible = showSuggestions && suggestions.isNotEmpty(),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 200.dp)
                        .background(Color.White)
                ) {
                    items(suggestions) { suggestion ->
                        SuggestionItem(
                            suggestion = suggestion,
                            onClick = {
                                searchManager.submit(
                                    suggestion.displayText ?: "",
                                    Geometry.fromPoint(suggestion.center!!),
                                    SearchOptions(),
                                    object : Session.SearchListener {
                                        override fun onSearchResponse(response: Response) {
                                            val point = response.collection.children
                                                .firstOrNull()
                                                ?.obj?.geometry?.firstOrNull()?.point

                                            point?.let {
                                                onLocationSelected(it, suggestion.displayText ?: "")
                                                onAddressChange(suggestion.displayText ?: "")
                                                showSuggestions = false
                                            }
                                        }

                                        override fun onSearchError(error: com.yandex.runtime.Error) {
                                            Toast.makeText(
                                                context,
                                                "Ошибка определения адреса",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun fetchSuggestions(
    query: String,
    searchManager: SearchManager,
    onResult: (List<SuggestItem>) -> Unit
) {
    val suggestSession = searchManager.createSuggestSession()
    val boundingBox = BoundingBox(
        Point(55.55, 37.37),
        Point(56.0, 37.9)
    )

    val options = SuggestOptions().apply {
        userPosition = Point(55.751574, 37.573856)
        suggestWords = true
    }

    suggestSession.suggest(
        query,
        boundingBox,
        options,
        object : SuggestSession.SuggestListener {
            override fun onResponse(response: SuggestResponse) {
                onResult(response.items)
            }

            override fun onError(error: com.yandex.runtime.Error) {
                onResult(emptyList())
            }
        }
    )
}