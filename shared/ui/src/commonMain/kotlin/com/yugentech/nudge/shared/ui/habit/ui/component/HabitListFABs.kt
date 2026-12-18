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
package com.yugentech.nudge.shared.ui.habit.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.yugentech.nudge.shared.ui.components.NudgeFab
import com.yugentech.nudge.shared.ui.components.fabDockLift
import com.yugentech.nudge.shared.ui.habit.HabitState
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun HabitListFABs(
    state: HabitState,
    fabVisible: Boolean,
    isScrollingDown: Boolean,
    onAction: (HabitsAction) -> Unit,
    onNavigateToPaywall: () -> Unit,
    isUserSubscribed: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    NudgeFab(
        visible = fabVisible,
        isScrollingDown = isScrollingDown,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
            if (isUserSubscribed || state.habitsWithAnalytics.size <= 5) {
                onAction(HabitsAction.OnAddHabitClicked)
            } else onNavigateToPaywall()
        },
        icon = Res.drawable.add,
        label = stringResource(Res.string.add_habit),
        modifier = modifier.padding(bottom = fabDockLift()),
    )
}
