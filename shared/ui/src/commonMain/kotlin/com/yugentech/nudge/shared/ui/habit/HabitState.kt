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
package com.yugentech.nudge.shared.ui.habit

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.yugentech.nudge.core.habits.HabitCategory
import com.yugentech.nudge.core.habits.HabitWithAnalytics
import com.yugentech.nudge.core.habits.OverallAnalytics
import kotlinx.datetime.DayOfWeek

@Stable
@Immutable
data class HabitState(
    val habitsWithAnalytics: List<HabitWithAnalytics> = emptyList(),
    val completedHabitIds: List<Long> = emptyList(),
    val overallAnalytics: OverallAnalytics = OverallAnalytics(),
    val analyticsHabitId: Long? = null,
    val showHabitAddSheet: Boolean = false,
    val editState: Boolean = false,
    val habitCategories: List<HabitCategory> = emptyList(),
    val selectedFilter: HabitFilter = HabitFilter.Today,
    val analyticsCategoryId: Long? = null,
    val compactHabitView: Boolean = false,
    val is24Hr: Boolean = false,
    val startingDay: DayOfWeek = DayOfWeek.MONDAY,
)
