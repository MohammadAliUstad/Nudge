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

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.yugentech.nudge.core.theme.Fonts
import com.yugentech.nudge.shared.ui.toFontRes
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.Font

@Composable
fun Fonts.toFontFamily(): FontFamily {
    val resource = toFontRes()
    return FontFamily(
        listOf(
                FontWeight.Light,
                FontWeight.Normal,
                FontWeight.Medium,
                FontWeight.SemiBold,
                FontWeight.Bold,
            )
            .map { weight ->
                Font(
                    resource = resource,
                    weight = weight,
                    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
                )
            }
    )
}

fun nudgeTypography(fontFamily: FontFamily): Typography =
    Typography(
        displayLarge = style(fontFamily, FontWeight.Bold, 52, 60, -0.25),
        displayMedium = style(fontFamily, FontWeight.Bold, 40, 48, 0.0),
        displaySmall = style(fontFamily, FontWeight.Bold, 32, 40, 0.0),
        headlineLarge = style(fontFamily, FontWeight.Bold, 28, 36, 0.0),
        headlineMedium = style(fontFamily, FontWeight.Bold, 24, 32, 0.0),
        headlineSmall = style(fontFamily, FontWeight.Bold, 20, 28, 0.0),
        titleLarge = style(fontFamily, FontWeight.Bold, 20, 26, 0.0),
        titleMedium = style(fontFamily, FontWeight.SemiBold, 16, 24, 0.15),
        titleSmall = style(fontFamily, FontWeight.SemiBold, 14, 20, 0.1),
        bodyLarge = style(fontFamily, FontWeight.Normal, 16, 24, 0.5),
        bodyMedium = style(fontFamily, FontWeight.Normal, 14, 20, 0.25),
        bodySmall = style(fontFamily, FontWeight.Normal, 12, 16, 0.4),
        labelLarge = style(fontFamily, FontWeight.Medium, 14, 20, 0.1),
        labelMedium = style(fontFamily, FontWeight.Medium, 12, 16, 0.5),
        labelSmall = style(fontFamily, FontWeight.Medium, 11, 16, 0.5),
    )

private fun style(
    fontFamily: FontFamily,
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Double,
) =
    TextStyle(
        fontFamily = fontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

@Preview(showBackground = true, backgroundColor = 0xFFFFFF)
@Composable
private fun TypographyPreview() {
    val typography = nudgeTypography(Fonts.GOOGLE_SANS.toFontFamily())
    Column {
        Text("Display Large", style = typography.displayLarge)
        Text("Headline Medium", style = typography.headlineMedium)
        Text("Title Medium", style = typography.titleMedium)
        Text("Body Medium", style = typography.bodyMedium)
        Text("Label Large", style = typography.labelLarge)
    }
}
