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

class IosReminder(
    val id: String,
    val title: String,
    val body: String,
    val hour: Int,
    val minute: Int,
    val weekdays: List<Int>,
    val fireAtEpochMillis: Long?,
)

interface IosAlarmBridge {
    fun schedule(reminder: IosReminder)

    fun cancel(id: String)

    fun cancelAll()
}

interface IosNotificationBridge {
    fun show(id: String, title: String, body: String)

    fun cancel(id: String)
}

interface IosBillingBridge {
    fun isPlusUser(): Boolean

    fun isFoss(): Boolean
}

interface IosAnalyticsBridge {
    fun track(event: String, properties: Map<String, String>)
}

interface IosBiometricBridge {
    fun getAuthenticators(): Int

    fun authenticationAvailable(): Boolean

    fun authenticate(reason: String, onResult: (Boolean) -> Unit)
}

class IosPlatformServices(
    val alarms: IosAlarmBridge,
    val notifications: IosNotificationBridge,
    val billing: IosBillingBridge,
    val analytics: IosAnalyticsBridge,
    val biometrics: IosBiometricBridge,
) {
    constructor() :
        this(
            alarms = NoopAlarmBridge,
            notifications = NoopNotificationBridge,
            billing = NoopBillingBridge,
            analytics = NoopAnalyticsBridge,
            biometrics = NoopBiometricBridge,
        )
}

internal object NoopAlarmBridge : IosAlarmBridge {
    override fun schedule(reminder: IosReminder) = Unit

    override fun cancel(id: String) = Unit

    override fun cancelAll() = Unit
}

internal object NoopNotificationBridge : IosNotificationBridge {
    override fun show(id: String, title: String, body: String) = Unit

    override fun cancel(id: String) = Unit
}

internal object NoopBillingBridge : IosBillingBridge {
    override fun isPlusUser(): Boolean = false

    override fun isFoss(): Boolean = false
}

internal object NoopAnalyticsBridge : IosAnalyticsBridge {
    override fun track(event: String, properties: Map<String, String>) = Unit
}

internal object NoopBiometricBridge : IosBiometricBridge {
    override fun getAuthenticators(): Int = 0

    override fun authenticationAvailable(): Boolean = false

    override fun authenticate(reason: String, onResult: (Boolean) -> Unit) = onResult(true)
}
