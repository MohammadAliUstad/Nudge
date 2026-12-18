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
package com.yugentech.nudge.shared.ui.habit.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.now
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.getGridMinWidth
import com.yugentech.nudge.shared.ui.components.DialogAction
import com.yugentech.nudge.shared.ui.components.LazierBlur
import com.yugentech.nudge.shared.ui.components.LazierGrid
import com.yugentech.nudge.shared.ui.components.NudgeAlertDialog
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.SubpageTopBar
import com.yugentech.nudge.shared.ui.components.settings.subpageBottomPadding
import com.yugentech.nudge.shared.ui.habit.HabitState
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitStatusDialog
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitUpsertSheet
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.CalendarMap
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.StartStats
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.Targets
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.WeekDayBreakdown
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.WeeklyActivity
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.WeeklyHeatMap
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private data class InsertMeasuredHabitsStatus(val date: LocalDate, val value: Double)

@Composable
fun AnalyticsPage(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    isUserSubscribed: Boolean,
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val currentMonth = remember { YearMonth.now() }
    val currentHabit =
        state.habitsWithAnalytics.find { it.habit.id == state.analyticsHabitId } ?: return
    val habit = currentHabit.habit
    val category = state.habitCategories.find { it.id == habit.categoryId }

    val heatMapState =
        rememberHeatMapCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )
    val calendarState =
        rememberCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )

    var insertStatusDialog: InsertMeasuredHabitsStatus? by remember { mutableStateOf(null) }
    var editDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    val onDateClick: (LocalDate, Double) -> Unit = { date, value ->
        if (habit.isMeasurable) insertStatusDialog = InsertMeasuredHabitsStatus(date, value)
        else onAction(HabitsAction.InsertStatus(habit, date))
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = colorScheme.background,
        topBar = {
            SubpageTopBar(
                title = habit.title,
                subtitle =
                    listOfNotNull(category?.name, habit.description.takeIf { it.isNotBlank() })
                        .joinToString(" · "),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { deleteDialog = true }) {
                        Icon(nudgeIcon(Res.drawable.delete), contentDescription = "Delete")
                    }
                    IconButton(onClick = { editDialog = true }) {
                        Icon(nudgeIcon(Res.drawable.edit), contentDescription = "Edit")
                    }
                },
            )
        },
    ) { scaffoldPadding ->
        val maxWidth = windowSizeClass.getGridMinWidth()
        LazierGrid(
            modifier = Modifier.fillMaxSize(),
            columns = StaggeredGridCells.Adaptive(minSize = maxWidth),
            contentPadding = PaddingValues(top = scaffoldPadding.calculateTopPadding()),
            extraPadding =
                PaddingValues(
                    start = MaterialTheme.spacing.m,
                    end = MaterialTheme.spacing.m,
                    top = MaterialTheme.spacing.s,
                    bottom = subpageBottomPadding(),
                ),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalItemSpacing = MaterialTheme.spacing.m,
            blur = LazierBlur.None,
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                StartStats(
                    consistency = currentHabit.consistency,
                    startDate = habit.time.date,
                    bestStreak = currentHabit.bestStreak,
                    currentStreak = currentHabit.currentStreak,
                )
            }

            item {
                WeeklyHeatMap(
                    isMeasurable = habit.isMeasurable,
                    targetValue = habit.targetValue,
                    heatMapState = heatMapState,
                    statuses = currentHabit.statuses,
                    days = habit.days,
                    onDateClick = onDateClick,
                )
            }

            item {
                CalendarMap(
                    canSeeContent = isUserSubscribed,
                    isMeasurable = habit.isMeasurable,
                    targetValue = habit.targetValue,
                    calendarState = calendarState,
                    onNavigateToPaywall = onNavigateToPaywall,
                    statuses = currentHabit.statuses,
                    days = habit.days,
                    onNavigateToCalendar = onNavigateToCalendar,
                    onDateClick = onDateClick,
                )
            }

            if (habit.isMeasurable) {
                item {
                    Targets(
                        days = habit.days,
                        measurableTargets = currentHabit.measurableTargets,
                        canSeeContent = isUserSubscribed,
                    )
                }
            }

            item {
                WeeklyActivity(
                    lineChartData = currentHabit.weeklyComparisonData,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }

            item {
                WeekDayBreakdown(
                    canSeeContent = isUserSubscribed,
                    weekDayData = currentHabit.weekDayFrequencyData,
                    onNavigateToPaywall = onNavigateToPaywall,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }
        }
    }

    if (deleteDialog) {
        NudgeAlertDialog(
            title = stringResource(Res.string.delete) + " \"" + habit.title + "\"?",
            message = stringResource(Res.string.delete_warning),
            icon = nudgeIcon(Res.drawable.warning),
            destructive = true,
            primaryLabel = stringResource(Res.string.delete),
            onPrimary = {
                onAction(HabitsAction.DeleteHabit(habit))
                onAction(HabitsAction.PrepareAnalytics(null))
                deleteDialog = false
                onNavigateBack()
            },
            onDismiss = { deleteDialog = false },
            secondaryActions =
                listOf(DialogAction(stringResource(Res.string.cancel), { deleteDialog = false })),
        )
    }

    if (editDialog) {
        HabitUpsertSheet(
            habit = habit,
            categories = state.habitCategories,
            onDismissRequest = { editDialog = false },
            onUpsertHabit = { onAction(HabitsAction.UpdateHabit(it)) },
            is24Hr = state.is24Hr,
            isEditSheet = true,
        )
    }

    insertStatusDialog?.let { dialog ->
        HabitStatusDialog(
            onDismissRequest = { insertStatusDialog = null },
            habit = habit,
            value = dialog.value,
            onAddStatus = { value ->
                onAction(HabitsAction.InsertMeasuredStatus(habit, dialog.date, value))
            },
        )
    }
}
