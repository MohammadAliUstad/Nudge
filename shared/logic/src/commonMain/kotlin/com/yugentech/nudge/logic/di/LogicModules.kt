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
package com.yugentech.nudge.logic.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.yugentech.nudge.core.habits.HabitRepo
import com.yugentech.nudge.core.habits.HabitStatusHandler
import com.yugentech.nudge.core.interfaces.AlarmScheduler
import com.yugentech.nudge.core.tasks.TaskRepo
import com.yugentech.nudge.core.tasks.TasksStatusHandler
import com.yugentech.nudge.logic.core.datastore.DatastoreFactory
import com.yugentech.nudge.logic.habits.database.HabitCategoryDao
import com.yugentech.nudge.logic.habits.database.HabitDatabase
import com.yugentech.nudge.logic.habits.database.HabitDbFactory
import com.yugentech.nudge.logic.habits.database.HabitStatusDao
import com.yugentech.nudge.logic.habits.database.HabitsDao
import com.yugentech.nudge.logic.tasks.database.CategoryDao
import com.yugentech.nudge.logic.tasks.database.SubTaskDao
import com.yugentech.nudge.logic.tasks.database.TaskDatabase
import com.yugentech.nudge.logic.tasks.database.TaskDbFactory
import com.yugentech.nudge.logic.tasks.database.TasksDao
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("com.yugentech.nudge.logic")
class LogicModules {
    @Single
    fun getDatastorePreferences(factory: DatastoreFactory): DataStore<Preferences> =
        factory.getPreferencesDataStore()

    @Single fun getTaskDatabase(factory: TaskDbFactory): TaskDatabase = factory.create().build()

    @Single fun getHabitDatabase(factory: HabitDbFactory): HabitDatabase = factory.create().build()

    @Single fun getTasksDao(db: TaskDatabase): TasksDao = db.taskDao()

    @Single fun getCategoryDao(db: TaskDatabase): CategoryDao = db.categoryDao()

    @Single fun getSubTasksDao(db: TaskDatabase): SubTaskDao = db.subTaskDao()

    @Single fun getHabitsDao(db: HabitDatabase): HabitsDao = db.habitDao()

    @Single fun getHabitStatusDao(db: HabitDatabase): HabitStatusDao = db.habitStatusDao()

    @Single fun getHabitCategoryDao(db: HabitDatabase): HabitCategoryDao = db.habitCategoryDao()

    @Single
    fun getTasksStatusHandler(repo: TaskRepo, scheduler: AlarmScheduler): TasksStatusHandler =
        TasksStatusHandler(repo, scheduler)

    @Single
    fun getHabitStatusHandler(repo: HabitRepo): HabitStatusHandler = HabitStatusHandler(repo)
}
