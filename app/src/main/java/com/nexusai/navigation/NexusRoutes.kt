package com.nexusai.navigation

import androidx.navigation.NavHostController

object NexusRoutes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val PROJECTS = "projects"
    const val TOOLS = "tools"
    const val SETTINGS = "settings"
    const val CHAT = "chat"

    const val FEATURE_ARGUMENT = "featureId"
    const val FEATURE_PATTERN = "feature/{$FEATURE_ARGUMENT}"

    fun feature(id: String): String = "feature/$id"
}

fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(NexusRoutes.HOME) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
