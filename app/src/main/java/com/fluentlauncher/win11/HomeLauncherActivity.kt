package com.fluentlauncher.win11

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fluentlauncher.win11.data.service.PackageChangeReceiver
import com.fluentlauncher.win11.ui.screens.HomeScreen
import com.fluentlauncher.win11.ui.theme.Win11FluentTheme
import com.fluentlauncher.win11.ui.viewmodel.AppListViewModel
import com.fluentlauncher.win11.ui.viewmodel.LauncherSettingsViewModel
import com.fluentlauncher.win11.ui.viewmodel.MusicViewModel

class HomeLauncherActivity : ComponentActivity() {

    private val appListViewModel: AppListViewModel by viewModels()
    private val musicViewModel: MusicViewModel by viewModels()
    private val settingsViewModel: LauncherSettingsViewModel by viewModels()

    private val homeResetSignal = mutableIntStateOf(0)
    private var packageChangeReceiver: PackageChangeReceiver? = null

    private val wallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            settingsViewModel.pickCustomWallpaper(uri)
        }
    }

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // User finished default Home role dialog
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        packageChangeReceiver = PackageChangeReceiver.register(this) {
            appListViewModel.refreshApps()
        }

        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !settings.isDarkGlass
                controller.isAppearanceLightNavigationBars = !settings.isDarkGlass
            }

            Win11FluentTheme(
                darkGlass = settings.isDarkGlass,
                accentColor = Color(settings.accentColorHex)
            ) {
                HomeScreen(
                    appListViewModel = appListViewModel,
                    musicViewModel = musicViewModel,
                    settingsViewModel = settingsViewModel,
                    homeResetSignal = homeResetSignal.intValue,
                    onPickWallpaper = {
                        wallpaperPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSetDefaultLauncher = ::promptSetDefaultLauncher
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        musicViewModel.refreshAccessStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeResetSignal.intValue += 1
        }
    }

    override fun onDestroy() {
        packageChangeReceiver?.let {
            runCatching { unregisterReceiver(it) }
        }
        packageChangeReceiver = null
        super.onDestroy()
    }

    private fun promptSetDefaultLauncher() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                roleRequestLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }
    }
}
