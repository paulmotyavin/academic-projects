package com.example.dobrodel.presentation.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import com.example.dobrodel.domain.model.PointTransaction
import com.example.dobrodel.domain.model.Reward
import com.example.dobrodel.domain.view_model.RewardsViewModel
import com.example.dobrodel.presentation.ui.components.ErrorSuccessNotifications
import com.example.dobrodel.presentation.ui.components.NetworkNotificationHost
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class RewardsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RewardsScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(
    viewModel: RewardsViewModel = hiltViewModel()
) {
    val rewards by viewModel.rewards.collectAsState()
    val myRewards by viewModel.myRewards.collectAsState()
    val transactions by viewModel.pointTransactions.collectAsState()
    val userPoints by viewModel.userPoints.collectAsState()
    val error by viewModel.error.collectAsState()
    val notification by viewModel.notifications.collectAsState(null)

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Доступные", "Мои награды", "История")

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
                            text = "Награды и баллы",
                            fontFamily = Stolzl,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = VioletBlue,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        containerColor = Lavender
    ) { paddingValues ->

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
            ) {
                ErrorSuccessNotifications(
                    error = notification as? StatusNotification.Error,
                    success = notification as? StatusNotification.Success,
                    onDismiss = viewModel::dismissNotification,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp)
                )

                PointsSummaryCard(
                    points = userPoints,
                    modifier = Modifier.padding(16.dp)
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Lavender,
                    contentColor = VioletBlue,
                    indicator = { tabPositions ->
                        Box(
                            Modifier
                                .customTabIndicator(
                                    currentTabPosition = tabPositions[selectedTab],
                                    color = Brilliant
                                )
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedTab == index) VioletBlue else VioletBlue.copy(
                                        alpha = 0.6f
                                    )
                                )
                            },
                            selectedContentColor = VioletBlue,
                            unselectedContentColor = VioletBlue.copy(alpha = 0.6f)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> AvailableRewardsContent(
                            rewards = rewards.filter { it.count > 0 },
                            userPoints = userPoints,
                            onRedeem = viewModel::redeemReward,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        1 -> MyRewardsContent(
                            rewards = myRewards,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        2 -> PointsHistoryContent(
                            transactions = transactions,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                }
            }
        }


    }
}

@Composable
private fun PointsSummaryCard(
    points: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = VioletBlue.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp),
        color = VioletBlue,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "БАЛЛОВ НА СЧЕТУ",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = points.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontFamily = Stolzl,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .drawBehind {
                            drawCircle(
                                color = Cornflower.copy(alpha = 0.2f),
                                radius = size.minDimension / 2
                            )
                        }
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Участвуйте в мероприятиях, пишите отзывы и получайте баллы!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AvailableRewardsContent(
    rewards: List<Reward>,
    userPoints: Int,
    onRedeem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        itemsIndexed(rewards, key = { _, r -> r.id }) { index, reward ->
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    initialOffsetY = { (index + 1) * 50 }
                ) + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                RewardCard(
                    reward = reward,
                    userPoints = userPoints,
                    onRedeem = { onRedeem(reward.id) },
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }

        if (rewards.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.CardGiftcard,
                    title = "Нет доступных наград",
                    description = "Скоро появятся новые награды, которые вы сможете получить за свои баллы",
                    modifier = Modifier.fillParentMaxSize()
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brilliant.copy(alpha = 0.3f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            fontFamily = Stolzl,
            fontSize = 20.sp,
            color = VioletBlue,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            fontFamily = Montserrat,
            fontSize = 14.sp,
            color = VioletBlue.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RewardCard(
    reward: Reward,
    userPoints: Int,
    onRedeem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canRedeem = userPoints >= reward.requiredPoints && !reward.isRedeemed

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        onClick = { if (canRedeem) onRedeem() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                SubcomposeAsyncImage(
                    model = reward.imageUrl,
                    contentDescription = null,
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
                            imageVector = Icons.Default.Redeem,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brilliant.copy(alpha = 0.9f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${reward.requiredPoints} баллов",
                        color = Color.White,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = reward.name,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = Stolzl,
                maxLines = 2,
                color = VioletBlue,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = reward.description,
                style = MaterialTheme.typography.bodyMedium,
                color = VioletBlue.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onRedeem,
                enabled = canRedeem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canRedeem) Brilliant else VioletBlue.copy(alpha = 0.2f),
                    disabledContainerColor = VioletBlue.copy(alpha = 0.2f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = if (canRedeem) 8.dp else 0.dp
                )
            ) {
                Text(
                    text = if (canRedeem) "Получить награду" else "Недостаточно баллов",
                    fontWeight = FontWeight.SemiBold,
                    color = if (canRedeem) Color.White else Cornflower,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun MyRewardsContent(
    rewards: List<Reward>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(rewards, key = { it.id }) { reward ->
            MyRewardItem(reward = reward)
        }

        if (rewards.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.CheckCircle,
                    title = "У вас пока нет наград",
                    description = "Участвуйте в проектах, зарабатывайте баллы и получайте награды",
                    modifier = Modifier.fillParentMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MyRewardItem(reward: Reward) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VioletBlue.copy(alpha = 0.1f))
            ) {
                SubcomposeAsyncImage(
                    model = reward.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = reward.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = VioletBlue,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Получено: ${reward.redeemedAt?.formatHumanDate() ?: ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletBlue.copy(alpha = 0.6f)
                )
                println(reward.redeemedAt)
            }

            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF00C853),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun PointsHistoryContent(
    transactions: List<PointTransaction>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(transactions, key = { it.id }) { transaction ->
            TransactionItem(transaction = transaction)
        }

        if (transactions.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.History,
                    title = "Нет истории операций",
                    description = "Здесь будет отображаться история начисления и списания баллов",
                    modifier = Modifier.fillParentMaxSize()
                )
            }
        }
    }
}

@Composable
private fun TransactionItem(transaction: PointTransaction) {
    val statuses = listOf(
        "REGISTRATION",
        "VISIT",
        "OTHER"
    )

    val isPositive = transaction.type in statuses
    val icon = if (isPositive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward
    val color = if (isPositive) Color(0xFF00C853) else Color(0xFFD50000)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = VioletBlue
                )

                Text(
                    text = transaction.createdAt.formatHumanDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletBlue.copy(alpha = 0.6f)
                )
            }

            Text(
                text = "${if (isPositive) "+" else "-"}${transaction.amount}",
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ErrorToast(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFF4444),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = message,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun Modifier.customTabIndicator(
    currentTabPosition: TabPosition,
    color: Color
): Modifier = drawBehind {
    val indicatorHeight = 4.dp.toPx()
    val indicatorWidth = 40.dp.toPx()

    val tabWidth = size.width / 3f
    val horizontalOffset = (tabWidth - indicatorWidth) / 2

    drawLine(
        color = color,
        start = Offset(
            currentTabPosition.left.toPx() + horizontalOffset,
            size.height - indicatorHeight / 2
        ),
        end = Offset(
            currentTabPosition.left.toPx() + horizontalOffset + indicatorWidth,
            size.height - indicatorHeight / 2
        ),
        strokeWidth = indicatorHeight,
        cap = StrokeCap.Round
    )
}

private fun LocalDateTime.formatHumanDate(): String {
    val systemZone = ZoneId.systemDefault()

    val utcZoned = this.atZone(ZoneOffset.UTC)

    val systemTime = utcZoned.withZoneSameInstant(systemZone)

    val now = ZonedDateTime.now(systemZone)

    val daysBetween = ChronoUnit.DAYS.between(systemTime.toLocalDate(), now.toLocalDate())

    return when {
        daysBetween == 0L -> "Сегодня в ${systemTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
        daysBetween == 1L -> "Вчера в ${systemTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
        daysBetween in 2L..6L -> systemTime.format(
            DateTimeFormatter.ofPattern("EEEE в HH:mm", Locale("ru"))
        ).replaceFirstChar { it.titlecase() }

        else -> systemTime.format(
            DateTimeFormatter.ofPattern("dd MMM yyyy в HH:mm", Locale("ru"))
        )
    }
}