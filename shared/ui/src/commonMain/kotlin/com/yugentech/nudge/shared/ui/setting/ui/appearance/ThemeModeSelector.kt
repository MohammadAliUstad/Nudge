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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.Theme
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.theme.LocalThemeReveal
import com.yugentech.nudge.shared.ui.theme.SLOW_FADE_MS
import com.yugentech.nudge.shared.ui.theme.getColorScheme
import com.yugentech.nudge.shared.ui.toDisplayString
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.brightness_6
import nudge.shared.ui.generated.resources.contrast
import nudge.shared.ui.generated.resources.dark_mode
import nudge.shared.ui.generated.resources.light_mode
import nudge.shared.ui.generated.resources.theme_mode
import org.jetbrains.compose.resources.stringResource

private val ModeOrder = listOf(AppTheme.LIGHT, AppTheme.DARK, AppTheme.SYSTEM)

@Composable
fun ThemeModeSelector(theme: Theme, onSelect: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val light = getColorScheme(theme.copy(appTheme = AppTheme.LIGHT))
    val dark = getColorScheme(theme.copy(appTheme = AppTheme.DARK))
    val reveal = LocalThemeReveal.current

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            icon = Res.drawable.brightness_6,
            title = stringResource(Res.string.theme_mode),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ModeOrder.forEach { mode ->
                val selected = theme.appTheme == mode
                val shape = RoundedCornerShape(20.dp)
                val icon =
                    when (mode) {
                        AppTheme.LIGHT -> Res.drawable.light_mode
                        AppTheme.DARK -> Res.drawable.dark_mode
                        AppTheme.SYSTEM -> Res.drawable.contrast
                    }

                Column(
                    modifier =
                        Modifier.weight(1f)
                            .clip(shape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                    val apply = { onSelect(mode) }
                                    reveal?.fade(apply, SLOW_FADE_MS) ?: apply()
                                }
                            }
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .selectionOutline(
                                isSelected = selected,
                                shape = shape,
                                unselectedColor =
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                            .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(0.72f)) {
                        when (mode) {
                            AppTheme.LIGHT -> drawMiniPhone(light)
                            AppTheme.DARK -> drawMiniPhone(dark)
                            AppTheme.SYSTEM -> {
                                drawMiniPhone(light)
                                clipRect(left = size.width / 2f) { drawMiniPhone(dark) }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = nudgeIcon(icon),
                            contentDescription = null,
                            tint =
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(mode.toDisplayString()),
                            style =
                                MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                            color =
                                if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawMiniPhone(scheme: ColorScheme) {
    val w = size.width
    val h = size.height
    val pad = w * 0.09f
    val inner = w - pad * 2

    drawRoundRect(scheme.background, cornerRadius = CornerRadius(w * 0.16f))
    drawRoundRect(
        color = scheme.outlineVariant,
        cornerRadius = CornerRadius(w * 0.16f),
        style = Stroke(width = 1.dp.toPx()),
    )

    val heroTop = pad * 1.6f
    val heroHeight = h * 0.28f
    drawRoundRect(
        brush =
            Brush.linearGradient(
                colors = listOf(scheme.primary, lerp(scheme.primary, Color.Black, 0.28f)),
                start = Offset(pad, heroTop),
                end = Offset(pad + inner, heroTop + heroHeight),
            ),
        topLeft = Offset(pad, heroTop),
        size = Size(inner, heroHeight),
        cornerRadius = CornerRadius(w * 0.09f),
    )
    val bar = h * 0.035f
    drawRoundRect(
        color = scheme.onPrimary.copy(alpha = 0.55f),
        topLeft = Offset(pad * 1.8f, heroTop + heroHeight * 0.22f),
        size = Size(inner * 0.30f, bar),
        cornerRadius = CornerRadius(bar / 2),
    )
    drawRoundRect(
        color = scheme.onPrimary.copy(alpha = 0.9f),
        topLeft = Offset(pad * 1.8f, heroTop + heroHeight * 0.48f),
        size = Size(inner * 0.55f, bar * 1.6f),
        cornerRadius = CornerRadius(bar),
    )

    val rowHeight = h * 0.11f
    val gap = h * 0.03f
    repeat(3) { i ->
        val top = heroTop + heroHeight + pad + i * (rowHeight + gap)
        drawRoundRect(
            color = scheme.surfaceContainer,
            topLeft = Offset(pad, top),
            size = Size(inner, rowHeight),
            cornerRadius = CornerRadius(rowHeight * 0.35f),
        )
        drawCircle(
            color = scheme.primary.copy(alpha = 0.75f),
            radius = rowHeight * 0.26f,
            center = Offset(pad + rowHeight * 0.5f, top + rowHeight / 2),
        )
        drawRoundRect(
            color = scheme.onSurfaceVariant.copy(alpha = 0.45f),
            topLeft = Offset(pad + rowHeight, top + rowHeight / 2 - bar / 2),
            size = Size(inner * (0.45f - 0.08f * i), bar),
            cornerRadius = CornerRadius(bar / 2),
        )
    }

    val navHeight = h * 0.07f
    drawRoundRect(
        color = scheme.surfaceContainerHigh,
        topLeft = Offset(pad * 1.5f, h - pad - navHeight),
        size = Size(w - pad * 3, navHeight),
        cornerRadius = CornerRadius(navHeight / 2),
    )
}
