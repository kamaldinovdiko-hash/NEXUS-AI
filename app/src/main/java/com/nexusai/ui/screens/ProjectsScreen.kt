package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.components.NexusChips
import com.nexusai.ui.components.NexusEmptyState
import com.nexusai.ui.components.NexusListCard
import com.nexusai.ui.components.NexusSectionTitle
import com.nexusai.ui.theme.NexusPalette

@Composable
fun ProjectsScreen(
    onNotice: (String) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 16.dp)
    ) {
        NexusChips(
            options = listOf("Все", "Minecraft", "Приложения", "Другие"),
            selectedIndex = selectedFilter,
            onSelect = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        NexusListCard(
            icon = Icons.Outlined.Add,
            title = "Создать новый проект",
            subtitle = "Приложение, мод или скрипт",
            onClick = { onNotice("Создание проектов пока не подключено.") },
            modifier = Modifier.padding(horizontal = 16.dp),
            accent = NexusPalette.Violet,
            badge = "НЕ ПОДКЛЮЧЕНО"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            NexusSectionTitle(text = "Мои проекты")
        }

        NexusEmptyState(
            icon = Icons.Outlined.FolderOpen,
            title = "Проектов пока нет",
            text = "Созданные проекты появятся здесь. Сейчас проекты не создаются и не сохраняются."
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            NexusSectionTitle(text = "Быстрый доступ")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickTile(
                icon = Icons.Outlined.Extension,
                label = "Моды",
                modifier = Modifier.weight(1f),
                onClick = { onNotice("Раздел «Моды» пока не подключён.") }
            )

            QuickTile(
                icon = Icons.Outlined.PhoneAndroid,
                label = "Приложения",
                modifier = Modifier.weight(1f),
                onClick = { onNotice("Раздел «Приложения» пока не подключён.") }
            )

            QuickTile(
                icon = Icons.Outlined.SportsEsports,
                label = "Игры",
                modifier = Modifier.weight(1f),
                onClick = { onNotice("Раздел «Игры» пока не подключён.") }
            )

            QuickTile(
                icon = Icons.Outlined.FolderOpen,
                label = "Файлы",
                modifier = Modifier.weight(1f),
                onClick = { onNotice("Работа с файлами пока не подключена.") }
            )
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .height(84.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(1.dp, NexusPalette.Outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NexusPalette.Primary,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            color = NexusPalette.TextSecondary,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}
