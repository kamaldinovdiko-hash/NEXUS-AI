package com.nexusai.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
            val isSelected = selectedRoute == tab.route
            NavigationBarItem(
                modifier = Modifier.drawBehind {
                    if (isSelected) {
                        val lineWidth = size.width * 0.5f
                        drawRoundRect(
                            color = NexusPalette.Primary,
                            topLeft = Offset((size.width - lineWidth) / 2f, 0f),
                            size = Size(lineWidth, 2.5.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx())
                        )
                    }
                },
                selected = isSelected,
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
