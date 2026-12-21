package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.ChatMessage
import com.nexusai.viewmodel.ConnectionStatus
import com.nexusai.viewmodel.NexusViewModel
import com.nexusai.viewmodel.SendRequestResult

private val ErrorColor = Color(0xFFFF8A8A)

@Composable
fun ChatScreen(
    viewModel: NexusViewModel,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val sending by viewModel.sending.collectAsStateWithLifecycle()
    val connection by viewModel.connection.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    var showModelPicker by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val itemCount = messages.size + if (sending) 1 else 0
    LaunchedEffect(itemCount) {
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    val availableModels = (status as? ConnectionStatus.Online)?.info?.models.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
    ) {
        ModeBar(
            mode = connection.mode,
            model = connection.model,
            onMode = { key -> viewModel.setMode(key, "") },
            onManual = { showModelPicker = true }
        )

        val statusLine = when (val current = status) {
            ConnectionStatus.NotConfigured ->
                "ИИ не подключён. Введите токен: Настройки → Модель ИИ."
            ConnectionStatus.Checking -> "Проверка связи с сервером…"
            is ConnectionStatus.Offline -> current.message
            is ConnectionStatus.Online -> ""
        }
        if (statusLine.isNotEmpty()) {
            Text(
                text = statusLine,
                color = if (status is ConnectionStatus.Offline) ErrorColor else NexusPalette.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Напишите сообщение, и NEXUS ответит.",
                    color = NexusPalette.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    val isLast = message.id == messages.last().id
                    if (message.fromUser) {
                        UserBubble(message)
                    } else {
                        AiBubble(
                            message = message,
                            showRetry = message.isError && isLast && !sending,
                            onRetry = {
                                val result = viewModel.retryLast()
                                if (result == SendRequestResult.BUSY) {
                                    onNotice("Дождитесь ответа на предыдущее сообщение.")
                                }
                            }
                        )
                    }
                }
                if (sending) {
                    item(key = "typing") { TypingBubble() }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Сообщение для NEXUS...") },
                maxLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = NexusPalette.TextPrimary,
                    unfocusedTextColor = NexusPalette.TextPrimary,
                    focusedContainerColor = NexusPalette.Surface,
                    unfocusedContainerColor = NexusPalette.Surface,
                    cursorColor = NexusPalette.Primary,
                    focusedBorderColor = NexusPalette.Violet,
                    unfocusedBorderColor = NexusPalette.Outline,
                    focusedPlaceholderColor = NexusPalette.TextMuted,
                    unfocusedPlaceholderColor = NexusPalette.TextMuted
                ),
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(48.dp)
                    .alpha(if (sending) 0.5f else 1f)
                    .clip(CircleShape)
                    .background(NexusPalette.Violet)
                    .clickable {
                        when (viewModel.sendChatMessage(input)) {
                            SendRequestResult.EMPTY -> onNotice("Сначала введите сообщение.")
                            SendRequestResult.BUSY -> onNotice("Дождитесь ответа на предыдущее сообщение.")
                            SendRequestResult.DEMO_REPLY, SendRequestResult.SENT -> {
                                input = ""
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = "Отправить",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    if (showModelPicker) {
        ModelPickerDialog(
            models = availableModels,
            selected = connection.model,
            onPick = { id ->
                viewModel.setMode(connection.mode, id)
                showModelPicker = false
            },
            onDismiss = { showModelPicker = false }
        )
    }
}

@Composable
private fun ModeBar(
    mode: String,
    model: String,
    onMode: (String) -> Unit,
    onManual: () -> Unit
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = NexusPalette.Surface,
        labelColor = NexusPalette.TextSecondary,
        selectedContainerColor = NexusPalette.Violet.copy(alpha = 0.35f),
        selectedLabelColor = NexusPalette.TextPrimary
    )
    val manual = model.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("economy", "smart", "max").forEach { key ->
            FilterChip(
                selected = !manual && mode == key,
                onClick = { onMode(key) },
                label = { Text(modeLabel(key), fontSize = 12.sp) },
                colors = chipColors
            )
        }
        FilterChip(
            selected = manual,
            onClick = onManual,
            label = {
                Text(
                    text = if (manual) "Вручную: " + model.take(18) else "Вручную",
                    fontSize = 12.sp,
                    maxLines = 1
                )
            },
            colors = chipColors
        )
    }
}

@Composable
private fun UserBubble(message: ChatMessage) {
    val shape = RoundedCornerShape(18.dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Text(
            text = message.text,
            color = NexusPalette.TextPrimary,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(Brush.linearGradient(listOf(NexusPalette.Purple, NexusPalette.Violet)))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun AiBubble(
    message: ChatMessage,
    showRetry: Boolean,
    onRetry: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (message.isError) ErrorColor.copy(alpha = 0.6f) else NexusPalette.Outline

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(shape)
                .background(NexusPalette.Surface)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            SelectionContainer {
                Text(
                    text = message.text,
                    color = if (message.isError) ErrorColor else NexusPalette.TextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )
            }

            val meta = message.meta
            if (meta != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = meta,
                    color = NexusPalette.TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            if (showRetry) {
                TextButton(onClick = onRetry) {
                    Text("Повторить", color = NexusPalette.Primary)
                }
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val shape = RoundedCornerShape(18.dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(NexusPalette.Surface)
                .border(1.dp, NexusPalette.Outline, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = NexusPalette.Primary
            )
            Text(
                text = "  NEXUS думает…",
                color = NexusPalette.TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ModelPickerDialog(
    models: List<String>,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusPalette.Surface,
        titleContentColor = NexusPalette.TextPrimary,
        textContentColor = NexusPalette.TextSecondary,
        title = { Text("Выбор модели") },
        text = {
            if (models.isEmpty()) {
                Text("Список моделей появится после подключения к серверу.")
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    PickerRow(
                        label = "Авто (по режиму)",
                        selected = selected.isBlank(),
                        onClick = { onPick("") }
                    )
                    models.forEach { id ->
                        PickerRow(
                            label = id,
                            selected = selected == id,
                            onClick = { onPick(id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = NexusPalette.Primary)
            }
        }
    )
}

@Composable
private fun PickerRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = (if (selected) "● " else "○ ") + label,
        fontSize = 14.sp,
        color = if (selected) NexusPalette.TextPrimary else NexusPalette.TextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp)
    )
}
