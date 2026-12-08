package com.mateju.frontend.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mateju.frontend.data.AuthRepository
import com.mateju.frontend.data.LoginResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registering: Boolean = false,
    val displayName: String = "",
    val message: String? = null,
)

class LoginPresenter(
    private val repository: AuthRepository,
    private val scope: CoroutineScope,
    private val onAuthenticated: (LoginResponse) -> Unit,
) {
    var state by mutableStateOf(LoginUiState())
        private set

    fun updateUsername(value: String) {
        state = state.copy(username = value, errorMessage = null)
    }

    fun updatePassword(value: String) {
        state = state.copy(password = value, errorMessage = null)
    }

    fun updateDisplayName(value: String) { state = state.copy(displayName = value, errorMessage = null) }
    fun toggleRegistration() { state = state.copy(registering = !state.registering, errorMessage = null, message = null, password = "") }
    fun register() {
        if (state.isLoading) return
        if (state.displayName.trim().length !in 2..80 || !state.username.trim().lowercase().matches(Regex("[a-z0-9._-]{3,32}")) || state.password.length !in 8..72) {
            state = state.copy(errorMessage = "Ingresa tu nombre, un usuario válido y una contraseña de al menos 8 caracteres."); return
        }
        state = state.copy(isLoading = true, errorMessage = null)
        scope.launch {
            repository.register(state.username, state.password, state.displayName)
                .onSuccess { state = state.copy(isLoading = false, registering = false, password = "", message = "¡Cuenta creada! Inicia sesión.") }
                .onFailure { state = state.copy(isLoading = false, errorMessage = it.message ?: "No fue posible crear la cuenta.") }
        }
    }

    fun login() {
        if (state.username.isBlank() || state.password.isBlank()) {
            state = state.copy(errorMessage = "Escribe tu usuario y contraseña.")
            return
        }
        if (state.isLoading) return

        state = state.copy(isLoading = true, errorMessage = null)
        scope.launch {
            repository.login(state.username, state.password)
                .onSuccess { session ->
                    state = state.copy(isLoading = false)
                    onAuthenticated(session)
                }
                .onFailure { error ->
                    state = state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "No fue posible conectar con Mateju.",
                    )
                }
        }
    }
}
