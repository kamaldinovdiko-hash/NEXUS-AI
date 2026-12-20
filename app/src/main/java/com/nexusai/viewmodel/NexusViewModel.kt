package com.nexusai.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NexusUiState(
    val messageDraft: String = ""
)

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String
)

enum class SendRequestResult {
    EMPTY,
    DEMO_REPLY
}

private const val NOT_CONNECTED_REPLY =
    "ИИ пока не подключён, поэтому ответа нет. Это демонстрация: сообщение никуда не отправлено."

class NexusViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NexusUiState())
    val uiState: StateFlow<NexusUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    private var nextId = 0L

    fun onDraftChanged(value: String) {
        _uiState.update { state ->
            state.copy(messageDraft = value)
        }
    }

    /**
     * Берёт текст из поля на главном экране и добавляет его в локальный диалог.
     * Сетевой запрос не выполняется: на сообщение отвечает заглушка.
     */
    fun sendFromDraft(): SendRequestResult {
        val text = _uiState.value.messageDraft.trim()
        if (text.isEmpty()) return SendRequestResult.EMPTY
        addDemoExchange(text)
        _uiState.update { state -> state.copy(messageDraft = "") }
        return SendRequestResult.DEMO_REPLY
    }

    fun sendChatMessage(text: String): SendRequestResult {
        val clean = text.trim()
        if (clean.isEmpty()) return SendRequestResult.EMPTY
        addDemoExchange(clean)
        return SendRequestResult.DEMO_REPLY
    }

    private fun addDemoExchange(text: String) {
        val userId = nextId++
        val replyId = nextId++
        _messages.update { list ->
            list + ChatMessage(userId, true, text) + ChatMessage(replyId, false, NOT_CONNECTED_REPLY)
        }
    }
}
