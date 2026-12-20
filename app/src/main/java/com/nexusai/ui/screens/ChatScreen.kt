package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexusai.ui.theme.NexusPalette
import com.nexusai.viewmodel.ChatMessage
import com.nexusai.viewmodel.NexusViewModel
import com.nexusai.viewmodel.SendRequestResult

@Composable
fun ChatScreen(
    viewModel: NexusViewModel,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
    ) {
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Напишите сообщение. ИИ пока не подключён, поэтому ответов не будет.",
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
                    MessageBubble(message)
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
                    .clip(CircleShape)
                    .background(NexusPalette.Violet)
                    .clickable {
                        when (viewModel.sendChatMessage(input)) {
                            SendRequestResult.EMPTY -> onNotice("Сначала введите сообщение.")
                            SendRequestResult.DEMO_REPLY -> {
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
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        val bubble = if (message.fromUser) {
            Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(Brush.linearGradient(listOf(NexusPalette.Purple, NexusPalette.Violet)))
        } else {
            Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(NexusPalette.Surface)
                .border(1.dp, NexusPalette.Outline, shape)
        }

        Text(
            text = message.text,
            color = NexusPalette.TextPrimary,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            modifier = bubble.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
