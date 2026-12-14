package com.nexusai

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nexusai.navigation.NexusNavHost
import com.nexusai.navigation.NexusRoutes
import com.nexusai.navigation.navigateToTab
import com.nexusai.ui.components.NexusBottomNavigation
import com.nexusai.ui.components.NexusDrawerContent
import com.nexusai.ui.components.NexusTopBar
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.NexusViewModel
import kotlinx.coroutines.launch

private fun subtitleFor(route: String): String = when (route) {
    NexusRoutes.HISTORY -> "История диалогов"
    NexusRoutes.PROJECTS -> "Ваши проекты"
    NexusRoutes.TOOLS -> "Инструменты и функции"
    NexusRoutes.SETTINGS -> "Настройки приложения"
    else -> "Больше, чем просто ИИ"
}

@Composable
fun NexusApp() {
    val navController = rememberNavController()
    val viewModel: NexusViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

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

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NexusDrawerContent(
                selectedRoute = selectedTab,
                onItemSelected = { route ->
                    coroutineScope.launch { drawerState.close() }
                    navController.navigateToTab(route)
                },
                onAboutClick = {
                    coroutineScope.launch { drawerState.close() }
                    showNotice("NEXUS AI 1.0.0 — демо-версия интерфейса. ИИ не подключён.")
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NexusPalette.Background,
            topBar = {
                NexusTopBar(
                    subtitle = subtitleFor(selectedTab),
                    onMenuClick = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onCrownClick = {
                        showNotice("Подписок пока нет: ИИ и аккаунты не подключены.")
                    },
                    onNotice = showNotice
                )
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(
                        bottom = if (selectedTab == NexusRoutes.HOME) 132.dp else 0.dp
                    )
                )
            },
            bottomBar = {
                NexusBottomNavigation(
                    selectedRoute = selectedTab,
                    onItemSelected = { route ->
                        navController.navigateToTab(route)
                    }
                )
            }
        ) { innerPadding ->
            NexusNavHost(
                navController = navController,
                viewModel = viewModel,
                onNotice = showNotice,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            )
        }
    }
}
