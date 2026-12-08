package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionStore
import com.example.data.model.ApiException
import com.example.data.model.Group
import com.example.data.model.PingResult
import com.example.data.model.User
import com.example.data.remote.ApiClient
import com.example.data.repository.HadirQuRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppRoute {
    DASHBOARD,
    GROUPS,
    ADMINS,
    MEMBERS,
    TERMINALS,
    REKAP,
    MORE,
    CARD_CHANGES,
    LOGS,
    WA_SETTINGS,
    TAP_PRESENSI
}

data class AppUiState(
    val isBooting: Boolean = true,
    val baseUrl: String = SessionStore.DEFAULT_BASE_URL,
    val baseUrlInput: String = SessionStore.DEFAULT_BASE_URL,
    val baseUrlError: String? = null,
    val isPinging: Boolean = false,
    val pingResult: PingResult? = null,
    val currentUser: User? = null,
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    val loginFieldErrors: Map<String, String> = emptyMap(),
    val showPublicTapScreen: Boolean = false,
    val currentRoute: AppRoute = AppRoute.DASHBOARD,
    val backStack: List<AppRoute> = emptyList(),
    val cachedGroups: List<Group> = emptyList(),
    val rekapInitialMemberId: Int? = null
) {
    val isUsingDefaultUrl: Boolean
        get() = baseUrl.trimEnd('/') == SessionStore.DEFAULT_BASE_URL.trimEnd('/')
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val sessionStore = SessionStore(application.applicationContext)
    private val api = ApiClient.create(sessionStore)
    val repository = HadirQuRepository(api, sessionStore)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            val (savedUrl, cachedUser) = sessionStore.initialize()
            _uiState.update {
                it.copy(
                    isBooting = false,
                    baseUrl = savedUrl,
                    baseUrlInput = savedUrl,
                    currentUser = cachedUser
                )
            }
            if (cachedUser != null) {
                refreshProfileSilently()
                refreshGroupsCache()
            }
        }

        // Force logout when any protected call receives HTTP 401
        viewModelScope.launch {
            repository.unauthorizedEvents.collect { msg ->
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        currentRoute = AppRoute.DASHBOARD,
                        backStack = emptyList(),
                        loginError = msg.ifBlank { "Sesi Anda berakhir. Silakan masuk kembali." }
                    )
                }
                emitMessage(msg.ifBlank { "Sesi berakhir (401). Silakan login ulang." })
            }
        }
    }

    fun emitMessage(msg: String) {
        _snackbarMessages.tryEmit(msg)
    }

    fun onBaseUrlInputChange(value: String) {
        _uiState.update {
            it.copy(baseUrlInput = value, baseUrlError = null, pingResult = null)
        }
    }

    fun saveBaseUrl(onSaved: (() -> Unit)? = null) {
        val raw = _uiState.value.baseUrlInput
        val normalized = SessionStore.normalizeBaseUrl(raw)
        if (normalized == null) {
            _uiState.update {
                it.copy(baseUrlError = "Format URL tidak valid. Contoh: http://192.168.1.10/presensi_rfid/api/v1/")
            }
            return
        }
        viewModelScope.launch {
            val saved = sessionStore.saveBaseUrl(normalized)
            _uiState.update {
                it.copy(
                    baseUrl = saved,
                    baseUrlInput = saved,
                    baseUrlError = null
                )
            }
            emitMessage("Alamat server diperbarui.")
            onSaved?.invoke()
        }
    }

    fun resetBaseUrlToDefault() {
        viewModelScope.launch {
            val def = sessionStore.resetBaseUrl()
            _uiState.update {
                it.copy(
                    baseUrl = def,
                    baseUrlInput = def,
                    baseUrlError = null,
                    pingResult = null
                )
            }
            emitMessage("Menggunakan alamat server default.")
        }
    }

    fun testServerConnection() {
        val raw = _uiState.value.baseUrlInput
        val normalized = SessionStore.normalizeBaseUrl(raw)
        if (normalized == null) {
            _uiState.update {
                it.copy(baseUrlError = "Format URL tidak valid.")
            }
            return
        }
        viewModelScope.launch {
            val saved = sessionStore.saveBaseUrl(normalized)
            _uiState.update {
                it.copy(
                    baseUrl = saved,
                    baseUrlInput = saved,
                    baseUrlError = null,
                    isPinging = true,
                    pingResult = null
                )
            }
            val result = repository.ping()
            _uiState.update {
                it.copy(isPinging = false, pingResult = result)
            }
        }
    }

    fun login(username: String, password: String) {
        val rawUrl = _uiState.value.baseUrlInput
        val normalizedUrl = SessionStore.normalizeBaseUrl(rawUrl)
        if (normalizedUrl == null) {
            _uiState.update {
                it.copy(baseUrlError = "Alamat server tidak valid sebelum login.")
            }
            return
        }
        if (username.isBlank() || password.isBlank()) {
            val errors = buildMap {
                if (username.isBlank()) put("username", "Username wajib diisi.")
                if (password.isBlank()) put("password", "Password wajib diisi.")
            }
            _uiState.update {
                it.copy(
                    loginError = "Masukkan username dan password Anda.",
                    loginFieldErrors = errors
                )
            }
            return
        }

        viewModelScope.launch {
            val savedUrl = sessionStore.saveBaseUrl(normalizedUrl)
            _uiState.update {
                it.copy(
                    baseUrl = savedUrl,
                    baseUrlInput = savedUrl,
                    isLoggingIn = true,
                    loginError = null,
                    loginFieldErrors = emptyMap()
                )
            }
            val res = repository.login(username, password)
            res.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        currentUser = data.user,
                        currentRoute = AppRoute.DASHBOARD,
                        backStack = emptyList(),
                        showPublicTapScreen = false,
                        loginError = null,
                        loginFieldErrors = emptyMap()
                    )
                }
                refreshGroupsCache()
            }.onFailure { err ->
                val apiErr = err as? ApiException
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        loginError = apiErr?.message ?: err.message ?: "Gagal login.",
                        loginFieldErrors = apiErr?.fieldErrors ?: emptyMap()
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    currentUser = null,
                    currentRoute = AppRoute.DASHBOARD,
                    backStack = emptyList(),
                    cachedGroups = emptyList(),
                    loginError = null
                )
            }
            emitMessage("Anda telah keluar.")
        }
    }

    fun refreshProfileSilently() {
        viewModelScope.launch {
            repository.getProfile().onSuccess { user ->
                _uiState.update { it.copy(currentUser = user) }
            }
        }
    }

    fun refreshGroupsCache() {
        viewModelScope.launch {
            repository.getGroups().onSuccess { groups ->
                _uiState.update { it.copy(cachedGroups = groups) }
            }
        }
    }

    fun openPublicTapScreen(open: Boolean) {
        if (open) {
            val normalized = SessionStore.normalizeBaseUrl(_uiState.value.baseUrlInput)
            if (normalized == null) {
                _uiState.update { it.copy(baseUrlError = "Format URL tidak valid.") }
                return
            }
            viewModelScope.launch {
                val saved = sessionStore.saveBaseUrl(normalized)
                _uiState.update {
                    it.copy(baseUrl = saved, baseUrlInput = saved, showPublicTapScreen = true)
                }
            }
        } else {
            _uiState.update { it.copy(showPublicTapScreen = false) }
        }
    }

    fun selectTopTab(route: AppRoute) {
        _uiState.update {
            it.copy(
                currentRoute = route,
                backStack = emptyList(),
                rekapInitialMemberId = if (route != AppRoute.REKAP) null else it.rekapInitialMemberId
            )
        }
    }

    fun navigateToSubScreen(route: AppRoute) {
        _uiState.update { state ->
            if (state.currentRoute == route) state
            else state.copy(
                backStack = state.backStack + state.currentRoute,
                currentRoute = route
            )
        }
    }

    fun openMemberAttendance(memberId: Int) {
        _uiState.update { state ->
            state.copy(
                backStack = state.backStack + state.currentRoute,
                currentRoute = AppRoute.REKAP,
                rekapInitialMemberId = memberId
            )
        }
    }

    fun clearRekapInitialMember() {
        _uiState.update { it.copy(rekapInitialMemberId = null) }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.backStack.isNotEmpty()) {
            val prev = state.backStack.last()
            _uiState.update {
                it.copy(
                    currentRoute = prev,
                    backStack = it.backStack.dropLast(1),
                    rekapInitialMemberId = if (prev != AppRoute.REKAP) null else it.rekapInitialMemberId
                )
            }
            return true
        }
        if (state.currentRoute != AppRoute.DASHBOARD) {
            _uiState.update { it.copy(currentRoute = AppRoute.DASHBOARD) }
            return true
        }
        return false
    }
}
