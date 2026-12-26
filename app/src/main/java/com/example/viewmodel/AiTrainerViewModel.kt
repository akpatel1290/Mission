package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.example.data.repository.AiTrainerRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AiTrainerViewModel(
    private val repository: AiTrainerRepository = AiTrainerRepository()
) : ViewModel() {

    private val history = mutableListOf<Content>()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    fun sendMessage(
        text: String,
        profile: UserProfile?,
        recentRuns: List<RunSession>,
        language: String
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isLoading.value) return

        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()
        _error.value = null
        _isLoading.value = true
        _messages.value = _messages.value + ChatMessage(userMsgId, true, trimmed) +
            ChatMessage(aiMsgId, false, "", isStreaming = true)

        viewModelScope.launch {
            try {
                val reply = repository.streamReply(
                    history = history.toList(),
                    userMessage = trimmed,
                    profile = profile,
                    recentRuns = recentRuns,
                    language = language,
                    onChunk = { accumulated ->
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == aiMsgId) msg.copy(text = accumulated, isStreaming = true) else msg
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    history.add(content("user") { text(trimmed) })
                    history.add(content("model") { text(reply) })
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == aiMsgId) msg.copy(text = reply, isStreaming = false) else msg
                    }
                } else {
                    _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                    _error.value = if (language == "hi") {
                        "मॉडल से कोई उत्तर नहीं मिला। कृपया पुनः प्रयास करें।"
                    } else {
                        "Model returned an empty response. Please try again."
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("AiTrainerVM", "AI trainer timed out", e)
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _error.value = if (language == "hi") {
                    "उत्तर में समय अधिक लगा। कृपया पुनः प्रयास करें।"
                } else {
                    "Generation timed out. Please try again."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiTrainerVM", "AI trainer error", e)
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _error.value = e.localizedMessage ?: "AI Trainer is temporarily unavailable."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
