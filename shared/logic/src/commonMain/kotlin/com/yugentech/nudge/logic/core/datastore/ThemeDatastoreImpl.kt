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
package com.yugentech.nudge.logic.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.yugentech.nudge.core.interfaces.ThemeDatastore
import com.yugentech.nudge.core.theme.AppTheme
import com.yugentech.nudge.core.theme.ColorTheme
import com.yugentech.nudge.core.theme.Fonts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [ThemeDatastore::class])
class ThemeDatastoreImpl(private val datastore: DataStore<Preferences>) : ThemeDatastore {
    companion object {
        private val appThemeKey = stringPreferencesKey("app_theme")
        private val colorThemeKey = stringPreferencesKey("color_theme")
        private val amoledKey = booleanPreferencesKey("amoled")
        private val fontPrefKey = stringPreferencesKey("font")
    }

    override suspend fun resetAppTheme() {
        datastore.edit { settings ->
            settings[colorThemeKey] = ColorTheme.DYNAMIC.name
            settings[amoledKey] = false
            settings[fontPrefKey] = Fonts.GOOGLE_SANS.name
        }
    }

    override fun getAppThemeFlow(): Flow<AppTheme> =
        datastore.data.map { prefs ->
            prefs[appThemeKey]?.let { name -> AppTheme.entries.firstOrNull { it.name == name } }
                ?: AppTheme.SYSTEM
        }

    override suspend fun setAppTheme(theme: AppTheme) {
        datastore.edit { prefs -> prefs[appThemeKey] = theme.name }
    }

    override fun getColorThemeFlow(): Flow<ColorTheme> =
        datastore.data.map { prefs ->
            prefs[colorThemeKey]?.let { name -> ColorTheme.entries.firstOrNull { it.name == name } }
                ?: ColorTheme.DYNAMIC
        }

    override suspend fun setColorTheme(colorTheme: ColorTheme) {
        datastore.edit { prefs -> prefs[colorThemeKey] = colorTheme.name }
    }

    override fun getAmoledPref(): Flow<Boolean> =
        datastore.data.map { prefs -> prefs[amoledKey] == true }

    override suspend fun setAmoledPref(pref: Boolean) {
        datastore.edit { prefs -> prefs[amoledKey] = pref }
    }

    override fun getFontPrefFlow(): Flow<Fonts> =
        datastore.data.map { prefs ->
            prefs[fontPrefKey]?.let { name -> Fonts.entries.firstOrNull { it.name == name } }
                ?: Fonts.GOOGLE_SANS
        }

    override suspend fun setFontPref(font: Fonts) {
        datastore.edit { prefs -> prefs[fontPrefKey] = font.name }
    }
}
