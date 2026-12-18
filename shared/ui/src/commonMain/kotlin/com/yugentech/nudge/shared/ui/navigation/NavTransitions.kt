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
package com.yugentech.nudge.shared.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import com.yugentech.nudge.shared.ui.navigation.screen.AppScreen

/*
 * Material 3 motion for screen changes, matching Sessions' NavTransitions.
 *
 * Shared axis X, for opening a screen and going back, and for switching tabs: both screens move
 * 30 dp along the x axis while the old one fades out quickly and the new one fades in after it.
 * Shared axis Y, for screens that rise over the app (the paywall, and overall analytics on a
 * compact window): the content moves 30 dp up on the way in and down on the way out.
 */

private const val DURATION_MS = 300

/** The share of the duration in which the outgoing screen fades out (Material: 90 of 300 ms). */
private const val FADE_OUT_SHARE = 0.3f

/** Material 3's emphasized easing (motion.easing.emphasized). */
private val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/**
 * The app's one [NavTransitions], for the nav host and for screens that animate their own content.
 * [isCompact]: a compact window, where overall analytics opens vertically like a sheet.
 */
@Composable
fun rememberNavTransitions(isCompact: Boolean): NavTransitions {
    val slideDistancePx = with(LocalDensity.current) { 30.dp.roundToPx() }
    return remember(slideDistancePx, isCompact) { NavTransitions(slideDistancePx, isCompact) }
}

/** [slideDistancePx]: how far screens move (30 dp; the transitions work in pixels). */
class NavTransitions(private val slideDistancePx: Int, private val isCompact: Boolean) {

    /**
     * Switching tabs, with the same shared axis X as opening a screen: [forward] when the new tab
     * is to the right of the old one, so they move the way the tab bar reads.
     */
    fun tabSwitch(forward: Boolean): ContentTransform =
        sharedAxisXIn(forward) togetherWith sharedAxisXOut(forward)

    // Opening a screen moves along the axis of the screen being opened
    fun enter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        if (scope.targetState.isVertical()) sharedAxisYIn(up = true)
        else sharedAxisXIn(forward = true)

    fun exit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        if (scope.targetState.isVertical()) sharedAxisYOut(up = true)
        else sharedAxisXOut(forward = true)

    // Going back moves along the axis of the screen being closed
    fun popEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        if (scope.initialState.isVertical()) sharedAxisYIn(up = false)
        else sharedAxisXIn(forward = false)

    fun popExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        if (scope.initialState.isVertical()) sharedAxisYOut(up = false)
        else sharedAxisXOut(forward = false)

    private fun NavBackStackEntry.isVertical(): Boolean =
        when (destination.route) {
            AppScreen.Paywall.route -> true
            AppScreen.OverallAnalytics.route -> isCompact
            else -> false
        }

    /** Forward: comes in from the right. Back: from the left. */
    private fun sharedAxisXIn(forward: Boolean): EnterTransition =
        slideInHorizontally(tween(DURATION_MS, easing = EmphasizedEasing)) {
            if (forward) slideDistancePx else -slideDistancePx
        } + fadeIn(fadeInSpec())

    /** Forward: leaves to the left. Back: to the right. */
    private fun sharedAxisXOut(forward: Boolean): ExitTransition =
        slideOutHorizontally(tween(DURATION_MS, easing = EmphasizedEasing)) {
            if (forward) -slideDistancePx else slideDistancePx
        } + fadeOut(fadeOutSpec())

    /** Up: comes in from below. Down: from above. */
    private fun sharedAxisYIn(up: Boolean): EnterTransition =
        slideInVertically(tween(DURATION_MS, easing = EmphasizedEasing)) {
            if (up) slideDistancePx else -slideDistancePx
        } + fadeIn(fadeInSpec())

    /** Up: leaves upwards. Down: downwards. */
    private fun sharedAxisYOut(up: Boolean): ExitTransition =
        slideOutVertically(tween(DURATION_MS, easing = EmphasizedEasing)) {
            if (up) -slideDistancePx else slideDistancePx
        } + fadeOut(fadeOutSpec())
}

private val FADE_OUT_MS = (DURATION_MS * FADE_OUT_SHARE).toInt()

private fun fadeInSpec() =
    tween<Float>(
        DURATION_MS - FADE_OUT_MS,
        delayMillis = FADE_OUT_MS,
        easing = LinearOutSlowInEasing,
    )

private fun fadeOutSpec() = tween<Float>(FADE_OUT_MS, easing = FastOutLinearInEasing)
