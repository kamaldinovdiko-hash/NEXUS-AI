package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.data.FeatureModule
import com.nexusai.data.FeatureModules
import com.nexusai.ui.components.NexusLogoMark
import com.nexusai.ui.theme.NexusPalette

@Composable
fun ToolsScreen(
    onModuleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val modules = FeatureModules.all

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusLogoMark(modifier = Modifier.size(38.dp))

            Spacer(modifier = Modifier.width(11.dp))

            Column {
                Text(
                    text = "NEXUS AI",
                    color = NexusPalette.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )

                Text(
                    text = "TOOLS / DEMO",
                    color = NexusPalette.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "ИНСТРУМЕНТЫ",
            color = NexusPalette.Cyan,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Направления",
            style = MaterialTheme.typography.headlineMedium,
            color = NexusPalette.TextPrimary
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = "Выберите карточку, чтобы открыть экран-заглушку.",
            style = MaterialTheme.typography.bodyMedium,
            color = NexusPalette.TextSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        NotConnectedNotice()

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolModuleCard(
                    feature = modules[0],
                    modifier = Modifier.weight(1f),
                    onClick = { onModuleClick(modules[0].id) }
                )

                ToolModuleCard(
                    feature = modules[1],
                    modifier = Modifier.weight(1f),
                    onClick = { onModuleClick(modules[1].id) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolModuleCard(
                    feature = modules[2],
                    modifier = Modifier.weight(1f),
                    onClick = { onModuleClick(modules[2].id) }
                )

                ToolModuleCard(
                    feature = modules[3],
                    modifier = Modifier.weight(1f),
                    onClick = { onModuleClick(modules[3].id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun NotConnectedNotice() {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = NexusPalette.Warning.copy(alpha = 0.24f),
                shape = shape
            )
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(7.dp)
                .background(NexusPalette.Warning, CircleShape)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = "Функции не подключены",
                color = NexusPalette.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "ИИ и внешние сервисы не используются. Все разделы ниже — заглушки.",
                color = NexusPalette.TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ToolModuleCard(
    feature: FeatureModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .height(140.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = feature.accent.copy(alpha = 0.24f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(feature.accent.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = feature.accent,
                modifier = Modifier.size(18.dp)
            )
        }

        Column {
            Text(
                text = feature.title,
                color = NexusPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = feature.subtitle,
                color = NexusPalette.TextMuted,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(NexusPalette.Warning, CircleShape)
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = "НЕ ПОДКЛЮЧЕНО",
                color = NexusPalette.Warning,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.2.sp,
                maxLines = 1
            )
        }
    }
}
