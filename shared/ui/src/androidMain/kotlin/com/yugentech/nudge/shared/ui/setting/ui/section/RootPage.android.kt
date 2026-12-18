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

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.yugentech.nudge.shared.ui.localization.AppLocale
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.language_system_default
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun currentLanguageName(): String? {
    LocalConfiguration.current
    return AppLocale.current(LocalContext.current)?.nativeName
        ?: stringResource(Res.string.language_system_default)
}
