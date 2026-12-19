package com.fluentlauncher.win11.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class LauncherSettings(
    val customWallpaperPath: String? = null,
    val accentColorHex: Long = 0xFF0078D4L,
    val tileOpacity: Float = 0.22f,
    val blurRadius: Int = 18,
    val isDarkGlass: Boolean = true,
    val tileCornerRadiusDp: Float = 20f
)

val FluentAccentPresets = listOf(
    0xFF0078D4L, // Windows 11 Blue
    0xFF4CC2FFL, // Fluent Sky
    0xFF7B61FFL, // Iris Violet
    0xFF00B7C3L, // Acrylic Teal
    0xFFE74856L, // Coral Rose
    0xFFFFB900L, // Amber Gold
    0xFF10893EL  // Emerald Green
)
