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
package com.yugentech.nudge.shared.ui.localization

import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.language_name_chinese
import nudge.shared.ui.generated.resources.language_name_english
import nudge.shared.ui.generated.resources.language_name_french
import nudge.shared.ui.generated.resources.language_name_german
import nudge.shared.ui.generated.resources.language_name_japanese
import nudge.shared.ui.generated.resources.language_name_korean
import nudge.shared.ui.generated.resources.language_name_portuguese
import nudge.shared.ui.generated.resources.language_name_russian
import nudge.shared.ui.generated.resources.language_name_spanish
import org.jetbrains.compose.resources.StringResource

enum class AppLanguage(val tag: String, val nativeName: String, val displayName: StringResource) {
    English("en", "English", Res.string.language_name_english),
    Spanish("es", "Español", Res.string.language_name_spanish),
    Portuguese("pt-BR", "Português", Res.string.language_name_portuguese),
    French("fr", "Français", Res.string.language_name_french),
    German("de", "Deutsch", Res.string.language_name_german),
    Japanese("ja", "日本語", Res.string.language_name_japanese),
    Korean("ko", "한국어", Res.string.language_name_korean),
    Chinese("zh-CN", "中文", Res.string.language_name_chinese),
    Russian("ru", "Русский", Res.string.language_name_russian);

    companion object {
        fun fromTag(tag: String?): AppLanguage? {
            if (tag.isNullOrBlank()) return null
            entries
                .firstOrNull { it.tag.equals(tag, ignoreCase = true) }
                ?.let {
                    return it
                }
            val language = tag.substringBefore('-').substringBefore('_')
            return entries.firstOrNull {
                it.tag.substringBefore('-').equals(language, ignoreCase = true)
            }
        }
    }
}
