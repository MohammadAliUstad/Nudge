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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.theme.Fonts
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.theme.toFontFamily
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import com.yugentech.nudge.shared.ui.toDisplayString
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.font
import org.jetbrains.compose.resources.stringResource

@Composable
fun FontSelector(current: Fonts, onSelect: (Fonts) -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(icon = Res.drawable.font, title = stringResource(Res.string.font))

        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
                contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.xs),
            ) {
                items(Fonts.entries) { font ->
                    val selected = current == font
                    val container = if (selected) scheme.secondaryContainer else Color.Transparent
                    val content =
                        if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant
                    val outline = if (selected) Color.Transparent else scheme.outlineVariant
                    FilterChip(
                        selected = selected,
                        colors =
                            FilterChipDefaults.filterChipColors(
                                containerColor = container,
                                selectedContainerColor = container,
                                labelColor = content,
                                selectedLabelColor = content,
                            ),
                        border =
                            FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = outline,
                                selectedBorderColor = outline,
                                borderWidth = 1.dp,
                                selectedBorderWidth = 1.dp,
                            ),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                            onSelect(font)
                        },
                        label = {
                            Text(
                                text = font.toDisplayString(),
                                fontFamily = font.toFontFamily(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                            )
                        },
                    )
                }
            }
        }
    }
}
