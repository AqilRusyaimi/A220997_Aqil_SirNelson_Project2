package com.example.a220997_aqil_sirnelson_project2.ui.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a220997_aqil_sirnelson_project2.data.User
import com.example.a220997_aqil_sirnelson_project2.data.UsersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import com.example.a220997_aqil_sirnelson_project2.data.ReportsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class UserUiState(
    val userId: Int = 0,
    val username: String = "Guest",
    val reportCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModel(
    private val usersRepository: UsersRepository,
    private val reportsRepository: ReportsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState
                .map { it.userId }
                .distinctUntilChanged()
                .flatMapLatest { userId ->
                    reportsRepository.getReportCountByUserIdStream(userId)
                }.collect { count ->
                _uiState.update { it.copy(reportCount = count) }
            }
        }
    }

    fun setUsername(name: String) {
        _uiState.update { it.copy(username = name) }
    }

    /**
     * Resets the user state to default.
     */
    fun logout() {
        _uiState.update { UserUiState() }
    }

    /**
     * Authenticates a user.
     */
    fun login(username: String, password: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val user = usersRepository.getUserByUsername(username).first()
            if (user != null && user.password == password) {
                _uiState.update { it.copy(
                    userId = user.id,
                    username = user.username
                ) }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    /**
     * Registers a new user in the database.
     */
    fun registerUser(username: String, password: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            // Check if user already exists
            val existingUser = usersRepository.getUserByUsername(username).first()
            if (existingUser == null) {
                val newUser = User(username = username, password = password)
                val newUserId = usersRepository.insertUser(newUser).toInt()
                _uiState.update { it.copy(
                    userId = newUserId,
                    username = username
                ) }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    /**
     * Inserts a new user into the database.
     */
    fun saveUser(user: User) {
        viewModelScope.launch {
            usersRepository.insertUser(user)
        }
    }
}
