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
package com.yugentech.nudge

import androidx.compose.ui.window.singleWindowApplication
import androidx.navigation.compose.rememberNavController
import com.yugentech.nudge.core.habits.HabitRepo
import com.yugentech.nudge.core.tasks.TaskRepo
import com.yugentech.nudge.di.NudgeModules
import com.yugentech.nudge.shared.ui.components.FossPaywall
import com.yugentech.nudge.shared.ui.navigation.host.AppNavHost
import kotlinx.coroutines.runBlocking
import org.koin.plugin.module.dsl.startKoin

fun main() {
    val koinApp = startKoin<NudgeModules>()
    val koin = koinApp.koin

    runBlocking {
        seedDesktopDefaults(habitRepo = koin.get<HabitRepo>(), taskRepo = koin.get<TaskRepo>())
    }

    singleWindowApplication(title = "Nudge") {
        val navController = rememberNavController()
        AppNavHost(navController = navController, paywall = { _, _ -> FossPaywall() })
    }
}
