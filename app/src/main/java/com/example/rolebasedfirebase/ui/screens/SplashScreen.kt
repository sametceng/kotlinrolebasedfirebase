package com.example.rolebasedfirebase.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.rolebasedfirebase.auth.AuthState

@Composable
fun SplashScreen(
    authState: AuthState
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()

        Text(
            text = when (authState) {
                AuthState.Loading -> "Kullanıcı kontrol ediliyor..."
                is AuthState.Authenticated -> "Yönlendiriliyor..."
                AuthState.Unauthenticated -> "Login sayfasına gidiliyor..."
                is AuthState.Error -> authState.message
            }
        )
    }
}