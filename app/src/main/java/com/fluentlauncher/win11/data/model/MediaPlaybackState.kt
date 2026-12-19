package com.fluentlauncher.win11.data.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable

@Immutable
data class MediaPlaybackState(
    val hasListenerAccess: Boolean = false,
    val hasActiveSession: Boolean = false,
    val title: String = "Belum ada musik diputar",
    val artist: String = "Putar lagu di aplikasi musik",
    val packageName: String? = null,
    val albumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)
