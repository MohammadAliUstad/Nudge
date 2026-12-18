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
package com.yugentech.nudge.shared.ui.navigation.screen

// Defines all available navigation routes in the application
sealed class AppScreen(val route: String) {
    // Hosts the bottom bar tabs (tasks, habits, settings)
    data object Main : AppScreen("main")

    data object Paywall : AppScreen("paywall")

    // Habits
    data object HabitAnalytics : AppScreen("habit_analytics")

    data object OverallAnalytics : AppScreen("overall_analytics")

    data object Calendar : AppScreen("calendar")

    data object CalendarHeatMap : AppScreen("calendar_heat_map")

    // Settings
    data object LookAndFeel : AppScreen("look_and_feel")

    data object Language : AppScreen("language")

    data object Backup : AppScreen("backup")

    data object About : AppScreen("about")

    data object Changelog : AppScreen("changelog")
}
