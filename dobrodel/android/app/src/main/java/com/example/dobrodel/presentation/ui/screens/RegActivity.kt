package com.example.dobrodel.presentation.ui.screens

import DateOfBirthField
import PhoneNumberField
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.apollographql.apollo3.api.Optional
import com.example.dobrodel.domain.view_model.OrganizationData
import com.example.dobrodel.domain.view_model.RegisterViewModel
import com.example.dobrodel.presentation.ui.components.ErrorIconWithTooltip
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Cornflower
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Rajah
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.example.dobrodel.presentation.ui.theme.YellowBright
import com.example.type.UserInput
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@AndroidEntryPoint
class RegActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DobroDelTheme {
                val viewModel = hiltViewModel<RegisterViewModel>()
                val context = LocalContext.current
                val state by viewModel.state.collectAsState()

                LaunchedEffect(state) {
                    when {
                        state.successUser != null && state.isOrganizer && state.successOrganization != null -> {
                            context.startActivity(Intent(context, AuthActivity::class.java))
                            finish()
                        }

                        state.successUser != null && !state.isOrganizer -> {
                            context.startActivity(Intent(context, AuthActivity::class.java))
                            finish()
                        }

                        state.errorMessage != null -> {
                            Toast.makeText(context, state.errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }
                }

                RegistrationScreen(
                    isLoading = state.isLoading,
                    onRegisterSuccess = { userInput, orgData ->
                        viewModel.registerUser(userInput, orgData)
                    }
                )
            }
        }
    }
}


@Composable
fun RegistrationScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    onRegisterSuccess: (UserInput, OrganizationData?) -> Unit = { _, _ -> }
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var isOrganizer by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(1) }
    var orgName by remember { mutableStateOf("") }
    var orgDescription by remember { mutableStateOf("") }
    var orgPhoneNumber by remember { mutableStateOf("") }
    var orgEmail by remember { mutableStateOf("") }
    var documents by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val context = LocalContext.current

    val nameRegex = "^[А-Яа-яЁё\\s-'’]+$".toRegex()
    var firstNameError by remember { mutableStateOf<String?>(null) }
    var lastNameError by remember { mutableStateOf<String?>(null) }
    var phoneNumberError by remember { mutableStateOf<String?>(null) }
    var birthDateError by remember { mutableStateOf<String?>(null) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    var orgNameError by remember { mutableStateOf<String?>(null) }
    var orgDescriptionError by remember { mutableStateOf<String?>(null) }
    var orgEmailError by remember { mutableStateOf<String?>(null) }
    var orgPhoneNumberError by remember { mutableStateOf<String?>(null) }


    val scrollState = rememberScrollState()


    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = Lavender)
    ) {
        Column(
            modifier = Modifier
                .align(alignment = Alignment.TopCenter)
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 3.dp)
        ) {
            Text(
                text = "ДОБРО",
                fontFamily = Stolzl,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = Brilliant
            )
            Text(
                text = "ПОЖАЛОВАТЬ!",
                fontFamily = Stolzl,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = Brilliant
            )
            Text(
                text = "Приступим к делу",
                fontFamily = Stolzl,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = Brilliant
            )
        }

        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 150.dp)
                .align(alignment = Alignment.TopCenter),
            shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .padding(32.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            if (currentStep == 1) {
                                (context as? Activity)?.finish()
                            } else currentStep--
                        }
                    ) {
                        Text(
                            text = "Назад",
                            color = Brilliant,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Left
                        )
                    }
                    Text(
                        text = if (isOrganizer) "Шаг $currentStep из 3" else "Шаг $currentStep из 2",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right,
                        fontFamily = Stolzl,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Brilliant
                    )
                }

                Text(
                    text = "Регистрация",
                    modifier = Modifier.padding(vertical = 16.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Stolzl,
                    color = Brilliant
                )

                AnimatedContent(
                    targetState = currentStep,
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
                        1 -> Step1Content(
                            firstName = firstName,
                            lastName = lastName,
                            phoneNumber = phoneNumber,
                            birthDate = birthDate,
                            onFirstNameChange = {
                                firstName = it
                                firstNameError = null
                            },
                            onLastNameChange = {
                                lastName = it
                                lastNameError = null
                            },
                            onPhoneNumberChange = {
                                phoneNumber = it
                                phoneNumberError = null
                            },
                            onBirthDateChange = {
                                birthDate = it
                                birthDateError = null
                            },
                            lastNameError = lastNameError,
                            firstNameError = firstNameError,
                            phoneNumberError = phoneNumberError,
                            birthDateError = birthDateError
                        )

                        2 -> Step2Content(
                            email = email,
                            password = password,
                            confirmPassword = confirmPassword,
                            onEmailChange = {
                                email = it
                                emailError = null
                            },
                            onPasswordChange = {
                                password = it
                                passwordError = null
                            },
                            onConfirmPasswordChange = {
                                confirmPassword = it
                                confirmPasswordError = null
                            },
                            onRoleChange = { isOrganizer = it },
                            isOrganizer = isOrganizer,
                            emailError = emailError,
                            passwordError = passwordError,
                            confirmPasswordError = confirmPasswordError
                        )

                        3 -> Step3Content(
                            orgName = orgName,
                            orgDescription = orgDescription,
                            orgEmail = orgEmail,
                            orgPhoneNumber = orgPhoneNumber,
                            onOrgNameChange = {
                                orgName = it
                                orgNameError
                            },
                            onOrgDescriptionChange = {
                                orgDescription = it
                                orgDescriptionError = null
                            },
                            onOrgEmailChange = {
                                orgEmail = it
                                orgEmailError = null
                            },
                            onOrgPhoneNumberChange = {
                                orgPhoneNumber = it
                                orgEmailError
                            },
                            onDocumentsSelected = { documents = it },
                            orgNameError = orgNameError,
                            orgDescriptionError = orgDescriptionError,
                            orgEmailError = orgEmailError,
                            orgPhoneNumberError = orgPhoneNumberError,

                            )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        when {
                            currentStep == 1 -> {
                                var hasError = false

                                if (lastName.isEmpty()) {
                                    lastNameError = "Фамилия обязательна"
                                    hasError = true
                                } else if (!lastName.matches(nameRegex)) {
                                    lastNameError = "Можно использовать только русские буквы, пробелы и дефисы"
                                    hasError = true
                                } else if (lastName.length <= 1) {
                                    lastNameError = "Минимальная длина - 2 символа"
                                    hasError = true
                                }

                                if (firstName.isEmpty()) {
                                    firstNameError = "Имя обязательно"
                                    hasError = true
                                } else if (!firstName.matches(nameRegex)) {
                                    firstNameError = "Можно использовать только русские буквы, пробелы и дефисы"
                                    hasError = true
                                } else if (firstName.length <= 1) {
                                    firstNameError = "Минимальная длина - 2 символа"
                                    hasError = true
                                }

                                if (phoneNumber.isEmpty() || phoneNumber.replace(
                                        "[^0-9]",
                                        ""
                                    ).length != 10
                                ) {
                                    phoneNumberError = "Введите номер телефона"
                                    hasError = true
                                }
                                if (birthDate.isEmpty()) {
                                    birthDateError = "Выберите дату рождения"
                                    hasError = true
                                } else {
                                    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

                                    val dateOfBirth = LocalDate.parse(birthDate, formatter)
                                    val age = ChronoUnit.YEARS.between(dateOfBirth, LocalDate.now())

                                    birthDateError = when {
                                        age < 14 -> {
                                            hasError = true
                                            "Минимальный возраст для регистрации — 14 лет"
                                        }

                                        age > 100 -> {
                                            hasError = true
                                            "Максимальный возраст для регистрации — 100 лет"
                                        }

                                        else -> null
                                    }

                                }
                                if (!hasError) currentStep = 2
                            }

                            currentStep == 2 -> {
                                var hasError = false

                                if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                        email
                                    ).matches()
                                ) {
                                    emailError = "Введите корректную почту"
                                    hasError = true
                                }

                                if (password.isEmpty()) {
                                    passwordError = "Пароль обязателен"
                                    hasError = true
                                } else if (password.length < 5) {
                                    passwordError = "Пароль должен быть не менее 5 символов"
                                    hasError = true
                                }

                                if (confirmPassword.isEmpty()) {
                                    confirmPasswordError = "Подтверждение пароля обязательно"
                                    hasError = true
                                }

                                if (password != confirmPassword) {
                                    confirmPasswordError = "Пароли должны совпадать"
                                    hasError = true
                                }


                                if (!hasError) {
                                    if (isOrganizer) {
                                        currentStep = 3
                                    } else {
                                        val userInput = UserInput(
                                            name = firstName,
                                            surname = lastName,
                                            phone = "7$phoneNumber",
                                            birthDate = birthDate,
                                            email = if (email.isEmpty()) Optional.Present(null) else Optional.Present(
                                                email
                                            ),
                                            password = password,
                                            role = "ВОЛОНТЕР",
                                            points = 0
                                        )
                                        onRegisterSuccess(userInput, null)
                                    }
                                }
                            }

                            else -> {
                                var hasError = false

                                if (orgName.isEmpty()) {
                                    orgNameError = "Название организации обязательно"
                                    hasError = true
                                }
                                if (orgDescription.isEmpty()) {
                                    orgDescriptionError = "Описание организации обязательно"
                                    hasError = true
                                }
                                if (orgDescription.isNotEmpty() && orgDescription.length < 10) {
                                    orgDescriptionError =
                                        "Описание организации должно быть не менее 10 символов"
                                    hasError = true
                                }
                                if (orgEmail.isEmpty()) {
                                    orgEmailError = "Контактная почта обязательна"
                                    hasError = true
                                }
                                if (orgEmail.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                        orgEmail
                                    ).matches()
                                ) {
                                    orgEmailError = "Введите корректную почту"
                                    hasError = true
                                }
                                if (orgPhoneNumber.isEmpty() || orgPhoneNumber.replace(
                                        "[^0-9]",
                                        ""
                                    ).length != 10
                                ) {
                                    orgPhoneNumberError = "Введите номер телефона"
                                    hasError = true
                                }
                                if (documents.isEmpty()) {
                                    hasError = true
                                    Toast.makeText(context, "Загрузите хотя бы один документ", Toast.LENGTH_SHORT).show()
                                }

                                if (!hasError) {
                                    val userInput = UserInput(
                                        name = firstName,
                                        surname = lastName,
                                        phone = "7$phoneNumber",
                                        birthDate = birthDate,
                                        email = if (email.isEmpty()) Optional.Present(null) else Optional.Present(
                                            email
                                        ),
                                        password = password,
                                        role = "ОРГАНИЗАТОР",
                                        points = 0
                                    )
                                    val orgData = OrganizationData(
                                        name = orgName,
                                        description = orgDescription,
                                        email = orgEmail,
                                        phone = "7$orgPhoneNumber",
                                        documents = documents
                                    )
                                    onRegisterSuccess(userInput, orgData)
                                }
                            }
                        }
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
                        text = when {
                            currentStep == 1 -> "Продолжить"
                            currentStep == 2 && isOrganizer -> "Продолжить"
                            else -> "Зарегистрироваться"
                        },
                        fontSize = 18.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun Step1Content(
    firstName: String,
    lastName: String,
    phoneNumber: String,
    birthDate: String,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onBirthDateChange: (String) -> Unit,
    lastNameError: String?,
    firstNameError: String?,
    phoneNumberError: String?,
    birthDateError: String?
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "О себе",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Montserrat,
            color = Brilliant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = { Text("Фамилия") },
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .padding(end = 8.dp),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = if (lastNameError != null) Color.Red else Brilliant,
                    unfocusedIndicatorColor = if (lastNameError != null) Color.Red else VioletBlue.copy(
                        alpha = 0.3f
                    ),
                    focusedLabelColor = if (lastNameError != null) Color.Red else Brilliant
                ),
                shape = RoundedCornerShape(16.dp),
                textStyle = TextStyle(
                    fontFamily = Montserrat,
                    fontSize = 16.sp,
                    color = Color.Gray
                ),
                trailingIcon = {
                    lastNameError?.let { ErrorIconWithTooltip(errorMessage = it) }
                }
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                label = { Text("Имя") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .padding(start = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = if (firstNameError != null) Color.Red else Brilliant,
                    unfocusedIndicatorColor = if (firstNameError != null) Color.Red else VioletBlue.copy(
                        alpha = 0.3f
                    ),
                    focusedLabelColor = if (firstNameError != null) Color.Red else Brilliant
                ),
                shape = RoundedCornerShape(16.dp),
                textStyle = TextStyle(
                    fontFamily = Montserrat,
                    fontSize = 16.sp,
                    color = Color.Gray
                ),
                trailingIcon = {
                    firstNameError?.let { ErrorIconWithTooltip(errorMessage = it) }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PhoneNumberField(
            value = phoneNumber,
            onValueChange = { newValue -> onPhoneNumberChange(newValue) },
            isOrganization = false,
            trailingIcon = {
                phoneNumberError?.let { ErrorIconWithTooltip(errorMessage = it) }
            },
            error = phoneNumberError
        )

        Spacer(modifier = Modifier.height(16.dp))

        DateOfBirthField(
            value = birthDate,
            onValueChange = onBirthDateChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            error = birthDateError
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun Step2Content(
    email: String,
    password: String,
    confirmPassword: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRoleChange: (Boolean) -> Unit,
    isOrganizer: Boolean,
    emailError: String?,
    passwordError: String?,
    confirmPasswordError: String?
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "Контактные данные",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Montserrat,
            color = Brilliant
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Электронная почта") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (emailError != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = if (emailError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (emailError != null) Color.Red else Brilliant
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                emailError?.let { ErrorIconWithTooltip(errorMessage = it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Пароль") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (passwordError != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = if (passwordError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (passwordError != null) Color.Red else Brilliant
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                passwordError?.let { ErrorIconWithTooltip(errorMessage = it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Подтверждение пароля") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (confirmPasswordError != null) Color.Red else Brilliant,
                unfocusedIndicatorColor = if (confirmPasswordError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (confirmPasswordError != null) Color.Red else Brilliant
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                confirmPasswordError?.let { ErrorIconWithTooltip(errorMessage = it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleSelector(isOrganizer = isOrganizer, onRoleChange = onRoleChange)
    }
}

data class DocumentInfo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val type: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step3Content(
    orgName: String,
    orgDescription: String,
    orgEmail: String,
    orgPhoneNumber: String,
    onOrgNameChange: (String) -> Unit,
    onOrgDescriptionChange: (String) -> Unit,
    onOrgEmailChange: (String) -> Unit,
    onOrgPhoneNumberChange: (String) -> Unit,
    onDocumentsSelected: (List<Uri>) -> Unit,
    orgNameError: String?,
    orgDescriptionError: String?,
    orgEmailError: String?,
    orgPhoneNumberError: String?,
) {
    var selectedDocuments by remember { mutableStateOf<List<DocumentInfo>>(emptyList()) }
    val maxFileSize = 25 * 1024 * 1024 // 25 MB
    val context = LocalContext.current
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "Об организации",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Montserrat,
            color = YellowBright
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = orgName,
            onValueChange = onOrgNameChange,
            label = { Text("Название организации") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (orgNameError != null) Color.Red else YellowBright,
                unfocusedIndicatorColor = if (orgNameError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (orgNameError != null) Color.Red else YellowBright
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                orgNameError?.let { ErrorIconWithTooltip(it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = orgDescription,
            onValueChange = onOrgDescriptionChange,
            label = { Text("Описание организации") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (orgDescriptionError != null) Color.Red else YellowBright,
                unfocusedIndicatorColor = if (orgDescriptionError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (orgDescriptionError != null) Color.Red else YellowBright
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                orgDescriptionError?.let { ErrorIconWithTooltip(it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = orgEmail,
            onValueChange = onOrgEmailChange,
            label = { Text("Электронная почта") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = if (orgEmailError != null) Color.Red else YellowBright,
                unfocusedIndicatorColor = if (orgEmailError != null) Color.Red else VioletBlue.copy(
                    alpha = 0.3f
                ),
                focusedLabelColor = if (orgEmailError != null) Color.Red else YellowBright
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            ),
            trailingIcon = {
                orgEmailError?.let { ErrorIconWithTooltip(it) }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PhoneNumberField(
            value = orgPhoneNumber,
            onValueChange = { newValue -> onOrgPhoneNumberChange(newValue) },
            isOrganization = true,
            trailingIcon = {
                orgPhoneNumberError?.let { ErrorIconWithTooltip(errorMessage = it) }
            },
            error = orgPhoneNumberError
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Документы организации",
                color = YellowBright,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip(containerColor = YellowBright) {
                        Text(
                            "Загрузите учредительные документы\n" +
                                    "Форматы: PDF, DOC, DOCX\n" +
                                    "Макс. размер: 25 МБ",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                },
                state = tooltipState,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                IconButton(
                    onClick = {
                        scope.launch {
                            tooltipState.show()
                        }
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Информация о документах",
                        tint = Rajah
                    )
                }
            }
        }

        FileUploadButton(
            selectedCount = selectedDocuments.size,
            onDocumentsSelected = { uris ->
                val newDocuments = uris.mapNotNull { uri ->
                    try {
                        val name = getFileName(context, uri)
                        val size = getFileSize(context, uri)
                        val type = context.contentResolver.getType(uri) ?: "Неизвестен"

                        if (size > maxFileSize) {
                            Toast.makeText(
                                context,
                                "Файл $name превышает лимит 25 МБ",
                                Toast.LENGTH_SHORT
                            ).show()
                            null
                        } else {
                            DocumentInfo(uri, name, size, type)
                        }
                    } catch (e: Exception) {
                        null
                    }
                }

                selectedDocuments = (selectedDocuments + newDocuments).distinctBy { it.uri }

                if (selectedDocuments.size > 5) {
                    selectedDocuments = selectedDocuments.take(5)
                    Toast.makeText(context, "Максимум 5 документов", Toast.LENGTH_SHORT).show()
                }

                onDocumentsSelected(selectedDocuments.map { it.uri })
            }
        )

        if (selectedDocuments.isEmpty()) {
            Text(
                text = "Необходимо загрузить хотя бы один документ",
                color = Color.Red,
                fontFamily = Montserrat,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else SelectedDocumentsList(
            documents = selectedDocuments,
            onRemoveDocument = { doc ->
                selectedDocuments = selectedDocuments.toMutableList().apply {
                    remove(doc)
                }
                onDocumentsSelected(selectedDocuments.map { it.uri })
            }
        )
    }
}

@Composable
private fun SelectedDocumentsList(
    documents: List<DocumentInfo>,
    onRemoveDocument: (DocumentInfo) -> Unit
) {
    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
        items(documents) { doc ->
            DocumentListItem(
                document = doc,
                onRemove = { onRemoveDocument(doc) }
            )
        }
    }
}

@Composable
private fun DocumentListItem(
    document: DocumentInfo,
    onRemove: () -> Unit
) {
    val fileSize = when {
        document.size > 1024 * 1024 -> "%.1f MB".format(document.size.toDouble() / (1024 * 1024))
        document.size > 1024 -> "%.1f KB".format(document.size.toDouble() / 1024)
        else -> "${document.size} B"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                imageVector = when (document.type) {
                    "application/pdf" -> Icons.Default.PictureAsPdf
                    "application/msword" -> Icons.Default.Description
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> Icons.Default.Description
                    else -> Icons.Default.InsertDriveFile
                },
                contentDescription = null,
                tint = Rajah
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fileSize,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, "Удалить", tint = Color.Red)
            }
        }
    }
}

fun getFileName(context: Context, uri: Uri): String {
    var name = uri.lastPathSegment ?: "Неизвестен"
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex)
                }
            }
        }
    } catch (e: Exception) {
        Log.e("FileUtils", "Ошибка получения названия", e)
    }
    return name
}

@Composable
fun FileUploadButton(
    selectedCount: Int,
    onDocumentsSelected: (List<Uri>) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onDocumentsSelected(uris)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .clickable {
                if (selectedCount >= 5) {
                    Toast.makeText(context, "Максимум 5 документов", Toast.LENGTH_SHORT).show()
                } else {
                    launcher.launch(
                        arrayOf(
                            "application/pdf",
                            "application/msword",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                    )
                }
            }
            .border(1.dp, Rajah.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AddCircle,
                contentDescription = "Загрузить",
                tint = Rajah
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedCount > 0) "Документов: $selectedCount" else "Загрузить документы",
                color = Rajah
            )
        }
    }
}

private fun getFileSize(context: Context, uri: Uri): Long {
    return context.contentResolver.openAssetFileDescriptor(uri, "r")?.use {
        it.length
    } ?: 0L
}


@Composable
fun RoleSelector(isOrganizer: Boolean, onRoleChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(
            onClick = { onRoleChange(false) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .height(40.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!isOrganizer) Brilliant else Color.Transparent
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (!isOrganizer) Color.Transparent else Brilliant
            )
        )
        {
            Text(
                text = "Волонтер",
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = if (!isOrganizer) Color.White else Brilliant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = { onRoleChange(true) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .height(40.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isOrganizer) YellowBright else Color.Transparent
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isOrganizer) Color.Transparent else YellowBright
            )
        )
        {
            Text(
                text = "Организатор",
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = if (isOrganizer) Color.White else YellowBright
            )
        }
    }
}

