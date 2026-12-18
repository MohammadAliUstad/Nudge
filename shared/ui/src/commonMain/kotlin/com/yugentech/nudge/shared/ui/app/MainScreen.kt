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
package com.yugentech.nudge.shared.ui.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthCompact
import com.yugentech.nudge.shared.ui.app.components.BottomNavBar
import com.yugentech.nudge.shared.ui.app.components.SideNavRail
import com.yugentech.nudge.shared.ui.components.settings.smoothBottomScrimBrush
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import com.yugentech.nudge.shared.ui.habit.ui.sections.HabitsList
import com.yugentech.nudge.shared.ui.navigation.rememberNavTransitions
import com.yugentech.nudge.shared.ui.navigation.screen.BottomBarScreen
import com.yugentech.nudge.shared.ui.setting.SettingsAction
import com.yugentech.nudge.shared.ui.setting.ui.section.RootPage
import com.yugentech.nudge.shared.ui.task.ui.TasksPage
import com.yugentech.nudge.shared.ui.viewmodel.HabitViewModel
import com.yugentech.nudge.shared.ui.viewmodel.SettingsViewModel
import com.yugentech.nudge.shared.ui.viewmodel.TasksViewModel

private val bottomNavItems = BottomBarScreen.items

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(
    startScreen: BottomBarScreen,
    isUserSubscribed: Boolean,
    tasksViewModel: TasksViewModel,
    habitViewModel: HabitViewModel,
    settingsViewModel: SettingsViewModel,
    onOpenPaywall: () -> Unit,
    onHabitAnalytics: () -> Unit,
    onOverallAnalytics: () -> Unit,
    onLookAndFeel: () -> Unit,
    onLanguage: () -> Unit,
    onBackup: () -> Unit,
    onChangelog: () -> Unit,
    onAbout: () -> Unit,
) {
    val isCompact = LocalWindowSizeClass.current.isWidthCompact()

    var currentScreen by
        rememberSaveable(
            stateSaver = Saver(save = { it.route }, restore = { BottomBarScreen.fromRoute(it) })
        ) {
            mutableStateOf(startScreen)
        }
    // Once a tab is picked, a late change to the starting section no longer moves the user
    var hasPickedTab by rememberSaveable { mutableStateOf(false) }
    val saveableStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(startScreen) { if (!hasPickedTab) currentScreen = startScreen }

    // Back from another tab returns to the starting one; from there it leaves the app
    BackHandler(enabled = currentScreen != startScreen) { currentScreen = startScreen }

    val onSelected: (BottomBarScreen) -> Unit = { screen ->
        hasPickedTab = true
        currentScreen = screen
    }

    val transitions = rememberNavTransitions(isCompact)
    val pages =
        @Composable {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val navigatingRight =
                        bottomNavItems.indexOf(targetState) > bottomNavItems.indexOf(initialState)
                    transitions.tabSwitch(forward = navigatingRight)
                },
                label = "TabSwitch",
            ) { screen ->
                saveableStateHolder.SaveableStateProvider(screen.route) {
                    when (screen) {
                        BottomBarScreen.Tasks -> {
                            val state by tasksViewModel.state.collectAsStateWithLifecycle()

                            TasksPage(
                                state = state,
                                onAction = tasksViewModel::onAction,
                                isPlusUser = isUserSubscribed,
                                onOpenPaywall = onOpenPaywall,
                            )
                        }

                        BottomBarScreen.Habits -> {
                            val state by habitViewModel.state.collectAsStateWithLifecycle()

                            LaunchedEffect(Unit) {
                                habitViewModel.onAction(HabitsAction.OnHabitsOpened)
                            }

                            HabitsList(
                                state = state,
                                onAction = habitViewModel::onAction,
                                onNavigateToAnalytics = onHabitAnalytics,
                                onNavigateToPaywall = onOpenPaywall,
                                onNavigateToOverallAnalytics = onOverallAnalytics,
                                isUserSubscribed = isUserSubscribed,
                                modifier = Modifier.background(colorScheme.background),
                            )
                        }

                        BottomBarScreen.Settings -> {
                            val state by settingsViewModel.state.collectAsStateWithLifecycle()

                            LaunchedEffect(Unit) {
                                settingsViewModel.onAction(SettingsAction.OnSettingsOpened)
                            }

                            RootPage(
                                modifier = Modifier.background(colorScheme.background),
                                state = state,
                                onAction = settingsViewModel::onAction,
                                onNavigateToLookAndFeel = onLookAndFeel,
                                onNavigateToLanguage = onLanguage,
                                onNavigateToBackup = onBackup,
                                onNavigateToChangelog = onChangelog,
                                onNavigateToAppInfo = onAbout,
                            )
                        }
                    }
                }
            }
        }

    if (!isCompact) {
        Row(modifier = Modifier.fillMaxSize().background(colorScheme.background)) {
            SideNavRail(
                items = bottomNavItems,
                currentScreen = currentScreen,
                onSelected = onSelected,
            )
            Box(modifier = Modifier.weight(1f)) { pages() }
        }
    } else {
        var dockHeightPx by remember { mutableIntStateOf(0) }
        val density = LocalDensity.current
        val background = colorScheme.background
        val scrimBrush =
            remember(background) { smoothBottomScrimBrush(background, bottomAlpha = 0.95f) }

        // As in Sessions, the pages run down under the floating dock
        Box(modifier = Modifier.fillMaxSize().background(background)) {
            pages()

            // A soft fade into the background along the bottom, under the dock, so the page
            // dissolves away behind it instead of being cut off at a hard edge
            if (dockHeightPx > 0) {
                Box(
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(with(density) { dockHeightPx.toDp() } + BottomFadeExtra)
                            .background(scrimBrush)
                )
            }

            BottomNavBar(
                items = bottomNavItems,
                currentScreen = currentScreen,
                onSelected = onSelected,
                modifier =
                    Modifier.align(Alignment.BottomCenter).onSizeChanged {
                        dockHeightPx = it.height
                    },
            )
        }
    }
}

/** How far the bottom fade reaches above the dock. */
private val BottomFadeExtra = 24.dp
