package com.code.book.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.book.data.model.User
import com.code.book.data.repository.UserRepository
import com.code.book.data.repository.UserStatistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID
import javax.inject.Inject

data class UserUiState(
    val users: List<User> = emptyList(),
    val adminUsers: List<User> = emptyList(),
    val regularUsers: List<User> = emptyList(),
    val currentUser: User? = null,
    val showAdminOnly: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statistics: UserStatistics? = null
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()
    
    private val _showAdminOnly = MutableStateFlow(false)
    
    init {
        loadUsers()
        loadStatistics()
    }
    
    private fun loadUsers() {
        viewModelScope.launch {
            _showAdminOnly.flatMapLatest { showAdminOnly ->
                if (showAdminOnly) {
                    userRepository.getAdminUsers()
                } else {
                    userRepository.getAllUsers()
                }
            }.catch { exception ->
                _uiState.update { it.copy(errorMessage = exception.message) }
            }.collect { users ->
                _uiState.update { it.copy(users = users, isLoading = false) }
            }
        }
        
        // 同时加载管理员和普通用户列表
        viewModelScope.launch {
            userRepository.getAdminUsers()
                .catch { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message) }
                }
                .collect { adminUsers ->
                    _uiState.update { it.copy(adminUsers = adminUsers) }
                }
        }
        
        viewModelScope.launch {
            userRepository.getRegularUsers()
                .catch { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message) }
                }
                .collect { regularUsers ->
                    _uiState.update { it.copy(regularUsers = regularUsers) }
                }
        }
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val statistics = userRepository.getUserStatistics()
                _uiState.update { it.copy(statistics = statistics) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun toggleAdminFilter() {
        val newValue = !_showAdminOnly.value
        _showAdminOnly.value = newValue
        _uiState.update { it.copy(showAdminOnly = newValue) }
    }
    
    fun setCurrentUser(user: User) {
        _uiState.update { it.copy(currentUser = user) }
    }
    
    fun createUser(
        name: String,
        email: String,
        phoneNumber: String? = null,
        isAdmin: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                // 检查邮箱是否已存在
                val existingUser = userRepository.getUserByEmail(email)
                if (existingUser != null) {
                    _uiState.update { it.copy(errorMessage = "该邮箱已被注册") }
                    return@launch
                }
                
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val user = User(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    email = email,
                    phoneNumber = phoneNumber,
                    isAdmin = isAdmin,
                    createdAt = now,
                    updatedAt = now
                )
                
                userRepository.insertUser(user)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun updateUser(user: User) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val updatedUser = user.copy(updatedAt = now)
                
                userRepository.updateUser(updatedUser)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun deleteUser(user: User) {
        viewModelScope.launch {
            try {
                userRepository.deleteUser(user)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun promoteToAdmin(user: User) {
        viewModelScope.launch {
            try {
                val updatedUser = user.copy(
                    isAdmin = true,
                    updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                )
                userRepository.updateUser(updatedUser)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun demoteFromAdmin(user: User) {
        viewModelScope.launch {
            try {
                val updatedUser = user.copy(
                    isAdmin = false,
                    updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                )
                userRepository.updateUser(updatedUser)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    suspend fun getUserById(userId: String): User? {
        return try {
            userRepository.getUserById(userId)
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = e.message) }
            null
        }
    }
    
    suspend fun getUserByEmail(email: String): User? {
        return try {
            userRepository.getUserByEmail(email)
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = e.message) }
            null
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
