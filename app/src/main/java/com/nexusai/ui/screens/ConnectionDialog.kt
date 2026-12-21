package com.nexusai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.ConnectionStatus
import com.nexusai.viewmodel.NexusViewModel

fun modeLabel(mode: String): String = when (mode) {
    "economy" -> "Экономный"
    "max" -> "Максимальный"
    else -> "Умный"
}

@Composable
fun ConnectionDialog(
    viewModel: NexusViewModel,
    onDismiss: () -> Unit
) {
    val saved by viewModel.connection.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var url by remember { mutableStateOf(saved.baseUrl) }
    var token by remember { mutableStateOf(saved.token) }
    var mode by remember { mutableStateOf(saved.mode) }
    var model by remember { mutableStateOf(saved.model) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = NexusPalette.TextPrimary,
        unfocusedTextColor = NexusPalette.TextPrimary,
        cursorColor = NexusPalette.Primary,
        focusedBorderColor = NexusPalette.Violet,
        unfocusedBorderColor = NexusPalette.Outline,
        focusedLabelColor = NexusPalette.Primary,
        unfocusedLabelColor = NexusPalette.TextMuted
    )

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = NexusPalette.Background,
        labelColor = NexusPalette.TextSecondary,
        selectedContainerColor = NexusPalette.Violet.copy(alpha = 0.35f),
        selectedLabelColor = NexusPalette.TextPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusPalette.Surface,
        titleContentColor = NexusPalette.TextPrimary,
        textContentColor = NexusPalette.TextSecondary,
        title = { Text("Подключение к ИИ") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Адрес сервера (https://…)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("Токен приложения (хранится зашифрованно)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Режим", fontSize = 13.sp, color = NexusPalette.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("economy", "smart", "max").forEach { key ->
                        FilterChip(
                            selected = mode == key,
                            onClick = { mode = key },
                            label = { Text(modeLabel(key), fontSize = 12.sp) },
                            colors = chipColors
                        )
                    }
                }

                val current = status
                val statusText = when (current) {
                    ConnectionStatus.NotConfigured -> "Сервер не подключён."
                    ConnectionStatus.Checking -> "Проверка связи…"
                    is ConnectionStatus.Online -> "Связь есть. Моделей на сервере: ${current.info.models.size}."
                    is ConnectionStatus.Offline -> current.message
                }
                val statusColor = when (current) {
                    is ConnectionStatus.Online -> NexusPalette.Success
                    is ConnectionStatus.Offline -> Color(0xFFFF8A8A)
                    else -> NexusPalette.TextSecondary
                }
                Text(statusText, fontSize = 13.sp, color = statusColor)

                if (current is ConnectionStatus.Online) {
                    Text("Модель (если выбрана, режим не используется)", fontSize = 13.sp, color = NexusPalette.TextMuted)
                    Column(
                        modifier = Modifier
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        ModelRow(
                            label = "Авто (по режиму)",
                            selected = model.isEmpty(),
                            onClick = { model = "" }
                        )
                        current.info.models.take(60).forEach { id ->
                            ModelRow(
                                label = id,
                                selected = model == id,
                                onClick = { model = id }
                            )
                        }
                    }
                }

                TextButton(onClick = {
                    viewModel.disconnect()
                    url = ""
                    token = ""
                    model = ""
                    mode = "smart"
                }) {
                    Text("Отключить ИИ", color = NexusPalette.TextMuted)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.saveConnection(url, token, mode, model) }) {
                Text("Проверить и сохранить", color = NexusPalette.Primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = NexusPalette.TextSecondary)
            }
        }
    )
}

@Composable
private fun ModelRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = (if (selected) "● " else "○ ") + label,
        fontSize = 14.sp,
        color = if (selected) NexusPalette.TextPrimary else NexusPalette.TextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    )
}
