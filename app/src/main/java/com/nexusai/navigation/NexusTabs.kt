package com.nexusai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class NexusTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val nexusTabs = listOf(
    NexusTab(NexusRoutes.HOME, "Главная", Icons.Outlined.Home),
    NexusTab(NexusRoutes.HISTORY, "История", Icons.Outlined.History),
    NexusTab(NexusRoutes.PROJECTS, "Проекты", Icons.Outlined.FolderOpen),
    NexusTab(NexusRoutes.TOOLS, "Инструменты", Icons.Outlined.Build),
    NexusTab(NexusRoutes.SETTINGS, "Настройки", Icons.Outlined.Settings)
)
