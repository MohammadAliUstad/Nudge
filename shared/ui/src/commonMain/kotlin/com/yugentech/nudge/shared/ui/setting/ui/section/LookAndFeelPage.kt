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
package com.yugentech.nudge.shared.ui.setting.ui.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.Theme
import com.yugentech.nudge.shared.ui.components.settings.SettingsSubpage
import com.yugentech.nudge.shared.ui.setting.SettingsAction
import com.yugentech.nudge.shared.ui.setting.SettingsState
import com.yugentech.nudge.shared.ui.setting.ui.appearance.AmoledThemeSelector
import com.yugentech.nudge.shared.ui.setting.ui.appearance.FontSelector
import com.yugentech.nudge.shared.ui.setting.ui.appearance.ThemeColorSelector
import com.yugentech.nudge.shared.ui.setting.ui.appearance.ThemeModeSelector
import com.yugentech.nudge.shared.ui.theme.NudgeTheme
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.appearance
import nudge.shared.ui.generated.resources.appearance_subtitle
import org.jetbrains.compose.resources.stringResource

@Composable
fun LookAndFeelPage(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = state.theme

    SettingsSubpage(
        title = stringResource(Res.string.appearance),
        subtitle = stringResource(Res.string.appearance_subtitle),
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            ThemeModeSelector(
                theme = theme,
                onSelect = { onAction(SettingsAction.ChangeAppTheme(it)) },
            )
        }
        item {
            AmoledThemeSelector(
                theme = theme,
                onToggle = { onAction(SettingsAction.ChangeAmoled(it)) },
                modifier = Modifier.padding(top = MaterialTheme.spacing.s),
            )
        }
        item {
            FontSelector(
                current = theme.font,
                onSelect = { onAction(SettingsAction.ChangeFontPref(it)) },
            )
        }
        item {
            ThemeColorSelector(
                theme = theme,
                onSelect = { onAction(SettingsAction.ChangeColorTheme(it)) },
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    NudgeTheme(theme = Theme(appTheme = AppTheme.DARK)) {
        LookAndFeelPage(state = SettingsState(), onAction = {}, onNavigateBack = {})
    }
}
