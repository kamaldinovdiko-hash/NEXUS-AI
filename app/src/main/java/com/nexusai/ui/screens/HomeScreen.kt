package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexusai.data.FeatureModule
import com.nexusai.data.FeatureModules
import com.nexusai.ui.components.CoreOrb
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.ConnectionStatus
import com.nexusai.viewmodel.NexusViewModel
import com.nexusai.viewmodel.SendRequestResult

private enum class ComposerAction {
    FILE,
    IMAGE,
    VOICE
}

@Composable
fun HomeScreen(
    viewModel: NexusViewModel,
    onFeatureClick: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenChat: () -> Unit,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    val handleSend: () -> Unit = {
        when (viewModel.sendFromDraft()) {
            SendRequestResult.EMPTY -> onNotice("Сначала введите сообщение.")
            SendRequestResult.DEMO_REPLY, SendRequestResult.SENT -> onOpenChat()
            SendRequestResult.BUSY -> onNotice("Дождитесь ответа на предыдущее сообщение.")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            CoreCard(status = status)

            Spacer(modifier = Modifier.height(22.dp))

            SectionTitle(text = "Что создаём сегодня?")

            Spacer(modifier = Modifier.height(12.dp))

            FeatureGrid(onFeatureClick = onFeatureClick)

            Spacer(modifier = Modifier.height(18.dp))

            RecentActionsCard(onOpenHistory = onOpenHistory)

            Spacer(modifier = Modifier.height(16.dp))
        }

        MessageComposer(
            draft = uiState.messageDraft,
            onDraftChange = viewModel::onDraftChanged,
            onSend = handleSend,
            onToolClick = { action ->
                val message = when (action) {
                    ComposerAction.FILE ->
                        "Прикрепление файлов пока не подключено."

                    ComposerAction.IMAGE ->
                        "Выбор изображений пока не подключён."

                    ComposerAction.VOICE ->
                        "Голосовой ввод пока не подключён."
                }
                onNotice(message)
            }
        )
    }
}

@Composable
private fun CoreCard(status: ConnectionStatus) {
    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NexusPalette.SurfaceRaised,
                        NexusPalette.Surface
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NexusPalette.Violet.copy(alpha = 0.8f),
                        NexusPalette.Outline,
                        NexusPalette.Violet.copy(alpha = 0.4f)
                    )
                ),
                shape = shape
            )
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CoreOrb(modifier = Modifier.size(200.dp))

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "NEXUS CORE",
            color = NexusPalette.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Ваш ИИ-помощник и ассистент",
            color = NexusPalette.TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        StatusPill(
            text = when (status) {
                ConnectionStatus.NotConfigured -> "DEMO · ИИ не подключён"
                ConnectionStatus.Checking -> "Проверка связи…"
                is ConnectionStatus.Online -> "ИИ подключён"
                is ConnectionStatus.Offline -> "Нет связи с сервером"
            },
            online = status is ConnectionStatus.Online
        )
    }
}

@Composable
private fun StatusPill(text: String, online: Boolean) {
    val tint = if (online) NexusPalette.Success else NexusPalette.Warning
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.10f))
            .border(
                width = 1.dp,
                color = tint.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(tint, CircleShape)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = text,
            color = tint,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 22.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(NexusPalette.Violet)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            color = NexusPalette.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FeatureGrid(
    onFeatureClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FeatureModules.all.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { feature ->
                    FeatureCard(
                        feature = feature,
                        modifier = Modifier.weight(1f),
                        onClick = { onFeatureClick(feature.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    feature: FeatureModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .height(100.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = feature.accent.copy(alpha = 0.30f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = feature.accent,
                modifier = Modifier.size(26.dp)
            )

            Column {
                Text(
                    text = feature.title,
                    color = NexusPalette.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = feature.subtitle,
                    color = NexusPalette.TextMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
private fun RecentActionsCard(
    onOpenHistory: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = NexusPalette.Outline,
                shape = shape
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = NexusPalette.Violet,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Недавние действия",
                color = NexusPalette.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenHistory)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Все",
                    color = NexusPalette.Primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = NexusPalette.Primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Пока пусто. Здесь появятся ваши последние проекты и чаты.",
            color = NexusPalette.TextMuted,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun MessageComposer(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onToolClick: (ComposerAction) -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .background(NexusPalette.Background)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(NexusPalette.Surface)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NexusPalette.Violet.copy(alpha = 0.6f),
                            NexusPalette.Outline
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 28.dp, max = 96.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = NexusPalette.TextPrimary
                ),
                cursorBrush = SolidColor(NexusPalette.Primary),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { onSend() }
                ),
                maxLines = 4,
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 28.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Сообщение для NEXUS…",
                                color = NexusPalette.TextMuted,
                                fontSize = 15.sp,
                                maxLines = 1
                            )
                        }

                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ComposerButton(
                    icon = Icons.Outlined.AttachFile,
                    description = "Прикрепить файл",
                    onClick = { onToolClick(ComposerAction.FILE) }
                )

                Spacer(modifier = Modifier.width(8.dp))

                ComposerButton(
                    icon = Icons.Outlined.Image,
                    description = "Добавить фото",
                    onClick = { onToolClick(ComposerAction.IMAGE) }
                )

                Spacer(modifier = Modifier.width(8.dp))

                ComposerButton(
                    icon = Icons.Outlined.Mic,
                    description = "Голосовой ввод",
                    onClick = { onToolClick(ComposerAction.VOICE) }
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    NexusPalette.Purple,
                                    NexusPalette.Violet
                                )
                            )
                        )
                        .clickable(onClick = onSend),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Send,
                        contentDescription = "Отправить",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposerButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(NexusPalette.SurfaceRaised)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = NexusPalette.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
