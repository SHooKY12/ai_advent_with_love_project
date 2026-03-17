package test.application.ai_study_with_love_1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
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

    private val apiKey = "AIzaSyAySyjFW28bonPgY8xnxjT3LQG49O90ptU"

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey
    )

    private val chatSession = generativeModel.startChat(
        history = listOf()
    )

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        _uiState.value = ChatUiState.Loading

        viewModelScope.launch {
            try {
                val response = chatSession.sendMessage(prompt)
                val text = response.text ?: "No response received."
                Log.d("ChatViewModel", "Response: $text")
                _uiState.value = ChatUiState.Success(text)
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error: ${e.localizedMessage}")
                _uiState.value = ChatUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
