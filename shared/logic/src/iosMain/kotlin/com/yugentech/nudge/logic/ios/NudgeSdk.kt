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
package com.yugentech.nudge.logic.ios

import com.yugentech.nudge.core.habits.HabitRepo
import com.yugentech.nudge.core.interfaces.ChangelogManager
import com.yugentech.nudge.core.interfaces.SettingsDatastore
import com.yugentech.nudge.core.interfaces.ThemeDatastore
import com.yugentech.nudge.core.settings.backup.ExportRepo
import com.yugentech.nudge.core.settings.backup.RestoreRepo
import com.yugentech.nudge.core.tasks.TaskRepo
import org.koin.mp.KoinPlatformTools

object NudgeSdk {
    internal var services: IosPlatformServices = IosPlatformServices()
        private set

    internal var billingHandler: IosBillingHandler = IosBillingHandler(NoopBillingBridge)
        private set

    private val koin
        get() =
            KoinPlatformTools.defaultContext().getOrNull()
                ?: error("The Nudge graph is not started yet, create the UI first")

    fun configure(services: IosPlatformServices) {
        this.services = services
        this.billingHandler = IosBillingHandler(services.billing)
    }

    fun configure() = configure(IosPlatformServices())

    fun refreshBilling() = billingHandler.refresh()

    fun biometricsAvailable(): Boolean = services.biometrics.authenticationAvailable()

    fun authenticate(reason: String, onResult: (Boolean) -> Unit) =
        services.biometrics.authenticate(reason, onResult)

    val habits: HabitRepo
        get() = koin.get()

    val tasks: TaskRepo
        get() = koin.get()

    val themeDatastore: ThemeDatastore
        get() = koin.get()

    val settingsDatastore: SettingsDatastore
        get() = koin.get()

    val exportRepo: ExportRepo
        get() = koin.get()

    val restoreRepo: RestoreRepo
        get() = koin.get()

    val changelogManager: ChangelogManager
        get() = koin.get()
}
