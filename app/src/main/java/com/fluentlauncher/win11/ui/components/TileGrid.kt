package com.fluentlauncher.win11.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluentlauncher.win11.data.model.AppCategory
import com.fluentlauncher.win11.data.model.AppInfo
import com.fluentlauncher.win11.data.model.MediaPlaybackState
import com.fluentlauncher.win11.ui.viewmodel.AppListUiState
import com.google.accompanist.drawablepainter.rememberDrawablePainter

@Composable
fun TileGrid(
    appState: AppListUiState,
    mediaState: MediaPlaybackState,
    accentColor: Color,
    isDarkGlass: Boolean,
    cornerRadius: Dp,
    onOpenCategory: (AppCategory) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onOpenPlayer: () -> Unit,
    onRequestMediaAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 14.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            FluentFolderTile(
                title = "Aplikasi Sistem",
                subtitle = "${appState.coreUtilityApps.size} utilitas",
                icon = Icons.Rounded.Tune,
                badgeColor = Color(0xFF4CC2FF),
                previewApps = appState.coreUtilityApps.take(4),
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onClick = { onOpenCategory(AppCategory.SYSTEM) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            FluentFolderTile(
                title = "Aplikasi Instalan",
                subtitle = "${appState.allApps.size} aplikasi",
                icon = Icons.Rounded.Apps,
                badgeColor = accentColor,
                previewApps = appState.allApps.take(4),
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onClick = onOpenAllApps,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            FluentActionTile(
                title = "Pengaturan",
                subtitle = "Sistem & Tema",
                icon = Icons.Rounded.Settings,
                badgeColor = Color(0xFF8A9AB8),
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onClick = onOpenSettings,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            FluentFolderTile(
                title = "Media Sosial",
                subtitle = "${appState.socialApps.size} aplikasi",
                icon = Icons.Rounded.Groups,
                badgeColor = Color(0xFFE74856),
                previewApps = appState.socialApps.take(4),
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onClick = { onOpenCategory(AppCategory.SOCIAL) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            FluentFolderTile(
                title = "Chat & Pesan",
                subtitle = "${appState.chatApps.size} aplikasi",
                icon = Icons.Rounded.ChatBubble,
                badgeColor = Color(0xFF10B981),
                previewApps = appState.chatApps.take(4),
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onClick = { onOpenCategory(AppCategory.CHAT) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            MusicWidget(
                state = mediaState,
                accentColor = accentColor,
                isDarkGlass = isDarkGlass,
                cornerRadius = cornerRadius,
                onPlayPause = onPlayPause,
                onNext = onSkipNext,
                onPrevious = onSkipPrevious,
                onOpenPlayer = onOpenPlayer,
                onRequestMediaAccess = onRequestMediaAccess,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun FluentFolderTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    previewApps: List<AppInfo>,
    isDarkGlass: Boolean,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isDarkGlass) Color.White else Color(0xFF141821)
    val subColor = contentColor.copy(alpha = 0.70f)

    AcrylicSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        interactive = true,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeColor.copy(alpha = if (isDarkGlass) 0.28f else 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isDarkGlass) Color.White else badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (previewApps.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(contentColor.copy(alpha = 0.08f))
                            .padding(5.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            MiniAppIcon(previewApps.getOrNull(0))
                            MiniAppIcon(previewApps.getOrNull(1))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            MiniAppIcon(previewApps.getOrNull(2))
                            MiniAppIcon(previewApps.getOrNull(3))
                        }
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = subColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FluentActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    isDarkGlass: Boolean,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isDarkGlass) Color.White else Color(0xFF141821)
    val subColor = contentColor.copy(alpha = 0.70f)

    AcrylicSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        interactive = true,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = if (isDarkGlass) 0.30f else 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isDarkGlass) Color.White else Color(0xFF2D3748),
                    modifier = Modifier.size(26.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = subColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MiniAppIcon(app: AppInfo?) {
    if (app != null) {
        Image(
            painter = rememberDrawablePainter(drawable = app.icon),
            contentDescription = null,
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    } else {
        Box(modifier = Modifier.size(16.dp))
    }
}
