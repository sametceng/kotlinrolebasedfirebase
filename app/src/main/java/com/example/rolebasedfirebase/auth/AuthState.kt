package com.example.rolebasedfirebase.auth

import com.example.rolebasedfirebase.data.model.AppUser

sealed interface AuthState{
    data object Loading: AuthState
    data object Unauthenticated: AuthState

    data class Authenticated(
        val user : AppUser,
        val token : String
    ): AuthState
    data class Error(
        val message: String,
    ): AuthState
}