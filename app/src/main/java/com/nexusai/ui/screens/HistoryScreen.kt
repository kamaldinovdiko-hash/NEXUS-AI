package com.nexusai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.components.NexusChips
import com.nexusai.ui.components.NexusEmptyState
import com.nexusai.ui.theme.NexusPalette

@Composable
fun HistoryScreen(
    onNotice: (String) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusPalette.Background)
            .padding(top = 6.dp)
    ) {
        NexusChips(
            options = listOf("Все", "Сегодня", "Вчера", "Неделя"),
            selectedIndex = selectedFilter,
            onSelect = { selectedFilter = it }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            NexusEmptyState(
                icon = Icons.Outlined.ChatBubbleOutline,
                title = "Пока пусто",
                text = "Диалоги появятся здесь, когда ИИ будет подключён. Сейчас сообщения не отправляются и не сохраняются."
            )
        }

        val shape = RoundedCornerShape(16.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(shape)
                .background(NexusPalette.Surface)
                .border(1.dp, NexusPalette.Outline, shape)
                .clickable { onNotice("История пуста, очищать нечего.") }
                .padding(vertical = 15.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = null,
                tint = NexusPalette.TextSecondary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Очистить историю",
                color = NexusPalette.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
