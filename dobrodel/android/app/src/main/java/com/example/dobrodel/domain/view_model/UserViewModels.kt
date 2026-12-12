package com.example.dobrodel.domain.view_model

import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dobrodel.domain.model.AchievementWithProgress
import com.example.dobrodel.domain.model.Certificate
import com.example.dobrodel.domain.model.DetailOrganization
import com.example.dobrodel.domain.model.DetailUser
import com.example.dobrodel.domain.model.SimpleUser
import com.example.dobrodel.domain.network.NetworkManager
import com.example.dobrodel.domain.network.NewUserClient
import com.example.dobrodel.domain.use_case.ContentUseCase
import com.example.dobrodel.domain.use_case.NewUserUseCase
import com.example.dobrodel.domain.use_case.UploadFileUseCase
import com.example.dobrodel.presentation.ui.components.StatusNotification
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val newUserClient: NewUserClient,
    private val sharedPreferences: SharedPreferences,
    private val uploadFileUseCase: UploadFileUseCase,
    private val networkManager: NetworkManager
) : ViewModel() {

    private val _state = MutableStateFlow(UserState())
    val state = _state.asStateFlow()

    val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
        ?: throw Exception("ID пользователя не найден")

    private val _notifications = Channel<StatusNotification?>()
    val notifications = _notifications.receiveAsFlow()

    private val _networkStatus = MutableStateFlow(false)
    val networkStatus: StateFlow<Boolean> = _networkStatus.asStateFlow()

    init {
        observeNetworkStatus()
        loadUserData()
        loadCertificates()
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            var currentNetworkState: StatusNotification.Network? = null

            networkManager.networkStatus.collect { isConnected ->
                _networkStatus.value = isConnected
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

    fun dismissNotification() {
        viewModelScope.launch {
            _notifications.send(null)
        }
    }

    fun updateAvatar(uri: Uri) {
        viewModelScope.launch {
            if (!networkManager.isConnected()) {
                _notifications.send(StatusNotification.Error("Отсутствует интернет-соединение"))
                return@launch
            }

            try {
                _state.value = _state.value.copy(isLoading = true)
                val fileUrl = uploadFileUseCase.execute(uri)
                newUserClient.updateAvatar(userId, fileUrl)
                loadUserData()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка обновления аватарки",
                    isLoading = false
                )
                _notifications.send(StatusNotification.Error("Ошибка загрузки: ${e.message}"))
            }
        }
    }

    fun updateEmail(newEmail: String) {
        viewModelScope.launch {
            if (!networkManager.isConnected()) {
                _notifications.send(StatusNotification.Error("Отсутствует интернет-соединение"))
                return@launch
            }

            try {
                _state.value = _state.value.copy(isLoading = true)
                newUserClient.updateEmail(userId, newEmail)
                loadUserData()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка обновления email",
                    isLoading = false
                )
                _notifications.send(StatusNotification.Error("Ошибка обновления: $e"))
            }
        }
    }

    fun updatePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            if (!networkManager.isConnected()) {
                _notifications.send(StatusNotification.Error("Отсутствует интернет-соединение"))
                return@launch
            }

            try {
                _state.value = _state.value.copy(isLoading = true)
                newUserClient.updatePassword(userId, oldPassword, newPassword)
                _state.value = _state.value.copy(
                    isLoading = false,
                    successMessage = "Пароль успешно изменен"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка смены пароля",
                    isLoading = false
                )
                _notifications.send(StatusNotification.Error("Ошибка изменения пароля"))
            }
        }
    }

    private fun loadUserData() {
        viewModelScope.launch {
            try {
                val token = getToken()
                _state.value = _state.value.copy(isLoading = true)
                val user = newUserClient.getCurrentUser(token)
                _state.value = _state.value.copy(
                    isLoading = false,
                    user = user
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Ошибка загрузки данных"
                )
            }
        }
    }

    private fun getToken(): String {
        return sharedPreferences.getString("AUTH_TOKEN", "")
            ?: throw IllegalStateException("Токен не найден")
    }

    fun clearMessages() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    private val _certificates = MutableStateFlow<List<Certificate>>(emptyList())
    val certificates = _certificates.asStateFlow()

    private fun loadCertificates() {
        viewModelScope.launch {
            try {
                val response = newUserClient.getUserCertificates(userId)
                _certificates.value = response
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Ошибка загрузки данных"
                )
            }
        }
    }
}

data class UserState(
    val isLoading: Boolean = true,
    val user: DetailUser? = null,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class OrganizationViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {
    private val _state = MutableStateFlow(OrganizationState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
                    ?: throw Exception("ID пользователя не найден")

                _state.update { it.copy(isLoading = true) }
                val organization = contentUseCase.getOrganizationDetails(userId)
                _state.update {
                    it.copy(
                        organization = organization,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки организации"
                    )
                }
            }
        }
    }

    data class OrganizationState(
        val organization: DetailOrganization? = null,
        val isLoading: Boolean = false,
        val selectedUser: SimpleUser? = null,
        val error: String? = null
    )
}

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val userUseCase: NewUserUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow<AchievementsUiState>(AchievementsUiState.Loading)
    val uiState: StateFlow<AchievementsUiState> = _uiState

    fun loadAchievements() {
        viewModelScope.launch {
            _uiState.value = AchievementsUiState.Loading
            try {
                val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
                    ?: throw Exception("Пользователь не авторизован")

                val achievements = userUseCase.getUserAchievementsWithProgress(userId).map {
                    it.copy(
                        requiredCount = parseRequiredCountFromCriteria(it.criteria)
                    )
                    val count = parseRequiredCountFromCriteria(it.criteria)
                    Log.d("ACHIEVEMENT_DEBUG", """
        Achievement: ${it.name}
        Criteria: ${it.criteria}
        Parsed count: $count
        Progress: ${it.progress}
    """.trimIndent())
                    it.copy(requiredCount = count)
                }

                _uiState.value = AchievementsUiState.Success(achievements)
            } catch (e: Exception) {
                _uiState.value = AchievementsUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    private fun parseRequiredCountFromCriteria(criteria: String): Int? {
        return try {
            val normalized = criteria
                .trim()
                .removeSurrounding("{", "}")
                .split(",")
                .associate { part ->
                    val keyValue = part.split("=")
                    val key = keyValue[0].trim().removeSurrounding("\"")
                    val value = keyValue.getOrNull(1)?.trim()?.removeSurrounding("\"") ?: ""
                    key to value
                }

            normalized["required_count"]?.toIntOrNull()
                ?: normalized["total_required"]?.toIntOrNull()
        } catch (e: Exception) {
            Log.e("CRITERIA_PARSE", "Ошибка парсинга критериев: $criteria", e)
            null
        }
    }
}

sealed class AchievementsUiState {
    object Loading : AchievementsUiState()
    data class Success(val achievements: List<AchievementWithProgress>) : AchievementsUiState()
    data class Error(val message: String) : AchievementsUiState()
}