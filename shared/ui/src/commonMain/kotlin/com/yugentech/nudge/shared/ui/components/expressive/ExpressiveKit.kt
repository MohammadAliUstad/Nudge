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
package com.yugentech.nudge.shared.ui.components.expressive

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon

class MorphShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotation: Float = 0f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = morph.toPath(progress = progress)
        val matrix = Matrix()
        matrix.scale(size.width, size.height)
        if (rotation != 0f) {
            matrix.translate(0.5f, 0.5f)
            matrix.rotateZ(rotation)
            matrix.translate(-0.5f, -0.5f)
        }
        path.transform(matrix)
        return Outline.Generic(path)
    }
}

@Composable
fun rememberMorph(from: RoundedPolygon, to: RoundedPolygon): Morph =
    remember(from, to) { Morph(from, to) }

@Composable
fun ShapeBadge(
    polygon: RoundedPolygon,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    spinning: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val rotation =
        if (spinning) {
            val transition = rememberInfiniteTransition(label = "badgeSpin")
            val angle by
                transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec =
                        infiniteRepeatable(
                            tween(18_000, easing = LinearEasing),
                            RepeatMode.Restart,
                        ),
                    label = "badgeSpinAngle",
                )
            angle
        } else 0f
    val morph = rememberMorph(polygon, polygon)
    val shape = remember(morph, rotation) { MorphShape(morph, 0f, rotation) }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.matchParentSize().background(color, shape))
        content()
    }
}

val ShapeCycle: List<RoundedPolygon> =
    listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Sunny,
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Flower,
        MaterialShapes.SoftBurst,
        MaterialShapes.Pentagon,
        MaterialShapes.Gem,
        MaterialShapes.Puffy,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Ghostish,
    )

fun shapeFor(seed: Long): RoundedPolygon = ShapeCycle[(seed.mod(ShapeCycle.size.toLong())).toInt()]

data class CategoryTone(val container: Color, val onContainer: Color, val accent: Color)

@Composable
fun categoryTone(color: String?): CategoryTone {
    val scheme = MaterialTheme.colorScheme
    return when (color) {
        "blue" -> CategoryTone(Color(0xFFD3E3FD), Color(0xFF041E49), Color(0xFF0B57D0))
        "red" -> CategoryTone(Color(0xFFFFDAD6), Color(0xFF410002), Color(0xFFBA1A1A))
        "orange" -> CategoryTone(Color(0xFFFFDBC8), Color(0xFF341100), Color(0xFFC45200))
        "green" -> CategoryTone(Color(0xFFC4EED0), Color(0xFF072711), Color(0xFF146C2E))
        "yellow" -> CategoryTone(Color(0xFFFFE08D), Color(0xFF241A00), Color(0xFF7A5900))
        else ->
            CategoryTone(scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.secondary)
    }
}
