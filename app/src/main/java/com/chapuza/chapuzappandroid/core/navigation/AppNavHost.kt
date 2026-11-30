package com.chapuza.chapuzappandroid.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.chapuza.chapuzappandroid.features.appointments.presentation.AppointmentsRouteScreen
import com.chapuza.chapuzappandroid.features.auth.presentation.LoginScreen
import com.chapuza.chapuzappandroid.features.auth.presentation.RegisterScreen
import com.chapuza.chapuzappandroid.features.favorites.presentation.FavoritesScreen
import com.chapuza.chapuzappandroid.features.home.presentation.HomeScreen
import com.chapuza.chapuzappandroid.features.messages.presentation.MessagesScreen
import com.chapuza.chapuzappandroid.features.profile.presentation.ProfileScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LoginRoute,
        modifier = modifier,
    ) {
        composable<Routes.HomeRoute> { HomeScreen() }
        composable<Routes.AppointmentsRoute> {
            AppointmentsRouteScreen(
                onFavoritesClick = { navController.navigate(Routes.FavoritesRoute) },
            )
        }
        composable<Routes.MessagesRoute> { MessagesScreen() }
        composable<Routes.ProfileRoute> {
            ProfileScreen(
                onFavoritesClick = { navController.navigate(Routes.FavoritesRoute) },
            )
        }
        composable<Routes.FavoritesRoute> {
            FavoritesScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
        composable<Routes.LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HomeRoute) {
                        popUpTo(Routes.LoginRoute) { inclusive = true }
                    }
                },
                onRegisterClick = {},
            )
        }
        composable<Routes.LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HomeRoute) {
                        popUpTo(Routes.LoginRoute) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Routes.RegisterRoute) },
            )
        }
        composable<Routes.RegisterRoute> {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.HomeRoute) {
                        popUpTo(Routes.LoginRoute) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() },
            )
        }
    }
}
