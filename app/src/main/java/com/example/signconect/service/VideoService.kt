package com.example.signconect.service

import com.example.signconect.R

/**
 * Servicio encargado de la lógica de selección de videos.
 */
class VideoService {
    fun getVideoResourceForText(text: String): Int? {
        val lowerText = text.lowercase()
        return when {
            lowerText.contains("necesito una cita") -> R.raw.necesito
            lowerText.contains("necesito") -> R.raw.necesito
            lowerText.contains("cita") -> R.raw.cita
            else -> null
        }
    }

    fun getNextVideoInSequence(currentRes: Int, text: String): Int? {
        return if (currentRes == R.raw.necesito && text.lowercase().contains("necesito una cita")) {
            R.raw.cita
        } else {
            null
        }
    }
}
