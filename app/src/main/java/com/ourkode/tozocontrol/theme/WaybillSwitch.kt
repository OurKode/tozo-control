package com.ourkode.tozocontrol.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Square Dispatch Waybill switch: a hard-edged 52x28dp track with a sliding
 * square thumb inside a 48dp-tall touch target. Replaces the rounded Material
 * pill so switches match the printed-console geometry and remain legible when
 * disabled in Carbon and AMOLED schemes.
 */
@Composable
fun WaybillSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    checkedTrackColor: Color = WaybillTheme.colors.red,
    checkedThumbColor: Color = WaybillTheme.colors.onRed,
    uncheckedTrackColor: Color = WaybillTheme.colors.paper,
    uncheckedThumbColor: Color = WaybillTheme.colors.ink,
    activeBorderColor: Color = WaybillTheme.colors.ink,
    disabledTrackColor: Color = WaybillTheme.colors.paperTint,
    disabledThumbColor: Color = WaybillTheme.colors.muted,
    disabledBorderColor: Color = WaybillTheme.colors.hairline
) {
    val motionEnabled = rememberMotionEnabled()
    val targetTrack = when {
        !enabled -> disabledTrackColor
        checked -> checkedTrackColor
        else -> uncheckedTrackColor
    }
    val targetThumb = when {
        !enabled -> disabledThumbColor
        checked -> checkedThumbColor
        else -> uncheckedThumbColor
    }
    val targetBorder = if (enabled) activeBorderColor else disabledBorderColor
    val trackColor by animateWaybillColor(targetTrack, motionEnabled, 150, "switchTrack")
    val thumbColor by animateWaybillColor(targetThumb, motionEnabled, 150, "switchThumb")
    val borderColor by animateWaybillColor(targetBorder, motionEnabled, 150, "switchBorder")

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 28.dp else 4.dp,
        animationSpec = if (motionEnabled) tween(150) else snap(),
        label = "switchThumbOffset"
    )

    val trackBox: @Composable (Modifier) -> Unit = { boxModifier ->
        Box(
            modifier = boxModifier
                .size(width = 52.dp, height = 28.dp)
                .clip(RectangleShape)
                .background(trackColor)
                .border(1.5.dp, borderColor)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 4.dp)
                    .size(20.dp)
                    .clip(RectangleShape)
                    .background(thumbColor)
            )
        }
    }

    if (onCheckedChange != null) {
        Box(
            modifier = modifier
                .size(width = 56.dp, height = 48.dp)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            trackBox(Modifier)
        }
    } else {
        trackBox(modifier)
    }
}
