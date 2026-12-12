package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dobrodel.R
import com.example.dobrodel.domain.view_model.LoginViewModel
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
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AuthActivity : ComponentActivity() {
    @Inject
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val projectId = intent.getIntExtra("PROJECT_ID", -1)
        if (projectId != -1) {
            sharedPreferences.edit().putInt("PENDING_PROJECT", projectId).apply()
        }

        setContent {
            DobroDelTheme {
                val viewModel = hiltViewModel<LoginViewModel>()
                val state by viewModel.state.collectAsState()

                val projectId = intent.getIntExtra("PROJECT_ID", -1)
                if (projectId != -1) {
                    sharedPreferences.edit().putInt("PENDING_PROJECT", projectId).apply()
                }

                AuthScreen(
                    state = state,
                    onLoginClick = { phone, password ->
                        viewModel.login(phone, password)
                    }
                )

                LaunchedEffect(state.successToken) {
                    state.successToken?.let {
                        val pendingProject = sharedPreferences.getInt("PENDING_PROJECT", -1)


                        if (pendingProject != -1) {
                            sharedPreferences.edit().remove("PENDING_PROJECT").apply()
                            val intent =
                                Intent(this@AuthActivity, DetailProjectActivity::class.java).apply {
                                    putExtra("PROJECT_ID", pendingProject)
                                }
                            startActivity(intent)
                        } else {
                            val role = sharedPreferences.getString("USER_ROLE", null)
                            println(role)
                            val intent = when (role) {
                                "VOLUNTEER" -> Intent(
                                    this@AuthActivity,
                                    VolunteerActivity::class.java
                                )

                                "ORGANIZER" -> Intent(
                                    this@AuthActivity,
                                    OrganizerActivity::class.java
                                )

                                else -> {
                                    null
                                }
                            }

                            if (intent != null) {
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(
                                    this@AuthActivity,
                                    "Неизвестная роль пользователя: $role",
                                    Toast.LENGTH_LONG
                                ).show()

                            }
                            finish()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    onLoginClick: (String, String) -> Unit,
    state: LoginViewModel.LoginState,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val notification by viewModel.notifications.collectAsState(null)
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = remember { SnackbarHostState() }) }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Lavender)
                .padding(padding)
        )
        {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Lavender)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    NetworkNotificationHost(
                        state = notification as? StatusNotification.Network,
                        onDismiss = viewModel::dismissNotification,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(Lavender)
                ) {
                    Column(
                        modifier = Modifier
                            .align(alignment = Alignment.TopCenter)
                            .padding(start = 16.dp, end = 16.dp, top = 50.dp, bottom = 3.dp)
                    ) {
                        Text(
                            text = "ПРИВЕТ!",
                            fontFamily = Stolzl,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = Brilliant
                        )
                        Text(
                            text = "Спеши делать добро",
                            fontFamily = Stolzl,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Brilliant
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 150.dp)
                            .align(Alignment.BottomCenter),
                        shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
                        elevation = CardDefaults.cardElevation(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(32.dp)
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Авторизация",
                                modifier = Modifier
                                    .padding(vertical = 16.dp)
                                    .fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Stolzl,
                                color = Brilliant
                            )

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                label = { Text("Телефон, электронная почта") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedIndicatorColor = Brilliant,
                                    unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                                    focusedLabelColor = Brilliant
                                ),
                                shape = RoundedCornerShape(16.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = Montserrat,
                                    fontSize = 16.sp,
                                    color = Color.Gray
                                )
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = "Забыли пароль?",
                                color = Brilliant,
                                fontSize = 13.sp,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                modifier = modifier
                                    .align(Alignment.Start)
                                    .clickable {
                                        context.startActivity(
                                            Intent(
                                                context,
                                                PasswordResetActivity::class.java
                                            )
                                        )
                                    }
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Пароль") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedIndicatorColor = Brilliant,
                                    unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                                    focusedLabelColor = Brilliant
                                ),
                                shape = RoundedCornerShape(16.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = Montserrat,
                                    fontSize = 16.sp,
                                    color = Color.Gray
                                ),
                                trailingIcon = {
                                    IconButton(onClick = {
                                        passwordVisible = !passwordVisible
                                    }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Видимость пароля"
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            Button(
                                onClick = {
                                    if (phoneNumber.isNotEmpty() && password.isNotEmpty()) {
                                        onLoginClick(phoneNumber, password)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Заполните все поля",
                                            Toast.LENGTH_SHORT
                                        )
                                            .show()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cornflower,
                                    contentColor = Color.White,
                                    disabledContainerColor = Cornflower.copy(alpha = 0.8f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                ),
                                enabled = !state.isLoading
                            ) {
                                if (state.isLoading) {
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
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Войти",
                                        fontSize = 18.sp,
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }

                            TextButton(
                                onClick = { },
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text(
                                    text = "Нет аккаунта?",
                                    color = VioletBlue,
                                    fontSize = 16.sp,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    context.startActivity(
                                        Intent(
                                            context,
                                            RegActivity::class.java
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = Brilliant
                                )
                            )
                            {
                                Text(
                                    text = "Зарегистрироваться",
                                    fontSize = 18.sp,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp,
                                    color = Brilliant
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .padding(top = 35.dp, end = 35.dp)
                                        .size(120.dp),
                                    painter = painterResource(R.drawable.logo),
                                    contentDescription = null,
                                    tint = Brilliant.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }

                    ErrorSuccessNotifications(
                        error = notification as? StatusNotification.Error,
                        success = notification as? StatusNotification.Success,
                        onDismiss = viewModel::dismissNotification,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }


    }
}
