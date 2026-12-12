package com.example.dobrodel.domain.view_model

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo3.api.Optional
import com.example.dobrodel.domain.model.SimpleOrganization
import com.example.dobrodel.domain.model.SimpleUser
import com.example.dobrodel.domain.model.Token
import com.example.dobrodel.domain.network.NetworkManager
import com.example.dobrodel.domain.use_case.ContentUseCase
import com.example.dobrodel.domain.use_case.NewUserUseCase
import com.example.dobrodel.domain.use_case.UploadFileUseCase
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.type.OrganizationInput
import com.example.type.UserInput
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {
    fun logout() {
        context.getSharedPreferences("AUTH_PREFS", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val newUserUseCase: NewUserUseCase,
    private val sharedPreferences: SharedPreferences,
    private val networkManager: NetworkManager
) : ViewModel() {
    private var wasOffline by mutableStateOf(false)

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _notifications = Channel<StatusNotification?>()
    val notifications = _notifications.receiveAsFlow()

    init {
        observeNetworkStatus()
    }

    fun dismissNotification() {
        viewModelScope.launch {
            _notifications.send(null)
        }
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            var currentNetworkState: StatusNotification.Network? = null

            networkManager.networkStatus.collect { isConnected ->
                when {
                    !isConnected -> {
                        currentNetworkState = StatusNotification.Network(connected = false)
                        _notifications.send(currentNetworkState)
                    }
                    currentNetworkState?.connected == false -> {
                        _notifications.send(StatusNotification.Network(connected = true))
                        currentNetworkState = null
                    }
                }
            }
        }
    }

    fun login(login: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginState(isLoading = true)

            if (login.isBlank() || password.isBlank()) {
                _notifications.send(StatusNotification.Error("Заполните все поля"))
                _state.value = LoginState(isLoading = false)
                return@launch
            }

            try {
                val result = newUserUseCase.login(login, password)
                handleLoginSuccess(result)
            } catch (e: Exception) {
                handleLoginError(e)
            }
        }
    }

    private fun handleLoginSuccess(result: Token) {
        viewModelScope.launch {
            try {
                val user = newUserUseCase.getCurrentUser(result.token)

                val role = user.role.uppercase()

                if (role in listOf("ADMIN", "MODERATOR", "ADMINISTRATOR")) {
                    _notifications.send(
                        StatusNotification.Error(
                            message = "Доступ через это приложение запрещен",
                            dismissible = false
                        )
                    )
                    _state.value = LoginState(isLoading = false)
                    return@launch
                }

                sharedPreferences.edit {
                    putString("AUTH_TOKEN", result.token)
                    putString("TOKEN_EXPIRES", result.expires_at.toString())
                    putString("USER_ROLE", user.role)
                    putInt("USER_ID", user.id)
                }

                _notifications.send(
                    StatusNotification.Success("Успешный вход!")
                )

                _state.value = _state.value.copy(
                    successToken = result,
                    isLoading = false
                )

            } catch (e: Exception) {
                _notifications.send(
                    StatusNotification.Error(
                        message = "Ошибка получения данных: ${e.message}",
                        dismissible = false
                    )
                )
                _state.value = _state.value.copy(
                    successToken = null,
                    isLoading = false
                )
            }
        }
    }

    private fun handleLoginError(e: Exception) {
        viewModelScope.launch {
            _notifications.send(
                StatusNotification.Error(
                    message = when {
                        e.message?.contains("Authentication failed") == true -> "Неверные данные для входа"
                        e.message?.contains("GraphQL") == true -> "Ошибка подключения к сети"
                        e is IOException -> "Ошибка сети: ${e.message}"
                        else -> "Произошла ошибка"
                    },
                    dismissible = false
                )
            )
            _state.value = LoginState(
                isLoading = false,
                successToken = null
            )
        }
    }

    data class LoginState(
        val isLoading: Boolean = false,
        val successToken: Token? = null
    )
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val newUserUseCase: NewUserUseCase,
    private val uploadFileUseCase: UploadFileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrationState())
    val state = _state.asStateFlow()

    fun registerUser(userInput: UserInput, organizationData: OrganizationData?) {

        viewModelScope.launch {
            _state.value = RegistrationState(isLoading = true)
            try {
                val userResult = newUserUseCase.registerUser(userInput)

                if (organizationData != null) {

                    val documentUrls = organizationData.documents.map { uri ->
                        uploadFileUseCase.execute(uri)
                    }

                    val orgInput = OrganizationInput(
                        name = organizationData.name,
                        description = organizationData.description,
                        contactEmail = organizationData.email!!,
                        contactPhone = Optional.present(organizationData.phone),
                        createdBy = userResult.id,
                        status = "ОЖИДАЕТ",
                        documents = documentUrls
                    )
                    val orgResult = contentUseCase.registerOrganization(orgInput)
                    _state.value = RegistrationState(
                        successUser = userResult,
                        successOrganization = orgResult,
                        isOrganizer = true
                    )
                } else {
                    _state.value = RegistrationState(
                        successUser = userResult,
                        isOrganizer = userInput.role == "ORGANIZER"
                    )
                }
            } catch (e: Exception) {
                println(e.message)
                _state.value = RegistrationState(
                    errorMessage = when {
                        e.message?.contains("GraphQL") == true -> "Ошибка подключения к сети"
                        e.message?.contains("Registration failed") == true -> "Пользователь с таким номером уже зарегистрирован"
                        e is IOException -> "Ошибка сети"
                        else -> "Произошла ошибка"
                    }
                )
                Log.d("StorageTest", "Успешная загрузка: $e")
            }
        }
    }

    data class RegistrationState(
        val isLoading: Boolean = false,
        val successUser: SimpleUser? = null,
        val successOrganization: SimpleOrganization? = null,
        val isOrganizer: Boolean = false,
        val errorMessage: String? = null
    )
}

data class OrganizationData(
    val name: String,
    val description: String,
    val email: String?,
    val phone: String,
    val documents: List<Uri>
)

@HiltViewModel
class PasswordResetViewModel @Inject constructor(
    private val newUserUseCase: NewUserUseCase,
    private val networkManager: NetworkManager

) : ViewModel() {

    private val _state = MutableStateFlow(PasswordResetState())
    val state: StateFlow<PasswordResetState> = _state

    fun sendResetCode(phone: String) {
        viewModelScope.launch {
            _state.update { it.copy(errorMessage = null) }


            if (!networkManager.isConnected()) {
                _state.value = _state.value.copy(
                    errorMessage = "Нет интернет-соединения"
                )
                return@launch
            }

            if (phone.length != 10) {
                _state.value = _state.value.copy(
                    errorMessage = "Некорректный номер телефона"
                )
                return@launch
            }

            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                currentStep = ResetStep.ENTER_PHONE
            )

            try {
                if (newUserUseCase.requestPasswordReset("7$phone")) {
                    _state.value = _state.value.copy(
                        currentStep = ResetStep.ENTER_CODE,
                        phone = phone,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = when {
                        e.message?.contains("не найден") == true -> "Пользователь не найден"
                        e is IOException -> "Ошибка сети: ${e.message}"
                        else -> "Ошибка: ${e.message}"
                    },
                    isLoading = false,
                    currentStep = ResetStep.ENTER_PHONE
                )
            }
        }
    }

    fun verifyCode(code: String) {
        viewModelScope.launch {
            _state.update { it.copy(errorMessage = null) }

            if (!networkManager.isConnected()) {
                _state.value = _state.value.copy(
                    errorMessage = "Нет интернет-соединения"
                )
                return@launch
            }

            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                currentStep = ResetStep.ENTER_CODE
            )

            try {
                if (code.length != 6) {
                    _state.value = _state.value.copy(
                        errorMessage = "Код должен содержать 6 цифр",
                        isLoading = false
                    )
                    return@launch
                }

                if (newUserUseCase.verifyResetCode("7${_state.value.phone}", code)) {
                    _state.value = _state.value.copy(
                        currentStep = ResetStep.ENTER_PASSWORD,
                        isLoading = false,
                        code = code,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = when {
                        e.message?.contains("Неверный") == true -> "Неверный или просроченный код"
                        e is IOException -> "Ошибка сети: ${e.message}"
                        else -> "Ошибка верификации: ${e.message}"
                    },
                    isLoading = false,
                    currentStep = ResetStep.ENTER_CODE
                )
            }
        }
    }

    fun resetPassword(newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            when {
                newPassword.length < 6 -> {
                    _state.value = _state.value.copy(
                        errorMessage = "Пароль должен быть не менее 6 символов"
                    )
                    return@launch
                }
                newPassword != confirmPassword -> {
                    _state.value = _state.value.copy(
                        errorMessage = "Пароли не совпадают"
                    )
                    return@launch
                }
                !networkManager.isConnected() -> {
                    _state.value = _state.value.copy(
                        errorMessage = "Нет интернет-соединения"
                    )
                    return@launch
                }
            }

            _state.value = _state.value.copy(isLoading = true)

            try {
                newUserUseCase.resetPassword(
                    "7${_state.value.phone}",
                    _state.value.code,
                    newPassword
                )
                _state.value = _state.value.copy(isSuccess = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = "Ошибка смены пароля: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}

enum class ResetStep { ENTER_PHONE, ENTER_CODE, ENTER_PASSWORD }

data class PasswordResetState(
    val currentStep: ResetStep = ResetStep.ENTER_PHONE,
    val phone: String = "",
    val code: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)