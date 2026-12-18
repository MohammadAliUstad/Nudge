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
package com.yugentech.nudge.app

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.os.Build
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.yugentech.nudge.BuildConfig
import com.yugentech.nudge.analytics.AnalyticsInitializer
import com.yugentech.nudge.billing.BillingInitializer
import com.yugentech.nudge.core.NudgeLogger
import com.yugentech.nudge.core.data.notification.NudgeNotificationManager
import com.yugentech.nudge.di.NudgeModules
import com.yugentech.nudge.shared.ui.localization.AppLocale
import com.yugentech.nudge.widgets.all_tasks_widget.AllTasksWidgetReceiver
import com.yugentech.nudge.widgets.habit_overview_widget.HabitOverviewWidgetReceiver
import com.yugentech.nudge.widgets.habit_streak_widget.HabitStreakWidgetReceiver
import com.yugentech.nudge.widgets.habit_week_chart_widget.HabitWeekChartWidgetReceiver
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.plugin.module.dsl.startKoin

class NudgeApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()

        NudgeNotificationManager.createNotificationChannel(this)

        startKoin<NudgeModules> {
            if (BuildConfig.DEBUG) androidLogger()
            androidContext(this@NudgeApplication)
        }

        BillingInitializer().initialize(this)
        AnalyticsInitializer().setup(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            val manager = GlanceAppWidgetManager(applicationContext)

            @SuppressLint("CheckResult")
            MainScope().launch {
                try {
                    manager.setWidgetPreviews(HabitOverviewWidgetReceiver::class)
                    manager.setWidgetPreviews(HabitStreakWidgetReceiver::class)
                    manager.setWidgetPreviews(AllTasksWidgetReceiver::class)
                    manager.setWidgetPreviews(HabitWeekChartWidgetReceiver::class)
                } catch (e: Exception) {
                    NudgeLogger.e("NudgeApplication", "Error while setting up widget previews", e)
                }
            }
        }
    }
}
