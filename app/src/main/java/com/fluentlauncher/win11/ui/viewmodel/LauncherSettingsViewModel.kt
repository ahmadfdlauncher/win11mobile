package com.fluentlauncher.win11.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fluentlauncher.win11.data.model.LauncherSettings
import com.fluentlauncher.win11.data.repository.LauncherSettingsRepository
import com.fluentlauncher.win11.util.BlurUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WallpaperState(
    val sharpBitmap: Bitmap? = null,
    val blurredBitmap: Bitmap? = null
)

class LauncherSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LauncherSettingsRepository(application.applicationContext)

    val settings: StateFlow<LauncherSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherSettings()
    )

    private val _wallpaperState = MutableStateFlow(WallpaperState())
    val wallpaperState: StateFlow<WallpaperState> = _wallpaperState.asStateFlow()

    private var lastLoadedKey: String? = null
    private var lastBlurRadius: Int = -1

    init {
        viewModelScope.launch {
            settings.collectLatest { cfg ->
                val wallpaperKey = cfg.customWallpaperPath ?: "bloom_${cfg.isDarkGlass}"
                val needReloadSharp = wallpaperKey != lastLoadedKey || _wallpaperState.value.sharpBitmap == null
                val needReblur = needReloadSharp || cfg.blurRadius != lastBlurRadius

                val sharp = if (needReloadSharp) {
                    val custom = cfg.customWallpaperPath?.let { BlurUtils.loadScaledBitmapFromFile(it) }
                    custom ?: BlurUtils.generateBloomWallpaper(darkMode = cfg.isDarkGlass)
                } else {
                    _wallpaperState.value.sharpBitmap
                }

                if (sharp != null && needReblur) {
                    val blurred = BlurUtils.createBlurredBackdrop(sharp, cfg.blurRadius)
                    lastLoadedKey = wallpaperKey
                    lastBlurRadius = cfg.blurRadius
                    _wallpaperState.value = WallpaperState(
                        sharpBitmap = sharp,
                        blurredBitmap = blurred
                    )
                }
            }
        }
    }

    fun pickCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            repository.saveCustomWallpaper(uri)
        }
    }

    fun resetWallpaper() {
        viewModelScope.launch {
            repository.resetToDefaultBloom()
        }
    }

    fun setAccentColor(hex: Long) {
        viewModelScope.launch { repository.setAccentColor(hex) }
    }

    fun setTileOpacity(opacity: Float) {
        viewModelScope.launch { repository.setTileOpacity(opacity) }
    }

    fun setBlurRadius(radius: Int) {
        viewModelScope.launch { repository.setBlurRadius(radius) }
    }

    fun setDarkGlass(isDark: Boolean) {
        viewModelScope.launch { repository.setDarkGlass(isDark) }
    }

    fun setCornerRadius(dp: Float) {
        viewModelScope.launch { repository.setCornerRadius(dp) }
    }
}
