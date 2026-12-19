package com.fluentlauncher.win11.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.fluentlauncher.win11.data.model.SystemTrayState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun rememberSystemTrayState(): State<SystemTrayState> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(readInitialStatus(context)) }

    DisposableEffect(context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        fun updateClock() {
            val (time, header) = formatClockAndHeader(context)
            state.value = state.value.copy(timeText = time, dateHeaderText = header)
        }

        fun updateAudio() {
            val ringer = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
            val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
            val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
            state.value = state.value.copy(
                ringerMode = ringer,
                mediaVolumePercent = ((curVol * 100f) / maxVol).toInt()
            )
        }

        fun updateNetwork() {
            val caps = connectivityManager?.getNetworkCapabilities(connectivityManager.activeNetwork)
            state.value = state.value.copy(
                isWifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true,
                isMobileConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            )
        }

        val statusReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    Intent.ACTION_DATE_CHANGED -> updateClock()

                    Intent.ACTION_BATTERY_CHANGED -> {
                        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL
                        state.value = state.value.copy(
                            batteryPercent = if (level >= 0) (level * 100 / scale) else state.value.batteryPercent,
                            isCharging = charging
                        )
                    }

                    AudioManager.RINGER_MODE_CHANGED_ACTION,
                    "android.media.VOLUME_CHANGED_ACTION" -> updateAudio()
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }

        ContextCompat.registerReceiver(
            context,
            statusReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = updateNetwork()
            override fun onLost(network: Network) = updateNetwork()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) = updateNetwork()
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { connectivityManager?.registerNetworkCallback(request, networkCallback) }

        updateClock()
        updateAudio()
        updateNetwork()

        onDispose {
            runCatching { context.unregisterReceiver(statusReceiver) }
            runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
        }
    }

    return state
}

private fun readInitialStatus(context: Context): SystemTrayState {
    val (time, header) = formatClockAndHeader(context)
    return SystemTrayState(timeText = time, dateHeaderText = header)
}

private fun formatClockAndHeader(context: Context): Pair<String, String> {
    val now = Date()
    val timePattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
    val timeText = SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    val dateText = SimpleDateFormat("EEEE, MMMM d", Locale.ENGLISH).format(now)
    return timeText to "$timeText • $dateText"
}
