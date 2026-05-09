package com.example.rolebasedfirebase.auth

import android.R.id.message
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rolebasedfirebase.data.model.AppUser
import com.example.rolebasedfirebase.data.model.UserRole
import com.example.rolebasedfirebase.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository : AuthRepository = AuthRepository()
): ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkCurrentUser()
    }

    fun checkCurrentUser() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = repository.getCurrentUserWithToken()
                _authState.value = if(result == null){
                    AuthState.Unauthenticated
                }else {
                    val user = result.first
                    val token = result.second
                    AuthState.Authenticated(
                        user = user,
                        token = token
                    )
                }
            }catch (e: Exception){
                _authState.value = AuthState.Error(
                    message = e.message ?: "Kullanıcı kontrol edilirken hata oluştu."
                )
            }
        }
    }
    fun login(
        email: String,
        password: String
    ){
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = repository.login(email,password)
                _authState.value = AuthState.Authenticated(
                    user = result.first,
                    token = result.second
                )
            }catch (e: Exception){
                _authState.value = AuthState.Error(
                    message = e.message ?: "Login sırasında hata oluştu."
                )
            }


        }
    }
    fun register(
        email: String,
        password: String,
        role: UserRole = UserRole.NORMAL
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val result = repository.register(
                    email = email,
                    password = password,
                    role = role
                )

                _authState.value = AuthState.Authenticated(
                    user = result.first,
                    token = result.second
                )
            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    message = e.message ?: "Register sırasında hata oluştu."
                )
            }
        }
    }
    fun refreshToken() {
        viewModelScope.launch {
            val currentState = _authState.value

            if (currentState !is AuthState.Authenticated) return@launch

            try {
                val newToken = repository.getFreshToken()

                _authState.value = currentState.copy(
                    token = newToken
                )
            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    message = e.message ?: "Token yenilenirken hata oluştu."
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                repository.signOut()
                _authState.value = AuthState.Unauthenticated

            }catch (e: Exception) {
                _authState.value = AuthState.Error(
                    message = e.message ?: "Çıkış yapılırken hata oluştu."
                )
            }

        }
    }

}

