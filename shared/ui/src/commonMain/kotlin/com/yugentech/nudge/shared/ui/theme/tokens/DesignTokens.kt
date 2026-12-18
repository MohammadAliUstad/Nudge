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
package com.yugentech.nudge.shared.ui.theme.tokens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SpacingTokens(
    val none: Dp,
    val xxs: Dp,
    val xs: Dp,
    val xsSmall: Dp,
    val s: Dp,
    val sm: Dp,
    val m: Dp,
    val l: Dp,
    val xl: Dp,
    val xxl: Dp,
    val jumbo: Dp,
    val edge: Dp,
)

@Immutable
data class CornerTokens(
    val small: Dp,
    val smallMedium: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
    val pill: Dp,
)

@Immutable
data class IconSizeTokens(
    val extraSmall: Dp,
    val small: Dp,
    val smallMedium: Dp,
    val mediumSmall: Dp,
    val medium: Dp,
    val mediumLarge: Dp,
    val large: Dp,
    val extraLarge: Dp,
    val xxl: Dp,
    val huge: Dp,
)

@Immutable
data class DesignTokens(
    val spacing: SpacingTokens,
    val corners: CornerTokens,
    val icons: IconSizeTokens,
)

val TokensCompact =
    DesignTokens(
        spacing =
            SpacingTokens(
                none = 0.dp,
                xxs = 2.dp,
                xs = 4.dp,
                xsSmall = 6.dp,
                s = 8.dp,
                sm = 12.dp,
                m = 16.dp,
                l = 24.dp,
                xl = 32.dp,
                xxl = 48.dp,
                jumbo = 56.dp,
                edge = 32.dp,
            ),
        corners =
            CornerTokens(
                small = 8.dp,
                smallMedium = 12.dp,
                medium = 16.dp,
                large = 24.dp,
                extraLarge = 30.dp,
                pill = 50.dp,
            ),
        icons =
            IconSizeTokens(
                extraSmall = 8.dp,
                small = 16.dp,
                smallMedium = 18.dp,
                mediumSmall = 20.dp,
                medium = 24.dp,
                mediumLarge = 28.dp,
                large = 32.dp,
                extraLarge = 40.dp,
                xxl = 48.dp,
                huge = 56.dp,
            ),
    )

val LocalDesignTokens = staticCompositionLocalOf { TokensCompact }

val MaterialTheme.spacing: SpacingTokens
    @Composable @ReadOnlyComposable get() = LocalDesignTokens.current.spacing

val MaterialTheme.corners: CornerTokens
    @Composable @ReadOnlyComposable get() = LocalDesignTokens.current.corners

val MaterialTheme.icons: IconSizeTokens
    @Composable @ReadOnlyComposable get() = LocalDesignTokens.current.icons
