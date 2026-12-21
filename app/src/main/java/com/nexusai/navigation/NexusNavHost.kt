package com.nexusai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nexusai.data.FeatureModules
import com.nexusai.ui.screens.ChatScreen
import com.nexusai.ui.screens.HistoryScreen
import com.nexusai.ui.screens.HomeScreen
import com.nexusai.ui.screens.PlaceholderScreen
import com.nexusai.ui.screens.ProjectsScreen
import com.nexusai.ui.screens.SettingsScreen
import com.nexusai.ui.screens.ToolsScreen
import com.nexusai.viewmodel.NexusViewModel

@Composable
fun NexusNavHost(
    navController: NavHostController,
    viewModel: NexusViewModel,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NexusRoutes.HOME,
        modifier = modifier
    ) {
        composable(NexusRoutes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onFeatureClick = { moduleId ->
                    navController.navigateToModule(moduleId)
                },
                onOpenHistory = {
                    navController.navigateToTab(NexusRoutes.HISTORY)
                },
                onOpenChat = {
                    navController.navigate(NexusRoutes.CHAT) {
                        launchSingleTop = true
                    }
                },
                onNotice = onNotice
            )
        }

        composable(NexusRoutes.CHAT) {
            ChatScreen(viewModel = viewModel, onNotice = onNotice)
        }

        composable(NexusRoutes.HISTORY) {
            HistoryScreen(onNotice = onNotice)
        }

        composable(NexusRoutes.PROJECTS) {
            ProjectsScreen(onNotice = onNotice)
        }

        composable(NexusRoutes.TOOLS) {
            ToolsScreen(onNotice = onNotice)
        }

        composable(NexusRoutes.SETTINGS) {
            SettingsScreen(viewModel = viewModel, onNotice = onNotice)
        }

        composable(
            route = NexusRoutes.FEATURE_PATTERN,
            arguments = listOf(
                navArgument(NexusRoutes.FEATURE_ARGUMENT) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val featureId = backStackEntry.arguments
                ?.getString(NexusRoutes.FEATURE_ARGUMENT)
                .orEmpty()
            val feature = FeatureModules.byId(featureId)

            if (feature != null) {
                PlaceholderScreen(
                    title = feature.title,
                    eyebrow = "MODULE / ${feature.id.uppercase()}",
                    description = feature.description,
                    icon = feature.icon,
                    accent = feature.accent,
                    onBack = { navController.popBackStack() }
                )
            } else {
                PlaceholderScreen(
                    title = "Раздел недоступен",
                    eyebrow = "MODULE / NOT FOUND",
                    description = "Для этого раздела нет подключённой реализации.",
                    icon = Icons.Outlined.FolderOpen,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.navigateToModule(moduleId: String) {
    if (moduleId == "projects") {
        navigateToTab(NexusRoutes.PROJECTS)
    } else {
        navigate(NexusRoutes.feature(moduleId)) {
            launchSingleTop = true
        }
    }
}
