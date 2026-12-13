package com.nexusai.navigation

object NexusRoutes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val PROJECTS = "projects"
    const val TOOLS = "tools"
    const val SETTINGS = "settings"

    const val FEATURE_ARGUMENT = "featureId"
    const val FEATURE_PATTERN = "feature/{$FEATURE_ARGUMENT}"

    fun feature(id: String): String = "feature/$id"
}
