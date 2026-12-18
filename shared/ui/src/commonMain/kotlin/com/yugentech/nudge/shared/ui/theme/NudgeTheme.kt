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
package com.yugentech.nudge.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.Theme
import com.yugentech.nudge.shared.ui.theme.tokens.LocalDesignTokens
import com.yugentech.nudge.shared.ui.theme.tokens.TokensCompact

@Composable
fun NudgeTheme(
    theme: Theme = Theme(),
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val colorScheme = getColorScheme(theme = theme, isSystemDark = isSystemDark)
    val amoledActive = theme.isDark(isSystemDark) && theme.isAmoled
    val typography = nudgeTypography(theme.font.toFontFamily())

    CompositionLocalProvider(
        LocalDesignTokens provides TokensCompact,
        LocalAmoledActive provides amoledActive,
        LocalHapticFeedback provides rememberGatedHaptics(hapticsEnabled),
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = typography,
            content = content,
        )
    }
}

fun Theme.isDark(isSystemDark: Boolean): Boolean =
    when (appTheme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> isSystemDark
    }

private class GatedHapticFeedback(
    private val system: HapticFeedback,
    private val enabled: () -> Boolean,
) : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        if (enabled()) system.performHapticFeedback(hapticFeedbackType)
    }
}

@Composable
private fun rememberGatedHaptics(enabled: Boolean): HapticFeedback {
    val system = LocalHapticFeedback.current
    val currentEnabled by rememberUpdatedState(enabled)
    return remember(system) { GatedHapticFeedback(system) { currentEnabled } }
}
