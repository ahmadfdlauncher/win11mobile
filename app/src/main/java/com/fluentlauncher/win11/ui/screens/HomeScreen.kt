package com.fluentlauncher.win11.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fluentlauncher.win11.data.model.AppCategory
import com.fluentlauncher.win11.data.service.LauncherAccessibilityService
import com.fluentlauncher.win11.ui.components.AcrylicBackdropData
import com.fluentlauncher.win11.ui.components.AppDrawerSheet
import com.fluentlauncher.win11.ui.components.CategoryFolderDialog
import com.fluentlauncher.win11.ui.components.ClockHeader
import com.fluentlauncher.win11.ui.components.CustomWallpaper
import com.fluentlauncher.win11.ui.components.LauncherSettingsSheet
import com.fluentlauncher.win11.ui.components.LocalAcrylicBackdrop
import com.fluentlauncher.win11.ui.components.Taskbar
import com.fluentlauncher.win11.ui.components.TileGrid
import com.fluentlauncher.win11.ui.viewmodel.AppListViewModel
import com.fluentlauncher.win11.ui.viewmodel.LauncherSettingsViewModel
import com.fluentlauncher.win11.ui.viewmodel.MusicViewModel
import com.fluentlauncher.win11.util.rememberSystemTrayState

@Composable
fun HomeScreen(
    appListViewModel: AppListViewModel,
    musicViewModel: MusicViewModel,
    settingsViewModel: LauncherSettingsViewModel,
    homeResetSignal: Int,
    onPickWallpaper: () -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    val context = LocalContext.current
    val appState by appListViewModel.uiState.collectAsStateWithLifecycle()
    val mediaState by musicViewModel.mediaState.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val wallpaperState by settingsViewModel.wallpaperState.collectAsStateWithLifecycle()
    val trayState by rememberSystemTrayState()

    var drawerOpen by remember { mutableStateOf(false) }
    var autoFocusSearch by remember { mutableStateOf(false) }
    var openFolderCategory by remember { mutableStateOf<AppCategory?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }

    val hasAnyOverlay = drawerOpen || openFolderCategory != null || settingsOpen

    LaunchedEffect(homeResetSignal) {
        if (homeResetSignal > 0) {
            drawerOpen = false
            openFolderCategory = null
            settingsOpen = false
            appListViewModel.resetDrawerFilters()
        }
    }

    BackHandler(enabled = hasAnyOverlay) {
        when {
            settingsOpen -> settingsOpen = false
            openFolderCategory != null -> openFolderCategory = null
            drawerOpen -> {
                drawerOpen = false
                appListViewModel.resetDrawerFilters()
            }
        }
    }
    BackHandler(enabled = !hasAnyOverlay) {
        // Intentional no-op: home launcher must not finish on Back
    }

    val blurredImageBitmap = remember(wallpaperState.blurredBitmap) {
        wallpaperState.blurredBitmap?.asImageBitmap()
    }
    val accentColor = Color(settings.accentColorHex)

    val backdropData = remember(blurredImageBitmap, rootSize, settings.isDarkGlass, settings.tileOpacity) {
        AcrylicBackdropData(
            blurredBitmap = blurredImageBitmap,
            rootSize = rootSize,
            isDarkGlass = settings.isDarkGlass,
            baseOpacity = settings.tileOpacity
        )
    }

    CompositionLocalProvider(LocalAcrylicBackdrop provides backdropData) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { rootSize = it }
        ) {
            CustomWallpaper(
                sharpBitmap = wallpaperState.sharpBitmap,
                isDarkGlass = settings.isDarkGlass
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                ClockHeader(
                    dateHeaderText = trayState.dateHeaderText,
                    isDarkGlass = settings.isDarkGlass
                )

                Spacer(modifier = Modifier.height(10.dp))

                TileGrid(
                    appState = appState,
                    mediaState = mediaState,
                    accentColor = accentColor,
                    isDarkGlass = settings.isDarkGlass,
                    cornerRadius = settings.tileCornerRadiusDp.dp,
                    onOpenCategory = { category -> openFolderCategory = category },
                    onOpenAllApps = {
                        autoFocusSearch = false
                        appListViewModel.resetDrawerFilters()
                        drawerOpen = true
                    },
                    onOpenSettings = { settingsOpen = true },
                    onPlayPause = musicViewModel::togglePlayPause,
                    onSkipNext = musicViewModel::skipNext,
                    onSkipPrevious = musicViewModel::skipPrevious,
                    onOpenPlayer = musicViewModel::openActivePlayer,
                    onRequestMediaAccess = musicViewModel::openNotificationAccessSettings,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Taskbar(
                    trayState = trayState,
                    isDarkGlass = settings.isDarkGlass,
                    isStartOpen = drawerOpen,
                    onStartClick = {
                        if (drawerOpen) {
                            drawerOpen = false
                            appListViewModel.resetDrawerFilters()
                        } else {
                            autoFocusSearch = false
                            appListViewModel.resetDrawerFilters()
                            drawerOpen = true
                        }
                    },
                    onSearchClick = {
                        autoFocusSearch = true
                        appListViewModel.resetDrawerFilters()
                        drawerOpen = true
                    },
                    onTaskViewClick = {
                        if (!LauncherAccessibilityService.openRecents()) {
                            Toast.makeText(
                                context,
                                "Aktifkan layanan 'Fluent 11 Task View' di Pengaturan Aksesibilitas",
                                Toast.LENGTH_LONG
                            ).show()
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    },
                    onPinnedClick = appListViewModel::launchPinnedShortcut
                )
            }

            val folderApps = when (openFolderCategory) {
                AppCategory.SYSTEM -> appState.coreUtilityApps
                AppCategory.SOCIAL -> appState.socialApps
                AppCategory.CHAT -> appState.chatApps
                else -> emptyList()
            }
            CategoryFolderDialog(
                category = openFolderCategory,
                apps = folderApps,
                allSystemApps = appState.systemApps,
                accentColor = accentColor,
                isDarkGlass = settings.isDarkGlass,
                onLaunchApp = {
                    openFolderCategory = null
                    appListViewModel.launchApp(it)
                },
                onOpenAppInfo = appListViewModel::openAppInfo,
                onDismiss = { openFolderCategory = null },
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )

            AppDrawerSheet(
                visible = drawerOpen,
                apps = appState.filteredDrawerApps,
                searchQuery = appState.searchQuery,
                activeFilter = appState.activeDrawerFilter,
                autoFocusSearch = autoFocusSearch,
                accentColor = accentColor,
                isDarkGlass = settings.isDarkGlass,
                onSearchChange = appListViewModel::updateSearchQuery,
                onFilterChange = appListViewModel::setDrawerFilter,
                onLaunchApp = {
                    drawerOpen = false
                    appListViewModel.resetDrawerFilters()
                    appListViewModel.launchApp(it)
                },
                onOpenAppInfo = appListViewModel::openAppInfo,
                onUninstallApp = appListViewModel::uninstallApp,
                onDismiss = {
                    drawerOpen = false
                    appListViewModel.resetDrawerFilters()
                },
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )

            LauncherSettingsSheet(
                visible = settingsOpen,
                settings = settings,
                hasMediaAccess = mediaState.hasListenerAccess,
                hasAccessibilityEnabled = LauncherAccessibilityService.isEnabled,
                onOpenAndroidSettings = {
                    settingsOpen = false
                    appListViewModel.openAndroidSettings()
                },
                onPickWallpaper = onPickWallpaper,
                onResetWallpaper = settingsViewModel::resetWallpaper,
                onAccentSelected = settingsViewModel::setAccentColor,
                onOpacityChange = settingsViewModel::setTileOpacity,
                onBlurRadiusChange = settingsViewModel::setBlurRadius,
                onDarkGlassToggle = settingsViewModel::setDarkGlass,
                onCornerRadiusChange = settingsViewModel::setCornerRadius,
                onSetDefaultLauncher = onSetDefaultLauncher,
                onOpenMediaAccessSettings = musicViewModel::openNotificationAccessSettings,
                onOpenAccessibilitySettings = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                },
                onDismiss = { settingsOpen = false },
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        }
    }
}
