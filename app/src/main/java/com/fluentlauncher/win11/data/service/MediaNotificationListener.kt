package com.fluentlauncher.win11.data.service

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MediaSessionBridge {
    private val _activeController = MutableStateFlow<MediaController?>(null)
    val activeController: StateFlow<MediaController?> = _activeController.asStateFlow()

    private val _listenerConnected = MutableStateFlow(false)
    val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

    fun isAccessGranted(context: Context): Boolean {
        return NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)
    }

    fun refreshFromSystem(context: Context) {
        if (!isAccessGranted(context)) {
            _activeController.value = null
            return
        }
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            ?: return
        val component = ComponentName(context, MediaNotificationListener::class.java)
        try {
            val controllers = manager.getActiveSessions(component)
            updateControllers(controllers)
        } catch (_: SecurityException) {
            _activeController.value = null
        }
    }

    internal fun setListenerConnected(connected: Boolean) {
        _listenerConnected.value = connected
        if (!connected) {
            _activeController.value = null
        }
    }

    internal fun updateControllers(controllers: List<MediaController>?) {
        if (controllers.isNullOrEmpty()) {
            _activeController.value = null
            return
        }
        val preferred = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PAUSED ||
                it.playbackState?.state == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        _activeController.value = preferred
    }
}

class MediaNotificationListener : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            MediaSessionBridge.updateControllers(controllers)
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaSessionBridge.setListenerConnected(true)
        registerSessionObserver()
    }

    override fun onListenerDisconnected() {
        unregisterSessionObserver()
        MediaSessionBridge.setListenerConnected(false)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        MediaSessionBridge.refreshFromSystem(this)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        MediaSessionBridge.refreshFromSystem(this)
    }

    override fun onDestroy() {
        unregisterSessionObserver()
        super.onDestroy()
    }

    private fun registerSessionObserver() {
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            ?: return
        sessionManager = manager
        val component = ComponentName(this, MediaNotificationListener::class.java)
        try {
            manager.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            MediaSessionBridge.updateControllers(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            MediaSessionBridge.setListenerConnected(false)
        }
    }

    private fun unregisterSessionObserver() {
        runCatching {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        }
        sessionManager = null
    }
}
