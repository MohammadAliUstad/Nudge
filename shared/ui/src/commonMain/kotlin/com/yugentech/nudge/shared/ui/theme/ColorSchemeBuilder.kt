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
package com.yugentech.nudge.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.yugentech.nudge.core.theme.ColorTheme
import com.yugentech.nudge.core.theme.Theme

val NudgeSeedColor = Color(0xFF12544B)

@Composable
fun getColorScheme(theme: Theme, isSystemDark: Boolean = isSystemInDarkTheme()): ColorScheme {
    val isDark = theme.isDark(isSystemDark)

    val wallpaperScheme = platformDynamicColorScheme(isDark)
    val lagoonScheme =
        if (isDark) AppColorSchemes.LagoonDarkColorScheme
        else AppColorSchemes.LagoonLightColorScheme

    var baseScheme =
        when (theme.colorTheme) {
            ColorTheme.DYNAMIC -> wallpaperScheme ?: lagoonScheme
            ColorTheme.LAGOON ->
                if (isDark) AppColorSchemes.LagoonDarkColorScheme
                else AppColorSchemes.LagoonLightColorScheme
            ColorTheme.GROVE ->
                if (isDark) AppColorSchemes.GroveDarkColorScheme
                else AppColorSchemes.GroveLightColorScheme
            ColorTheme.HARVEST ->
                if (isDark) AppColorSchemes.HarvestDarkColorScheme
                else AppColorSchemes.HarvestLightColorScheme
            ColorTheme.SAKURA ->
                if (isDark) AppColorSchemes.SakuraDarkColorScheme
                else AppColorSchemes.SakuraLightColorScheme
            ColorTheme.ALPINE ->
                if (isDark) AppColorSchemes.AlpineDarkColorScheme
                else AppColorSchemes.AlpineLightColorScheme
            ColorTheme.TWILIGHT ->
                if (isDark) AppColorSchemes.TwilightDarkColorScheme
                else AppColorSchemes.TwilightLightColorScheme
            ColorTheme.MOCHA ->
                if (isDark) AppColorSchemes.MochaDarkColorScheme
                else AppColorSchemes.MochaLightColorScheme
        }

    if (isDark && theme.colorTheme != ColorTheme.DYNAMIC) {
        baseScheme = baseScheme.deepenSurfaces(fraction = 0.12f)
    }

    return if (isDark && theme.isAmoled) baseScheme.toAmoled() else baseScheme
}

@Composable expect fun platformDynamicColorScheme(isDark: Boolean): ColorScheme?

expect fun isDynamicColorSupported(): Boolean

fun ColorScheme.deepenSurfaces(fraction: Float): ColorScheme =
    copy(
        background = lerp(background, Color.Black, fraction),
        surface = lerp(surface, Color.Black, fraction),
        surfaceDim = lerp(surfaceDim, Color.Black, fraction),
        surfaceBright = lerp(surfaceBright, Color.Black, fraction),
        surfaceContainerLowest = lerp(surfaceContainerLowest, Color.Black, fraction),
        surfaceContainerLow = lerp(surfaceContainerLow, Color.Black, fraction),
        surfaceContainer = lerp(surfaceContainer, Color.Black, fraction),
        surfaceContainerHigh = lerp(surfaceContainerHigh, Color.Black, fraction),
        surfaceContainerHighest = lerp(surfaceContainerHighest, Color.Black, fraction),
        surfaceVariant = lerp(surfaceVariant, Color.Black, fraction * 0.5f),
        onBackground = lerp(onBackground, Color.Black, fraction * 0.15f),
        onSurface = lerp(onSurface, Color.Black, fraction * 0.15f),
        onSurfaceVariant = lerp(onSurfaceVariant, Color.Black, fraction * 0.15f),
    )

fun ColorScheme.toAmoled(): ColorScheme =
    copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF101010),
        scrim = Color.Black,
    )
