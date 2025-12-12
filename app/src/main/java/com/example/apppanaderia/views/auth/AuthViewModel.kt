package com.example.apppanaderia.views.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para manejar autenticación en memoria
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    /**
     * Iniciar sesión con Firebase
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            val result = authRepository.login(email, password)
            _authState.value = if (result.isSuccess) {
                val (userId, role, name) = result.getOrNull()!!
                AuthState.Success(userId, role, name)
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }
    
    /**
     * Registrar nuevo usuario con Firebase
     */
    fun register(email: String, password: String, name: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            val result = authRepository.register(email, password, name, role)
            _authState.value = if (result.isSuccess) {
                // Después de registrar, hacer login automático
                login(email, password)
                AuthState.Idle // Temporal, el login actualizará el estado
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Error al registrar")
            }
        }
    }
    
    /**
     * Cerrar sesión
     */
    fun logout() {
        authRepository.logout()
        _authState.value = AuthState.Idle
    }
    
    /**
     * Resetear estado
     */
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

/**
 * Estados de autenticación
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: String, val role: String, val name: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
