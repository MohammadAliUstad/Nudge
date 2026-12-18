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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthCompact
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun NudgeFab(
    visible: Boolean,
    isScrollingDown: Boolean,
    onClick: () -> Unit,
    icon: DrawableResource,
    label: String,
    modifier: Modifier = Modifier,
) {
    var isVisible by remember { mutableStateOf(visible) }
    var isExpanded by remember { mutableStateOf(true) }

    LaunchedEffect(visible) {
        if (visible) {
            isExpanded = false
            isVisible = true
            delay(200)
            isExpanded = true
        } else {
            isExpanded = false
            delay(200)
            isVisible = false
        }
    }

    LaunchedEffect(isScrollingDown) {
        if (isVisible) {
            isExpanded = !isScrollingDown
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(animationSpec = tween(200)),
        exit = scaleOut(animationSpec = tween(200)),
        modifier = modifier,
    ) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(64.dp).widthIn(min = 64.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = nudgeIcon(icon),
                    contentDescription = label,
                    modifier = Modifier.size(26.dp),
                )
                AnimatedVisibility(
                    visible = isExpanded,
                    enter =
                        fadeIn(animationSpec = tween(200)) +
                            expandHorizontally(
                                animationSpec = tween(200),
                                expandFrom = Alignment.Start,
                            ),
                    exit =
                        fadeOut(animationSpec = tween(200)) +
                            shrinkHorizontally(
                                animationSpec = tween(200),
                                shrinkTowards = Alignment.Start,
                            ),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}

class FabScrollState {
    var isScrollingDown by mutableStateOf(false)

    val connection =
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -5) isScrollingDown = true
                else if (available.y > 5) isScrollingDown = false
                return Offset.Zero
            }
        }
}

@Composable fun rememberFabScrollState(): FabScrollState = remember { FabScrollState() }

@Composable
fun fabDockLift(): Dp = if (LocalWindowSizeClass.current.isWidthCompact()) DockAreaHeight else 0.dp

@Composable fun fabListBottomPadding(): Dp = fabDockLift() + FabSpacing + FabHeight + FabGap

private val DockAreaHeight = 72.dp
private val FabSpacing = 16.dp
private val FabHeight = 64.dp
private val FabGap = 8.dp
