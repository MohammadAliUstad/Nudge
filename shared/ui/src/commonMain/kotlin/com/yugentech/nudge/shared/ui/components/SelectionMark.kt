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
package com.yugentech.nudge.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SelectionMark(selected: Boolean, ring: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val colors = MaterialTheme.colorScheme
    val fill = remember { Animatable(if (selected) 1f else 0f) }
    val check = remember { Animatable(if (selected) 1f else 0f) }
    val pulse = remember { Animatable(1f) }
    val shown = remember { mutableStateOf(selected) }

    LaunchedEffect(selected) {
        if (shown.value == selected) return@LaunchedEffect
        shown.value = selected
        if (selected) {
            launch {
                fill.animateTo(
                    1f,
                    spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
                )
            }
            launch {
                pulse.snapTo(0f)
                pulse.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
            }
            delay(90)
            check.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        } else {
            launch { check.animateTo(0f, tween(120, easing = FastOutLinearInEasing)) }
            launch { pulse.snapTo(1f) }
            fill.animateTo(0f, tween(200, easing = FastOutLinearInEasing))
        }
    }

    val primary = colors.primary
    val onPrimary = colors.onPrimary
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val ringWidth = 2.dp.toPx()

        val p = pulse.value
        if (p < 1f) {
            drawCircle(
                color = primary.copy(alpha = 0.35f * (1f - p)),
                radius = radius * (1f + 0.7f * p),
                style = Stroke(width = ringWidth * (1f - 0.5f * p)),
            )
        }

        drawCircle(
            color = ring,
            radius = radius - ringWidth / 2f,
            style = Stroke(width = ringWidth),
        )

        val f = fill.value
        if (f > 0f) drawCircle(color = primary, radius = radius * f)

        val c = check.value
        if (c > 0f) {
            val path =
                Path().apply {
                    moveTo(this@Canvas.size.width * 0.28f, this@Canvas.size.height * 0.52f)
                    lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.67f)
                    lineTo(this@Canvas.size.width * 0.73f, this@Canvas.size.height * 0.36f)
                }
            val measure = PathMeasure().apply { setPath(path, false) }
            val drawn = Path()
            measure.getSegment(0f, measure.length * c, drawn, true)
            drawPath(
                path = drawn,
                color = onPrimary,
                style =
                    Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}
