package com.nexusai

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nexusai.navigation.NexusNavHost
import com.nexusai.navigation.NexusRoutes
import com.nexusai.ui.components.NexusBottomNavigation
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.NexusViewModel
import kotlinx.coroutines.launch

@Composable
fun NexusApp() {
    val navController = rememberNavController()
    val viewModel: NexusViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val selectedTab = when (currentRoute) {
        NexusRoutes.HOME -> NexusRoutes.HOME
        NexusRoutes.HISTORY -> NexusRoutes.HISTORY
        NexusRoutes.PROJECTS -> NexusRoutes.PROJECTS
        NexusRoutes.TOOLS -> NexusRoutes.TOOLS
        NexusRoutes.SETTINGS -> NexusRoutes.SETTINGS
        NexusRoutes.FEATURE_PATTERN -> {
            when (navController.previousBackStackEntry?.destination?.route) {
                NexusRoutes.HISTORY -> NexusRoutes.HISTORY
                NexusRoutes.PROJECTS -> NexusRoutes.PROJECTS
                NexusRoutes.TOOLS -> NexusRoutes.TOOLS
                NexusRoutes.SETTINGS -> NexusRoutes.SETTINGS
                else -> NexusRoutes.HOME
            }
        }
        else -> NexusRoutes.HOME
    }

    val showNotice: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NexusPalette.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            NexusBottomNavigation(
                selectedRoute = selectedTab,
                onItemSelected = { destination ->
                    navController.navigate(destination) {
                        popUpTo(NexusRoutes.HOME) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NexusNavHost(
            navController = navController,
            viewModel = viewModel,
            onNotice = showNotice,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
