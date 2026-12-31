package com.chapuza.chapuzappandroid.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.chapuza.chapuzappandroid.features.appointments.presentation.AppointmentsScreen
import com.chapuza.chapuzappandroid.features.auth.presentation.LoginScreen
import com.chapuza.chapuzappandroid.features.auth.presentation.RegisterScreen
import com.chapuza.chapuzappandroid.features.booking.presentation.BookingScreen
import com.chapuza.chapuzappandroid.features.chat.presentation.ChatScreen
import com.chapuza.chapuzappandroid.features.favorites.presentation.FavoritesScreen
import com.chapuza.chapuzappandroid.features.home.presentation.HomeScreen
import com.chapuza.chapuzappandroid.features.messages.presentation.MessagesScreen
import com.chapuza.chapuzappandroid.features.professional_detail.presentation.ProfessionalDetailScreen
import com.chapuza.chapuzappandroid.features.profile.presentation.ProfileScreen
import com.chapuza.chapuzappandroid.features.search.presentation.SearchScreen
import com.chapuza.chapuzappandroid.features.settings.presentation.SettingsScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Routes,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LoginRoute,
        modifier = modifier,
    ) {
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
        composable<Routes.HomeRoute> {
            HomeScreen(
                onProfessionalClick = { professionalId ->
                    navController.navigate(Routes.ProfessionalDetailRoute(professionalId))
                },
                onSearchClick = {
                    navController.navigate(Routes.SearchRoute)
                },
            )
        }
        composable<Routes.SearchRoute> {
            SearchScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onProfessionalClick = { professionalId ->
                    navController.navigate(Routes.ProfessionalDetailRoute(professionalId))
                },
            )
        }
        composable<Routes.ProfessionalDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<Routes.ProfessionalDetailRoute>()
            ProfessionalDetailScreen(
                professionalId = route.professionalId,
                onBack = {
                    navController.popBackStack()
                },
                onBookClick = { professionalId ->
                    navController.navigate(Routes.BookingRoute(professionalId))
                },
            )
        }

        composable<Routes.ProfileRoute> {
            ProfileScreen(
                onSettingsClick = { navController.navigate(Routes.SettingsRoute) },
                onFavoritesClick = { navController.navigate(Routes.FavoritesRoute) },
            )
        }
        composable<Routes.SettingsRoute> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable<Routes.BookingRoute> {
            BookingScreen(
                onBack = { navController.popBackStack() },
                onViewAppointments = {
                    navController.navigate(Routes.AppointmentsRoute) {
                        popUpTo(Routes.HomeRoute)
                    }
                },
            )
        }
        composable<Routes.AppointmentsRoute> {
            AppointmentsScreen (
                onAppointmentClick = {},
                onSearchClick = {
                    navController.navigate(Routes.SearchRoute)
                },
            )
        }
        composable<Routes.MessagesRoute> {
            MessagesScreen(
                onConversationClick = { conversacion ->
                    navController.navigate(
                        Routes.ChatRoute(
                            idConversacion = conversacion.idConversacion,
                            interlocutorId = conversacion.interlocutorId,
                            nombre = conversacion.nombre,
                        )
                    )
                },
                onSearchProfessionals = { navController.navigate(Routes.SearchRoute) },

            )
        }
        composable<Routes.ChatRoute> {
            ChatScreen(onBack = { navController.popBackStack() })
        }
    }
}
