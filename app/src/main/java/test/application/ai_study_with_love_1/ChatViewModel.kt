package test.application.ai_study_with_love_1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ChatUiState {
    object Idle : ChatUiState()
    object Loading : ChatUiState()
    data class Success(val response: String) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
}

class ChatViewModel : ViewModel() {

    private val apiService = ClaudeApiService()
    private val messages = mutableListOf<ApiMessage>()

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        _uiState.value = ChatUiState.Loading
        messages.add(ApiMessage(role = "user", content = prompt))

        viewModelScope.launch {
            apiService.sendMessage(messages = messages.toList())
                .onSuccess { text ->
                    messages.add(ApiMessage(role = "assistant", content = text))
                    Log.d("ChatViewModel", "Response: $text")
                    _uiState.value = ChatUiState.Success(text)
                }
                .onFailure { e ->
                    messages.removeLast()
                    Log.e("ChatViewModel", "Error: ${e.localizedMessage}")
                    _uiState.value = ChatUiState.Error(e.localizedMessage ?: "Unknown error")
                }
        }
    }
}
