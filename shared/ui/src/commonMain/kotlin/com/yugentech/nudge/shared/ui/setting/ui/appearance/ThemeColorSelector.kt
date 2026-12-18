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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.theme.ColorTheme
import com.yugentech.nudge.core.theme.Theme
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.theme.COLOR_THEME_FADE_MS
import com.yugentech.nudge.shared.ui.theme.LocalThemeReveal
import com.yugentech.nudge.shared.ui.theme.getColorScheme
import com.yugentech.nudge.shared.ui.theme.isDynamicColorSupported
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.check
import nudge.shared.ui.generated.resources.color_theme
import nudge.shared.ui.generated.resources.color_theme_alpine
import nudge.shared.ui.generated.resources.color_theme_dynamic
import nudge.shared.ui.generated.resources.color_theme_grove
import nudge.shared.ui.generated.resources.color_theme_harvest
import nudge.shared.ui.generated.resources.color_theme_lagoon
import nudge.shared.ui.generated.resources.color_theme_mocha
import nudge.shared.ui.generated.resources.color_theme_sakura
import nudge.shared.ui.generated.resources.color_theme_twilight
import nudge.shared.ui.generated.resources.palette
import nudge.shared.ui.generated.resources.state_selected
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun ColorTheme.displayName(): StringResource =
    when (this) {
        ColorTheme.DYNAMIC -> Res.string.color_theme_dynamic
        ColorTheme.LAGOON -> Res.string.color_theme_lagoon
        ColorTheme.GROVE -> Res.string.color_theme_grove
        ColorTheme.HARVEST -> Res.string.color_theme_harvest
        ColorTheme.SAKURA -> Res.string.color_theme_sakura
        ColorTheme.ALPINE -> Res.string.color_theme_alpine
        ColorTheme.TWILIGHT -> Res.string.color_theme_twilight
        ColorTheme.MOCHA -> Res.string.color_theme_mocha
    }

@Composable
fun ThemeColorSelector(
    theme: Theme,
    onSelect: (ColorTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = LocalThemeReveal.current
    val options = remember {
        ColorTheme.entries.filter { it != ColorTheme.DYNAMIC || isDynamicColorSupported() }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(icon = Res.drawable.palette, title = stringResource(Res.string.color_theme))

        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
            options.chunked(2).forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
                ) {
                    rowOptions.forEach { option ->
                        ThemeCard(
                            name = stringResource(option.displayName()),
                            scheme = getColorScheme(theme.copy(colorTheme = option)),
                            isSelected =
                                option == theme.colorTheme ||
                                    (theme.colorTheme == ColorTheme.DYNAMIC &&
                                        !isDynamicColorSupported() &&
                                        option == ColorTheme.LAGOON),
                            onClick = {
                                val apply = { onSelect(option) }
                                reveal?.fade(apply, COLOR_THEME_FADE_MS) ?: apply()
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowOptions.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    name: String,
    scheme: ColorScheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(MaterialTheme.corners.large)
    val spin = remember { Animatable(0f) }
    var wasSelected by remember { mutableStateOf(isSelected) }
    LaunchedEffect(isSelected) {
        val becameSelected = isSelected && !wasSelected
        wasSelected = isSelected
        if (becameSelected) {
            spin.snapTo(-90f)
            spin.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
        } else if (!isSelected && spin.value != 0f) {
            spin.animateTo(0f, spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    Box(
        modifier =
            modifier
                .clip(shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (!isSelected) {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        onClick()
                    }
                }
                .background(scheme.surfaceContainer)
                .crossfadeSelectionOutline(
                    isSelected = isSelected,
                    shape = shape,
                    unselectedColor = scheme.outlineVariant.copy(alpha = 0.5f),
                )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(
                    modifier = Modifier.size(DiscSize).graphicsLayer { rotationZ = spin.value }
                ) {
                    drawPaletteDisc(
                        scheme.primary,
                        scheme.secondary,
                        scheme.tertiary,
                        cut = scheme.surfaceContainer,
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 20.dp),
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)) {
                listOf(
                        lerp(scheme.primaryContainer, scheme.primary, SwatchLift),
                        lerp(scheme.secondaryContainer, scheme.secondary, SwatchLift),
                        lerp(scheme.tertiaryContainer, scheme.tertiary, SwatchLift),
                        lerp(scheme.surfaceVariant, scheme.outline, SwatchLift),
                    )
                    .forEach { swatch ->
                        Box(modifier = Modifier.weight(1f).height(8.dp).background(swatch))
                    }
            }
        }

        ThemeCheck(
            isSelected = isSelected,
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
    }
}

@Composable
private fun ThemeCheck(
    isSelected: Boolean,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = isSelected,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastEffectsSpec()) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(20.dp).clip(CircleShape).background(containerColor),
        ) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.check),
                contentDescription = stringResource(Res.string.state_selected),
                tint = contentColor,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

private const val SwatchLift = 0.35f

private val DiscSize = 44.dp

private fun DrawScope.drawPaletteDisc(
    top: Color,
    bottomLeft: Color,
    bottomRight: Color,
    cut: Color,
) {
    val diameter = size.minDimension
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    val arc = Size(diameter, diameter)
    drawArc(
        top,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = topLeft,
        size = arc,
    )
    drawArc(
        bottomRight,
        startAngle = 0f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = topLeft,
        size = arc,
    )
    drawArc(
        bottomLeft,
        startAngle = 90f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = topLeft,
        size = arc,
    )
    val gap = 2.dp.toPx()
    val center = Offset(size.width / 2f, size.height / 2f)
    drawLine(cut, Offset(topLeft.x, center.y), Offset(topLeft.x + diameter, center.y), gap)
    drawLine(cut, center, Offset(center.x, topLeft.y + diameter), gap)
}
