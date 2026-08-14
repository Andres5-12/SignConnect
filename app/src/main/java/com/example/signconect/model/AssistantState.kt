package com.example.signconect.model

/**
 * Representa el estado de la pantalla del asistente.
 */
data class AssistantState(
    val transcribedText: String = "El asistente está listo para escucharte...",
    val isListening: Boolean = false,
    val currentVideoRes: Int? = null,
    val manualText: String = ""
)
