package com.ourkode.tozocontrol.theme

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Dispatch Waybill motion stays mechanical and brief: state restyles in place,
 * and chrome collapses only when toggling Focus Mode. When the platform
 * Remove animations setting is on, transitions become an instant cut.
 */
@Composable
fun rememberMotionEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var enabled by remember(resolver) { mutableStateOf(readMotionEnabled(resolver)) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = readMotionEnabled(resolver)
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}

private fun readMotionEnabled(resolver: ContentResolver): Boolean {
    return try {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    } catch (_: Exception) {
        true
    }
}

fun waybillCollapseEnter(motionEnabled: Boolean): EnterTransition {
    return if (!motionEnabled) {
        EnterTransition.None
    } else {
        expandVertically(
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(durationMillis = 160, easing = LinearOutSlowInEasing)
        )
    }
}

fun waybillCollapseExit(motionEnabled: Boolean): ExitTransition {
    return if (!motionEnabled) {
        ExitTransition.None
    } else {
        shrinkVertically(
            animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)
        ) + fadeOut(
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
        )
    }
}

@Composable
fun animateWaybillColor(
    targetValue: Color,
    motionEnabled: Boolean,
    durationMillis: Int = 160,
    label: String = "waybillColor"
): State<Color> {
    return animateColorAsState(
        targetValue = targetValue,
        animationSpec = if (motionEnabled) {
            tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
        } else {
            snap()
        },
        label = label
    )
}
