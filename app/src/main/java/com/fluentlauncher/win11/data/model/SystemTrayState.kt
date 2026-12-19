package com.fluentlauncher.win11.data.model

import android.media.AudioManager
import androidx.compose.runtime.Immutable

@Immutable
data class SystemTrayState(
    val timeText: String = "12:45",
    val dateHeaderText: String = "12:45 • Saturday, December 19",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = false,
    val isMobileConnected: Boolean = false,
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val mediaVolumePercent: Int = 50
)
