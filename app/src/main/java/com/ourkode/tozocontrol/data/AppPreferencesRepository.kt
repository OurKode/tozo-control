package com.ourkode.tozocontrol.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

internal const val TOZO_PREFS_NAME = "tozo_prefs"
internal const val KEY_DEBUG_SIMULATION_ENABLED = "m3_debug_simulation_enabled"

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val amoledEnabled: Boolean = false,
    val hapticEnabled: Boolean = true,
    val focusModeEnabled: Boolean = false,
    val debugSimulationEnabled: Boolean = false
)

/**
 * Pure mapping of stored theme keys to the current settings model.
 * Legacy `AMOLED` and palette/dynamic-color keys are accepted without crashing.
 */
internal fun resolveStoredThemeMode(rawThemeMode: String?): AppThemeMode {
    return when (rawThemeMode) {
        "SYSTEM" -> AppThemeMode.SYSTEM
        "LIGHT" -> AppThemeMode.LIGHT
        "DARK" -> AppThemeMode.DARK
        "AMOLED" -> AppThemeMode.DARK
        else -> AppThemeMode.SYSTEM
    }
}

internal fun isLegacyAmoledTheme(rawThemeMode: String?): Boolean = rawThemeMode == "AMOLED"

class AppPreferencesRepository private constructor(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(TOZO_PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val rawThemeMode = prefs.getString(KEY_THEME_MODE, null)
        val legacyAmoled = isLegacyAmoledTheme(rawThemeMode)
        val themeMode = when {
            legacyAmoled -> AppThemeMode.DARK
            rawThemeMode != null -> resolveStoredThemeMode(rawThemeMode)
            prefs.contains("dark_mode") ->
                if (prefs.getBoolean("dark_mode", false)) AppThemeMode.DARK else AppThemeMode.LIGHT
            else -> AppThemeMode.SYSTEM
        }
        val amoledEnabled = legacyAmoled || prefs.getBoolean(KEY_AMOLED_ENABLED, false)

        if (legacyAmoled) {
            // Migrate the removed AMOLED theme mode into Dark + AMOLED toggle.
            prefs.edit()
                .putString(KEY_THEME_MODE, AppThemeMode.DARK.name)
                .putBoolean(KEY_AMOLED_ENABLED, true)
                .apply()
        }

        val hapticEnabled = prefs.getBoolean(KEY_HAPTIC_ENABLED, true)
        val focusModeEnabled = prefs.getBoolean(KEY_FOCUS_MODE_ENABLED, false)
        val debugSimulationEnabled = SimulationProvider.SUPPORTED &&
            prefs.getBoolean(KEY_DEBUG_SIMULATION_ENABLED, false)

        return AppSettings(
            themeMode = themeMode,
            amoledEnabled = amoledEnabled,
            hapticEnabled = hapticEnabled,
            focusModeEnabled = focusModeEnabled,
            debugSimulationEnabled = debugSimulationEnabled
        )
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit()
            .putString(KEY_THEME_MODE, mode.name)
            .putBoolean("dark_mode", mode == AppThemeMode.DARK)
            .apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setAmoledEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMOLED_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(amoledEnabled = enabled)
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(hapticEnabled = enabled)
    }

    fun setFocusModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FOCUS_MODE_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(focusModeEnabled = enabled)
    }

    fun setDebugSimulationEnabled(enabled: Boolean) {
        if (!SimulationProvider.SUPPORTED) return
        prefs.edit().putBoolean(KEY_DEBUG_SIMULATION_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(debugSimulationEnabled = enabled)
    }

    companion object {
        private const val KEY_THEME_MODE = "m3_theme_mode"
        private const val KEY_AMOLED_ENABLED = "m3_amoled_enabled"
        private const val KEY_HAPTIC_ENABLED = "m3_haptic_enabled"
        private const val KEY_FOCUS_MODE_ENABLED = "m3_focus_mode_enabled"

        @Volatile
        private var instance: AppPreferencesRepository? = null

        fun getInstance(context: Context): AppPreferencesRepository {
            return instance ?: synchronized(this) {
                instance ?: AppPreferencesRepository(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
