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
package com.yugentech.nudge.shared.ui.ios

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.yugentech.nudge.logic.ios.NudgeSdk
import com.yugentech.nudge.shared.ui.components.FossPaywall
import com.yugentech.nudge.shared.ui.navigation.host.AppNavHost
import com.yugentech.nudge.shared.ui.theme.NudgeTheme
import com.yugentech.nudge.shared.ui.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NudgeIosApp() {
    val mainViewModel = koinViewModel<MainViewModel>()
    val state by mainViewModel.state.collectAsStateWithLifecycle()

    var showContent by remember { mutableStateOf(false) }
    var askedForAuthentication by remember { mutableStateOf(false) }

    LaunchedEffect(state.isAppUnlocked, state.isBiometricLockOn) {
        val isLockOn = state.isBiometricLockOn ?: return@LaunchedEffect

        when {
            !isLockOn || state.isAppUnlocked -> showContent = true
            askedForAuthentication -> Unit
            !NudgeSdk.biometricsAvailable() -> {
                mainViewModel.setBiometricLock(false)
                showContent = true
            }
            else -> {
                askedForAuthentication = true
                NudgeSdk.authenticate("Unlock Nudge") { success ->
                    if (success) mainViewModel.setAppUnlocked(true)
                    showContent = true
                }
            }
        }
    }

    if (showContent) {
        val navController = rememberNavController()
        AppNavHost(navController = navController, paywall = { _, _ -> FossPaywall() })
    } else {
        NudgeTheme(theme = state.theme) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {}
        }
    }
}
