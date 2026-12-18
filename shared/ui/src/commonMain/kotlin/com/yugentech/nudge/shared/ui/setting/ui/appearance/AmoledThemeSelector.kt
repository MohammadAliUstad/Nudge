/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.yugentech.nudge.shared.ui.setting.ui.appearance

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.theme.Theme
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.NudgeSwitch
import com.yugentech.nudge.shared.ui.components.settings.pressClickable
import com.yugentech.nudge.shared.ui.theme.isDark
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.amoled_subtitle
import nudge.shared.ui.generated.resources.amoled_title
import nudge.shared.ui.generated.resources.amoled_unavailable
import nudge.shared.ui.generated.resources.dark_mode
import org.jetbrains.compose.resources.stringResource

private const val TAU = (2 * PI).toFloat()
private const val STARS = 26
private val NightFallEasing = Easing { 1f - FastOutSlowInEasing.transform(1f - it) }
private val SwitchCentreFromEnd = 44.dp

@Composable
fun AmoledThemeSelector(theme: Theme, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val isDarkThemeActive = theme.isDark(isSystemInDarkTheme())
    val haptic = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(MaterialTheme.corners.extraLarge)
    val isOn = theme.isAmoled && isDarkThemeActive

    val night by
        animateFloatAsState(
            targetValue = if (isOn) 1f else 0f,
            animationSpec =
                tween(
                    durationMillis = 900,
                    easing = if (isOn) NightFallEasing else FastOutSlowInEasing,
                ),
            label = "amoledNight",
        )
    val twinkle =
        if (isOn || night > 0f) {
            rememberInfiniteTransition(label = "amoledStars")
                .animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec =
                        infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
                    label = "amoledTwinkle",
                )
        } else {
            null
        }
    val contentAlpha by
        animateFloatAsState(if (isDarkThemeActive) 1f else 0.5f, label = "amoledEnabled")

    fun toggle(on: Boolean) {
        haptic.performHapticFeedback(
            if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
        )
        onToggle(on)
    }

    Box(
        modifier =
            modifier.fillMaxWidth().pressClickable(
                shape = shape,
                enabled = isDarkThemeActive,
                pressedScale = 0.98f,
            ) {
                toggle(!theme.isAmoled)
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(scheme.surfaceContainer)
            drawNight(night, twinkle?.value ?: 0f, scheme.primary)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.dark_mode),
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(24.dp).graphicsLayer { alpha = contentAlpha },
            )

            Spacer(Modifier.width(MaterialTheme.spacing.m))

            Column(modifier = Modifier.weight(1f).graphicsLayer { alpha = contentAlpha }) {
                Text(
                    text = stringResource(Res.string.amoled_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                )
                Text(
                    text =
                        if (isDarkThemeActive) stringResource(Res.string.amoled_subtitle)
                        else stringResource(Res.string.amoled_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }

            NudgeSwitch(
                checked = theme.isAmoled,
                enabled = isDarkThemeActive,
                onCheckedChange = ::toggle,
                checkedIcon = Res.drawable.dark_mode,
            )
        }
    }
}

private fun DrawScope.drawNight(night: Float, twinkle: Float, glow: Color) {
    if (night <= 0f) return
    val origin = Offset(size.width - SwitchCentreFromEnd.toPx(), size.height / 2)
    val radius = hypot(origin.x, size.height / 2) * night
    drawCircle(Color.Black, radius, origin)

    drawRect(
        Brush.radialGradient(
            listOf(glow.copy(alpha = 0.30f * night), Color.Transparent),
            center = Offset(size.width * 0.30f, size.height * 1.25f),
            radius = size.width * 0.55f,
        )
    )

    val edge = 16.dp.toPx()
    repeat(STARS) { i ->
        val star =
            Offset(
                fraction(0.13f + i * 0.7548777f) * size.width,
                fraction(0.29f + i * 0.5698403f) * size.height,
            )
        val shown = ((radius - (star - origin).getDistance()) / edge).coerceIn(0f, 1f)
        if (shown <= 0f) return@repeat
        val turns = 1 + i % 3
        val shine = 0.35f + 0.65f * (0.5f + 0.5f * sin((twinkle * turns + i * 0.37f) * TAU))
        val white = Color.White.copy(alpha = shown * shine)
        val r = (0.8f + (i % 4) * 0.3f).dp.toPx()
        drawCircle(white, r, star)
        if (i % 6 == 0) {
            val arm = r * 3.5f
            val stroke = 0.8.dp.toPx()
            drawLine(white, star - Offset(arm, 0f), star + Offset(arm, 0f), stroke, StrokeCap.Round)
            drawLine(white, star - Offset(0f, arm), star + Offset(0f, arm), stroke, StrokeCap.Round)
        }
    }
}

private fun fraction(x: Float): Float = x - floor(x)
