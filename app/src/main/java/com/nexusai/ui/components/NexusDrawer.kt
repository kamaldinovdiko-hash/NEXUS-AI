package com.nexusai.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.navigation.nexusTabs
import com.nexusai.ui.theme.NexusPalette

@Composable
fun NexusDrawerContent(
    selectedRoute: String,
    onItemSelected: (String) -> Unit,
    onAboutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = NexusPalette.Surface,
        drawerContentColor = NexusPalette.TextPrimary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusLogoMark(modifier = Modifier.size(44.dp))

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = buildAnnotatedString {
                        append("NEXUS ")
                        withStyle(SpanStyle(color = NexusPalette.Violet)) {
                            append("AI")
                        }
                    },
                    color = NexusPalette.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Больше, чем просто ИИ",
                    color = NexusPalette.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        val itemColors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = NexusPalette.Violet.copy(alpha = 0.20f),
            unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
            selectedIconColor = NexusPalette.Primary,
            unselectedIconColor = NexusPalette.TextSecondary,
            selectedTextColor = NexusPalette.Primary,
            unselectedTextColor = NexusPalette.TextPrimary
        )

        nexusTabs.forEach { tab ->
            NavigationDrawerItem(
                label = { Text(text = tab.label) },
                selected = selectedRoute == tab.route,
                onClick = { onItemSelected(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null
                    )
                },
                colors = itemColors,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            color = NexusPalette.Outline
        )

        NavigationDrawerItem(
            label = { Text(text = "О приложении") },
            selected = false,
            onClick = onAboutClick,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null
                )
            },
            colors = itemColors,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}
