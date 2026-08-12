package com.rockmusic.app.player

import android.content.Context
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.util.Log

/**
 * SAYANTH ROCK - Premium 2026 Audio Laboratory Control System.
 * Manages native Android Equalizer and Virtualizer sound enhancement effects
 * with safe device capabilities checking and error fallbacks.
 */
class AudioLabManager(context: Context, audioSessionId: Int) {
    private var equalizer: Equalizer? = null
    private var virtualizer: Virtualizer? = null

    init {
        try {
            if (audioSessionId != 0) {
                equalizer = Equalizer(0, audioSessionId).apply {
                    enabled = true
                }
                virtualizer = Virtualizer(0, audioSessionId).apply {
                    enabled = true
                }
            }
        } catch (e: Exception) {
            Log.e("AudioLabManager", "Failed to initialize Audio Effects: ${e.localizedMessage}")
        }
    }

    fun isSupported(): Boolean = equalizer != null

    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
            virtualizer?.enabled = enabled
        } catch (e: Exception) {
            Log.e("AudioLabManager", "Error toggling effects: ${e.localizedMessage}")
        }
    }

    fun setBandLevel(band: Short, level: Short) {
        try {
            equalizer?.setBandLevel(band, level)
        } catch (e: Exception) {
            Log.e("AudioLabManager", "Error setting band level: ${e.localizedMessage}")
        }
    }

    fun setVirtualizerStrength(strength: Short) {
        try {
            if (virtualizer?.strengthSupported == true) {
                virtualizer?.setStrength(strength)
            }
        } catch (e: Exception) {
            Log.e("AudioLabManager", "Error setting virtualizer strength: ${e.localizedMessage}")
        }
    }

    fun release() {
        equalizer?.release()
        virtualizer?.release()
        equalizer = null
        virtualizer = null
    }
}
