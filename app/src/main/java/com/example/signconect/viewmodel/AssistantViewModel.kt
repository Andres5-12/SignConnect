package com.example.signconect.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.signconect.model.AssistantState
import com.example.signconect.service.SpeechService
import com.example.signconect.service.VideoService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel que actúa como Controlador (C) en la arquitectura MVCS.
 * Gestiona el estado de la UI y la interacción con los servicios.
 */
class AssistantViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AssistantState())
    val uiState: StateFlow<AssistantState> = _uiState.asStateFlow()

    private val speechService = SpeechService(application)
    private val videoService = VideoService()
    private var hideJob: Job? = null

    fun onListenClick() {
        if (_uiState.value.isListening) {
            speechService.stopListening()
            _uiState.update { it.copy(isListening = false) }
        } else {
            _uiState.update { it.copy(isListening = true) }
            speechService.startListening(
                onResult = { result ->
                    processText(result)
                    _uiState.update { it.copy(isListening = false) }
                },
                onError = {
                    processText("Error al procesar audio")
                    _uiState.update { it.copy(isListening = false) }
                }
            )
        }
    }

    fun onManualTextEntry(text: String) {
        if (text.isNotBlank()) {
            processText(text)
            _uiState.update { it.copy(manualText = "") }
        }
    }

    fun onManualTextChange(text: String) {
        _uiState.update { it.copy(manualText = text) }
    }

    private fun processText(text: String) {
        hideJob?.cancel()
        val videoRes = videoService.getVideoResourceForText(text)
        _uiState.update { it.copy(transcribedText = text, currentVideoRes = videoRes) }
    }

    fun onVideoCompleted() {
        val currentRes = _uiState.value.currentVideoRes ?: return
        val nextRes = videoService.getNextVideoInSequence(currentRes, _uiState.value.transcribedText)

        if (nextRes != null) {
            _uiState.update { it.copy(currentVideoRes = nextRes) }
        } else {
            hideJob?.cancel()
            hideJob = viewModelScope.launch {
                delay(4000)
                _uiState.update {
                    it.copy(
                        currentVideoRes = null,
                        transcribedText = "El asistente está listo para escucharte..."
                    )
                }
            }
        }
    }

    fun onClearText() {
        _uiState.update { it.copy(transcribedText = "El asistente está listo para escucharte...", currentVideoRes = null) }
    }

    override fun onCleared() {
        super.onCleared()
        speechService.destroy()
    }
}
