package com.example.dobrodel.presentation.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dobrodel.domain.model.CategoryDistribution
import com.example.dobrodel.domain.model.OrganizerStatistics
import com.example.dobrodel.domain.model.ParticipationTrend
import com.example.dobrodel.domain.model.StatusDistribution
import com.example.dobrodel.domain.view_model.StatisticsState
import com.example.dobrodel.domain.view_model.StatisticsViewModel
import com.example.dobrodel.domain.view_model.TimePeriod
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2

class StatisticsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StatisticsScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()

    LaunchedEffect(Unit){
        viewModel.loadStatistics()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Статистика проектов",
                        fontFamily = Stolzl,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VioletBlue
                )
            )
        },
        containerColor = Lavender
    ) { padding ->
        when (state) {
            is StatisticsState.Loading -> FullScreenLoader()
            is StatisticsState.Error -> ErrorState(
                message = (state as StatisticsState.Error).message,
                onRetry = { viewModel.loadStatistics() }
            )
            is StatisticsState.Success -> StatisticsContent(
                data = (state as StatisticsState.Success).data,
                selectedPeriod = selectedPeriod,
                onPeriodChange = { viewModel.setPeriod(it) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}


@Composable
private fun StatisticsContent(
    data: OrganizerStatistics,
    selectedPeriod: TimePeriod,
    onPeriodChange: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                SummaryCards(data)
            }
        }

        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                StatusDistributionChart(data.statusDistribution)
            }
        }

        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                CategoryDistributionChart(data.categoryDistribution)
            }
        }

        item {
            TimePeriodSelector(
                selectedPeriod = selectedPeriod,
                onPeriodSelected = onPeriodChange
            )
        }

        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                ParticipationTrendChart(
                    trend = data.participationTrend,
                    period = selectedPeriod
                )
            }
        }
    }
}

@Composable
private fun TimePeriodSelector(
    selectedPeriod: TimePeriod,
    onPeriodSelected: (TimePeriod) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TimePeriod.values().forEach { period ->
                PeriodChip(
                    period = period,
                    isSelected = period == selectedPeriod,
                    onClick = { onPeriodSelected(period) }
                )
            }
        }
    }
}

@Composable
private fun PeriodChip(
    period: TimePeriod,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val animatedBackground by animateColorAsState(
        targetValue = if (isSelected) VioletBlue.copy(alpha = 0.1f) else Color.Transparent,
        animationSpec = tween(300)
    )

    val animatedTextColor by animateColorAsState(
        targetValue = if (isSelected) VioletBlue else VioletBlue.copy(alpha = 0.6f),
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(animatedBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = when (period) {
                TimePeriod.WEEK -> "Неделя"
                TimePeriod.MONTH -> "Месяц"
                TimePeriod.YEAR -> "Год"
                TimePeriod.ALL -> "Все время"
            },
            color = animatedTextColor,
            fontFamily = if (isSelected) Stolzl else Montserrat,
            fontSize = 14.sp)
    }
}

@Composable
private fun SummaryCards(data: OrganizerStatistics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(delayMillis = 100))
        ) {
            StatCard(
                title = "Всего проектов",
                value = data.totalProjects.toString(),
                icon = Icons.Default.PieChart,
                modifier = Modifier.weight(1f))
        }

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(delayMillis = 200))
        ) {
            StatCard(
                title = "Активных",
                value = data.activeProjects.toString(),
                icon = Icons.Default.BarChart,
                modifier = Modifier.weight(1f))
        }

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(delayMillis = 300))
        ) {
            StatCard(
                title = "Средний охват",
                value = "%.1f".format(data.avgParticipants),
                icon = Icons.Default.ShowChart,
                modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Brilliant,
                modifier = Modifier.size(24.dp))

                        Spacer(Modifier.height(8.dp))

                        Text(
                        text = value,
                fontFamily = Stolzl,
                fontSize = 24.sp,
                color = VioletBlue)

            Text(
                text = title,
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.6f),
                fontSize = 12.sp)
        }
    }
}

@Composable
private fun StatusDistributionChart(distribution: List<StatusDistribution>) {
    var selectedIndex by remember { mutableStateOf(-1) }
    val normalizedDistribution = remember(distribution) {
        val total = distribution.sumOf { it.percentage.toDouble() }
        distribution.map {
            it.copy(percentage = (it.percentage * 100f / total).toFloat()) // Приведение к Float
        }
    }

    ChartCard(title = "Распределение по статусам") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f
                )
        ) {
            val totalSweep = normalizedDistribution.sumOf { it.percentage.toDouble() }.toFloat()
            var startAngle = -90f // Начинаем с 12 часов

            // Фон для неактивных сегментов
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.2f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = true
                )
            }

            // Активные сегменты
            Canvas(modifier = Modifier.fillMaxSize()) {
                normalizedDistribution.forEachIndexed { index, status ->
                    val sweepAngle = (status.percentage / 100f) * 360f
                    val isSelected = selectedIndex == index

                    drawArc(
                        color = status.color().let {
                            if (isSelected) it else it.copy(alpha = 0.7f)
                        },
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true
                    )
                    startAngle += sweepAngle // Обновляем начальный угол для следующего сегмента
                }
            }

            // Центральный текст
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${normalizedDistribution.sumOf { it.count }}",
                    fontFamily = Stolzl,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = "Всего проектов",
                    fontFamily = Montserrat,
                    color = Color.White
                )
            }
        }

        // Легенда
        Column(modifier = Modifier.padding(16.dp)) {
            normalizedDistribution.forEachIndexed { index, status ->
                LegendItem(
                    color = status.color(),
                    label = status.status,
                    value = "${status.count} (${"%.1f".format(status.percentage)}%)",
                    isSelected = selectedIndex == index,
                    onClick = { selectedIndex = if (selectedIndex == index) -1 else index }
                )
            }
        }
    }
}

fun Offset.getDistanceTo(other: Offset): Float {
    return kotlin.math.sqrt(
        (x - other.x) * (x - other.x) +
                (y - other.y) * (y - other.y)
    )
}

private fun calculateAngle(offset: Offset, center: Float): Float {
    val x = offset.x - center
    val y = center - offset.y
    return (atan2(y, x) * 180f / PI.toFloat() + 360f) % 360f
}

private fun findSelectedSegment(angle: Float, distribution: List<StatusDistribution>): Int {
    val total = distribution.sumOf { it.percentage.toDouble() }.toFloat()
    var startAngle = 0f

    distribution.forEachIndexed { index, status ->
        val sweepAngle = (status.percentage / total) * 360f
        if (angle >= startAngle && angle < startAngle + sweepAngle) {
            return index
        }
        startAngle += sweepAngle
    }
    return -1
}

@Composable
private fun CategoryDistributionChart(categories: List<CategoryDistribution>) {
    ChartCard(title = "Распределение по категориям") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val maxCount = categories.maxOf { it.count }.toFloat()

            categories.forEach { category ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = category.categoryName,
                        fontFamily = Montserrat,
                        color = VioletBlue,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brilliant.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(category.count / maxCount)
                                .height(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brilliant)
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "${category.count}",
                        fontFamily = Stolzl,
                        color = VioletBlue)
                }
            }
        }
    }
}

@Composable
private fun ParticipationTrendChart(
    trend: List<ParticipationTrend>,
    period: TimePeriod
) {
    val dateFormatter = remember(period) {
        when (period) {
            TimePeriod.WEEK -> SimpleDateFormat("EEE", Locale("ru"))
            TimePeriod.MONTH -> SimpleDateFormat("d MMM", Locale("ru"))
            TimePeriod.YEAR -> SimpleDateFormat("MMM", Locale("ru"))
            TimePeriod.ALL -> SimpleDateFormat("MMM yyyy", Locale("ru"))
        }
    }

    fun formatDate(dateString: String): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = formatter.parse(dateString) ?: return dateString
        return dateFormatter.format(date)
    }

    ChartCard(title = "Динамика участия") {
        Column(modifier = Modifier.padding(16.dp)) {
            var selectedPoint by remember { mutableStateOf<ParticipationTrend?>(null) }

            // Header with stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoBadge(
                    icon = Icons.Default.ShowChart,
                    value = "${trend.sumOf { it.participants }}",
                    label = "Всего участников"
                )
                InfoBadge(
                    icon = Icons.Default.TrendingUp,
                    value = "${trend.last().participants - trend.first().participants}",
                    label = "Изменение за период"
                )
            }

            // График
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val xStep = size.width / (trend.size - 1)
                            val index = (offset.x / xStep).toInt().coerceIn(0, trend.size - 1)
                            selectedPoint = trend[index]
                        }
                    }
            ) {
                val points = trend.map { it.participants }
                val maxY = (points.maxOrNull() ?: 1).let { if (it == 0) 1 else it }
                val yStep = maxY / 4f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Vertical grid
                    for (i in 1 until trend.size) {
                        drawLine(
                            color = VioletBlue.copy(alpha = 0.1f),
                            start = Offset(size.width * i / (trend.size - 1), 0f),
                            end = Offset(size.width * i / (trend.size - 1), size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Horizontal grid
                    for (i in 0..4) {
                        val yPos = size.height * (1 - i * 0.2f)
                        drawLine(
                            color = VioletBlue.copy(alpha = 0.1f),
                            start = Offset(0f, yPos),
                            end = Offset(size.width, yPos),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Линия графика с кривыми Безье
                    val path = Path().apply {
                        var previousX = 0f
                        var previousY = 0f

                        trend.forEachIndexed { index, data ->
                            val x = size.width * index / (trend.size - 1)
                            val y = size.height * (1 - data.participants.toFloat() / maxY)

                            when (index) {
                                0 -> moveTo(x, y)
                                else -> {
                                    val controlX1 = previousX + (x - previousX) * 0.3f
                                    val controlY1 = previousY
                                    val controlX2 = previousX + (x - previousX) * 0.7f
                                    val controlY2 = y
                                    cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                                }
                            }
                            previousX = x
                            previousY = y
                        }
                    }

                    drawPath(
                        path = path,
                        color = Brilliant,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )

                    // Точки с анимацией
                    trend.forEachIndexed { index, data ->
                        val x = size.width * index / (trend.size - 1)
                        val y = size.height * (1 - data.participants.toFloat() / maxY)
                        drawCircle(
                            color = Brilliant,
                            radius = 8f,
                            center = Offset(x, y)
                        )
                    }

                    // Выбранная точка с анимацией
                    selectedPoint?.let { point ->
                        val index = trend.indexOf(point)
                        val x = size.width * index / (trend.size - 1)
                        val y = size.height * (1 - point.participants.toFloat() / maxY)

                        drawCircle(
                            color = Cornflower,
                            radius = 12f,
                            center = Offset(x, y))
                    }
                }

                // Y-axis labels
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 4 downTo 0) {
                        Text(
                            text = "${(yStep * i).toInt()}",
                            color = VioletBlue.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 4.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }

                // X-axis dates
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    trend.forEach { data ->
                        Text(
                            text = formatDate(data.date),
                            color = VioletBlue.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Анимированный тултип
            selectedPoint?.let { point ->
                val date = formatDate(point.date)
                var targetOffset by remember { mutableStateOf(Offset.Zero) }

                LaunchedEffect(point) {
                    val index = trend.indexOf(point)
                    targetOffset = calculateTooltipPosition(index, trend.size)
                }

                val animatedOffset by animateOffsetAsState(
                    targetValue = targetOffset,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)
                )

                Surface(
                    modifier = Modifier
                        .offset(animatedOffset.x.dp, animatedOffset.y.dp)
                        .shadow(8.dp, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp),
                    color = VioletBlue
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PeopleAlt,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$date: ${point.participants} участников",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

private fun calculateTooltipPosition(index: Int, trendSize: Int): Offset {
    val xPercentage = index.toFloat() / (trendSize - 1).coerceAtLeast(1)
    // Adjust these values based on your chart's dimensions and desired positioning
    val chartWidth = 300.dp.value // Example width, adjust as per your layout
    val tooltipWidth = 100.dp.value // Approximate tooltip width to center it
    val x = xPercentage * chartWidth - tooltipWidth / 2
    val y = -40.dp.value // Position above the data point
    return Offset(x, y)
}

private fun formatDate(dateString: String): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val date = formatter.parse(dateString) ?: return dateString
    return SimpleDateFormat("d MMM", Locale("ru")).format(date)
}

@Composable
private fun InfoBadge(icon: ImageVector, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VioletBlue.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Column {
            Text(
                text = value,
                fontFamily = Stolzl,
                color = VioletBlue,
                fontSize = 14.sp)
            Text(
                text = label,
                fontFamily = Montserrat,
                color = VioletBlue.copy(alpha = 0.6f),
                fontSize = 10.sp)
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontFamily = Stolzl,
                fontSize = 18.sp,
                color = VioletBlue,
                modifier = Modifier.padding(bottom = 16.dp))

            content()
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    value: String,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color.copy(alpha = 0.1f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color))

        Spacer(Modifier.width(8.dp))

        Text(
            text = label,
            fontFamily = Montserrat,
            color = VioletBlue,
            modifier = Modifier.weight(1f),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)

        Text(
            text = value,
            fontFamily = Stolzl,
            color = VioletBlue,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}

private fun StatusDistribution.color(): Color {
    return when (status) {
        "ПРОШЕЛ" -> Brilliant
        "ОТМЕНЕН" -> Color(0xFFD32F2F)
        "АКТИВЕН" -> Color(0xFF00C853)
        else -> Cornflower
    }
}

@Composable
private fun FullScreenLoader() {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(64.dp)) {
            drawArc(
                color = Brilliant,
                startAngle = rotation - 90,
                sweepAngle = 90f,
                useCenter = false,
                style = Stroke(4f, cap = StrokeCap.Round)
            )
        }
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
            text = "Ошибка загрузки статистики",
            fontFamily = Stolzl,
            color = VioletBlue,
            fontSize = 20.sp)

        Text(
            text = "Проверьте интернет-соединение",
            fontFamily = Montserrat,
            color = VioletBlue.copy(alpha = 0.6f),
            modifier = Modifier.padding(16.dp))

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