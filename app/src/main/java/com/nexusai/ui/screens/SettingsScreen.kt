package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexusai.viewmodel.ConnectionStatus
import com.nexusai.viewmodel.NexusViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.components.NexusDialog
import com.nexusai.ui.components.NexusListCard
import com.nexusai.ui.components.NexusLogoMark
import com.nexusai.ui.theme.NexusPalette

@Composable
fun SettingsScreen(
    viewModel: NexusViewModel,
    onNotice: (String) -> Unit
) {
    val connection by viewModel.connection.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    var showConnectionDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAvatarDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileCard(
                onAvatarClick = { showAvatarDialog = true },
                onClick = { onNotice("Аккаунты пока не подключены.") }
            )

            Spacer(modifier = Modifier.height(4.dp))

            NexusListCard(
                icon = Icons.Outlined.Palette,
                title = "Оформление",
                subtitle = "Тёмная тема · Фиолетовый",
                onClick = { showThemeDialog = true }
            )

            NexusListCard(
                icon = Icons.Outlined.Language,
                title = "Язык",
                subtitle = "Русский",
                onClick = { onNotice("Выбор языка появится позже.") }
            )

            NexusListCard(
                icon = Icons.Outlined.Memory,
                title = "Модель ИИ",
                subtitle = when {
                    !connection.isComplete -> "Не подключена"
                    status is ConnectionStatus.Online -> "Подключена · " + if (connection.model.isNotBlank()) "вручную" else modeLabel(connection.mode)
                    status is ConnectionStatus.Checking -> "Проверка связи…"
                    else -> "Нет связи с сервером"
                },
                onClick = { showConnectionDialog = true }
            )

            NexusListCard(
                icon = Icons.Outlined.Storage,
                title = "Память",
                subtitle = "Не подключена",
                onClick = { onNotice("Память проектов пока не подключена.") }
            )

            NexusListCard(
                icon = Icons.Outlined.Notifications,
                title = "Уведомления",
                subtitle = "Пока не используются",
                onClick = { onNotice("Уведомления пока не используются.") }
            )

            NexusListCard(
                icon = Icons.Outlined.Info,
                title = "О приложении",
                subtitle = "Версия 1.1.0",
                onClick = { onNotice("NEXUS AI 1.1.0") }
            )

            Spacer(modifier = Modifier.height(6.dp))
        }

        if (showConnectionDialog) {
            ConnectionDialog(
                viewModel = viewModel,
                onDismiss = { showConnectionDialog = false }
            )
        }

        if (showThemeDialog) {
            ThemeDialog(onDismiss = { showThemeDialog = false })
        }

        if (showAvatarDialog) {
            AvatarDialog(
                onDismiss = { showAvatarDialog = false },
                onPick = {
                    showAvatarDialog = false
                    onNotice("Выбор изображения пока не подключён.")
                }
            )
        }
    }
}

@Composable
private fun ProfileCard(
    onAvatarClick: () -> Unit,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = NexusPalette.Violet.copy(alpha = 0.35f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(NexusPalette.SurfaceRaised)
                .border(1.dp, NexusPalette.Violet.copy(alpha = 0.7f), CircleShape)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center
        ) {
            NexusLogoMark(modifier = Modifier.size(38.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Гость",
                color = NexusPalette.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Аккаунт не подключён",
                color = NexusPalette.TextSecondary,
                fontSize = 14.sp
            )
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = NexusPalette.TextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun ThemeDialog(
    onDismiss: () -> Unit
) {
    NexusDialog(
        title = "Оформление",
        onDismiss = onDismiss
    ) {
        DialogLabel("ТЕМА")
        OptionRow(label = "Системная тема", selected = false, hint = "скоро")
        OptionRow(label = "Тёмная тема", selected = true)
        OptionRow(label = "Светлая тема", selected = false, hint = "скоро")

        Spacer(modifier = Modifier.height(14.dp))

        DialogLabel("ЦВЕТ")
        OptionRow(label = "Фиолетовый стиль", selected = true)
        OptionRow(label = "Синий стиль", selected = false, hint = "скоро")
    }
}

@Composable
private fun AvatarDialog(
    onDismiss: () -> Unit,
    onPick: () -> Unit
) {
    NexusDialog(
        title = "Аватар профиля",
        onDismiss = onDismiss
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(NexusPalette.SurfaceRaised)
                    .border(2.dp, NexusPalette.Violet, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                NexusLogoMark(modifier = Modifier.size(80.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val shape = RoundedCornerShape(16.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(NexusPalette.Violet.copy(alpha = 0.25f))
                .border(1.dp, NexusPalette.Violet.copy(alpha = 0.6f), shape)
                .clickable(onClick = onPick)
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Выбрать изображение",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Функция пока не подключена. Позже: JPG, PNG, WEBP.",
            color = NexusPalette.TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ColumnScope.DialogLabel(text: String) {
    Text(
        text = text,
        color = NexusPalette.TextMuted,
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    hint: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(
                    width = 2.dp,
                    color = if (selected) NexusPalette.Violet else NexusPalette.Outline,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(NexusPalette.Violet, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = label,
            color = if (hint == null) NexusPalette.TextPrimary else NexusPalette.TextMuted,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )

        if (hint != null) {
            Text(
                text = hint,
                color = NexusPalette.Warning,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}
