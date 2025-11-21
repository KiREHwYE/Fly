package com.example.flyfrontend.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flyfrontend.network.model.user.LoginRequest
import com.example.flyfrontend.network.model.user.UserDto
import com.example.flyfrontend.network.model.user.UserRegistrationRequest
import com.example.flyfrontend.repository.UserRepository
import com.example.flyfrontend.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: UserRepository
) : ViewModel() {


    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()


    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _user = MutableStateFlow<UserDto?>(null)
    val user: StateFlow<UserDto?> = _user.asStateFlow()

    // Observe token presence reactively (through repository)
    val hasToken: StateFlow<Boolean?> = repo.hasTokenFlow
        .map<Boolean, Boolean?> { it }    // convert Boolean -> Boolean?
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    suspend fun waitForToken(): Boolean = repo.waitForToken()

    suspend fun checkToken(): Boolean = repo.hasValidToken()

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.register(UserRegistrationRequest(username, email, password))) {
                is ApiResult.Success -> _message.value = "Registered"
                is ApiResult.Error -> _message.value = res.message ?: "Unknown error"
            }
            _loading.value = false
        }
    }


    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.login(LoginRequest(username, password))) {
                is ApiResult.Success -> _message.value = "Logged in"
                is ApiResult.Error -> _message.value = res.message ?: "Login failed"
            }
            _loading.value = false
        }
    }


    fun logout() {
        viewModelScope.launch {
            _message.value = null
            repo.logout()
        }
    }


    fun loadProfile() {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.getProfile()) {
                is ApiResult.Success -> _user.value = res.data
                is ApiResult.Error -> _message.value = res.message ?: "Failed to load profile"
            }
            _loading.value = false
        }
    }
}