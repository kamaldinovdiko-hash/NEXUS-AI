package com.nexusai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nexusai.data.FeatureModules
import com.nexusai.ui.screens.HomeScreen
import com.nexusai.ui.screens.PlaceholderScreen
import com.nexusai.ui.screens.ToolsScreen
import com.nexusai.ui.theme.NexusPalette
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
                onNotice = onNotice
            )
        }

        composable(NexusRoutes.HISTORY) {
            PlaceholderScreen(
                title = "История",
                eyebrow = "WORKSPACE / HISTORY",
                description = "История появится после подключения функций ассистента. Сейчас сообщения не отправляются и не сохраняются.",
                icon = Icons.Outlined.History
            )
        }

        composable(NexusRoutes.PROJECTS) {
            val projects = FeatureModules.byId("projects")

            PlaceholderScreen(
                title = projects?.title ?: "Projects",
                eyebrow = "WORKSPACE / PROJECTS",
                description = projects?.description
                    ?: "Рабочее пространство проектов пока не подключено.",
                icon = projects?.icon ?: Icons.Outlined.FolderOpen,
                accent = projects?.accent ?: NexusPalette.Cyan
            )
        }

        composable(NexusRoutes.TOOLS) {
            ToolsScreen(
                onModuleClick = { moduleId ->
                    navController.navigateToModule(moduleId)
                }
            )
        }

        composable(NexusRoutes.SETTINGS) {
            PlaceholderScreen(
                title = "Настройки",
                eyebrow = "SYSTEM / SETTINGS",
                description = "Настройки подключения пока недоступны. В этом прототипе модель ИИ, интернет и агент не настроены.",
                icon = Icons.Outlined.Settings
            )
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
        navigate(NexusRoutes.PROJECTS) {
            popUpTo(NexusRoutes.HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    } else {
        navigate(NexusRoutes.feature(moduleId)) {
            launchSingleTop = true
        }
    }
}
