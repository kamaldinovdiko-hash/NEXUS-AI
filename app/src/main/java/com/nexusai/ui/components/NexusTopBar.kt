package com.nexusai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.theme.NexusPalette

@Composable
fun NexusTopBar(
    subtitle: String,
    onMenuClick: () -> Unit,
    onCrownClick: () -> Unit,
    onNotice: (String) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NexusPalette.Background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderIconButton(
            icon = Icons.Outlined.Menu,
            description = "Меню",
            onClick = onMenuClick
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    append("NEXUS ")
                    withStyle(SpanStyle(color = NexusPalette.Violet)) {
                        append("AI")
                    }
                },
                color = NexusPalette.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Text(
                text = subtitle,
                color = NexusPalette.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        HeaderIconButton(
            icon = Icons.Outlined.Star,
            description = "Premium",
            accent = true,
            onClick = onCrownClick
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box {
            HeaderIconButton(
                icon = Icons.Outlined.MoreVert,
                description = "Ещё",
                onClick = { menuExpanded = true }
            )

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(NexusPalette.SurfaceRaised)
            ) {
                MenuEntry(
                    icon = Icons.Outlined.Share,
                    text = "Поделиться приложением"
                ) {
                    menuExpanded = false
                    onNotice("Поделиться пока нельзя: приложение ещё не опубликовано.")
                }

                MenuEntry(
                    icon = Icons.Outlined.Feedback,
                    text = "Отправить отзыв"
                ) {
                    menuExpanded = false
                    onNotice("Отправка отзывов пока не подключена.")
                }

                MenuEntry(
                    icon = Icons.Outlined.Info,
                    text = "Справка"
                ) {
                    menuExpanded = false
                    onNotice("Справка пока не добавлена.")
                }

                MenuEntry(
                    icon = Icons.Outlined.Refresh,
                    text = "Сбросить настройки"
                ) {
                    menuExpanded = false
                    onNotice("Сбрасывать пока нечего: настроек ещё нет.")
                }
            }
        }
    }
}

@Composable
private fun MenuEntry(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                color = NexusPalette.TextPrimary,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NexusPalette.Primary
            )
        },
        onClick = onClick
    )
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    accent: Boolean = false
) {
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = if (accent) {
                    NexusPalette.Violet.copy(alpha = 0.7f)
                } else {
                    NexusPalette.Outline
                },
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (accent) NexusPalette.Primary else NexusPalette.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}
