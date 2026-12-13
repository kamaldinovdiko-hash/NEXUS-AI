package com.nexusai.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.navigation.NexusRoutes
import com.nexusai.ui.theme.NexusPalette

private data class BottomNavigationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavigationItems = listOf(
    BottomNavigationItem(
        route = NexusRoutes.HOME,
        label = "Главная",
        icon = Icons.Outlined.Home
    ),
    BottomNavigationItem(
        route = NexusRoutes.HISTORY,
        label = "История",
        icon = Icons.Outlined.History
    ),
    BottomNavigationItem(
        route = NexusRoutes.PROJECTS,
        label = "Проекты",
        icon = Icons.Outlined.FolderOpen
    ),
    BottomNavigationItem(
        route = NexusRoutes.TOOLS,
        label = "Инструменты",
        icon = Icons.Outlined.Build
    ),
    BottomNavigationItem(
        route = NexusRoutes.SETTINGS,
        label = "Настройки",
        icon = Icons.Outlined.Settings
    )
)

@Composable
fun NexusBottomNavigation(
    selectedRoute: String,
    onItemSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = NexusPalette.BottomBar,
        contentColor = NexusPalette.TextPrimary,
        tonalElevation = 0.dp
    ) {
        bottomNavigationItems.forEach { item ->
            NavigationBarItem(
                selected = selectedRoute == item.route,
                onClick = { onItemSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NexusPalette.Cyan,
                    selectedTextColor = NexusPalette.Cyan,
                    indicatorColor = NexusPalette.Cyan.copy(alpha = 0.12f),
                    unselectedIconColor = NexusPalette.TextMuted,
                    unselectedTextColor = NexusPalette.TextMuted
                )
            )
        }
    }
}
