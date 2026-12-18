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
package com.yugentech.nudge.shared.ui.habit.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.core.minusDays
import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.habits.HabitWithAnalytics
import com.yugentech.nudge.core.now
import com.yugentech.nudge.core.toFormattedString
import com.yugentech.nudge.shared.ui.components.SelectionMark
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlin.math.roundToInt
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import nudge.shared.ui.generated.resources.*

@Composable
fun HabitCard(
    habitWithAnalytics: HabitWithAnalytics,
    completed: Boolean,
    onInsertStatus: (Habit, LocalDate, Double) -> Unit,
    onPrepareAnalytics: (Habit) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    editState: Boolean,
    compactView: Boolean,
    startingDay: DayOfWeek,
    reorderHandle: @Composable () -> Unit,
    is24Hr: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    categoryColor: Color? = null,
) {
    val habit = habitWithAnalytics.habit
    val today = LocalDate.now()
    val canCompleteToday = today.dayOfWeek in habit.days
    val todayStatus = habitWithAnalytics.statuses.find { it.date == today }
    val haptic = LocalHapticFeedback.current

    val container by
        animateColorAsState(
            if (completed) colorScheme.secondaryContainer else colorScheme.surfaceContainer,
            tween(250),
            label = "habitRow",
        )
    val ring by
        animateColorAsState(
            if (completed) colorScheme.primary else colorScheme.outline,
            tween(250),
            label = "habitRing",
        )

    val details = buildList {
        if (habit.reminder) add(habit.time.time.toFormattedString(is24Hr))
        if (habit.isMeasurable) {
            add(
                "${(todayStatus?.value ?: 0.0).pretty()}/${habit.targetValue.pretty()} " +
                    habit.targetUnit
            )
        }
        if (!canCompleteToday) add("Rest day")
        if (habit.description.isNotBlank()) add(habit.description)
    }

    Column(
        modifier =
            modifier.fillMaxWidth().clip(shape).background(container).clickable(
                enabled = !editState
            ) {
                onPrepareAnalytics(habit)
                onNavigateToAnalytics()
            }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ListItem(
                headlineContent = {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier.padding(
                                start = MaterialTheme.spacing.s,
                                top = MaterialTheme.spacing.s,
                            ),
                    )
                },
                supportingContent =
                    if (details.isEmpty()) null
                    else {
                        {
                            Text(
                                text = details.joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier.padding(
                                        start = MaterialTheme.spacing.s,
                                        bottom = MaterialTheme.spacing.s,
                                    ),
                            )
                        }
                    },
                leadingContent =
                    if (categoryColor == null) null
                    else {
                        {
                            Box(
                                modifier =
                                    Modifier.size(MaterialTheme.spacing.s)
                                        .clip(CircleShape)
                                        .background(categoryColor)
                            )
                        }
                    },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.heat),
                            contentDescription = null,
                            tint = colorScheme.tertiary,
                            modifier = Modifier.size(MaterialTheme.icons.smallMedium),
                        )
                        Text(
                            text = habitWithAnalytics.currentStreak.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                        )
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.weight(1f),
            )

            if (editState) {
                reorderHandle()
                Spacer(Modifier.width(MaterialTheme.spacing.m))
            } else {
                IconButton(
                    enabled = canCompleteToday,
                    onClick = {
                        haptic.performHapticFeedback(
                            if (completed) HapticFeedbackType.ToggleOff
                            else HapticFeedbackType.ToggleOn
                        )
                        onInsertStatus(habit, today, todayStatus?.value ?: 0.0)
                    },
                ) {
                    SelectionMark(selected = completed, ring = ring)
                }
                Spacer(Modifier.width(MaterialTheme.spacing.s))
            }
        }

        if (habit.isMeasurable) {
            val progress by
                animateFloatAsState(
                    targetValue =
                        ((todayStatus?.value ?: 0.0) / habit.targetValue)
                            .toFloat()
                            .coerceIn(0f, 1f),
                    animationSpec = tween(250),
                    label = "measuredProgress",
                )
            LinearProgressIndicator(
                progress = { progress },
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            start = MaterialTheme.spacing.l,
                            end = MaterialTheme.spacing.l,
                            bottom = MaterialTheme.spacing.m,
                        ),
            )
        }

        AnimatedVisibility(visible = !compactView && !editState) {
            WeekRow(
                habitWithAnalytics = habitWithAnalytics,
                today = today,
                onDayClick = { date, value -> onInsertStatus(habit, date, value) },
                modifier =
                    Modifier.padding(
                        start = MaterialTheme.spacing.l,
                        end = MaterialTheme.spacing.l,
                        bottom = MaterialTheme.spacing.m,
                    ),
            )
        }
    }
}

@Composable
private fun WeekRow(
    habitWithAnalytics: HabitWithAnalytics,
    today: LocalDate,
    onDayClick: (LocalDate, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val habit = habitWithAnalytics.habit
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
    ) {
        (6 downTo 0).forEach { back ->
            val date = today.minusDays(back)
            val status = habitWithAnalytics.statuses.find { it.date == date }
            val valid = date.dayOfWeek in habit.days
            val fill =
                when {
                    status == null -> 0f
                    habit.isMeasurable ->
                        (status.value / habit.targetValue).toFloat().coerceIn(0.3f, 1f)
                    else -> 1f
                }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = date.dayOfWeek.name.take(1),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (date == today) colorScheme.primary else colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(MaterialTheme.spacing.xs))
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .then(
                                if (status != null) {
                                    Modifier.background(colorScheme.primary.copy(alpha = fill))
                                } else {
                                    Modifier.border(
                                        width = 1.5.dp,
                                        color =
                                            if (valid) colorScheme.outlineVariant
                                            else colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        shape = CircleShape,
                                    )
                                }
                            )
                            .clickable(enabled = valid, role = Role.Checkbox) {
                                onDayClick(date, status?.value ?: 0.0)
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = date.day.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color =
                            when {
                                status != null && fill > 0.6f -> colorScheme.onPrimary
                                valid -> colorScheme.onSurface
                                else -> colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            },
                    )
                }
            }
        }
    }
}

internal fun Double.pretty(): String =
    if (this == roundToInt().toDouble()) roundToInt().toString()
    else ((this * 10).roundToInt() / 10.0).toString()
