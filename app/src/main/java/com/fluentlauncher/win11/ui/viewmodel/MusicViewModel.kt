package com.fluentlauncher.win11.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fluentlauncher.win11.data.model.MediaPlaybackState
import com.fluentlauncher.win11.data.service.MediaSessionBridge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val _mediaState = MutableStateFlow(MediaPlaybackState())
    val mediaState: StateFlow<MediaPlaybackState> = _mediaState.asStateFlow()

    private var boundController: MediaController? = null
    private var progressJob: Job? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            pushControllerState(boundController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            pushControllerState(boundController)
        }

        override fun onSessionDestroyed() {
            detachController()
            _mediaState.value = MediaPlaybackState(
                hasListenerAccess = MediaSessionBridge.isAccessGranted(context)
            )
        }
    }

    init {
        viewModelScope.launch {
            MediaSessionBridge.activeController.collectLatest { controller ->
                if (controller?.sessionToken != boundController?.sessionToken) {
                    detachController()
                    boundController = controller
                    controller?.registerCallback(controllerCallback)
                }
                pushControllerState(controller)
            }
        }
        refreshAccessStatus()
    }

    fun refreshAccessStatus() {
        val granted = MediaSessionBridge.isAccessGranted(context)
        if (granted) {
            MediaSessionBridge.refreshFromSystem(context)
        }
        _mediaState.value = _mediaState.value.copy(hasListenerAccess = granted)
    }

    fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun togglePlayPause() {
        val controller = boundController ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipNext() {
        boundController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        boundController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        boundController?.transportControls?.seekTo(positionMs)
        _mediaState.value = _mediaState.value.copy(positionMs = positionMs)
    }

    fun openActivePlayer() {
        val controller = boundController ?: run {
            val fallback = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MUSIC)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
            return
        }
        val sent = runCatching { controller.sessionActivity?.send(); true }.getOrDefault(false)
        if (!sent) {
            val pkgIntent = context.packageManager.getLaunchIntentForPackage(controller.packageName)
            pkgIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            pkgIntent?.let { runCatching { context.startActivity(it) } }
        }
    }

    private fun pushControllerState(controller: MediaController?) {
        val hasAccess = MediaSessionBridge.isAccessGranted(context)
        if (controller == null) {
            stopProgressTicker()
            _mediaState.value = MediaPlaybackState(hasListenerAccess = hasAccess)
            return
        }

        val metadata = controller.metadata
        val playbackState = controller.playbackState
        val isPlaying = playbackState?.state == PlaybackState.STATE_PLAYING
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() } ?: "Sedang memutar"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?.takeIf { it.isNotBlank() }
            ?: controller.packageName.substringAfterLast('.')
        val art = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)

        _mediaState.value = MediaPlaybackState(
            hasListenerAccess = hasAccess,
            hasActiveSession = true,
            title = title,
            artist = artist,
            packageName = controller.packageName,
            albumArt = art,
            isPlaying = isPlaying,
            positionMs = calculatePosition(playbackState, duration),
            durationMs = duration
        )

        if (isPlaying) startProgressTicker() else stopProgressTicker()
    }

    private fun calculatePosition(state: PlaybackState?, durationMs: Long): Long {
        if (state == null) return 0L
        val pos = if (state.state == PlaybackState.STATE_PLAYING && state.lastPositionUpdateTime > 0L) {
            val delta = SystemClock.elapsedRealtime() - state.lastPositionUpdateTime
            state.position + (delta * state.playbackSpeed).toLong()
        } else {
            state.position
        }
        return if (durationMs > 0L) pos.coerceIn(0L, durationMs) else pos.coerceAtLeast(0L)
    }

    private fun startProgressTicker() {
        if (progressJob?.isActive == true) return
        progressJob = viewModelScope.launch {
            while (isActive) {
                delay(500L)
                val controller = boundController ?: break
                val playback = controller.playbackState ?: break
                val duration = _mediaState.value.durationMs
                _mediaState.value = _mediaState.value.copy(
                    positionMs = calculatePosition(playback, duration)
                )
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun detachController() {
        stopProgressTicker()
        runCatching { boundController?.unregisterCallback(controllerCallback) }
        boundController = null
    }

    override fun onCleared() {
        detachController()
        super.onCleared()
    }
}
