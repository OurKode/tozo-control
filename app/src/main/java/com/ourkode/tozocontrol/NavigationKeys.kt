package com.ourkode.tozocontrol

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data object Equalizer : NavKey

@Serializable data object Settings : NavKey

@Serializable data object SettingsAppearance : NavKey

@Serializable data object SettingsBehavior : NavKey

@Serializable data object SettingsUpdates : NavKey

@Serializable data object SettingsDebug : NavKey

@Serializable data object SettingsAbout : NavKey
