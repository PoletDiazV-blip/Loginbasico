package com.polet.loginbasico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Data class para el estado del login
data class LoginState(
    val username: String = "",
    val password: String = "",
    val isLoginEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false
)

// Data class para los resultados del login
sealed class LoginResult {
    object Success : LoginResult()
    data class Error(val message: String) : LoginResult()
}

class LoginViewModels : ViewModel() {

    // Estado del login
    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    // Credenciales válidas
    private val validUsername = "admin"
    private val validPassword = "123"

    // Actualizar username
    fun onUsernameChange(newUsername: String) {
        _loginState.value = _loginState.value.copy(
            username = newUsername,
            errorMessage = null
        )
        updateLoginButtonState()
    }

    // Actualizar password
    fun onPasswordChange(newPassword: String) {
        _loginState.value = _loginState.value.copy(
            password = newPassword,
            errorMessage = null
        )
        updateLoginButtonState()
    }

    // Actualizar estado del botón de login
    private fun updateLoginButtonState() {
        _loginState.value = _loginState.value.copy(
            isLoginEnabled = _loginState.value.username.isNotBlank() &&
                    _loginState.value.password.isNotBlank()
        )
    }

    // Función para iniciar sesión
    fun login() {
        viewModelScope.launch {
            // Mostrar loading
            _loginState.value = _loginState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            // Simular una pequeña demora de red
            delay(1000)

            // Validar credenciales
            val result = validateCredentials(
                _loginState.value.username,
                _loginState.value.password
            )

            when (result) {
                is LoginResult.Success -> {
                    _loginState.value = _loginState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        errorMessage = null
                    )
                }
                is LoginResult.Error -> {
                    _loginState.value = _loginState.value.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    // Validar credenciales
    private fun validateCredentials(username: String, password: String): LoginResult {
        return when {
            username.isBlank() || password.isBlank() -> {
                LoginResult.Error("Usuario y contraseña son requeridos")
            }
            username == validUsername && password == validPassword -> {
                LoginResult.Success
            }
            else -> {
                LoginResult.Error("Usuario o contraseña incorrectos")
            }
        }
    }

    // Función para cerrar sesión
    fun logout() {
        _loginState.value = LoginState()
    }

    // Limpiar errores manualmente
    fun clearError() {
        _loginState.value = _loginState.value.copy(
            errorMessage = null
        )
    }

    // Función para resetear el estado completo
    fun resetState() {
        _loginState.value = LoginState()
    }
}