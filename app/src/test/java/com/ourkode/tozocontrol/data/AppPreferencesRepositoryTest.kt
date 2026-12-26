package com.ourkode.tozocontrol.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.ourkode.tozocontrol.Equalizer
import com.ourkode.tozocontrol.Main
import com.ourkode.tozocontrol.Settings
import com.ourkode.tozocontrol.SettingsAbout
import com.ourkode.tozocontrol.SettingsAppearance
import com.ourkode.tozocontrol.SettingsBehavior
import com.ourkode.tozocontrol.SettingsDebug
import com.ourkode.tozocontrol.SettingsUpdates
import com.ourkode.tozocontrol.theme.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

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
        assertNotNull(SettingsAppearance)
        assertNotNull(SettingsBehavior)
        assertNotNull(SettingsUpdates)
        assertNotNull(SettingsDebug)
        assertNotNull(SettingsAbout)
    }

    @Test
    fun defaultSettings_hasSensibleDefaults() {
        val settings = AppSettings()
        assertEquals(AppThemeMode.SYSTEM, settings.themeMode)
        assertEquals(AppInterfaceStyle.WAYBILL, settings.interfaceStyle)
        assertEquals(AppAppearance.WAYBILL, settings.appearance)
        assertEquals(false, settings.dynamicColorEnabled)
        assertEquals(false, settings.amoledEnabled)
        assertTrue(settings.hapticEnabled)
        assertEquals(false, settings.focusModeEnabled)
        assertEquals(false, settings.debugSimulationEnabled)
    }

    @Test
    fun appInterfaceStyle_resolvesKnownAndFallsBackToWaybill() {
        assertEquals(
            listOf("WAYBILL", "MATERIAL3", "DECK"),
            AppInterfaceStyle.entries.map { it.name }
        )
        assertEquals(AppInterfaceStyle.WAYBILL, resolveStoredInterfaceStyle("WAYBILL"))
        assertEquals(AppInterfaceStyle.MATERIAL3, resolveStoredInterfaceStyle("MATERIAL3"))
        assertEquals(AppInterfaceStyle.DECK, resolveStoredInterfaceStyle("DECK"))
        assertEquals(AppInterfaceStyle.WAYBILL, resolveStoredInterfaceStyle("UNKNOWN"))
        assertEquals(AppInterfaceStyle.WAYBILL, resolveStoredInterfaceStyle(null))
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

    @Test
    fun appAppearance_resolvesKnownAndFallsBackToWaybill() {
        assertEquals(
            listOf("WAYBILL", "BLUEPRINT", "ARCHIVE", "STUDIO", "MONOGRAPH"),
            AppAppearance.entries.map { it.name }
        )
        assertEquals(AppAppearance.BLUEPRINT, resolveStoredAppearance("BLUEPRINT"))
        assertEquals(AppAppearance.ARCHIVE, resolveStoredAppearance("ARCHIVE"))
        assertEquals(AppAppearance.STUDIO, resolveStoredAppearance("STUDIO"))
        assertEquals(AppAppearance.MONOGRAPH, resolveStoredAppearance("MONOGRAPH"))
        assertEquals(AppAppearance.WAYBILL, resolveStoredAppearance("LEGACY_PALETTE"))
        assertEquals(AppAppearance.WAYBILL, resolveStoredAppearance(null))
    }

    @Test
    fun allAppearances_supportAmoledAndMeetWcagAaContrast() {
        AppAppearance.entries.forEach { edition ->
            val light = resolveWaybillColors(edition, isDark = false, isAmoled = false)
            val dark = resolveWaybillColors(edition, isDark = true, isAmoled = false)
            val amoled = resolveWaybillColors(edition, isDark = true, isAmoled = true)

            assertEquals(Color(0xFF000000), amoled.paper)
            assertEquals(Color(0xFF0D0E0E), amoled.paperTint)
            assertEquals(dark.ink, amoled.ink)

            listOf(light, dark, amoled).forEach { wb ->
                assertTrue("${edition.name} ink/paper", contrastRatio(wb.ink, wb.paper) >= 4.5)
                assertTrue("${edition.name} muted/paper", contrastRatio(wb.muted, wb.paper) >= 4.5)
                assertTrue("${edition.name} muted/tint", contrastRatio(wb.muted, wb.paperTint) >= 4.5)
                assertTrue("${edition.name} onRed/red", contrastRatio(wb.onRed, wb.red) >= 4.5)
                assertTrue("${edition.name} redText/paper", contrastRatio(wb.redText, wb.paper) >= 4.5)
                assertTrue("${edition.name} blue/paper", contrastRatio(wb.blue, wb.paper) >= 4.5)
                assertTrue("${edition.name} onBlue/blue", contrastRatio(wb.onBlue, wb.blue) >= 4.5)
                assertTrue("${edition.name} green/paper", contrastRatio(wb.green, wb.paper) >= 4.5)
                assertTrue("${edition.name} amber/paper", contrastRatio(wb.amber, wb.paper) >= 4.5)
                assertTrue("${edition.name} error/paper", contrastRatio(wb.error, wb.paper) >= 4.5)
                assertTrue("${edition.name} offline/paper", contrastRatio(wb.offline, wb.paper) >= 4.5)
            }
        }
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.04045) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = relativeLuminance(a)
        val l2 = relativeLuminance(b)
        val hi = maxOf(l1, l2)
        val lo = minOf(l1, l2)
        return (hi + 0.05) / (lo + 0.05)
    }
}
