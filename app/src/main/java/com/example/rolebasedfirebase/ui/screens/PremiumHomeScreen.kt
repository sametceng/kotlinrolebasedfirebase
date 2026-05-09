package com.example.rolebasedfirebase.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rolebasedfirebase.auth.AuthState

@Composable
fun PremiumHomeScreen(
    authState: AuthState,
    onRefreshTokenClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val state = authState as? AuthState.Authenticated

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Premium User Home",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Email: ${state?.user?.email.orEmpty()}")
        Text("Role: ${state?.user?.role}")

        Spacer(modifier = Modifier.height(16.dp))

        Text("Premium özellikler burada açılır.")
        Text("Örneğin: özel filtreler, limitsiz kullanım, AI araçları.")

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Token preview: ${state?.token?.take(25).orEmpty()}..."
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRefreshTokenClick
        ) {
            Text("Refresh Token")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSignOutClick
        ) {
            Text("Sign Out")
        }
    }
}