package com.fluentlauncher.win11.ui.components

import android.media.AudioManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluentlauncher.win11.data.model.PinnedShortcutType
import com.fluentlauncher.win11.data.model.SystemTrayState

@Composable
fun Taskbar(
    trayState: SystemTrayState,
    isDarkGlass: Boolean,
    isStartOpen: Boolean,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onTaskViewClick: () -> Unit,
    onPinnedClick: (PinnedShortcutType) -> Unit,
    modifier: Modifier = Modifier
) {
    val iconTint = if (isDarkGlass) Color.White else Color(0xFF141821)

    AcrylicSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .height(60.dp),
        cornerRadius = 22.dp,
        opacityBoost = 0.08f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Centered action group weighted to prevent overlap with System Tray on compact screens
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isStartOpen) Color(0xFF0078D4).copy(alpha = 0.25f) else Color.Transparent
                        )
                        .clickable { onStartClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Windows11Logo(modifier = Modifier.size(21.dp))
                }

                TaskbarIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = iconTint,
                    onClick = onSearchClick
                )

                TaskbarIconButton(
                    icon = Icons.Rounded.Layers,
                    contentDescription = "Task View",
                    tint = iconTint,
                    onClick = onTaskViewClick
                )

                TaskbarIconButton(
                    icon = Icons.Rounded.Phone,
                    contentDescription = "Phone",
                    tint = Color(0xFF34D399),
                    onClick = { onPinnedClick(PinnedShortcutType.PHONE) }
                )

                TaskbarIconButton(
                    icon = Icons.Rounded.Public,
                    contentDescription = "Browser",
                    tint = Color(0xFF60A5FA),
                    onClick = { onPinnedClick(PinnedShortcutType.BROWSER) }
                )

                TaskbarIconButton(
                    icon = Icons.Rounded.CameraAlt,
                    contentDescription = "Camera",
                    tint = if (isDarkGlass) Color(0xFFE2E8F0) else Color(0xFF334155),
                    onClick = { onPinnedClick(PinnedShortcutType.CAMERA) }
                )
            }

            // Right-corner System Tray: Wi-Fi, Volume, Battery, small clock
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val netIcon = when {
                    trayState.isWifiConnected -> Icons.Rounded.Wifi
                    trayState.isMobileConnected -> Icons.Rounded.SignalCellularAlt
                    else -> Icons.Rounded.WifiOff
                }
                Icon(
                    imageVector = netIcon,
                    contentDescription = "Network",
                    tint = iconTint.copy(alpha = 0.85f),
                    modifier = Modifier.size(12.dp)
                )

                val volIcon = when (trayState.ringerMode) {
                    AudioManager.RINGER_MODE_SILENT -> Icons.Rounded.VolumeOff
                    AudioManager.RINGER_MODE_VIBRATE -> Icons.Rounded.Vibration
                    else -> Icons.Rounded.VolumeUp
                }
                Icon(
                    imageVector = volIcon,
                    contentDescription = "Volume",
                    tint = iconTint.copy(alpha = 0.85f),
                    modifier = Modifier.size(12.dp)
                )

                Icon(
                    imageVector = if (trayState.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (trayState.isCharging) Color(0xFF34D399) else iconTint.copy(alpha = 0.85f),
                    modifier = Modifier.size(12.dp)
                )

                Text(
                    text = trayState.timeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iconTint.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
private fun TaskbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun Windows11Logo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.08f
        val tileW = (size.width - gap) / 2f
        val tileH = (size.height - gap) / 2f
        val r = CornerRadius(size.width * 0.08f, size.width * 0.08f)

        val brush = Brush.linearGradient(
            colors = listOf(Color(0xFF4CC2FF), Color(0xFF0078D4)),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        drawRoundRect(brush, Offset(0f, 0f), Size(tileW, tileH), r)
        drawRoundRect(brush, Offset(tileW + gap, 0f), Size(tileW, tileH), r)
        drawRoundRect(brush, Offset(0f, tileH + gap), Size(tileW, tileH), r)
        drawRoundRect(brush, Offset(tileW + gap, tileH + gap), Size(tileW, tileH), r)
    }
}
