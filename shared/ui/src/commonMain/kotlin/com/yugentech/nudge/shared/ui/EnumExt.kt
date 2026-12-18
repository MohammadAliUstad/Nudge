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
package com.yugentech.nudge.shared.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.habits.CalendarType
import com.yugentech.nudge.core.habits.StreakPosition
import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.Fonts
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.StringResource

fun AppTheme.toDisplayString(): StringResource {
    return when (this) {
        SYSTEM -> Res.string.system
        DARK -> Res.string.dark
        LIGHT -> Res.string.light
    }
}

fun Fonts.toDisplayString(): String {
    return when (this) {
        GOOGLE_SANS -> "Google Sans"
        OUTFIT -> "Outfit"
        MANROPE -> "Manrope"
        URBANIST -> "Urbanist"
        FIGTREE -> "Figtree"
        GARAMOND -> "Garamond"
    }
}

fun Fonts.toFontRes(): FontResource {
    return when (this) {
        GOOGLE_SANS -> Res.font.google_sans_flex
        OUTFIT -> Res.font.outfit
        MANROPE -> Res.font.manrope
        URBANIST -> Res.font.urbanist
        FIGTREE -> Res.font.figtree
        GARAMOND -> Res.font.eb_garamond
    }
}

fun CalendarType.toStringRes(): StringResource {
    return when (this) {
        MONTH -> Res.string.monthly
        YEAR -> Res.string.yearly
    }
}

fun calendarMapStreakShape(
    streakPosition: StreakPosition,
    isFirstDayOfWeek: Boolean,
    isLastDayOfWeek: Boolean,
    isFirstDayOfMonth: Boolean,
    isLastDayOfMonth: Boolean,
): Shape {
    if (streakPosition == StreakPosition.ISOLATED) return CircleShape

    val leftRadius =
        when {
            streakPosition == StreakPosition.START -> 20.dp
            isFirstDayOfWeek || isFirstDayOfMonth -> 4.dp
            else -> 0.dp
        }

    val rightRadius =
        when {
            streakPosition == StreakPosition.END -> 20.dp
            isLastDayOfWeek || isLastDayOfMonth -> 4.dp
            else -> 0.dp
        }

    return RoundedCornerShape(
        topStart = leftRadius,
        bottomStart = leftRadius,
        topEnd = rightRadius,
        bottomEnd = rightRadius,
    )
}

fun heatMapStreakShape(
    streakPosition: StreakPosition,
    isFirstDayOfWeek: Boolean,
    isLastDayOfWeek: Boolean,
): Shape {
    if (streakPosition == StreakPosition.ISOLATED) return CircleShape

    val topRadius =
        when {
            streakPosition == StreakPosition.START -> 20.dp
            isFirstDayOfWeek -> 4.dp
            else -> 0.dp
        }

    val bottomRadius =
        when {
            streakPosition == StreakPosition.END -> 20.dp
            isLastDayOfWeek -> 4.dp
            else -> 0.dp
        }

    return RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius,
    )
}
