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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.yugentech.nudge.shared.ui.app.MainAppState
import com.yugentech.nudge.shared.ui.navigation.screen.AppScreen
import com.yugentech.nudge.shared.ui.setting.SettingsAction
import com.yugentech.nudge.shared.ui.setting.ui.section.About
import com.yugentech.nudge.shared.ui.setting.ui.section.BackupPage
import com.yugentech.nudge.shared.ui.setting.ui.section.Changelog
import com.yugentech.nudge.shared.ui.setting.ui.section.LanguagePage
import com.yugentech.nudge.shared.ui.setting.ui.section.LookAndFeelPage
import com.yugentech.nudge.shared.ui.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.configGraph(
    navController: NavHostController,
    viewModelStoreOwner: ViewModelStoreOwner,
    globalState: () -> MainAppState,
) {
    // Settings > Language: the app's own language, apart from the device's
    composable(AppScreen.Language.route) {
        LanguagePage(
            onNavigateBack = { navController.popBackStack() },
            modifier = Modifier.background(colorScheme.background),
        )
    }

    // Defines the look and feel settings screen
    composable(AppScreen.LookAndFeel.route) {
        val viewModel: SettingsViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        LookAndFeelPage(
            state = state,
            onAction = viewModel::onAction,
            onNavigateBack = { navController.popBackStack() },
            modifier = Modifier.background(colorScheme.background),
        )
    }

    // Defines the backup and restore screen
    composable(AppScreen.Backup.route) {
        val viewModel: SettingsViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        BackupPage(
            modifier = Modifier.background(colorScheme.background),
            state = state,
            onAction = viewModel::onAction,
            onNavigateBack = { navController.popBackStack() },
        )
    }

    // Defines the about screen
    composable(AppScreen.About.route) {
        val viewModel: SettingsViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) { viewModel.onAction(SettingsAction.OnAboutViewed) }

        About(
            modifier = Modifier.background(colorScheme.background),
            versionName = state.currentVersion ?: "1.0.00-Demo",
            onNavigateBack = { navController.popBackStack() },
        )
    }

    // Defines the changelog screen
    composable(AppScreen.Changelog.route) {
        val viewModel: SettingsViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
        val state by viewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) { viewModel.onAction(SettingsAction.OnChangelogViewed) }

        Changelog(
            modifier = Modifier.background(colorScheme.background),
            changelog = state.changelog,
            onNavigateBack = { navController.popBackStack() },
        )
    }
}
