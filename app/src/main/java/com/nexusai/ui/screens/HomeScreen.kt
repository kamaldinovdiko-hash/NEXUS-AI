package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.nexusai.ui.components.NexusLogoMark
import com.nexusai.ui.theme.NexusPalette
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
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val handleSend: () -> Unit = {
        val message = when (viewModel.requestSend()) {
            SendRequestResult.EMPTY ->
                "Сначала введите сообщение."

            SendRequestResult.NOT_CONNECTED ->
                "ИИ не подключён. Сообщение не отправлено; текст оставлен в поле."
        }
        onNotice(message)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
    ) {
        HomeHeader()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(top = 10.dp)
            ) {
                Text(
                    text = "ПЕРСОНАЛЬНОЕ ПРОСТРАНСТВО",
                    color = NexusPalette.Cyan,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Что создаём\nсегодня?",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NexusPalette.TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Выберите направление или оставьте идею в поле ниже.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NexusPalette.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                val coreSize = minOf(maxWidth * 0.55f, 210.dp)
                CoreOrb(modifier = Modifier.size(coreSize))
            }

            Text(
                text = "NEXUS CORE",
                color = NexusPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Анимированное ядро интерфейса · ИИ не подключён",
                color = NexusPalette.TextMuted,
                fontSize = 10.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Быстрый доступ",
                        color = NexusPalette.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "4 МОДУЛЯ",
                        color = NexusPalette.TextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FeatureGrid(onFeatureClick = onFeatureClick)
            }

            Spacer(modifier = Modifier.height(20.dp))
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
private fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NexusLogoMark(modifier = Modifier.size(38.dp))

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "NEXUS AI",
                color = NexusPalette.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "PERSONAL AI ASSISTANT",
                color = NexusPalette.TextMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatusBadge(
                text = "DEMO",
                foreground = NexusPalette.Warning,
                background = NexusPalette.Warning.copy(alpha = 0.10f),
                borderColor = NexusPalette.Warning.copy(alpha = 0.30f)
            )

            StatusBadge(
                text = "AI NOT CONNECTED",
                foreground = NexusPalette.TextSecondary,
                background = NexusPalette.SurfaceRaised,
                borderColor = NexusPalette.Outline
            )
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    foreground: Color,
    background: Color,
    borderColor: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = CircleShape
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(foreground, CircleShape)
        )

        Spacer(modifier = Modifier.width(5.dp))

        Text(
            text = text,
            color = foreground,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun FeatureGrid(
    onFeatureClick: (String) -> Unit
) {
    val modules = FeatureModules.all

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeatureCard(
                feature = modules[0],
                modifier = Modifier.weight(1f),
                onClick = { onFeatureClick(modules[0].id) }
            )

            FeatureCard(
                feature = modules[1],
                modifier = Modifier.weight(1f),
                onClick = { onFeatureClick(modules[1].id) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeatureCard(
                feature = modules[2],
                modifier = Modifier.weight(1f),
                onClick = { onFeatureClick(modules[2].id) }
            )

            FeatureCard(
                feature = modules[3],
                modifier = Modifier.weight(1f),
                onClick = { onFeatureClick(modules[3].id) }
            )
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

    Column(
        modifier = modifier
            .height(100.dp)
            .clip(shape)
            .background(NexusPalette.Surface)
            .border(
                width = 1.dp,
                color = feature.accent.copy(alpha = 0.22f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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

            Text(
                text = feature.subtitle,
                color = NexusPalette.TextMuted,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MessageComposer(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onToolClick: (ComposerAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .background(NexusPalette.Background)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "СООБЩЕНИЕ",
                color = NexusPalette.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "ИИ НЕ ПОДКЛЮЧЁН",
                color = NexusPalette.Warning,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.4.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NexusPalette.Surface)
                .border(
                    width = 1.dp,
                    color = NexusPalette.Outline,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(start = 10.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
                .defaultMinSize(minHeight = 58.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp, max = 92.dp)
                    .padding(horizontal = 5.dp, vertical = 7.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = NexusPalette.TextPrimary,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(NexusPalette.Cyan),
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
                            .heightIn(min = 24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Введите сообщение…",
                                color = NexusPalette.TextMuted,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onSend,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NexusPalette.Violet,
                                NexusPalette.Cyan
                            )
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = "Отправить",
                    tint = NexusPalette.Background,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComposerTool(
                icon = Icons.Outlined.AttachFile,
                label = "Файл",
                onClick = { onToolClick(ComposerAction.FILE) }
            )

            ComposerTool(
                icon = Icons.Outlined.Image,
                label = "Фото",
                onClick = { onToolClick(ComposerAction.IMAGE) }
            )

            ComposerTool(
                icon = Icons.Outlined.Mic,
                label = "Голос",
                onClick = { onToolClick(ComposerAction.VOICE) }
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "ДЕМО",
                color = NexusPalette.TextMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun ComposerTool(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = NexusPalette.TextSecondary,
            modifier = Modifier.size(15.dp)
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = label,
            color = NexusPalette.TextSecondary,
            fontSize = 9.sp
        )
    }
}
