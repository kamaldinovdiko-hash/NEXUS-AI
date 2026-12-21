package com.nexusai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.data.ApiMessage
import com.nexusai.data.ApiResult
import com.nexusai.data.ChatReply
import com.nexusai.data.ConnectionConfig
import com.nexusai.data.ConnectionStore
import com.nexusai.data.ModelsInfo
import com.nexusai.data.NexusApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class NexusUiState(
    val messageDraft: String = ""
)

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val meta: String? = null,
    val isError: Boolean = false,
    val isDemo: Boolean = false
)

enum class SendRequestResult {
    EMPTY,
    DEMO_REPLY,
    SENT,
    BUSY
}

sealed interface ConnectionStatus {
    object NotConfigured : ConnectionStatus
    object Checking : ConnectionStatus
    data class Online(val info: ModelsInfo) : ConnectionStatus
    data class Offline(val message: String) : ConnectionStatus
}

private const val NO_TOKEN_REPLY =
    "Токен приложения не задан, поэтому сообщение никуда не отправлено. " +
        "Откройте Настройки → Модель ИИ, введите токен и нажмите «Повторить»."

class NexusViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ConnectionStore(application)

    private val _uiState = MutableStateFlow(NexusUiState())
    val uiState: StateFlow<NexusUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _connection = MutableStateFlow(store.load())
    val connection: StateFlow<ConnectionConfig> = _connection.asStateFlow()

    private val _status = MutableStateFlow<ConnectionStatus>(
        if (_connection.value.isComplete) ConnectionStatus.Checking else ConnectionStatus.NotConfigured
    )
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending.asStateFlow()

    private var nextId = 0L

    init {
        if (_connection.value.isComplete) verifyConnection()
    }

    fun onDraftChanged(value: String) {
        _uiState.update { state ->
            state.copy(messageDraft = value)
        }
    }

    fun saveConnection(baseUrl: String, token: String, mode: String, model: String) {
        val config = ConnectionConfig(
            baseUrl = NexusApi.normalizeBaseUrl(baseUrl),
            token = token.trim(),
            mode = mode,
            model = model
        )
        if (!store.save(config)) {
            _status.value = ConnectionStatus.Offline(
                "Не удалось безопасно сохранить токен на этом телефоне."
            )
            return
        }
        _connection.value = config
        verifyConnection()
    }

    /** Меняет режим или модель, не трогая токен и адрес. Пустая модель = выбор по режиму. */
    fun setMode(mode: String, model: String) {
        val updated = _connection.value.copy(mode = mode, model = model)
        if (store.save(updated)) {
            _connection.value = updated
        }
    }

    fun disconnect() {
        store.clear()
        _connection.value = store.load()
        _status.value = ConnectionStatus.NotConfigured
    }

    fun verifyConnection() {
        val config = _connection.value
        if (!config.isComplete) {
            _status.value = ConnectionStatus.NotConfigured
            return
        }
        _status.value = ConnectionStatus.Checking
        viewModelScope.launch {
            _status.value = when (val result = NexusApi.models(config)) {
                is ApiResult.Success -> ConnectionStatus.Online(result.value)
                is ApiResult.Failure -> ConnectionStatus.Offline(result.message)
            }
        }
    }

    /** Берёт текст из поля на главном экране и отправляет его в диалог. */
    fun sendFromDraft(): SendRequestResult {
        val text = _uiState.value.messageDraft.trim()
        if (text.isEmpty()) return SendRequestResult.EMPTY
        val result = submit(text)
        if (result == SendRequestResult.DEMO_REPLY || result == SendRequestResult.SENT) {
            _uiState.update { state -> state.copy(messageDraft = "") }
        }
        return result
    }

    fun sendChatMessage(text: String): SendRequestResult {
        val clean = text.trim()
        if (clean.isEmpty()) return SendRequestResult.EMPTY
        return submit(clean)
    }

    /** Повторяет последний запрос, если он закончился ошибкой. */
    fun retryLast(): SendRequestResult {
        if (_sending.value) return SendRequestResult.BUSY
        val list = _messages.value
        val last = list.lastOrNull()
        if (last == null || !last.isError) return SendRequestResult.EMPTY
        val question = list.getOrNull(list.size - 2)
        if (question == null || !question.fromUser) return SendRequestResult.EMPTY
        _messages.value = list.dropLast(2)
        return submit(question.text)
    }

    private fun submit(text: String): SendRequestResult {
        val config = _connection.value
        if (!config.isComplete) {
            addNoTokenExchange(text)
            return SendRequestResult.DEMO_REPLY
        }
        if (_sending.value) return SendRequestResult.BUSY

        val history = _messages.value
            .filter { !it.isDemo && !it.isError }
            .takeLast(20)
            .map { ApiMessage(if (it.fromUser) "user" else "assistant", it.text) } +
            ApiMessage("user", text)

        _messages.update { list -> list + ChatMessage(nextId++, true, text) }
        _sending.value = true

        viewModelScope.launch {
            val answer = when (val result = NexusApi.chat(config, history)) {
                is ApiResult.Success -> ChatMessage(
                    id = nextId++,
                    fromUser = false,
                    text = result.value.text,
                    meta = describe(result.value)
                )

                is ApiResult.Failure -> ChatMessage(
                    id = nextId++,
                    fromUser = false,
                    text = result.message,
                    isError = true
                )
            }
            _messages.update { list -> list + answer }
            _sending.value = false
        }
        return SendRequestResult.SENT
    }

    private fun describe(reply: ChatReply): String {
        val total = reply.promptTokens + reply.completionTokens
        val cost = reply.costEstimate
        val costText = if (cost != null) {
            val unit = if (reply.priceUnit.isNotBlank()) " ${reply.priceUnit}" else ""
            "≈ ${String.format(Locale.US, "%.4f", cost)}$unit (оценка)"
        } else {
            "стоимость не рассчитана (на сервере нет таблицы цен)"
        }
        val lines = mutableListOf(
            "${reply.model} · $total ток. (${reply.promptTokens} вх / ${reply.completionTokens} вых) · $costText"
        )
        if (reply.reason.isNotBlank()) lines += "Почему: ${reply.reason}"
        if (reply.escalated) lines += "Первая модель не ответила, запрос передан более сильной."
        return lines.joinToString("\n")
    }

    private fun addNoTokenExchange(text: String) {
        val userId = nextId++
        val replyId = nextId++
        _messages.update { list ->
            list +
                ChatMessage(userId, true, text, isDemo = true) +
                ChatMessage(replyId, false, NO_TOKEN_REPLY, isError = true, isDemo = true)
        }
    }
}
