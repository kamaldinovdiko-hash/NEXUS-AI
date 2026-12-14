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
            title = "Программирование",
            subtitle = "Код и разработка",
            icon = Icons.Outlined.Code,
            accent = NexusPalette.Violet,
            description = "Экран режима программирования. Модель ИИ и инструменты запуска кода не подключены."
        ),
        FeatureModule(
            id = "games",
            title = "Игры",
            subtitle = "2D и 3D проекты",
            icon = Icons.Outlined.SportsEsports,
            accent = NexusPalette.Violet,
            description = "Здесь будет раздел игровых идей и прототипов. Генерация и запуск игр пока недоступны."
        ),
        FeatureModule(
            id = "projects",
            title = "Проекты",
            subtitle = "Создание приложений",
            icon = Icons.Outlined.FolderOpen,
            accent = NexusPalette.Primary,
            description = "Рабочее пространство проектов пока не подключено. Проекты не создаются и не сохраняются."
        ),
        FeatureModule(
            id = "internet",
            title = "Интернет",
            subtitle = "Поиск и анализ",
            icon = Icons.Outlined.Public,
            accent = NexusPalette.Cyan,
            description = "Интернет-поиск не подключён. Сетевые запросы из этого интерфейса не выполняются."
        )
    )

    fun byId(id: String): FeatureModule? = all.firstOrNull { it.id == id }
}
