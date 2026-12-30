package com.chapuza.chapuzappandroid.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chapuza.chapuzappandroid.features.auth.presentation.SessionViewModel

@Composable
fun MainScreen(sessionViewModel: SessionViewModel = hiltViewModel()) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    if (isLoggedIn == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val navController = rememberNavController()
        val startDestination = remember {
            if (isLoggedIn == true) Routes.HomeRoute else Routes.LoginRoute
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val showBottomBar = bottomNavItems.any { item ->
            currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
        }

        LaunchedEffect(isLoggedIn) {
            val current = navController.currentDestination
            val inAuth = current?.hasRoute(Routes.LoginRoute::class) == true ||
                    current?.hasRoute(Routes.RegisterRoute::class) == true
            if (isLoggedIn == false && !inAuth) {
                navController.navigate(Routes.LoginRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomBar(navController)
                }
            },
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        }
    }
}