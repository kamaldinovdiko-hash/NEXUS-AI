package com.nexusai.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.nexusai.ui.theme.NexusPalette

data class FeatureModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val description: String
)

object FeatureModules {

    val all = listOf(
        FeatureModule(
            id = "programming",
            title = "Programming",
            subtitle = "Код и разработки",
            icon = Icons.Outlined.Code,
            accent = NexusPalette.Cyan,
            description = "Экран режима программирования. Модель ИИ и инструменты запуска кода не подключены."
        ),
        FeatureModule(
            id = "games",
            title = "Games",
            subtitle = "Игры и идеи",
            icon = Icons.Outlined.SportsEsports,
            accent = NexusPalette.Violet,
            description = "Здесь будет раздел игровых идей и прототипов. Генерация и запуск игр пока недоступны."
        ),
        FeatureModule(
            id = "projects",
            title = "Projects",
            subtitle = "Рабочее пространство",
            icon = Icons.Outlined.FolderOpen,
            accent = NexusPalette.Blue,
            description = "Рабочее пространство проектов пока не подключено. Проекты не создаются и не сохраняются."
        ),
        FeatureModule(
            id = "internet",
            title = "Internet",
            subtitle = "Поиск отключён",
            icon = Icons.Outlined.Public,
            accent = NexusPalette.Mint,
            description = "Интернет-поиск не подключён. Сетевые запросы из этого интерфейса не выполняются."
        )
    )

    fun byId(id: String): FeatureModule? = all.firstOrNull { it.id == id }
}
