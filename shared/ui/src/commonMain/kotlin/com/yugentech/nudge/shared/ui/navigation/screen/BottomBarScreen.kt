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

import com.yugentech.nudge.core.settings.Sections
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.alarm
import nudge.shared.ui.generated.resources.check_list
import nudge.shared.ui.generated.resources.habits
import nudge.shared.ui.generated.resources.settings
import nudge.shared.ui.generated.resources.tasks
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

// Defines the main bottom navigation screens
sealed class BottomBarScreen(
    val route: String,
    val title: StringResource,
    val icon: DrawableResource,
    val animation: String,
) {
    data object Tasks :
        BottomBarScreen(
            route = "tasks",
            title = Res.string.tasks,
            icon = Res.drawable.check_list,
            animation = "files/lottie/tasks.json",
        )

    data object Habits :
        BottomBarScreen(
            route = "habits",
            title = Res.string.habits,
            icon = Res.drawable.alarm,
            animation = "files/lottie/habits.json",
        )

    data object Settings :
        BottomBarScreen(
            route = "settings",
            title = Res.string.settings,
            icon = Res.drawable.settings,
            animation = "files/lottie/settings.json",
        )

    companion object {
        // The tabs, in the order the bar shows them
        val items: List<BottomBarScreen> = listOf(Tasks, Habits, Settings)

        // Maps a string route to its corresponding screen object
        fun fromRoute(route: String): BottomBarScreen =
            when (route) {
                Tasks.route -> Tasks
                Habits.route -> Habits
                Settings.route -> Settings
                else -> Tasks
            }

        // The tab the app opens on, as picked in settings
        fun fromSection(section: Sections): BottomBarScreen =
            when (section) {
                Sections.Tasks -> Tasks
                Sections.Habits -> Habits
            }
    }
}
