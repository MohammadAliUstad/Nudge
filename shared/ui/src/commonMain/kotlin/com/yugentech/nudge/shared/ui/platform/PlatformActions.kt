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
package com.yugentech.nudge.shared.ui.platform

import androidx.compose.runtime.Composable

class PlatformActions(val share: ((String) -> Unit)?, val openNotificationSettings: (() -> Unit)?)

@Composable expect fun rememberPlatformActions(): PlatformActions

object AppLinks {
    const val GITHUB = "https://github.com/MohammadAliUstad/Nudge"
    const val ISSUES = "https://github.com/MohammadAliUstad/Nudge/issues"
    const val GRIT = "https://github.com/shub39/Grit"
    const val KOFI = "https://ko-fi.com/yugentech"
    const val EMAIL = "mailto:yugentech.kazuki@gmail.com"
    const val STORE = "https://play.google.com/store/apps/details?id=com.yugentech.nudge"
    const val SESSIONS_STORE =
        "https://play.google.com/store/apps/details?id=com.yugentech.sessions"
    const val LORDICON = "https://lordicon.com"
}
