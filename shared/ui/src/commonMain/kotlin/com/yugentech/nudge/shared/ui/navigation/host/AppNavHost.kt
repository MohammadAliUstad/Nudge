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
package com.yugentech.nudge.shared.ui.navigation.host

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthCompact
import com.yugentech.nudge.shared.ui.navigation.navgraph.configGraph
import com.yugentech.nudge.shared.ui.navigation.navgraph.dashGraph
import com.yugentech.nudge.shared.ui.navigation.navgraph.habitsGraph
import com.yugentech.nudge.shared.ui.navigation.rememberNavTransitions
import com.yugentech.nudge.shared.ui.navigation.screen.AppScreen
import com.yugentech.nudge.shared.ui.theme.NudgeTheme
import com.yugentech.nudge.shared.ui.theme.ThemeRevealHost
import com.yugentech.nudge.shared.ui.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    paywall: @Composable (Boolean, () -> Unit) -> Unit,
) {
    val mainViewModel = koinViewModel<MainViewModel>()
    val globalState by mainViewModel.state.collectAsStateWithLifecycle()

    // The screens share the app's view models (habits, tasks, settings) rather than each back
    // stack entry getting its own, so they all keep showing the same state
    val viewModelStoreOwner =
        checkNotNull(LocalViewModelStoreOwner.current) { "AppNavHost needs a ViewModelStoreOwner" }

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    CompositionLocalProvider(LocalWindowSizeClass provides windowSizeClass) {
        NudgeTheme(theme = globalState.theme, hapticsEnabled = globalState.hapticsEnabled) {
            ThemeRevealHost {
                val transitions = rememberNavTransitions(windowSizeClass.isWidthCompact())

                NavHost(
                    navController = navController,
                    startDestination = AppScreen.Main.route,
                    modifier = modifier.fillMaxSize().background(colorScheme.background),
                    enterTransition = { transitions.enter(this) },
                    exitTransition = { transitions.exit(this) },
                    popEnterTransition = { transitions.popEnter(this) },
                    popExitTransition = { transitions.popExit(this) },
                ) {
                    dashGraph(
                        navController = navController,
                        viewModelStoreOwner = viewModelStoreOwner,
                        mainViewModel = mainViewModel,
                        globalState = { globalState },
                        paywall = paywall,
                    )
                    habitsGraph(
                        navController = navController,
                        viewModelStoreOwner = viewModelStoreOwner,
                        globalState = { globalState },
                    )
                    configGraph(
                        navController = navController,
                        viewModelStoreOwner = viewModelStoreOwner,
                        globalState = { globalState },
                    )
                }
            }
        }
    }
}
