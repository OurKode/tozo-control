package com.ourkode.tozocontrol.theme

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.ourkode.tozocontrol.R

enum class UiIcon {
    CONTROLS,
    EQUALIZER,
    SETTINGS,
    BACK,
    CHEVRON_RIGHT,
    APPEARANCE,
    BEHAVIOR,
    UPDATES,
    DEBUG,
    ABOUT,
    ANC,
    TRANSPARENCY,
    WIND,
    LEISURE,
    NORMAL,
    GAME,
    BLUETOOTH
}

/**
 * Renders the 17 app UI icons from bundled Material Symbols VectorDrawables:
 * Sharp when squareCaps is true (Waybill / Studio Deck), Rounded otherwise (Material 3).
 */
@Composable
fun UiVectorIcon(
    icon: UiIcon,
    color: Color,
    modifier: Modifier = Modifier,
    squareCaps: Boolean = false
) {
    Icon(
        painter = painterResource(icon.drawableRes(sharp = squareCaps)),
        contentDescription = null,
        tint = color,
        modifier = modifier
    )
}

@DrawableRes
private fun UiIcon.drawableRes(sharp: Boolean): Int = when (this) {
    UiIcon.CONTROLS -> if (sharp) R.drawable.ic_ui_controls_sharp else R.drawable.ic_ui_controls_rounded
    UiIcon.EQUALIZER -> if (sharp) R.drawable.ic_ui_equalizer_sharp else R.drawable.ic_ui_equalizer_rounded
    UiIcon.SETTINGS -> if (sharp) R.drawable.ic_ui_settings_sharp else R.drawable.ic_ui_settings_rounded
    UiIcon.BACK -> if (sharp) R.drawable.ic_ui_back_sharp else R.drawable.ic_ui_back_rounded
    UiIcon.CHEVRON_RIGHT -> if (sharp) R.drawable.ic_ui_chevron_right_sharp else R.drawable.ic_ui_chevron_right_rounded
    UiIcon.APPEARANCE -> if (sharp) R.drawable.ic_ui_appearance_sharp else R.drawable.ic_ui_appearance_rounded
    UiIcon.BEHAVIOR -> if (sharp) R.drawable.ic_ui_behavior_sharp else R.drawable.ic_ui_behavior_rounded
    UiIcon.UPDATES -> if (sharp) R.drawable.ic_ui_updates_sharp else R.drawable.ic_ui_updates_rounded
    UiIcon.DEBUG -> if (sharp) R.drawable.ic_ui_debug_sharp else R.drawable.ic_ui_debug_rounded
    UiIcon.ABOUT -> if (sharp) R.drawable.ic_ui_about_sharp else R.drawable.ic_ui_about_rounded
    UiIcon.ANC -> if (sharp) R.drawable.ic_ui_anc_sharp else R.drawable.ic_ui_anc_rounded
    UiIcon.TRANSPARENCY -> if (sharp) R.drawable.ic_ui_transparency_sharp else R.drawable.ic_ui_transparency_rounded
    UiIcon.WIND -> if (sharp) R.drawable.ic_ui_wind_sharp else R.drawable.ic_ui_wind_rounded
    UiIcon.LEISURE -> if (sharp) R.drawable.ic_ui_leisure_sharp else R.drawable.ic_ui_leisure_rounded
    UiIcon.NORMAL -> if (sharp) R.drawable.ic_ui_normal_sharp else R.drawable.ic_ui_normal_rounded
    UiIcon.GAME -> if (sharp) R.drawable.ic_ui_game_sharp else R.drawable.ic_ui_game_rounded
    UiIcon.BLUETOOTH -> if (sharp) R.drawable.ic_ui_bluetooth_sharp else R.drawable.ic_ui_bluetooth_rounded
}
