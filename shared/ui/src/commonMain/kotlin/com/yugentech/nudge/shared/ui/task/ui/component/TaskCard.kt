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
package com.yugentech.nudge.shared.ui.task.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.tasks.TaskWithSubTasks
import com.yugentech.nudge.core.toFormattedString
import com.yugentech.nudge.shared.ui.components.SelectionMark
import com.yugentech.nudge.shared.ui.components.settings.itemShape
import com.yugentech.nudge.shared.ui.task.ui.section.ShowSubTaskUpsertSheet
import com.yugentech.nudge.shared.ui.task.ui.section.UpdateStatusTarget
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun TaskCard(
    modifier: Modifier = Modifier,
    taskWithSubTasks: TaskWithSubTasks,
    dragState: Boolean = false,
    reorderIcon: @Composable () -> Unit,
    is24Hr: Boolean,
    shape: Shape = RoundedCornerShape(4.dp),
    onUpdateStatus: (UpdateStatusTarget) -> Unit,
    onEdit: () -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
) {
    val task = taskWithSubTasks.task
    var menu by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf(DpOffset.Zero) }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val currentOnUpdateStatus by rememberUpdatedState(onUpdateStatus)
    val currentOnShowSubTasksSheet by rememberUpdatedState(onShowSubTasksSheet)

    val ring by
        animateColorAsState(
            if (task.status) colorScheme.primary else colorScheme.outline,
            tween(250),
            label = "taskRing",
        )

    Column(modifier = modifier) {
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(shape)
                        .background(colorScheme.surfaceContainer)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {
                                    touchOffset =
                                        with(density) { DpOffset(it.x.toDp(), it.y.toDp()) }
                                    menu = true
                                },
                                onTap = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                    currentOnUpdateStatus(UpdateStatusTarget.TaskStatus)
                                },
                            )
                        },
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color =
                                if (task.status) colorScheme.onSurfaceVariant
                                else colorScheme.onSurface,
                            textDecoration =
                                if (task.status) TextDecoration.LineThrough
                                else TextDecoration.None,
                            modifier =
                                Modifier.padding(
                                    start = MaterialTheme.spacing.s,
                                    top = MaterialTheme.spacing.s,
                                ),
                        )
                    },
                    supportingContent = {
                        val details = buildList {
                            task.reminder?.let { add(it.toFormattedString(is24Hr)) }
                            if (taskWithSubTasks.subTasks.isNotEmpty()) {
                                val done = taskWithSubTasks.subTasks.count { it.status }
                                add("$done/${taskWithSubTasks.subTasks.size} subtasks")
                            }
                        }
                        if (details.isNotEmpty()) {
                            Text(
                                text = details.joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                modifier =
                                    Modifier.padding(
                                        start = MaterialTheme.spacing.s,
                                        bottom = MaterialTheme.spacing.s,
                                    ),
                            )
                        }
                    },
                    trailingContent = {
                        if (dragState) reorderIcon()
                        else SelectionMark(selected = task.status, ring = ring)
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.weight(1f),
                )
            }

            Box(
                modifier =
                    Modifier.offset {
                        IntOffset(touchOffset.x.roundToPx(), touchOffset.y.roundToPx())
                    }
            ) {
                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    modifier = Modifier.width(180.dp),
                    shape = RoundedCornerShape(24.dp),
                    containerColor = colorScheme.surfaceContainer,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                ) {
                    MenuRow(
                        label = stringResource(Res.string.edit_task),
                        onClick = {
                            onEdit()
                            menu = false
                        },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    MenuRow(
                        label = stringResource(Res.string.add_subtasks),
                        onClick = {
                            onShowSubTasksSheet(ShowSubTaskUpsertSheet.Add(task))
                            menu = false
                        },
                    )
                }
            }
        }

        if (taskWithSubTasks.subTasks.isNotEmpty()) {
            AnimatedVisibility(visible = !dragState, enter = fadeIn(), exit = fadeOut()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
                    modifier =
                        Modifier.padding(
                            start = MaterialTheme.spacing.l,
                            top = MaterialTheme.spacing.xxs,
                        ),
                ) {
                    taskWithSubTasks.subTasks.forEachIndexed { index, subTask ->
                        val current by rememberUpdatedState(subTask)
                        val subRing by
                            animateColorAsState(
                                if (subTask.status) colorScheme.primary else colorScheme.outline,
                                tween(250),
                                label = "subTaskRing",
                            )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(itemShape(index, taskWithSubTasks.subTasks.size))
                                    .background(colorScheme.surfaceContainerLow)
                                    .pointerInput(subTask.id, task.status) {
                                        if (!task.status) {
                                            detectTapGestures(
                                                onTap = {
                                                    currentOnUpdateStatus(
                                                        UpdateStatusTarget.SubTaskStatus(current)
                                                    )
                                                },
                                                onLongPress = {
                                                    currentOnShowSubTasksSheet(
                                                        ShowSubTaskUpsertSheet.Edit(current)
                                                    )
                                                },
                                            )
                                        }
                                    }
                                    .padding(
                                        horizontal = MaterialTheme.spacing.m,
                                        vertical = MaterialTheme.spacing.sm,
                                    ),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subTask.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color =
                                        if (subTask.status) colorScheme.onSurfaceVariant
                                        else colorScheme.onSurface,
                                    textDecoration =
                                        if (subTask.status) TextDecoration.LineThrough
                                        else TextDecoration.None,
                                )
                                subTask.reminder?.let {
                                    Text(
                                        text = it.toFormattedString(is24Hr),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.width(MaterialTheme.spacing.s))
                            SelectionMark(selected = subTask.status, ring = subRing, size = 20.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text = label, fontWeight = FontWeight.Medium) },
        onClick = onClick,
        modifier =
            Modifier.padding(horizontal = 8.dp)
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerHighest),
    )
}
