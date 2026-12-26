package com.ourkode.tozocontrol

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ourkode.tozocontrol.data.AppPreferencesRepository
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.data.AppUpdater
import com.ourkode.tozocontrol.theme.TOZOControlTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefsRepo = AppPreferencesRepository.getInstance(applicationContext)
        val appUpdater = AppUpdater.getInstance(applicationContext)

        enableEdgeToEdge()
        setContent {
            val settings by prefsRepo.settings.collectAsStateWithLifecycle()
            val otaState by appUpdater.state.collectAsStateWithLifecycle()
            val isSystemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> isSystemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            TOZOControlTheme(
                themeMode = settings.themeMode,
                interfaceStyle = settings.interfaceStyle,
                appearance = settings.appearance,
                dynamicColorEnabled = settings.dynamicColorEnabled,
                amoledEnabled = settings.amoledEnabled,
                hapticEnabled = settings.hapticEnabled,
                focusModeEnabled = settings.focusModeEnabled
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation(
                        appSettings = settings,
                        otaState = otaState,
                        onInterfaceStyleChange = { prefsRepo.setInterfaceStyle(it) },
                        onThemeModeChange = { prefsRepo.setThemeMode(it) },
                        onAppearanceChange = { prefsRepo.setAppearance(it) },
                        onDynamicColorChange = { prefsRepo.setDynamicColorEnabled(it) },
                        onAmoledChange = { prefsRepo.setAmoledEnabled(it) },
                        onHapticChange = { prefsRepo.setHapticEnabled(it) },
                        onFocusModeChange = { prefsRepo.setFocusModeEnabled(it) },
                        onSimulationChange = { prefsRepo.setDebugSimulationEnabled(it) },
                        onCheckUpdate = { appUpdater.checkForUpdate() },
                        onDownloadUpdate = { appUpdater.downloadAndVerify(it) },
                        onCancelUpdate = { appUpdater.cancelDownload() },
                        onInstallUpdate = { appUpdater.installApk(it) },
                        onDiscardUpdate = { appUpdater.discardDownloadedApk() },
                        onDismissUpdateResult = { appUpdater.dismissResult() },
                        canRequestPackageInstalls = { appUpdater.canRequestPackageInstalls() },
                        onOpenInstallPermission = {
                            runCatching { startActivity(appUpdater.createInstallUnknownAppsIntent()) }
                        },
                        onOpenAppSettings = {
                            runCatching { startActivity(appUpdater.createAppInfoIntent()) }
                        },
                        onOpenReleasePage = { url ->
                            appUpdater.createReleasePageIntent(url)?.let { intent ->
                                runCatching { startActivity(intent) }
                            }
                        }
                    )
                }
            }
        }
    }
}
