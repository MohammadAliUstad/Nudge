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
package com.yugentech.nudge.core.interfaces

import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.ColorTheme
import com.yugentech.nudge.core.theme.Fonts
import kotlinx.coroutines.flow.Flow

interface ThemeDatastore {
    suspend fun resetAppTheme()

    fun getAppThemeFlow(): Flow<AppTheme>

    suspend fun setAppTheme(theme: AppTheme)

    fun getColorThemeFlow(): Flow<ColorTheme>

    suspend fun setColorTheme(colorTheme: ColorTheme)

    fun getAmoledPref(): Flow<Boolean>

    suspend fun setAmoledPref(pref: Boolean)

    fun getFontPrefFlow(): Flow<Fonts>

    suspend fun setFontPref(font: Fonts)
}
