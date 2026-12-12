package com.example.dobrodel.presentation.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.VectorDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.dobrodel.R
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.BoundingBox
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.location.Location
import com.yandex.mapkit.location.LocationListener
import com.yandex.mapkit.location.LocationStatus
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.search.Response
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.Session
import com.yandex.mapkit.search.SuggestItem
import com.yandex.mapkit.search.SuggestOptions
import com.yandex.mapkit.search.SuggestResponse
import com.yandex.mapkit.search.SuggestSession
import com.yandex.runtime.Error
import com.yandex.runtime.image.ImageProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun YandexMap(
    modifier: Modifier = Modifier,
    onLocationSelected: (Point?, String) -> Unit = { _, _ -> },
    showBackButton: Boolean = true,
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val locationManager = remember { MapKitFactory.getInstance().createLocationManager() }
    val searchManager =
        remember { SearchFactory.getInstance().createSearchManager(SearchManagerType.COMBINED) }

    var searchQuery by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<SuggestItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var userLocation by remember { mutableStateOf<Point?>(null) }
    var selectedPoint by remember { mutableStateOf<Point?>(null) }
    var address by remember { mutableStateOf("") }

    var userLocationPlacemark by remember { mutableStateOf<PlacemarkMapObject?>(null) }
    var selectedPlacemark by remember { mutableStateOf<PlacemarkMapObject?>(null) }

    val suggestSession = remember { searchManager.createSuggestSession() }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        MapKitFactory.getInstance().onStart()
        mapView.onStart()

        val initialPosition = Point(55.753544, 37.621202)
        mapView.map.move(
            CameraPosition(initialPosition, 16f, 0f, 0f),
            Animation(Animation.Type.SMOOTH, 0f),
            null
        )

        onDispose {
            MapKitFactory.getInstance().onStop()
            mapView.onStop()
        }
    }

    LaunchedEffect(selectedPoint) {
        selectedPoint?.let { point ->
            searchManager.submit(
                "${point.latitude},${point.longitude}",
                Geometry.fromPoint(point),
                SearchOptions().apply { resultPageSize = 1 },
                object : Session.SearchListener {
                    override fun onSearchResponse(response: Response) {
                        val result = response.collection.children.firstOrNull()?.obj
                        address =
                            "${result?.name ?: "Адрес не найден"}\n${result?.descriptionText ?: ""}"
                        onLocationSelected(point, address)
                    }

                    override fun onSearchError(error: Error) {
                        address = "Ошибка определения адреса: ${error}"
                    }
                }
            )
        }
    }

    LaunchedEffect(locationPermissionState.status) {
        if (locationPermissionState.status.isGranted) {
            locationManager.requestSingleUpdate(object : LocationListener {
                override fun onLocationUpdated(location: Location) {
                    userLocation = location.position
                    userLocationPlacemark?.let { mapView.map.mapObjects.remove(it) }
                    userLocationPlacemark = mapView.map.mapObjects.addPlacemark().apply {
                        geometry = location.position
                        setIcon(createUserLocationIcon(context))
                        isDraggable = false
                    }
                    mapView.map.move(
                        CameraPosition(location.position, 17f, 0f, 0f),
                        Animation(Animation.Type.SMOOTH, 1f),
                        null
                    )
                }

                override fun onLocationStatusUpdated(status: LocationStatus) {}
            })
        }
    }

    LaunchedEffect(selectedPoint) {
        selectedPoint?.let { point ->
            selectedPlacemark?.let { mapView.map.mapObjects.remove(it) }
            selectedPlacemark = mapView.map.mapObjects.addPlacemark().apply {
                geometry = point
                setIcon(createSelectedLocationIcon(context))
                isDraggable = false
                addTapListener { _, _ ->
                    selectedPoint = null
                    true
                }
            }
        } ?: run {
            selectedPlacemark?.let {
                mapView.map.mapObjects.remove(it)
                selectedPlacemark = null
            }
        }
    }

    LaunchedEffect(searchQuery) {
        searchJob?.cancel()
        searchError = null
        if (searchQuery.length >= 3) {
            isLoading = true
            searchJob = launch {
                delay(300)
                try {
                    val point = userLocation ?: Point(55.753673, 37.61988)
                    val boundingBox = BoundingBox(
                        Point(point.latitude - 0.1, point.longitude - 0.1),
                        Point(point.latitude + 0.1, point.longitude + 0.1)
                    )

                    val suggestOptions = SuggestOptions().apply {
                        userPosition = userLocation
                        suggestWords = true

                    }

                    suggestSession.suggest(
                        searchQuery,
                        boundingBox,
                        suggestOptions,
                        object : SuggestSession.SuggestListener {
                            override fun onResponse(p0: SuggestResponse) {
                                suggestions = p0.items
                                isLoading = false
                            }

                            override fun onError(error: Error) {
                                searchError = "Ошибка поиска: ${error}"
                                suggestions = emptyList()
                                isLoading = false
                            }
                        }
                    )
                } catch (e: Exception) {
                    searchError = "Ошибка: ${e.localizedMessage}"
                    isLoading = false
                }
            }
        } else {
            suggestions = emptyList()
            isLoading = false
        }
    }

    DisposableEffect(Unit) {
        val listener = object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                selectedPoint = point
                onLocationSelected(point, address)
            }

            override fun onMapLongTap(map: Map, point: Point) {}
        }

        mapView.map.addInputListener(listener)
        onDispose {
            mapView.map.removeInputListener(listener)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth()
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { (context as Activity).finish() }, modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Назад",
                        tint = Brilliant
                    )
                }

                SearchTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }



            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp),
                    color = VioletBlue
                )
            }

            searchError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }

            SuggestionsList(
                suggestions = suggestions,
                onSuggestionClick = { suggestion ->
                    suggestion.center?.let { center ->
                        searchManager.submit(
                            suggestion.displayText ?: "",
                            Geometry.fromPoint(center),
                            SearchOptions(),
                            object : Session.SearchListener {
                                override fun onSearchResponse(response: Response) {
                                    response.collection.children.firstOrNull()?.obj?.let { obj ->
                                        obj.geometry.firstOrNull()?.point?.let { point ->
                                            mapView.map.move(
                                                CameraPosition(point, 17f, 0f, 0f),
                                                Animation(Animation.Type.SMOOTH, 1f),
                                                null
                                            )
                                            selectedPoint = point
                                            onLocationSelected(point, address)
                                        }
                                    }
                                    searchQuery = ""
                                    suggestions = emptyList()
                                }

                                override fun onSearchError(error: Error) {
                                    searchQuery = ""
                                    suggestions = emptyList()
                                }
                            }
                        )
                    } ?: run {
                        searchQuery = ""
                        suggestions = emptyList()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        FloatingActionButton(
            containerColor = Brilliant,
            onClick = {
                if (locationPermissionState.status.isGranted) {
                    locationManager.requestSingleUpdate(object : LocationListener {
                        override fun onLocationUpdated(location: Location) {
                            userLocation = location.position
                            mapView.map.move(
                                CameraPosition(location.position, 17f, 0f, 0f),
                                Animation(Animation.Type.SMOOTH, 1f),
                                null
                            )
                            onLocationSelected(location.position, address)
                            selectedPoint = location.position
                        }

                        override fun onLocationStatusUpdated(status: LocationStatus) {}
                    })
                }
            },
            modifier = Modifier
                .padding(end = 16.dp, bottom = 100.dp)
                .align(Alignment.BottomEnd)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Мое местоположение",
                tint = Color.White
            )
        }

        AnimatedVisibility(
            visible = selectedPoint != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp, start = 16.dp, end = 16.dp)
        ) {
            selectedPoint?.let { point ->
                AddressInfoCard(
                    point = point,
                    address = address,
                    onDismiss = {
                        selectedPoint = null
                        onLocationSelected(null, "")
                    },
                    onClick = onConfirm
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            MapKitFactory.getInstance().onStop()
        }
    }
}

@Composable
private fun SearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White),
        placeholder = {
            Text(
                "Введите адрес...",
                color = VioletBlue.copy(alpha = 0.6f),
                fontFamily = Montserrat
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Поиск",
                tint = Brilliant
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Очистить",
                    modifier = Modifier.clickable { onValueChange("") },
                    tint = Brilliant
                )
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.White,
            unfocusedIndicatorColor = Color.White,
            focusedTextColor = VioletBlue,
            unfocusedTextColor = VioletBlue
        ),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Montserrat)
    )
}

@Composable
private fun SuggestionsList(
    suggestions: List<SuggestItem>,
    onSuggestionClick: (SuggestItem) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = suggestions.isNotEmpty(),
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .padding(top = 8.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(8.dp)
                    .heightIn(max = 200.dp)
            ) {
                items(suggestions) { suggestion ->
                    SuggestionItem(
                        suggestion = suggestion,
                        onClick = { onSuggestionClick(suggestion) }
                    )
                }
            }
        }
    }
}

@Composable
fun SuggestionItem(
    suggestion: SuggestItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = Brilliant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.size(12.dp))

        Column {
            Text(
                text = suggestion.title.text,
                style = MaterialTheme.typography.bodyMedium,
                color = VioletBlue,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold
            )

            suggestion.subtitle?.text?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VioletBlue.copy(alpha = 0.7f),
                    fontFamily = Montserrat
                )
            }

        }
    }
}

@Composable
private fun AddressInfoCard(
    point: Point,
    address: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val (mainAddress, description) = address.split("\n").let {
        if (it.size >= 2) it[0] to it[1] else address to ""
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Выбранное место",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = Stolzl,
                    fontWeight = FontWeight.Bold,
                    color = Brilliant
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Закрыть",
                    tint = Brilliant,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mainAddress,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold,
                color = VioletBlue
            )

            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = Montserrat,
                    color = VioletBlue.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Brilliant,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = "Широта: ${"%.6f".format(point.latitude)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletBlue.copy(alpha = 0.7f),
                    fontFamily = Montserrat
                )

                Text(
                    text = "Долгота: ${"%.6f".format(point.longitude)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletBlue.copy(alpha = 0.7f),
                    fontFamily = Montserrat
                )
            }

            Spacer(modifier.height(10.dp))

            Button(
                onClick = {
                    onClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(8.dp, shape = RoundedCornerShape(16.dp), clip = true),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cornflower,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Подтвердить",
                    fontSize = 18.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}


private fun createUserLocationIcon(context: Context): ImageProvider {
    return ImageProvider.fromBitmap(
        createVectorIconBitmap(
            context = context,
            drawableId = R.drawable.ic_my_location,
            tintColor = Brilliant,
            sizeDp = 48
        )
    )
}

private fun createSelectedLocationIcon(context: Context): ImageProvider {
    return ImageProvider.fromBitmap(
        createVectorIconBitmap(
            context = context,
            drawableId = R.drawable.ic_place,
            tintColor = VioletBlue,
            sizeDp = 56
        )
    )
}

fun createVectorIconBitmap(
    context: Context,
    drawableId: Int,
    tintColor: Color,
    sizeDp: Int
): Bitmap {
    val sizePx = (sizeDp * context.resources.displayMetrics.density).toInt()

    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val drawable = ContextCompat.getDrawable(context, drawableId) as VectorDrawable
    drawable.setBounds(0, 0, canvas.width, canvas.height)

    val paint = Paint().apply {
        colorFilter = PorterDuffColorFilter(
            tintColor.toArgb(),
            PorterDuff.Mode.SRC_IN
        )
    }

    drawable.draw(canvas)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)

    return bitmap
}