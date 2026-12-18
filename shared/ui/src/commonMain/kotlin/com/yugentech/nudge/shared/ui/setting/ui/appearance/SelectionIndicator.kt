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

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.yugentech.nudge.shared.ui.theme.SLOW_FADE_MS

private const val SELECTION_FADE_MS = 280

@Composable
fun Modifier.selectionOutline(
    isSelected: Boolean,
    shape: Shape,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedWidth: Dp = 2.5.dp,
    unselectedWidth: Dp = 1.dp,
): Modifier {
    val restingColor =
        if (unselectedWidth == 0.dp) selectedColor.copy(alpha = 0f) else unselectedColor
    val fade by
        animateFloatAsState(
            targetValue = if (isSelected) 1f else 0f,
            animationSpec = tween(SELECTION_FADE_MS, easing = FastOutSlowInEasing),
            label = "selectionOutlineFade",
        )
    return border(
        border =
            BorderStroke(
                width = lerp(unselectedWidth, selectedWidth, fade).coerceAtLeast(0.dp),
                color = lerp(restingColor, selectedColor, fade),
            ),
        shape = shape,
    )
}

@Composable
fun Modifier.crossfadeSelectionOutline(
    isSelected: Boolean,
    shape: Shape,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedWidth: Dp = 2.5.dp,
    unselectedWidth: Dp = 1.dp,
): Modifier {
    val fade by
        animateFloatAsState(
            targetValue = if (isSelected) 1f else 0f,
            animationSpec = tween(SLOW_FADE_MS, easing = FastOutSlowInEasing),
            label = "selectionOutlineCrossfade",
        )
    val resting =
        if (unselectedWidth > 0.dp) border(unselectedWidth, unselectedColor, shape) else this
    return if (fade > 0f) {
        resting.border(selectedWidth, selectedColor.copy(alpha = selectedColor.alpha * fade), shape)
    } else {
        resting
    }
}
