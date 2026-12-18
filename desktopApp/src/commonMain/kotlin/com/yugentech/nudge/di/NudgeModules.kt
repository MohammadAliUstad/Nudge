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
package com.yugentech.nudge.di

import com.yugentech.nudge.core.AnalyticsEvent
import com.yugentech.nudge.core.NudgeLogger
import com.yugentech.nudge.core.billing.BillingHandler
import com.yugentech.nudge.core.billing.SubscriptionResult
import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.interfaces.AlarmScheduler
import com.yugentech.nudge.core.interfaces.AnalyticsWrapper
import com.yugentech.nudge.core.interfaces.AppNotificationManager
import com.yugentech.nudge.core.interfaces.BiometricUtils
import com.yugentech.nudge.core.tasks.SubTask
import com.yugentech.nudge.core.tasks.Task
import com.yugentech.nudge.logic.di.LogicModules
import com.yugentech.nudge.shared.ui.di.UIModules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Configuration
@Module(includes = [UIModules::class, LogicModules::class])
@ComponentScan("com.yugentech.nudge")
class NudgeModules {
    @Single
    fun provideBiometricUtils(): BiometricUtils =
        object : BiometricUtils {
            override fun getAuthenticators(): Int = 0

            override fun authenticationAvailable(): Boolean = false
        }

    @Single
    fun provideBillingHandler(): BillingHandler =
        object : BillingHandler {
            override val isPlus: StateFlow<Boolean> = MutableStateFlow(true)

            override suspend fun isPlusUser(): Boolean = true

            override suspend fun userResult(): SubscriptionResult = SubscriptionResult.Subscribed

            override suspend fun isFoss(): Boolean = true
        }

    @Single
    fun provideAnalyticsWrapper(): AnalyticsWrapper =
        object : AnalyticsWrapper {
            override fun trackEvent(event: AnalyticsEvent, properties: Map<String, Any>) {
                NudgeLogger.d("Analytics", "${event.name}: $properties")
            }
        }

    @Single
    fun getAlarmScheduler(): AlarmScheduler =
        object : AlarmScheduler {
            override fun schedule(habit: Habit) {
                NudgeLogger.d("AlarmScheduler", "Scheduled: $habit")
            }

            override fun schedule(task: Task) {
                NudgeLogger.d("AlarmScheduler", "Scheduled: $task")
            }

            override fun schedule(subTask: SubTask) {
                NudgeLogger.d("AlarmScheduler", "Scheduled: $subTask")
            }

            override fun cancel(habit: Habit) {
                NudgeLogger.d("AlarmScheduler", "Cancelled: $habit")
            }

            override fun cancel(task: Task) {
                NudgeLogger.d("AlarmScheduler", "Cancelled: $task")
            }

            override fun cancel(subTask: SubTask) {
                NudgeLogger.d("AlarmScheduler", "Cancelled: $subTask")
            }

            override fun cancelAll() {
                NudgeLogger.d("AlarmScheduler", "Cancelled all alarms")
            }
        }

    @Single
    fun getNotificationManager(): AppNotificationManager =
        object : AppNotificationManager {
            override fun habitNotification(habit: Habit) {
                NudgeLogger.d("NotificationManager", "Habit Notification: $habit")
            }

            override fun taskNotification(task: Task) {
                NudgeLogger.d("NotificationManager", "Task Notification: $task")
            }

            override fun subTaskNotification(subTask: SubTask) {
                NudgeLogger.d("NotificationManager", "SubTask Notification: $subTask")
            }

            override fun cancelNotification(habitId: Int) {
                NudgeLogger.d("NotificationManager", "Cancel Habit Notification: $habitId")
            }

            override fun cancelNotification(task: Task) {
                NudgeLogger.d("NotificationManager", "Cancel Task Notification: $task")
            }

            override fun cancelNotification(subTask: SubTask) {
                NudgeLogger.d("NotificationManager", "Cancel SubTask Notification: $subTask")
            }
        }
}
