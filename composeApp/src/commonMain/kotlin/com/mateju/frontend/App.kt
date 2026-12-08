package com.mateju.frontend

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.mateju.frontend.data.AuthRepository
import com.mateju.frontend.data.LoginResponse
import com.mateju.frontend.data.UserRole
import com.mateju.frontend.data.backendBaseUrl
import com.mateju.frontend.data.createHttpClient
import com.mateju.frontend.ui.AdminDashboard
import com.mateju.frontend.ui.LoginPresenter
import com.mateju.frontend.ui.LoginScreen
import com.mateju.frontend.ui.ProfessorDashboard
import com.mateju.frontend.ui.StudentDashboard

@Composable
fun MatejuApp() {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<LoginResponse?>(null) }
    val presenter = remember {
        LoginPresenter(
            repository = AuthRepository(createHttpClient(), backendBaseUrl()),
            scope = scope,
            onAuthenticated = { session = it },
        )
    }

    MaterialTheme {
        when (val activeSession = session) {
            null -> LoginScreen(
                state = presenter.state,
                onUsernameChange = presenter::updateUsername,
                onPasswordChange = presenter::updatePassword,
                onLogin = presenter::login,
                onRegister = presenter::register,
                onToggleRegistration = presenter::toggleRegistration,
                onDisplayNameChange = presenter::updateDisplayName,
            )
            else -> when (activeSession.role) {
                UserRole.STUDENT -> StudentDashboard(activeSession) { session = null }
                UserRole.PROFESSOR -> ProfessorDashboard(activeSession) { session = null }
                UserRole.ADMIN -> AdminDashboard(activeSession) { session = null }
            }
        }
    }
}
