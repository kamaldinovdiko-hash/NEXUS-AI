package com.nexusai.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NexusUiState(
    val messageDraft: String = ""
)

enum class SendRequestResult {
    EMPTY,
    NOT_CONNECTED
}

class NexusViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NexusUiState())
    val uiState: StateFlow<NexusUiState> = _uiState.asStateFlow()

    fun onDraftChanged(value: String) {
        _uiState.update { state ->
            state.copy(messageDraft = value)
        }
    }

    /**
     * Только проверяет состояние формы.
     * Сетевой запрос и отправка сообщения не выполняются.
     */
    fun requestSend(): SendRequestResult {
        return if (_uiState.value.messageDraft.isBlank()) {
            SendRequestResult.EMPTY
        } else {
            SendRequestResult.NOT_CONNECTED
        }
    }
}
