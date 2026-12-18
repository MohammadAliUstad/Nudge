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

import com.yugentech.nudge.core.billing.BillingHandler
import com.yugentech.nudge.core.interfaces.AlarmScheduler
import com.yugentech.nudge.core.interfaces.AnalyticsWrapper
import com.yugentech.nudge.core.interfaces.AppNotificationManager
import com.yugentech.nudge.core.interfaces.BiometricUtils
import com.yugentech.nudge.logic.di.LogicModules
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(includes = [LogicModules::class])
class IosModules {
    @Single fun getAlarmScheduler(): AlarmScheduler = IosAlarmScheduler(NudgeSdk.services.alarms)

    @Single
    fun getNotificationManager(): AppNotificationManager =
        IosNotificationManager(NudgeSdk.services.notifications)

    @Single fun getBillingHandler(): BillingHandler = NudgeSdk.billingHandler

    @Single
    fun getAnalyticsWrapper(): AnalyticsWrapper = IosAnalyticsWrapper(NudgeSdk.services.analytics)

    @Single
    fun getBiometricUtils(): BiometricUtils = IosBiometricUtils(NudgeSdk.services.biometrics)
}
