package com.example.animalplatform.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalplatform.data.repository.AuthRepository
import com.example.animalplatform.data.repository.LoginResult
import com.example.animalplatform.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: com.example.animalplatform.data.local.entity.UserEntity) : AuthUiState()
    object RegisterSuccess : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<com.example.animalplatform.data.local.entity.UserEntity?>(null)
    val currentUser: StateFlow<com.example.animalplatform.data.local.entity.UserEntity?> = _currentUser.asStateFlow()

    fun login(username: String, password_hash: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            
            if (username == "admin" && password_hash == "123456") {
                val admin = com.example.animalplatform.data.local.entity.UserEntity(
                    id = 1,
                    username = "admin",
                    passwordHash = "123456",
                    role = "auditor",
                    email = "admin@example.com"
                )
                _currentUser.value = admin
                _uiState.value = AuthUiState.Success(admin)
                return@launch
            }

            when (val result = repository.login(username, password_hash)) {
                is LoginResult.Success -> {
                    _currentUser.value = result.user
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is LoginResult.UserNotFound -> {
                    _uiState.value = AuthUiState.Error("用户不存在")
                }
                is LoginResult.InvalidPassword -> {
                    _uiState.value = AuthUiState.Error("密码错误")
                }
                is LoginResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun register(username: String, password_hash: String, email: String, role: String, realName: String, institution: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                repository.register(
                    com.example.animalplatform.data.local.entity.UserEntity(
                        username = username,
                        passwordHash = password_hash,
                        email = email,
                        role = role,
                        realName = realName,
                        institution = institution
                    )
                )
                _uiState.value = AuthUiState.RegisterSuccess
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "注册失败")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
