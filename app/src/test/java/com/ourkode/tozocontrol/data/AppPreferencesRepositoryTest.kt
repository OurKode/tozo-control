package com.ourkode.tozocontrol.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.ourkode.tozocontrol.Equalizer
import com.ourkode.tozocontrol.Main
import com.ourkode.tozocontrol.Settings
import com.ourkode.tozocontrol.theme.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPreferencesRepositoryTest {

    @Test
    fun appThemeMode_hasSystemLightDarkEntriesOnly() {
        val modes = AppThemeMode.entries.map { it.name }
        assertEquals(listOf("SYSTEM", "LIGHT", "DARK"), modes)
    }

    @Test
    fun legacyAmoledTheme_migratesToDarkWithAmoledEnabled() {
        assertEquals(AppThemeMode.DARK, resolveStoredThemeMode("AMOLED"))
        assertTrue(isLegacyAmoledTheme("AMOLED"))
        assertEquals(AppThemeMode.LIGHT, resolveStoredThemeMode("LIGHT"))
        assertEquals(AppThemeMode.SYSTEM, resolveStoredThemeMode("UNKNOWN"))
        assertEquals(AppThemeMode.SYSTEM, resolveStoredThemeMode(null))
    }

    @Test
    fun amoledScheme_usesPureZeroNitBlack() {
        assertEquals(Color(0xFF000000), AmoledColorScheme.background)
        assertEquals(Color(0xFF000000), AmoledColorScheme.surface)
        assertEquals(Color(0xFF0D0E0E), AmoledColorScheme.surfaceVariant)
        assertEquals(Color(0xFF242625), AmoledColorScheme.outlineVariant)
        assertEquals(Color(0xFF000000), AmoledWaybill.paper)
        assertEquals(Color(0xFFE8E6DE), AmoledWaybill.ink)
    }

    @Test
    fun darkAndLightSchemes_areFirstClassWaybillPalettes() {
        assertEquals(Color(0xFFEFEEE8), PaperColorScheme.background)
        assertEquals(Color(0xFF141513), PaperColorScheme.onBackground)
        assertEquals(Color(0xFF16181A), CarbonColorScheme.background)
        assertEquals(Color(0xFFE8E6DE), CarbonColorScheme.onBackground)
        assertEquals(Color(0xFFD6331F), PaperWaybill.red)
        assertEquals(Color(0xFF2B4FD8), PaperWaybill.blue)
    }

    @Test
    fun toAmoled_convertsAnySchemeToPureBlack() {
        val amoled = CarbonColorScheme.toAmoled()
        assertEquals(Color(0xFF000000), amoled.background)
        assertEquals(Color(0xFF000000), amoled.surface)
        assertEquals(Color(0xFF0D0E0E), amoled.surfaceVariant)
        assertEquals(Color(0xFF242625), amoled.outlineVariant)
    }

    @Test
    fun navigationKeys_containControlsEqualizerAndSettings() {
        assertNotNull(Main)
        assertNotNull(Equalizer)
        assertNotNull(Settings)
    }

    @Test
    fun defaultSettings_hasSensibleDefaults() {
        val settings = AppSettings()
        assertEquals(AppThemeMode.SYSTEM, settings.themeMode)
        assertEquals(false, settings.amoledEnabled)
        assertTrue(settings.hapticEnabled)
        assertEquals(false, settings.focusModeEnabled)
        assertEquals(false, settings.debugSimulationEnabled)
    }

    @Test
    fun typography_hasCompleteMaterial3Ramp() {
        assertNotNull(Typography.displayLarge)
        assertNotNull(Typography.headlineMedium)
        assertNotNull(Typography.titleLarge)
        assertNotNull(Typography.titleMedium)
        assertNotNull(Typography.titleSmall)
        assertNotNull(Typography.bodyLarge)
        assertNotNull(Typography.bodyMedium)
        assertNotNull(Typography.bodySmall)
        assertNotNull(Typography.labelLarge)
        assertNotNull(Typography.labelMedium)
        assertNotNull(Typography.labelSmall)
    }

    @Test
    fun telemetryTypography_usesMonospaceFont() {
        assertEquals(FontFamily.Monospace, TelemetryValueStyle.fontFamily)
        assertEquals(FontFamily.Monospace, TelemetryLabelStyle.fontFamily)
        assertEquals(FontFamily.Monospace, WaybillLabelStyle.fontFamily)
    }
}
