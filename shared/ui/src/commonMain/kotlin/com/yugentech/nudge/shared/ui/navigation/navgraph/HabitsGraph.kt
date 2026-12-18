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
package com.yugentech.nudge.shared.ui.navigation.navgraph

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.yugentech.nudge.shared.ui.app.MainAppState
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import com.yugentech.nudge.shared.ui.habit.ui.sections.AnalyticsPage
import com.yugentech.nudge.shared.ui.habit.ui.sections.Calendar
import com.yugentech.nudge.shared.ui.habit.ui.sections.CalendarHeatMap
import com.yugentech.nudge.shared.ui.habit.ui.sections.OverallAnalytics
import com.yugentech.nudge.shared.ui.navigation.screen.AppScreen
import com.yugentech.nudge.shared.ui.viewmodel.HabitViewModel
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.habitsGraph(
    navController: NavHostController,
    viewModelStoreOwner: ViewModelStoreOwner,
    globalState: () -> MainAppState,
) {
    // Defines the analytics screen for one habit
    composable(AppScreen.HabitAnalytics.route) {
        val viewModel: HabitViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        AnalyticsPage(
            state = state,
            onAction = viewModel::onAction,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToPaywall = { navController.navigateSingleTop(AppScreen.Paywall) },
            onNavigateToCalendar = { navController.navigateSingleTop(AppScreen.Calendar) },
            isUserSubscribed = globalState().isUserSubscribed,
            modifier = Modifier.background(colorScheme.background),
        )
    }

    // Defines the calendar for one habit
    composable(AppScreen.Calendar.route) {
        val viewModel: HabitViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        Calendar(
            state = state,
            onNavigateBack = { navController.popBackStack() },
            onDateClick = { habit, date, value ->
                if (value != null) {
                    viewModel.onAction(HabitsAction.InsertMeasuredStatus(habit, date, value))
                } else {
                    viewModel.onAction(HabitsAction.InsertStatus(habit, date))
                }
            },
            modifier = Modifier.background(colorScheme.background),
        )
    }

    // Defines the analytics across all habits
    composable(AppScreen.OverallAnalytics.route) {
        OverallAnalyticsRoute(navController, viewModelStoreOwner, globalState)
    }

    // Defines the heat map of completed habits by day
    composable(AppScreen.CalendarHeatMap.route) {
        val viewModel: HabitViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        CalendarHeatMap(
            state = state,
            onNavigateBack = { navController.popBackStack() },
            onChangeSelectedDay = {
                viewModel.onAction(HabitsAction.FetchCompletedHabitsForDate(it))
            },
            modifier = Modifier.background(colorScheme.background),
        )
    }
}

// Overall analytics across all habits
@Composable
private fun OverallAnalyticsRoute(
    navController: NavHostController,
    viewModelStoreOwner: ViewModelStoreOwner,
    globalState: () -> MainAppState,
) {
    val viewModel: HabitViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.onAction(HabitsAction.OnOverallAnalyticsViewed) }

    OverallAnalytics(
        state = state,
        onAction = viewModel::onAction,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToPaywall = { navController.navigateSingleTop(AppScreen.Paywall) },
        isUserSubscribed = globalState().isUserSubscribed,
        onNavigateToCalendarHeatMap = {
            navController.navigateSingleTop(AppScreen.CalendarHeatMap)
        },
        modifier = Modifier.background(colorScheme.background),
    )
}
