package com.fluentlauncher.win11.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluentlauncher.win11.data.model.FluentAccentPresets
import com.fluentlauncher.win11.data.model.LauncherSettings

@Composable
fun LauncherSettingsSheet(
    visible: Boolean,
    settings: LauncherSettings,
    hasMediaAccess: Boolean,
    hasAccessibilityEnabled: Boolean,
    onOpenAndroidSettings: () -> Unit,
    onPickWallpaper: () -> Unit,
    onResetWallpaper: () -> Unit,
    onAccentSelected: (Long) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onBlurRadiusChange: (Int) -> Unit,
    onDarkGlassToggle: (Boolean) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenMediaAccessSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (settings.isDarkGlass) Color.White else Color(0xFF141821)
    val subColor = contentColor.copy(alpha = 0.68f)
    val accent = Color(settings.accentColorHex)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AcrylicSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .clickable(enabled = false) {},
                cornerRadius = 24.dp,
                opacityBoost = 0.30f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pengaturan Launcher",
                            style = MaterialTheme.typography.titleLarge,
                            color = contentColor
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = subColor)
                        }
                    }

                    SettingsRowCard(
                        icon = Icons.Rounded.Settings,
                        title = "Pengaturan Sistem Android",
                        subtitle = "Wi-Fi, Bluetooth, layar, penyimpanan & baterai",
                        accent = accent,
                        contentColor = contentColor,
                        subColor = subColor,
                        onClick = onOpenAndroidSettings
                    )

                    SectionHeader("Wallpaper", subColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SettingsActionButton(
                            icon = Icons.Rounded.Wallpaper,
                            label = "Pilih Galeri",
                            background = accent,
                            contentColor = Color.White,
                            onClick = onPickWallpaper,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsActionButton(
                            icon = Icons.Rounded.Refresh,
                            label = "Default Bloom",
                            background = contentColor.copy(alpha = 0.14f),
                            contentColor = contentColor,
                            onClick = onResetWallpaper,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SectionHeader("Warna Aksen Tile", subColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FluentAccentPresets.forEach { hex ->
                            val selected = settings.accentColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (selected) 2.5.dp else 0.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onAccentSelected(hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    SectionHeader("Tampilan Acrylic Glass", subColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(contentColor.copy(alpha = 0.08f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mode Kaca Gelap", color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Sesuaikan kontras teks & tile", color = subColor, fontSize = 11.sp)
                        }
                        Switch(
                            checked = settings.isDarkGlass,
                            onCheckedChange = onDarkGlassToggle,
                            colors = SwitchDefaults.colors(checkedTrackColor = accent)
                        )
                    }

                    SliderRow(
                        label = "Opasitas Tile",
                        valueText = "${(settings.tileOpacity * 100).toInt()}%",
                        value = settings.tileOpacity,
                        range = 0.08f..0.60f,
                        accent = accent,
                        contentColor = contentColor,
                        onValueChange = onOpacityChange
                    )

                    SliderRow(
                        label = "Intensitas Blur Acrylic",
                        valueText = "${settings.blurRadius}",
                        value = settings.blurRadius.toFloat(),
                        range = 6f..28f,
                        accent = accent,
                        contentColor = contentColor,
                        onValueChange = { onBlurRadiusChange(it.toInt()) }
                    )

                    SliderRow(
                        label = "Radius Sudut Tile",
                        valueText = "${settings.tileCornerRadiusDp.toInt()}dp",
                        value = settings.tileCornerRadiusDp,
                        range = 12f..26f,
                        accent = accent,
                        contentColor = contentColor,
                        onValueChange = onCornerRadiusChange
                    )

                    SectionHeader("Integrasi Sistem", subColor)
                    SettingsRowCard(
                        icon = Icons.Rounded.Home,
                        title = "Jadikan Launcher Default",
                        subtitle = "Atur sebagai layar utama tombol Home",
                        accent = accent,
                        contentColor = contentColor,
                        subColor = subColor,
                        onClick = onSetDefaultLauncher
                    )
                    SettingsRowCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Akses Pemutar Musik",
                        subtitle = if (hasMediaAccess) "Aktif" else "Ketuk untuk mengizinkan Notification Access",
                        accent = if (hasMediaAccess) Color(0xFF10B981) else accent,
                        contentColor = contentColor,
                        subColor = subColor,
                        onClick = onOpenMediaAccessSettings
                    )
                    SettingsRowCard(
                        icon = Icons.Rounded.AccessibilityNew,
                        title = "Akses Task View (Recent Apps)",
                        subtitle = if (hasAccessibilityEnabled) "Aktif" else "Opsional: aktifkan di Aksesibilitas",
                        accent = if (hasAccessibilityEnabled) Color(0xFF10B981) else accent,
                        contentColor = contentColor,
                        subColor = subColor,
                        onClick = onOpenAccessibilitySettings
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = color
    )
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    contentColor: Color,
    subColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(contentColor.copy(alpha = 0.08f))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = subColor, fontSize = 11.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = subColor)
    }
}

@Composable
private fun SettingsActionButton(
    icon: ImageVector,
    label: String,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(label, color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    contentColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = contentColor.copy(alpha = 0.20f)
            )
        )
    }
}
