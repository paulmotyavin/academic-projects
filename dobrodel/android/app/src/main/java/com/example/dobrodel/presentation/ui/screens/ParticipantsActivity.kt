package com.example.dobrodel.presentation.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import com.example.dobrodel.R
import com.example.dobrodel.domain.model.CardUser
import com.example.dobrodel.domain.model.SimpleRegistration
import com.example.dobrodel.domain.model.UserReview
import com.example.dobrodel.domain.view_model.ParticipantsViewModel
import com.example.dobrodel.presentation.ui.screens.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.example.type.UserReviewInput
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class ParticipantsActivity : ComponentActivity() {
    companion object {
        private const val KEY_PARTICIPANTS_JSON = "participants_json"

        fun start(context: Context, participants: List<SimpleRegistration>) {
            val gson = Gson()
            val json = gson.toJson(participants)

            Intent(context, ParticipantsActivity::class.java).apply {
                putExtra(KEY_PARTICIPANTS_JSON, json)
                context.startActivity(this)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val json = intent.getStringExtra(KEY_PARTICIPANTS_JSON) ?: ""
            val participants = Gson().fromJson(json, Array<SimpleRegistration>::class.java).toList()
            val viewModel: ParticipantsViewModel = hiltViewModel()

            DobroDelTheme {
                ParticipantsScreen(
                    viewModel = viewModel,
                    initialParticipants = participants,
                    onBack = { finish() }
                )
            }
        }
    }
}

@Composable
private fun ParticipantsScreen(
    viewModel: ParticipantsViewModel,
    initialParticipants: List<SimpleRegistration>,
    onBack: () -> Unit
) {
    val participants by viewModel.participants.collectAsState()
    val profileUser by viewModel.showProfileDialog.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadParticipants(initialParticipants)
    }

    if (profileUser != null && currentUser != null) {
        UserProfileDialog(
            user = profileUser!!,
            onDismiss = { viewModel.dismissProfileDialog() }
        )
    }

    Scaffold(
        topBar = { ParticipantsAppBar(onBack) }
    ) { padding ->
        ParticipantsList(
            participants = participants,
            padding = padding,
            onDelete = viewModel::deleteParticipant,
            onViewProfile = viewModel::showUserProfile,
            isOrganizer = viewModel.isOrganizer,
            currentUserId = viewModel.userId
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParticipantsAppBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Участники",
                fontFamily = Stolzl,
                color = Color.White
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = VioletBlue)
    )
}

@Composable
private fun ParticipantsList(
    participants: List<SimpleRegistration>,
    padding: PaddingValues,
    onDelete: (SimpleRegistration) -> Unit,
    onViewProfile: (CardUser) -> Unit,
    isOrganizer: Boolean,
    currentUserId: Int
) {
    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Lavender)
    )
    {
        itemsIndexed(participants) { index, reg ->
            ParticipantCard(
                reg = reg,
                onDelete = { onDelete(reg) },
                onViewProfile = { onViewProfile(reg.user) },
                currentUserId = currentUserId,
                isOrganizer = isOrganizer
            )
            if (index < participants.lastIndex) {
                Divider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = VioletBlue.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
private fun ParticipantCard(
    reg: SimpleRegistration,
    onDelete: () -> Unit,
    onViewProfile: () -> Unit,
    currentUserId: Int,
    isOrganizer: Boolean
) {
    var showMenu by remember { mutableStateOf(false) }
    val status = reg.status

    val showMenuButton = isOrganizer || (reg.user.id == currentUserId && status == "PENDING")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatar(avatarUrl = reg.user.avatarUrl, size = 48.dp)

            Column(modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)) {
                Text(
                    text = "${reg.user.surname} ${reg.user.name}",
                    fontFamily = Stolzl,
                    fontSize = 16.sp,
                    color = VioletBlue
                )
                StatusBadge(status = status)
            }

            if (showMenuButton) {
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            "Действия",
                            tint = VioletBlue.copy(alpha = 0.8f)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .background(Color.White)
                            .border(1.dp, Brilliant.copy(alpha = 0.1f))
                    ) {
                        if (isOrganizer) {
                            DropdownMenuItem(
                                text = { MenuItemContent("Профиль", Icons.Default.Person) },
                                onClick = {
                                    onViewProfile()
                                    showMenu = false
                                }
                            )
                        }
                        if (status == "PENDING") {
                            DropdownMenuItem(
                                text = {
                                    val text = if (isOrganizer) "Удалить" else "Отменить"
                                    MenuItemContent(text, Icons.Default.Close, Color.Red)
                                },
                                onClick = {
                                    onDelete()
                                    showMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItemContent(text: String, icon: ImageVector, color: Color = VioletBlue) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, fontFamily = Montserrat, color = color)
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (text, color) = when (status) {
        "CONFIRMED" -> "Подтвержден" to Color(0xFF4CAF50)
        "PENDING" -> "Ожидает подтверждения" to Color(0xFFFFA000)
        "EXPIRED" -> "Просрочен" to Color(0xFFD32F2F)
        else -> "Отменен" to Color(0xFFD32F2F)
    }

    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontFamily = Montserrat,
        modifier = Modifier
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )

}

@Composable
private fun UserProfileDialog(
    user: CardUser,
    onDismiss: () -> Unit
) {
    val viewModel: ParticipantsViewModel = hiltViewModel()
    val userReviews by viewModel.userReviews.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(user) {
        viewModel.loadUserReviews(user.id)
    }

    var reviewText by remember { mutableStateOf("") }
    var selectedRating by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp, max = 600.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn( // Заменяем Column на LazyColumn для правильного скролла
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally // Центрирование всего содержимого

            ) {
                item {
                    // Шапка диалога
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Профиль участника",
                            fontFamily = Stolzl,
                            fontSize = 20.sp,
                            color = VioletBlue
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Default.Close,
                                "Закрыть",
                                tint = VioletBlue.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Основная информация
                    ProfileInfoSection(user)
                }

                item {
                    if (viewModel.isOrganizer) {
                        NewReviewSection(
                            reviewText = reviewText,
                            selectedRating = selectedRating,
                            onTextChange = { reviewText = it },
                            onRatingChange = { selectedRating = it },
                            onSubmit = {
                                if (currentUser != null) {
                                    val input = UserReviewInput(
                                        organizerId = currentUser!!.id,
                                        volunteerId = user.id,
                                        rating = selectedRating,
                                        comment = reviewText
                                    )
                                    viewModel.submitReview(input)
                                    reviewText = ""
                                    selectedRating = 0
                                }
                            }
                        )
                    }
                }

                item {
                    SectionTitle("Отзывы участников (${userReviews.size})")
                }

                items(userReviews) { review ->
                    ReviewItem(review)
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoSection(user: CardUser) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProfileAvatar(avatarUrl = user.avatarUrl, size = 120.dp)

        Spacer(Modifier.height(16.dp))

        Text(
            text = "${user.surname} ${user.name}",
            fontFamily = Stolzl,
            fontSize = 18.sp,
            color = VioletBlue
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "${calculateAge(user.birthDate)} ${getAgeSuffix(calculateAge(user.birthDate))}",
            fontFamily = Montserrat,
            color = VioletBlue.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun NewReviewSection(
    reviewText: String,
    selectedRating: Int,
    onTextChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    Column {
        SectionTitle("Оставить отзыв")

        // Выбор рейтинга
        StarRating(
            rating = selectedRating,
            editable = true,
            onRatingChange = onRatingChange
        )

        Spacer(Modifier.height(12.dp))

        // Поле ввода
        OutlinedTextField(
            value = reviewText,
            onValueChange = onTextChange,
            label = { Text("Ваш отзыв...") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Brilliant,
                unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                focusedLabelColor = Brilliant
            ),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            shape = RoundedCornerShape(16.dp),
            maxLines = 4
        )

        Spacer(Modifier.height(12.dp))

        // Кнопка отправки
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = reviewText.isNotBlank() && selectedRating > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brilliant,
                contentColor = Color.White
            )
        ) {
            Text("Отправить отзыв", fontFamily = Montserrat)
        }
    }
}

@Composable
private fun ReviewItem(review: UserReview) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Lavender)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(avatarUrl = review.organizer.avatarUrl, size = 40.dp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "${review.organizer.surname} ${review.organizer.name}",
                        fontFamily = Montserrat,
                        fontSize = 14.sp,
                        color = VioletBlue
                    )
                    Text(
                        text = review.createdAt.format(DateTimeFormatter.ofPattern("d MMMM yyyy")),
                        fontFamily = Montserrat,
                        fontSize = 12.sp,
                        color = VioletBlue.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            StarRating(
                rating = review.rating,
                editable = false
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = review.comment,
                fontFamily = Montserrat,
                fontSize = 14.sp,
                color = VioletBlue
            )
        }
    }
}

@Composable
private fun StarRating(
    rating: Int,
    editable: Boolean = false,
    onRatingChange: (Int) -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = if (editable) Modifier.clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current
        ) {
            // Логика обработки клика
        } else Modifier
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = "Рейтинг",
                tint = if (index < rating) Brilliant else Brilliant.copy(alpha = 0.3f),
                modifier = Modifier
                    .size(24.dp)
                    .let {
                        if (editable) it.clickable { onRatingChange(index + 1) }
                        else it
                    }
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontFamily = Stolzl,
        fontSize = 18.sp,
        color = VioletBlue,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

@Composable
private fun ProfileAvatar(avatarUrl: String?, size: Dp) {
    SubcomposeAsyncImage(
        model = avatarUrl?.ifBlank { null },
        contentDescription = "Аватар",
        modifier = Modifier
            .size(size)
            .clip(CircleShape),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brilliant.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Brilliant,
                    strokeWidth = 2.dp
                )
            }
        },
        error = {
            Image(
                painter = painterResource(R.drawable.icon_app_cir),
                contentDescription = "Default Avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    )
}

private fun calculateAge(birthDate: String): Int {
    return try {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val dob = LocalDate.parse(birthDate, formatter)
        Period.between(dob, LocalDate.now()).years
    } catch (e: Exception) {
        0
    }
}

private fun getAgeSuffix(age: Int): String {
    val lastDigit = age % 10
    val lastTwoDigits = age % 100

    return when {
        lastTwoDigits in 11..14 -> "лет"
        lastDigit == 1 -> "год"
        lastDigit in 2..4 -> "года"
        else -> "лет"
    }
}