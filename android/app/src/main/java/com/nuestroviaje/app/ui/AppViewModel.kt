package com.nuestroviaje.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuestroviaje.app.data.MemoryRepository
import com.nuestroviaje.app.data.SessionStore
import com.nuestroviaje.app.data.model.LoginRequest
import com.nuestroviaje.app.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val username: String) : SessionState
}

data class LoginUiState(val isLoading: Boolean = false, val error: String? = null)

class AppViewModel(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val memoryRepository: MemoryRepository,
) : ViewModel() {

    private val loaded = MutableStateFlow(false)

    // Waits for load() so no request goes out before the saved token is in memory.
    val session: StateFlow<SessionState> = combine(sessionStore.session, loaded) { saved, isLoaded ->
        when {
            !isLoaded -> SessionState.Loading
            saved == null -> SessionState.LoggedOut
            else -> SessionState.LoggedIn(saved.username)
        }
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.load()
            loaded.value = true
        }
    }

    fun logIn(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _login.value = LoginUiState(error = "Escribe tu usuario y contraseña.")
            return
        }
        _login.value = LoginUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val tokens = api.login(LoginRequest(username.trim(), password))
                sessionStore.save(tokens.access, tokens.refresh, username.trim())
                _login.value = LoginUiState()
            } catch (e: HttpException) {
                val message = when (e.code()) {
                    401 -> "Usuario o contraseña incorrectos."
                    429 -> "Demasiados intentos. Espera un minuto."
                    else -> "El servidor respondió con un error (${e.code()})."
                }
                _login.update { LoginUiState(error = message) }
            } catch (e: IOException) {
                _login.update { LoginUiState(error = "No hay conexión con el servidor.") }
            }
        }
    }

    fun logOut() {
        viewModelScope.launch {
            memoryRepository.clearCache()
            sessionStore.clear()
        }
    }
}
