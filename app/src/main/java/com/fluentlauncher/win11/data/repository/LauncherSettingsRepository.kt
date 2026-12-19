package com.fluentlauncher.win11.data.repository

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fluentlauncher.win11.data.model.LauncherSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.launcherDataStore by preferencesDataStore(name = "fluent_launcher_settings")

class LauncherSettingsRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_PATH = stringPreferencesKey("wallpaper_path")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val TILE_OPACITY = floatPreferencesKey("tile_opacity")
        val BLUR_RADIUS = intPreferencesKey("blur_radius")
        val DARK_GLASS = booleanPreferencesKey("dark_glass")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val savedPath = prefs[Keys.WALLPAPER_PATH]?.takeIf { File(it).exists() }
        LauncherSettings(
            customWallpaperPath = savedPath,
            accentColorHex = prefs[Keys.ACCENT_COLOR] ?: 0xFF0078D4L,
            tileOpacity = (prefs[Keys.TILE_OPACITY] ?: 0.22f).coerceIn(0.08f, 0.65f),
            blurRadius = (prefs[Keys.BLUR_RADIUS] ?: 18).coerceIn(4, 28),
            isDarkGlass = prefs[Keys.DARK_GLASS] ?: true,
            tileCornerRadiusDp = (prefs[Keys.CORNER_RADIUS] ?: 20f).coerceIn(12f, 28f)
        )
    }

    suspend fun saveCustomWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
        val destFile = File(dir, "custom_${System.currentTimeMillis()}.jpg")

        val copied = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.exists() && destFile.length() > 0L
        }.getOrDefault(false)

        if (!copied) {
            destFile.delete()
            return@withContext null
        }

        dir.listFiles()?.forEach { file ->
            if (file.absolutePath != destFile.absolutePath) {
                file.delete()
            }
        }

        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PATH] = destFile.absolutePath
        }
        destFile.absolutePath
    }

    suspend fun resetToDefaultBloom() = withContext(Dispatchers.IO) {
        File(context.filesDir, "wallpapers").listFiles()?.forEach { it.delete() }
        context.launcherDataStore.edit { prefs ->
            prefs.remove(Keys.WALLPAPER_PATH)
        }
    }

    suspend fun setAccentColor(colorHex: Long) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ACCENT_COLOR] = colorHex
        }
    }

    suspend fun setTileOpacity(opacity: Float) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.TILE_OPACITY] = opacity.coerceIn(0.08f, 0.65f)
        }
    }

    suspend fun setBlurRadius(radius: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.BLUR_RADIUS] = radius.coerceIn(4, 28)
        }
    }

    suspend fun setDarkGlass(isDark: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DARK_GLASS] = isDark
        }
    }

    suspend fun setCornerRadius(radiusDp: Float) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CORNER_RADIUS] = radiusDp.coerceIn(12f, 28f)
        }
    }
}
