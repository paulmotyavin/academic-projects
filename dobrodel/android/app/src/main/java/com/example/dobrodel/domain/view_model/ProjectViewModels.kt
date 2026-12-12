package com.example.dobrodel.domain.view_model

import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dobrodel.domain.model.Category
import com.example.dobrodel.domain.model.DetailOrganization
import com.example.dobrodel.domain.model.DetailProject
import com.example.dobrodel.domain.model.OrganizerStatistics
import com.example.dobrodel.domain.model.PointTransaction
import com.example.dobrodel.domain.model.ProjectOrganizer
import com.example.dobrodel.domain.model.ProjectReview
import com.example.dobrodel.domain.model.Reward
import com.example.dobrodel.domain.model.Tag
import com.example.dobrodel.domain.model.VolunteerProject
import com.example.dobrodel.domain.network.NetworkManager
import com.example.dobrodel.domain.use_case.ContentUseCase
import com.example.dobrodel.domain.use_case.NewUserUseCase
import com.example.dobrodel.domain.use_case.UploadFileUseCase
import com.example.dobrodel.presentation.ui.components.StatusNotification
import com.example.dobrodel.presentation.ui.screens.parseGeom
import com.example.type.LocationInput
import com.example.type.PointInput
import com.example.type.ProjectInput
import com.example.type.ProjectReviewInput
import com.example.type.ProjectTagInput
import com.example.type.RegistrationInput
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.UnknownHostException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CreateProjectViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val uploadFileUseCase: UploadFileUseCase,
    private val sharedPreferences: SharedPreferences,
    private val networkManager: NetworkManager
) : ViewModel() {

    private val _state = MutableStateFlow(CreateProjectState())
    val state = _state.asStateFlow()
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _tags = MutableStateFlow<List<Tag>>(emptyList())
    val tags = _tags.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            loadCategoriesAndTags()
        }
    }

    fun createProject(
        title: String,
        description: String,
        startDate: LocalDateTime?,
        durationMinutes: Int,
        minAge: Int,
        maxParticipants: Int,
        location: Point?,
        address: String,
        category: Category?,
        tags: Set<Tag>,
        imageUri: Uri?
    ) {
        _state.value = CreateProjectState(loading = true)

        if (!checkNetworkConnection()) {
            _state.value = CreateProjectState(loading = false)
            return
        }

        val errors = validateFields(
            title,
            description,
            startDate,
            durationMinutes,
            minAge,
            maxParticipants,
            location,
            category,
            tags,
            imageUri
        )

        if (errors.isNotEmpty()) {
            _state.value = _state.value.copy(errors = errors, loading = false)
            return
        }

        viewModelScope.launch {

            try {
                val imageUrl = uploadFileUseCase.execute(imageUri!!)

                val locationId = contentUseCase.createLocation(
                    LocationInput(
                        address = address,
                        geom = PointInput(
                            latitude = location!!.latitude,
                            longitude = location.longitude
                        )
                    )
                ).id

                val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
                    ?: throw Exception("ID пользователя не найден")

                val organization = contentUseCase.getOrganizationDetails(userId)

                val utcZonedStart = startDate!!
                    .atZone(ZoneId.systemDefault())
                    .withZoneSameInstant(ZoneOffset.UTC)

                val utcZonedEnd = utcZonedStart.plusMinutes(durationMinutes.toLong())

                val projectInput = ProjectInput(
                    title = title,
                    description = description,
                    categoryId = category!!.id,
                    locationId = locationId,
                    startDate = utcZonedStart.format(DateTimeFormatter.ISO_INSTANT),
                    endDate = utcZonedEnd.format(DateTimeFormatter.ISO_INSTANT),
                    minAge = minAge,
                    imageUrl = imageUrl,
                    organizerId = userId,
                    organizationId = organization.id,
                    status = "ОЖИДАЕТСЯ",
                    maxParticipants = maxParticipants
                )

                val project = contentUseCase.createProject(projectInput)

                tags.forEach { tag ->
                    contentUseCase.createProjectTag(
                        ProjectTagInput(
                            projectId = project.id,
                            tagId = tag.id
                        )
                    )
                }

                _state.value = CreateProjectState(success = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errors = mapOf("general" to (e.message ?: "Неизвестная ошибка")),
                    loading = false
                )
            }
        }
    }

    fun checkNetworkConnection(): Boolean {
        return if (networkManager.isConnected()) {
            true
        } else {
            _toastMessage.value = "Отсутствует интернет-соединение"
            false
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    private suspend fun loadCategoriesAndTags() {
        try {
            _categories.value = contentUseCase.getCategories()
            _tags.value = contentUseCase.getTags()
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    errors = it.errors + ("general" to "Ошибка загрузки категорий и тегов"),
                    loading = false
                )
            }
        }
    }

    private fun validateFields(
        title: String,
        description: String,
        startDate: LocalDateTime?,
        durationMinutes: Int,
        minAge: Int,
        maxParticipants: Int,
        location: Point?,
        category: Category?,
        tags: Set<Tag>,
        imageUri: Uri?
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        println(imageUri)
        println(location)
        with(errors) {
            if (title.isEmpty()) put("title", "Введите название")
            if (description.isEmpty()) put("description", "Введите описание")
            if (startDate == null) put("startDate", "Выберите дату начала")
            if (durationMinutes < 60) put("duration", "Минимальная продолжительность 1 час")
            if (minAge < 14) put("minAge", "Минимальный возраст 14 лет")
            if (minAge > 100) put("minAge", "Максимальный возраст 100 лет")
            if (maxParticipants < 1) put("maxParticipants", "Введите количество участников")
            if (location == null) put("location", "Выберите локацию")
            if (category == null) put("category", "Выберите категорию")
            if (tags.isEmpty()) put("tags", "Выберите хотя бы один тег")
            if (imageUri == null) put("image", "Загрузите изображение")
        }

        return errors
    }

    fun clearError(key: String) {
        _state.update {
            it.copy(errors = it.errors - key)
        }
    }
}

data class CreateProjectState(
    val loading: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val success: Boolean = false
)

@HiltViewModel
class EditProjectViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val uploadFileUseCase: UploadFileUseCase,
    private val sharedPreferences: SharedPreferences,
    private val networkManager: NetworkManager
) : ViewModel() {

    private val _state = MutableStateFlow(CreateProjectState())
    val state = _state.asStateFlow()

    private val _project = MutableStateFlow<DetailProject?>(null)
    val project = _project.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _tags = MutableStateFlow<List<Tag>>(emptyList())
    val tags = _tags.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun loadProject(projectId: Int) {
        viewModelScope.launch {
            try {
                _project.value = contentUseCase.getDetailProject(projectId)
                loadCategoriesAndTags()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        errors = mapOf("general" to (e.message ?: "Ошибка загрузки проекта")),
                        loading = false
                    )
                }
            }
        }
    }

    fun updateProject(
        title: String,
        description: String,
        startDate: LocalDateTime?,
        durationMinutes: Int,
        minAge: Int,
        maxParticipants: Int,
        location: Point?,
        address: String,
        category: Category?,
        tags: Set<Tag>,
        imageUri: Uri?,
        currentImageUrl: String?
    ) {
        _state.value = CreateProjectState(loading = true)

        if (!checkNetworkConnection()) {
            _state.value = CreateProjectState(loading = false)
            return
        }

        val errors = validateFields(
            title,
            description,
            startDate,
            durationMinutes,
            minAge,
            maxParticipants,
            location,
            category,
            tags,
            imageUri,
            currentImageUrl
        )

        if (errors.isNotEmpty()) {
            _state.value = _state.value.copy(errors = errors, loading = false)
            return
        }


        viewModelScope.launch {

            try {
                val imageUrl = imageUri?.let { uploadFileUseCase.execute(it) } ?: currentImageUrl!!

                val oldLocation = parseGeom(_project.value!!.location.geom)
                var newLocationId = _project.value!!.location.id

                if (location != oldLocation || address != _project.value!!.location.address) {
                    newLocationId = contentUseCase.createLocation(
                        LocationInput(
                            address = address,
                            geom = PointInput(
                                latitude = location!!.latitude,
                                longitude = location.longitude
                            )
                        )
                    ).id
                }

                val zonedStartDate = startDate!!.atZone(ZoneId.systemDefault())
                val zonedEndDate = zonedStartDate.plusMinutes(durationMinutes.toLong())

                val projectInput = ProjectInput(
                    title = title,
                    description = description,
                    categoryId = category!!.id,
                    locationId = newLocationId,
                    startDate = zonedStartDate.format(DateTimeFormatter.ISO_INSTANT),
                    endDate = zonedEndDate.format(DateTimeFormatter.ISO_INSTANT),
                    minAge = minAge,
                    imageUrl = imageUrl,
                    organizerId = sharedPreferences.getInt("USER_ID", -1),
                    organizationId = _project.value!!.organization.id,
                    status = "ОЖИДАЕТСЯ",
                    maxParticipants = maxParticipants
                )

                contentUseCase.updateProject(_project.value!!.id, projectInput)

                updateTags(_project.value!!.id, tags)

                _state.value = CreateProjectState(success = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errors = mapOf("general" to (e.message ?: "Неизвестная ошибка")),
                    loading = false
                )
            }
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun checkNetworkConnection(): Boolean {
        return if (networkManager.isConnected()) {
            true
        } else {
            _toastMessage.value = "Отсутствует интернет-соединение"
            false
        }
    }


    private suspend fun updateTags(projectId: Int, newTags: Set<Tag>) {
        val currentTags = _project.value!!.tags.map { it.id }.toSet()
        val newTagIds = newTags.map { it.id }.toSet()

        currentTags.minus(newTagIds).forEach { tagId ->
            contentUseCase.deleteProjectTag(
                projectId = projectId,
                tagId = tagId
            )
        }

        newTagIds.minus(currentTags).forEach { tagId ->
            contentUseCase.createProjectTag(
                ProjectTagInput(
                    projectId = projectId,
                    tagId = tagId
                )
            )
        }
    }

    private suspend fun loadCategoriesAndTags() {
        try {
            _categories.value = contentUseCase.getCategories()
            _tags.value = contentUseCase.getTags()
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    errors = it.errors + ("general" to "Ошибка загрузки категорий и тегов"),
                    loading = false
                )
            }
        }
    }

    private fun validateFields(
        title: String,
        description: String,
        startDate: LocalDateTime?,
        durationMinutes: Int,
        minAge: Int,
        maxParticipants: Int,
        location: Point?,
        category: Category?,
        tags: Set<Tag>,
        imageUri: Uri?,
        currentImageUrl: String?
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        with(errors) {
            if (title.isEmpty()) put("title", "Введите название")
            if (description.isEmpty()) put("description", "Введите описание")
            if (startDate == null) put("startDate", "Выберите дату начала")
            if (durationMinutes < 60) put("duration", "Минимальная продолжительность 1 час")
            if (minAge < 14) put("minAge", "Минимальный возраст 14 лет")
            if (minAge > 100) put("minAge", "Максимальный возраст 100 лет")
            if (maxParticipants < 1) put("maxParticipants", "Введите количество участников")
            if (location == null) put("location", "Выберите локацию")
            if (category == null) put("category", "Выберите категорию")
            if (tags.isEmpty()) put("tags", "Выберите хотя бы один тег")
            if (imageUri == null && currentImageUrl == null) put("image", "Загрузите изображение")
        }
        return errors
    }

    fun clearError(key: String) {
        _state.update {
            it.copy(errors = it.errors - key)
        }
    }
}

@HiltViewModel
class DetailProjectViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val newUserUseCase: NewUserUseCase,
    private val userUseCase: NewUserUseCase,
    private val networkManager: NetworkManager,
    sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _userAge = MutableStateFlow<Int?>(null)
    val userAge: StateFlow<Int?> = _userAge.asStateFlow()

    private val _reviews = MutableStateFlow<List<ProjectReview>>(emptyList())
    val reviews = _reviews.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Загружаем возраст пользователя при инициализации
    init {
        viewModelScope.launch {
            try {
                val token = sharedPreferences.getString("AUTH_TOKEN", "").takeIf { it != "" }
                    ?: throw Exception("Токен пользователя не найден")

                val user = userUseCase.getCurrentUser(token)
                val birthDate = LocalDate.parse(user.birthDate)
                val currentDate = LocalDate.now()
                val age = Period.between(birthDate, currentDate).years
                _userAge.value = age
            } catch (e: Exception) {
                _userAge.value = null
            }
        }
    }

    private fun checkNetworkConnection(): Boolean {
        return if (networkManager.isConnected()) {
            true
        } else {
            _toastMessage.value = "Отсутствует интернет-соединение"
            false
        }
    }

    fun loadReviews(projectId: Int) {
        viewModelScope.launch {
            try {

                _reviews.value = contentUseCase.getProjectReviews(projectId)
            } catch (e: Exception) {
                println(e)
            }
        }
    }

    fun createReview(input: ProjectReviewInput) {
        viewModelScope.launch {
            try {
                if (!checkNetworkConnection()) return@launch
                contentUseCase.createProjectReview(input)
                _toastMessage.value = "Отзыв отправлен на модерацию"
            } catch (e: Exception) {
                // Обработка ошибок
            }
        }
    }

    private val _state = MutableStateFlow(DetailProjectState())
    val state = _state.asStateFlow()
    val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
        ?: throw Exception("ID пользователя не найден")

    fun participateInProject(projectId: Int) {
        viewModelScope.launch {
            try {
                if (!checkNetworkConnection()) return@launch

                // Проверяем перед участием
                val project = contentUseCase.getDetailProject(projectId)
                val currentAge = _userAge.value

                // Проверка возраста
                if (currentAge == null || currentAge < project.minAge) {
                    _state.value = _state.value.copy(
                        error = "Для участия в проекте минимальный возраст: ${project.minAge} лет",
                        isActionLoading = false
                    )
                    return@launch
                }

                // Проверка количества участников
                if (project.registrations.size >= project.maxParticipants) {
                    _state.value = _state.value.copy(
                        error = "Набрано максимальное количество участников (${project.maxParticipants})",
                        isActionLoading = false
                    )
                    return@launch
                }

                _state.value = _state.value.copy(isActionLoading = true)
                newUserUseCase.createRegistration(
                    RegistrationInput(
                        userId = userId,
                        projectId = projectId
                    )
                )
                loadProject(projectId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка участия",
                    isActionLoading = false
                )
            }
        }
    }

    fun cancelParticipation(projectId: Int) {
        viewModelScope.launch {
            try {
                if (!checkNetworkConnection()) return@launch
                _state.value = _state.value.copy(isActionLoading = true)
                newUserUseCase.deleteRegistration(userId, projectId)
                loadProject(projectId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка отмены",
                    isActionLoading = false
                )
            }
        }
    }

    fun cancelProject(projectId: Int) {
        viewModelScope.launch {
            try {
                if (!checkNetworkConnection()) return@launch
                _state.value = _state.value.copy(isActionLoading = true)
                contentUseCase.cancelProject(projectId)
                loadProject(projectId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка отмены проекта",
                    isActionLoading = false
                )
            }
        }
    }

    private fun checkFavoriteStatus(projectId: Int) {
        viewModelScope.launch {
            _isFavorite.value = contentUseCase.getFavoriteProjectStatus(
                userId = userId,
                projectId = projectId
            )
        }
    }

    fun toggleFavorite(projectId: Int) {
        viewModelScope.launch {
            if (!checkNetworkConnection()) return@launch
            val current = _isFavorite.value
            if (current) {
                contentUseCase.deleteFavoriteProject(projectId, userId)
            } else {
                contentUseCase.createFavoriteProject(userId, projectId)
            }
            _isFavorite.value = !current
        }
    }

    fun loadProject(projectId: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val project = contentUseCase.getDetailProject(projectId)
                _state.value = _state.value.copy(
                    project = project,
                    isLoading = false
                )
                checkFavoriteStatus(projectId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Ошибка загрузки",
                    isLoading = false
                )
            }
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }
}

data class DetailProjectState(
    val project: DetailProject? = null,
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val isFavoriteLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProjectOrganizerViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private companion object {
        const val PAGE_SIZE = 10
        const val INVALID_USER_ID = -1
    }

    data class ProjectState(
        val projects: List<ProjectOrganizer> = emptyList(),
        val isLoading: Boolean = false,
        val isLoadingMore: Boolean = false,
        val error: String? = null,
        val currentOffset: Int = 0,
        val totalCount: Int = 0,
        val canLoadMore: Boolean = true
    )

    private val _activeState = MutableStateFlow(ProjectState())
    private val _archiveState = MutableStateFlow(ProjectState())

    val activeState = _activeState.asStateFlow()
    val archiveState = _archiveState.asStateFlow()

    // Выбор текущего состояния по вкладке
    private fun currentState(tab: Int) = when (tab) {
        0 -> _activeState
        else -> _archiveState
    }

    // Статусы для фильтрации на сервере
    private fun getStatuses(tab: Int) = when (tab) {
        0 -> listOf("В_ПРОЦЕССЕ", "ОЖИДАЕТСЯ")
        else -> listOf("ПРОШЕЛ", "ОТМЕНЕН")
    }

    fun handleTabChange(tab: Int) {
        val currentState = if (tab == 0) _activeState else _archiveState
        if (currentState.value.projects.isEmpty()) {
            loadOrganizerProjects(tab, forceRefresh = true)
        }
    }

    private val _organization = MutableStateFlow<DetailOrganization?>(null)
    val organization: StateFlow<DetailOrganization?> = _organization.asStateFlow()

    private val organizerId: Int by lazy {
        sharedPreferences.getInt("USER_ID", INVALID_USER_ID).takeIf { it != INVALID_USER_ID }
            ?: throw IllegalStateException("User ID not found in SharedPreferences")
    }

    init {
        loadOrganizer()
        loadOrganizerProjects(tab = 0)
    }

    fun loadOrganizer() {
        viewModelScope.launch {
            try {
                val organization = contentUseCase.getOrganizationDetails(organizerId)
                _organization.value = organization
            } catch (e: Exception) {

            }
        }
    }

    // Обновляем метод загрузки
    fun loadOrganizerProjects(
        tab: Int,
        loadMore: Boolean = false,
        forceRefresh: Boolean = false
    ) {
        val state = currentState(tab)
        if (loadMore && (!state.value.canLoadMore || state.value.isLoadingMore)) return

        viewModelScope.launch {
            state.update {
                it.copy(
                    isLoading = !loadMore && !forceRefresh,
                    isLoadingMore = loadMore,
                    error = null
                )
            }

            try {
                val newOffset = when {
                    forceRefresh -> 0
                    loadMore -> state.value.currentOffset
                    else -> 0
                }

                val response = contentUseCase.getProjectsByOrganizer(
                    organizerId = organizerId,
                    statuses = getStatuses(tab),
                    limit = PAGE_SIZE,
                    offset = newOffset
                )

                state.update {
                    val newProjects = when {
                        loadMore -> it.projects + response.items
                        forceRefresh -> response.items
                        else -> response.items
                    }

                    it.copy(
                        projects = newProjects.distinctBy { p -> p.id },
                        currentOffset = newOffset + PAGE_SIZE,
                        totalCount = response.totalCount,
                        canLoadMore = newProjects.size < response.totalCount,
                        isLoading = false,
                        isLoadingMore = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                state.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        error = "Ошибка загрузки"
                    )
                }
            }
        }
    }
}

@HiltViewModel
class VolunteerSearchViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    private val sharedPreferences: SharedPreferences,
    private val networkManager: NetworkManager
) : ViewModel() {

    private val _state = MutableStateFlow(VolunteerSearchState())
    val state: StateFlow<VolunteerSearchState> = _state.asStateFlow()

    private val _notifications = Channel<StatusNotification?>()
    val notifications = _notifications.receiveAsFlow()

    init {
        loadInitialData()
        observeNetworkStatus()
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            var previousStatus: Boolean? = null

            networkManager.networkStatus.collect { isConnected ->
                when {
                    previousStatus == null -> {
                        previousStatus = isConnected
                    }
                    isConnected != previousStatus -> {
                        _notifications.send(
                            StatusNotification.Network(connected = isConnected)
                        )
                        previousStatus = isConnected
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

    fun loadInitialData() {
        viewModelScope.launch {
            try {
                if (!networkManager.isConnected()) {
                    _state.update { it.copy(isLoading = false, error = "Нет интернета") }
                    _notifications.send(StatusNotification.Error("Отсутствует интернет-соединение"))
                    return@launch
                }

                _state.update { it.copy(isLoading = true, error = null) }

                val (projects, categories) = coroutineScope {
                    val projectsDeferred = async {
                        contentUseCase.getVolunteerProjects(limit = 100, offset = 0)
                    }
                    val categoriesDeferred = async {
                        contentUseCase.getCategories()
                    }
                    Pair(projectsDeferred.await(), categoriesDeferred.await())
                }

                val updatedProjects = projects.map { project ->
                    val isFav = withContext(Dispatchers.IO) {
                        contentUseCase.getFavoriteProjectStatus(
                            userId = getCurrentUserId(),
                            projectId = project.id
                        )
                    }
                    project.copy(isFavorite = isFav)
                }

                _state.update {
                    it.copy(
                        allProjects = updatedProjects,
                        categories = categories,
                        isLoading = false
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = if (e is IOException) "Ошибка сети" else "Ошибка загрузки"
                    )
                }
            }
        }
    }

    fun selectTab(tabId: String) {
        _state.update { it.copy(selectedTab = tabId) }
    }

    fun setSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }


    fun toggleFavorite(projectId: Int) {
        viewModelScope.launch {
            try {

                val project = _state.value.allProjects.first { it.id == projectId }
                val userId = getCurrentUserId()

                if (project.isFavorite) {
                    contentUseCase.deleteFavoriteProject(projectId, userId)
                } else {
                    contentUseCase.createFavoriteProject(userId, projectId)
                }

                _state.update { state ->
                    val updatedProjects = state.allProjects.map {
                        if (it.id == projectId) it.copy(isFavorite = !it.isFavorite) else it
                    }
                    state.copy(allProjects = updatedProjects)
                }
            } catch (e: Exception) {
                // Обработка ошибки
            }
        }
    }

    private fun getCurrentUserId(): Int {
        val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
            ?: throw Exception("ID пользователя не найден")
        return userId
    }
}

data class SortState(
    val type: SortType,
    val direction: SortDirection = SortDirection.ASC
)

enum class SortType {
    NAME, AGE, DURATION
}

enum class SortDirection {
    ASC, DESC
}

data class VolunteerSearchState(
    val allProjects: List<VolunteerProject> = emptyList(),
    val filteredProjects: List<VolunteerProject> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedTab: String = "all",
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class RewardsViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    sharedPreferences: SharedPreferences,
    private val userUseCase: NewUserUseCase,
    private val networkManager: NetworkManager
) : ViewModel() {
    private val _rewards = MutableStateFlow<List<Reward>>(emptyList())
    val rewards: StateFlow<List<Reward>> = _rewards.asStateFlow()

    private val _myRewards = MutableStateFlow<List<Reward>>(emptyList())
    val myRewards: StateFlow<List<Reward>> = _myRewards.asStateFlow()

    private val _pointTransactions = MutableStateFlow<List<PointTransaction>>(emptyList())
    val pointTransactions: StateFlow<List<PointTransaction>> = _pointTransactions.asStateFlow()

    private val _userPoints = MutableStateFlow(0)
    val userPoints: StateFlow<Int> = _userPoints.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _notifications = Channel<StatusNotification?>()
    val notifications = _notifications.receiveAsFlow()

    private val userId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
        ?: throw Exception("ID пользователя не найден")

    private val token = sharedPreferences.getString("AUTH_TOKEN", "")
        ?: throw Exception("Токен пользователя не найден")

    init {
        loadData()
        observeNetworkStatus()
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            var previousStatus: Boolean? = null

            networkManager.networkStatus.collect { isConnected ->
                when {
                    previousStatus == null -> {
                        previousStatus = isConnected
                    }
                    isConnected != previousStatus -> {
                        _notifications.send(
                            StatusNotification.Network(connected = isConnected)
                        )
                        previousStatus = isConnected
                        if (isConnected) loadData()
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

    private fun loadData() {
        viewModelScope.launch {
            try {
                if (!networkManager.isConnected()) {
                    _error.value = "Отсутствует интернет-соединение"
                    _notifications.send(StatusNotification.Network(connected = false))
                    return@launch
                }
                val rewardsDeferred = async { contentUseCase.getRewards(userId) }
                val myRewardsDeferred = async { contentUseCase.getUserRewards(userId) }
                val transactionsDeferred = async { contentUseCase.getPointTransactions(userId) }
                val userDeferred = async { userUseCase.getCurrentUser(token) }

                _rewards.value = rewardsDeferred.await()
                _myRewards.value = myRewardsDeferred.await()
                _pointTransactions.value = transactionsDeferred.await()
                _userPoints.value = userDeferred.await().points
                _error.value = null

            } catch (e: UnknownHostException) {
                _error.value = "Отсутствует интернет-соединение"
                _notifications.send(StatusNotification.Error("Проверьте подключение к интернету"))
            } catch (e: Exception) {
                Log.e("RewardsViewModel", "Ошибка загрузки: ${e.message}", e)
                _error.value = "Не удалось загрузить данные. Попробуйте позже."
                _notifications.send(StatusNotification.Error("Ошибка загрузки данных"))
            }
        }
    }

    fun redeemReward(rewardId: Int) {
        viewModelScope.launch {
            try {
                if (!networkManager.isConnected()) {
                    _notifications.send(
                        StatusNotification.Error(
                            message = "Нет интернет-соединения",
                            duration = 5000L
                        )
                    )
                    return@launch
                }

                contentUseCase.redeemReward(userId, rewardId)
                loadData()
                _notifications.send(StatusNotification.Success("Награда успешно получена!"))

            } catch (e: UnknownHostException) {
                _notifications.send(StatusNotification.Error("Проверьте подключение к интернету"))
            } catch (e: Exception) {
                _notifications.send(
                    StatusNotification.Error(
                        message = "Ошибка: ${e.message ?: "Неизвестная ошибка"}",
                        duration = 5000L
                    )
                )
            }
        }
    }
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
    sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _state = MutableStateFlow<StatisticsState>(StatisticsState.Loading)
    val state = _state.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(TimePeriod.MONTH)
    val selectedPeriod: StateFlow<TimePeriod> = _selectedPeriod.asStateFlow()

    private val organizerId = sharedPreferences.getInt("USER_ID", -1).takeIf { it != -1 }
        ?: throw Exception("ID пользователя не найден")

    fun loadStatistics() {
        viewModelScope.launch {
            _state.value = StatisticsState.Loading
            try {
                val stats = contentUseCase.getStatistics(organizerId)
                _state.value = StatisticsState.Success(stats)
            } catch (e: Exception) {
                _state.value = StatisticsState.Error(e.toString())
            }
        }
    }

    fun setPeriod(period: TimePeriod) {
        if (_selectedPeriod.value != period) {
            _selectedPeriod.value = period
            loadStatistics()
        }
    }
}

sealed class StatisticsState {
    data object Loading : StatisticsState()
    data class Success(val data: OrganizerStatistics) : StatisticsState()
    data class Error(val message: String) : StatisticsState()
}

enum class TimePeriod { WEEK, MONTH, YEAR, ALL }
