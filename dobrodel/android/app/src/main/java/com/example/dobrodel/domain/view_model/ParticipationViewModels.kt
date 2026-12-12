package com.example.dobrodel.domain.view_model

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dobrodel.domain.model.CardUser
import com.example.dobrodel.domain.model.DetailUser
import com.example.dobrodel.domain.model.Registration
import com.example.dobrodel.domain.model.SimpleRegistration
import com.example.dobrodel.domain.model.UserReview
import com.example.dobrodel.domain.network.NetworkManager
import com.example.dobrodel.domain.network.NewUserClient
import com.example.dobrodel.domain.use_case.ContentUseCase
import com.example.dobrodel.domain.use_case.NewUserUseCase
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.type.UserReviewInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val newUserClient: NewUserClient,
    private val sharedPreferences: SharedPreferences,
    private val networkManager: NetworkManager
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrationState())
    val state = _state.asStateFlow()

    private val _notifications = Channel<StatusNotification?>()
    val notifications = _notifications.receiveAsFlow()

    val completedEventsCount: Int
        get() = _state.value.registrations.count {
            it.status == "CONFIRMED" &&
                    it.project.status == "COMPLETED"
        }

    val totalHours: Long
        get() = _state.value.registrations
            .filter {
                it.status == "CONFIRMED" &&
                        it.project.status == "COMPLETED"
            }
            .sumOf { registration ->
                ChronoUnit.HOURS.between(
                    registration.project.startDate,
                    registration.project.endDate
                ).coerceAtLeast(0)
            }

    init {
        loadRegistrations()
        observeNetworkStatus()
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            var previousStatus: Boolean? = null

            networkManager.networkStatus.collect { isConnected ->
                when {
                    previousStatus == null -> previousStatus = isConnected
                    isConnected != previousStatus -> {
                        _notifications.send(StatusNotification.Network(connected = isConnected))
                        previousStatus = isConnected
                        if (isConnected) loadRegistrations()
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

    fun loadRegistrations() {
        viewModelScope.launch {
            if (!networkManager.isConnected()) {
                _notifications.send(
                    StatusNotification.Error("Отсутствует интернет-соединение")
                )
                _state.update { it.copy(isLoading = false) }
                return@launch
            }

            _state.update { it.copy(isLoading = true) }
            try {
                val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
                    ?: throw Exception("User ID not found")

                val registrations = newUserClient.getRegistrations(
                    userId = userId,
                    limit = 100,
                    offset = 0
                )

                _state.update {
                    it.copy(
                        registrations = registrations,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _notifications.send(
                    StatusNotification.Error(
                        message = "Ошибка загрузки: ${e.localizedMessage ?: "неизвестная ошибка"}"
                    )
                )
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}

data class RegistrationState(
    val registrations: List<Registration> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ParticipantsViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val newUserUseCase: NewUserUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _participants = MutableStateFlow<List<SimpleRegistration>>(emptyList())
    val participants: StateFlow<List<SimpleRegistration>> = _participants.asStateFlow()

    private val _showProfileDialog = MutableStateFlow<CardUser?>(null)
    val showProfileDialog: StateFlow<CardUser?> = _showProfileDialog.asStateFlow()

    val userId = sharedPreferences.getInt("USER_ID", -1)
    val isOrganizer = sharedPreferences.getString("USER_ROLE", "") == "ORGANIZER"

    private val _currentUser = MutableStateFlow<DetailUser?>(null)
    val currentUser: StateFlow<DetailUser?> = _currentUser.asStateFlow()

    private val _userReviews = MutableStateFlow<List<UserReview>>(emptyList())
    val userReviews: StateFlow<List<UserReview>> = _userReviews.asStateFlow()

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            val token = sharedPreferences.getString("AUTH_TOKEN", "") ?: ""
            _currentUser.value = newUserUseCase.getCurrentUser(token)
        }
    }

    fun loadParticipants(initialParticipants: List<SimpleRegistration>) {
        _participants.value = initialParticipants
    }

    fun deleteParticipant(registration: SimpleRegistration) {
        viewModelScope.launch {
            try {
                if (isOrganizer) {
                    newUserUseCase.deleteRegistration(registration.user.id, registration.projectId.id)
                } else {
                    newUserUseCase.deleteRegistration(userId, registration.projectId.id)
                }
                _participants.value -= registration
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun showUserProfile(user: CardUser) {
        _showProfileDialog.value = user
    }

    fun dismissProfileDialog() {
        _showProfileDialog.value = null
    }

    fun loadUserReviews(volunteerId: Int) {
        viewModelScope.launch {
            try {
                _userReviews.value = newUserUseCase.getUserReviews(volunteerId)
            } catch (e: Exception) {
                // Обработка ошибок
            }
        }
    }

    fun submitReview(input: UserReviewInput) {
        viewModelScope.launch {
            try {
                newUserUseCase.createUserReview(input)
                loadUserReviews(input.volunteerId)
            } catch (e: Exception) {
                // Обработка ошибок
            }
        }
    }
}