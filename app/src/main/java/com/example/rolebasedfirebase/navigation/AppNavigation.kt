package com.example.rolebasedfirebase.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.rolebasedfirebase.auth.AuthState
import com.example.rolebasedfirebase.auth.AuthViewModel
import com.example.rolebasedfirebase.data.model.UserRole
import com.example.rolebasedfirebase.ui.screens.AdminHomeScreen
import com.example.rolebasedfirebase.ui.screens.LoginScreen
import com.example.rolebasedfirebase.ui.screens.NormalHomeScreen
import com.example.rolebasedfirebase.ui.screens.PremiumHomeScreen
import com.example.rolebasedfirebase.ui.screens.RegisterScreen
import com.example.rolebasedfirebase.ui.screens.SplashScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Authenticated -> {
                val destination = when (state.user.role) {
                    UserRole.NORMAL -> Routes.NORMAL_HOME
                    UserRole.PREMIUM -> Routes.PREMIUM_HOME
                    UserRole.ADMIN -> Routes.ADMIN_HOME
                }

                navController.navigate(destination) {
                    popUpTo(Routes.SPLASH) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            AuthState.Unauthenticated -> {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            AuthState.Loading -> Unit

            is AuthState.Error -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(authState = authState)
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                authState = authState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onGoToRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authState = authState,
                onRegisterClick = { email, password, role ->
                    authViewModel.register(
                        email = email,
                        password = password,
                        role = role
                    )
                },
                onGoToLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.NORMAL_HOME) {
            NormalHomeScreen(
                authState = authState,
                onRefreshTokenClick = {
                    authViewModel.refreshToken()
                },
                onSignOutClick = {
                    authViewModel.signOut()
                }
            )
        }

        composable(Routes.PREMIUM_HOME) {
            PremiumHomeScreen(
                authState = authState,
                onRefreshTokenClick = {
                    authViewModel.refreshToken()
                },
                onSignOutClick = {
                    authViewModel.signOut()
                }
            )
        }

        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                authState = authState,
                onRefreshTokenClick = {
                    authViewModel.refreshToken()
                },
                onSignOutClick = {
                    authViewModel.signOut()
                }
            )
        }
    }
}