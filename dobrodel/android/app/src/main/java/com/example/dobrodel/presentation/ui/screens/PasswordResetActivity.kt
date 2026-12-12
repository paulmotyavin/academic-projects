package com.example.dobrodel.presentation.ui.screens

import PhoneNumberField
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dobrodel.domain.view_model.PasswordResetState
import com.example.dobrodel.domain.view_model.PasswordResetViewModel
import com.example.dobrodel.domain.view_model.ResetStep
import com.example.dobrodel.presentation.ui.components.ErrorIconWithTooltip
import com.example.dobrodel.presentation.ui.screens.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PasswordResetActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DobroDelTheme {
                val viewModel = hiltViewModel<PasswordResetViewModel>()
                val state by viewModel.state.collectAsState()

                PasswordResetScreen(
                    state = state,
                    onPhoneSubmit = { phone -> viewModel.sendResetCode(phone) },
                    onCodeSubmit = { code -> viewModel.verifyCode(code) },
                    onPasswordSubmit = { newPass, confirmPass ->
                        viewModel.resetPassword(newPass, confirmPass)
                    },
                    onBack = { finish() },
                    viewModel
                )

                LaunchedEffect(state.isSuccess) {
                    if (state.isSuccess) {
                        Toast.makeText(
                            this@PasswordResetActivity,
                            "Пароль успешно изменен!",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordResetScreen(
    state: PasswordResetState,
    onPhoneSubmit: (String) -> Unit,
    onCodeSubmit: (String) -> Unit,
    onPasswordSubmit: (String, String) -> Unit,
    onBack: () -> Unit,
    viewModel: PasswordResetViewModel
) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Восстановление пароля",
                        fontFamily = Stolzl,
                        fontWeight = FontWeight.Bold,
                        color = Brilliant
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            "Назад",
                            tint = Brilliant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Lavender
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Lavender)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 100.dp)
                    .align(Alignment.TopCenter),
                shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = state.currentStep,
                        transitionSpec = {
                            if (targetState > initialState) {
                                slideInHorizontally { width -> width } + fadeIn() togetherWith
                                        slideOutHorizontally { width -> -width } + fadeOut()
                            } else {
                                slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                        slideOutHorizontally { width -> width } + fadeOut()
                            }
                        }
                    ) { step ->
                        when (step) {
                            ResetStep.ENTER_PHONE -> PhoneStep(
                                phone = phone,
                                onPhoneChange = { phone = it },
                                onSubmit = { onPhoneSubmit(phone) },
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage,
                                state = state,
                                viewModel = viewModel
                            )

                            ResetStep.ENTER_CODE -> CodeStep(
                                code = code,
                                onCodeChange = { code = it },
                                onSubmit = { onCodeSubmit(code) },
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage
                            )

                            ResetStep.ENTER_PASSWORD -> PasswordStep(
                                newPassword = newPassword,
                                confirmPassword = confirmPassword,
                                onNewPasswordChange = { newPassword = it },
                                onConfirmPasswordChange = { confirmPassword = it },
                                onSubmit = {
                                    onPasswordSubmit(newPassword, confirmPassword)
                                },
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage,
                                state = state
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneStep(
    phone: String,
    onPhoneChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    state: PasswordResetState,
    viewModel: PasswordResetViewModel
) {


    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "Введите номер телефона",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = Stolzl,
            color = Brilliant,
            modifier = Modifier.fillMaxWidth()
        )

        PhoneNumberField(
            value = phone,
            onValueChange = {
                onPhoneChange(it)
                viewModel.clearError()
            },
            isOrganization = false,
            error = errorMessage,
            trailingIcon = {
                errorMessage?.let { ErrorIconWithTooltip(errorMessage = it) }
            }
        )

        Button(
            onClick = onSubmit,
            enabled = phone.length == 10 && !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cornflower,
                disabledContainerColor = Cornflower.copy(alpha = 0.6f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    "Отправить код",
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
private fun CodeStep(
    code: String,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "Введите код из Telegram",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = Stolzl,
            color = Brilliant,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = code,
            onValueChange = { if (it.length <= 6) onCodeChange(it) },
            label = { Text("Код подтверждения") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (errorMessage != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                focusedLabelColor = Brilliant
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                letterSpacing = 8.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                errorMessage?.let {
                    ErrorIconWithTooltip(
                        errorMessage = it
                    )
                }
            }
        )

        Button(
            onClick = onSubmit,
            enabled = code.length == 6 && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cornflower,
                disabledContainerColor = Cornflower.copy(alpha = 0.6f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    "Подтвердить код",
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PasswordStep(
    newPassword: String,
    confirmPassword: String,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    state: PasswordResetState
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "Создайте новый пароль",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = Stolzl,
            color = Brilliant,
            modifier = Modifier.fillMaxWidth()
        )

        PasswordTextField(
            value = newPassword,
            onValueChange = onNewPasswordChange,
            label = "Новый пароль",
            isError = errorMessage != null,
            passwordVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible }
        )

        PasswordTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Повторите пароль",
            isError = errorMessage != null,
            passwordVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible }
        )

        errorMessage?.let {
            Text(
                text = it,
                color = Color.Red,
                fontFamily = Montserrat,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Button(
            onClick = { onSubmit() },
            enabled = newPassword.isNotEmpty() &&
                    confirmPassword.isNotEmpty() &&
                    !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cornflower,
                disabledContainerColor = Cornflower.copy(alpha = 0.6f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    "Изменить пароль",
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    passwordVisible: Boolean,
    onVisibilityChange: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = if (isError) Color.Red else Brilliant,
            unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
            focusedLabelColor = Brilliant
        ),
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontFamily = Montserrat,
            fontSize = 16.sp,
            color = Color.Gray
        ),
        trailingIcon = {
            IconButton(onClick = onVisibilityChange) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Видимость пароля",
                    tint = Brilliant
                )
            }
        }
    )
}