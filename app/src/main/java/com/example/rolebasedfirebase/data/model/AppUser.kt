package com.example.rolebasedfirebase.data.model

data class AppUser(
    val uid: String = "",
    val email: String = "",
    val role: UserRole = UserRole.NORMAL
)

