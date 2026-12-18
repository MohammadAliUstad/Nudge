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
package com.yugentech.nudge.shared.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthCompact
import com.yugentech.nudge.shared.ui.progressiveBlurPossible

object PageInsets {
    val NavBarHeight: Dp = 80.dp

    val Edge: Dp = 16.dp
}

enum class LazierBlur {
    None,
    Top,
}

object LazierDefaults {
    private val EdgeBlur: Dp = 24.dp

    @Composable
    fun navBarClearance(): Dp =
        if (LocalWindowSizeClass.current.isWidthCompact()) PageInsets.NavBarHeight else 0.dp

    @Composable
    fun appBarClearance(): Dp = if (LocalWindowSizeClass.current.isWidthCompact()) 6.dp else 0.dp

    @Composable
    fun pagePadding(): PaddingValues =
        PaddingValues(
            start = PageInsets.Edge,
            end = PageInsets.Edge,
            top = PageInsets.Edge + appBarClearance(),
            bottom = PageInsets.Edge + navBarClearance(),
        )

    @Composable
    fun contentPaddingWith(scaffoldPadding: PaddingValues): PaddingValues {
        val direction = LocalLayoutDirection.current
        val page = pagePadding()

        return PaddingValues(
            start =
                scaffoldPadding.calculateStartPadding(direction) +
                    page.calculateStartPadding(direction),
            end =
                scaffoldPadding.calculateEndPadding(direction) +
                    page.calculateEndPadding(direction),
            top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
            bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
        )
    }

    @Composable
    fun Modifier.lazierEdgeBlur(blur: LazierBlur): Modifier {
        val spec = edgeBlurSpec(blur) ?: return this

        return this.blur(blurRadiusSpec = spec)
    }

    @Composable
    fun edgeBlurSpec(edges: LazierBlur): BlurRadiusSpec? {
        if (edges == LazierBlur.None || !progressiveBlurPossible()) return null

        val blurTop = edges == LazierBlur.Top || edges == LazierBlur.Top

        return when {
            blurTop ->
                BlurRadiusSpec.verticalGradient(
                    listOf(BlurStop(0f, EdgeBlur), BlurStop(0.15f, 0.dp), BlurStop(1f, 0.dp))
                )

            else -> null
        }
    }
}
