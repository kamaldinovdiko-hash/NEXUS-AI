package com.nexusai.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.navigation.nexusTabs
import com.nexusai.ui.theme.NexusPalette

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
        nexusTabs.forEach { tab ->
            NavigationBarItem(
                selected = selectedRoute == tab.route,
                onClick = { onItemSelected(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NexusPalette.Primary,
                    selectedTextColor = NexusPalette.Primary,
                    indicatorColor = NexusPalette.Violet.copy(alpha = 0.20f),
                    unselectedIconColor = NexusPalette.TextMuted,
                    unselectedTextColor = NexusPalette.TextMuted
                )
            )
        }
    }
}
