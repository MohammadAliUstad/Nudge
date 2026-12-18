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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.yugentech.nudge.shared.ui.app.MainAppState
import com.yugentech.nudge.shared.ui.app.MainScreen
import com.yugentech.nudge.shared.ui.navigation.screen.AppScreen
import com.yugentech.nudge.shared.ui.navigation.screen.BottomBarScreen
import com.yugentech.nudge.shared.ui.viewmodel.HabitViewModel
import com.yugentech.nudge.shared.ui.viewmodel.MainViewModel
import com.yugentech.nudge.shared.ui.viewmodel.SettingsViewModel
import com.yugentech.nudge.shared.ui.viewmodel.TasksViewModel
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.dashGraph(
    navController: NavHostController,
    viewModelStoreOwner: ViewModelStoreOwner,
    mainViewModel: MainViewModel,
    globalState: () -> MainAppState,
    paywall: @Composable (Boolean, () -> Unit) -> Unit,
) {
    // Defines the main screen, which hosts the tasks, habits and settings tabs
    composable(AppScreen.Main.route) {
        val state = globalState()
        val tasksViewModel: TasksViewModel =
            koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val habitViewModel: HabitViewModel =
            koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val settingsViewModel: SettingsViewModel =
            koinViewModel(viewModelStoreOwner = viewModelStoreOwner)

        MainScreen(
            startScreen = BottomBarScreen.fromSection(state.startingSection),
            isUserSubscribed = state.isUserSubscribed,
            tasksViewModel = tasksViewModel,
            habitViewModel = habitViewModel,
            settingsViewModel = settingsViewModel,
            onOpenPaywall = { navController.navigateSingleTop(AppScreen.Paywall) },
            onHabitAnalytics = { navController.navigateSingleTop(AppScreen.HabitAnalytics) },
            onOverallAnalytics = { navController.navigateSingleTop(AppScreen.OverallAnalytics) },
            onLookAndFeel = { navController.navigateSingleTop(AppScreen.LookAndFeel) },
            onLanguage = { navController.navigateSingleTop(AppScreen.Language) },
            onBackup = { navController.navigateSingleTop(AppScreen.Backup) },
            onChangelog = { navController.navigateSingleTop(AppScreen.Changelog) },
            onAbout = { navController.navigateSingleTop(AppScreen.About) },
        )
    }

    // Defines the paywall, opened from any screen
    composable(AppScreen.Paywall.route) {
        LaunchedEffect(Unit) { mainViewModel.trackPaywallOpened() }

        paywall(globalState().isUserSubscribed) {
            mainViewModel.updateSubscription()
            navController.popBackStack()
        }
    }
}

// Opens a screen without stacking a second copy when it is already on top
internal fun NavHostController.navigateSingleTop(screen: AppScreen) {
    navigate(screen.route) { launchSingleTop = true }
}
