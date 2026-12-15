package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.components.NexusListCard
import com.nexusai.ui.theme.NexusPalette

private data class ToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val toolItems = listOf(
    ToolItem("ИИ-агенты", "Автономные помощники", Icons.Outlined.SmartToy),
    ToolItem("Программирование", "Генерация и помощь с кодом", Icons.Outlined.Code),
    ToolItem("Генерация контента", "Текст, изображения и другое", Icons.Outlined.AutoAwesome),
    ToolItem("Анализ файлов", "Анализ документов и кода", Icons.Outlined.Description),
    ToolItem("Переводчик", "Многоязычный перевод", Icons.Outlined.Translate),
    ToolItem("Голосовой помощник", "Голосовой режим", Icons.Outlined.Mic)
)

@Composable
fun ToolsScreen(
    onNotice: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NotConnectedNotice()

        toolItems.forEach { tool ->
            NexusListCard(
                icon = tool.icon,
                title = tool.title,
                subtitle = tool.subtitle,
                onClick = {
                    onNotice("«${tool.title}» пока не подключён.")
                }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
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
                color = NexusPalette.Warning.copy(alpha = 0.30f),
                shape = shape
            )
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(8.dp)
                .background(NexusPalette.Warning, CircleShape)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = "Функции не подключены",
                color = NexusPalette.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "ИИ и внешние сервисы не используются. Все инструменты ниже пока заглушки.",
                color = NexusPalette.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 17.sp
            )
        }
    }
}
