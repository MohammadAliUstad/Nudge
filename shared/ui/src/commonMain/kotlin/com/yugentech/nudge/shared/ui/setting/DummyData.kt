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
package com.yugentech.nudge.shared.ui.setting

import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.habits.HabitCategory
import com.yugentech.nudge.core.habits.HabitRepo
import com.yugentech.nudge.core.habits.HabitStatus
import com.yugentech.nudge.core.now
import com.yugentech.nudge.core.tasks.Category
import com.yugentech.nudge.core.tasks.CategoryColors
import com.yugentech.nudge.core.tasks.SubTask
import com.yugentech.nudge.core.tasks.Task
import com.yugentech.nudge.core.tasks.TaskRepo
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private data class HabitSeed(
    val title: String,
    val description: String,
    val category: String,
    val days: Set<DayOfWeek>,
    val hour: Int,
    val reliability: Double,
    val target: Double = 0.0,
    val unit: String = "",
)

private val WEEKDAYS = DayOfWeek.entries.toSet() - DayOfWeek.SATURDAY - DayOfWeek.SUNDAY
private val EVERY_DAY = DayOfWeek.entries.toSet()

private val HABIT_CATEGORIES =
    listOf(
        "Health" to CategoryColors.GREEN,
        "Mind" to CategoryColors.BLUE,
        "Growth" to CategoryColors.ORANGE,
    )

private val HABITS =
    listOf(
        HabitSeed(
            "Drink water",
            "8 glasses through the day",
            "Health",
            EVERY_DAY,
            9,
            0.82,
            8.0,
            "glasses",
        ),
        HabitSeed(
            "Morning run",
            "Easy pace, no excuses",
            "Health",
            setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY),
            6,
            0.62,
            5.0,
            "km",
        ),
        HabitSeed("Stretch", "", "Health", EVERY_DAY, 21, 0.55),
        HabitSeed("Meditate", "Ten quiet minutes", "Mind", EVERY_DAY, 7, 0.68, 10.0, "min"),
        HabitSeed("Journal", "Three lines before bed", "Mind", EVERY_DAY, 22, 0.5),
        HabitSeed("No phone after 11", "", "Mind", EVERY_DAY, 23, 0.44),
        HabitSeed("Read", "Any book counts", "Growth", EVERY_DAY, 21, 0.72, 20.0, "pages"),
        HabitSeed("Practice guitar", "", "Growth", WEEKDAYS, 19, 0.47, 30.0, "min"),
        HabitSeed("Learn Spanish", "One lesson", "Growth", EVERY_DAY, 13, 0.78),
        HabitSeed("Deep work block", "90 focused minutes", "Growth", WEEKDAYS, 10, 0.66),
    )

private val TASK_CATEGORIES =
    listOf(
        "Personal" to CategoryColors.BLUE,
        "Work" to CategoryColors.RED,
        "Errands" to CategoryColors.YELLOW,
    )

private val TASKS =
    mapOf(
        "Personal" to
            listOf(
                "Book dentist appointment" to emptyList(),
                "Plan weekend trip" to listOf("Pick a place", "Book a stay", "Make a playlist"),
                "Call grandma" to emptyList(),
                "Sort out old photos" to listOf("Phone", "Laptop", "Cloud backup"),
                "Renew passport" to emptyList(),
            ),
        "Work" to
            listOf(
                "Prepare quarterly review" to listOf("Collect numbers", "Draft slides", "Dry run"),
                "Reply to client email" to emptyList(),
                "Fix onboarding bug" to listOf("Reproduce", "Write test", "Ship fix"),
                "Update project roadmap" to emptyList(),
                "1:1 notes for Friday" to emptyList(),
            ),
        "Errands" to
            listOf(
                "Groceries" to listOf("Milk", "Eggs", "Coffee beans", "Spinach", "Bread"),
                "Pick up dry cleaning" to emptyList(),
                "Return library books" to emptyList(),
                "Buy birthday gift" to emptyList(),
            ),
    )

suspend fun fillDummyData(
    habitRepo: HabitRepo,
    taskRepo: TaskRepo,
    random: Random = Random.Default,
) {
    val today = LocalDate.now()

    HABIT_CATEGORIES.forEachIndexed { index, (name, color) ->
        if (habitRepo.getHabitCategories().none { it.name == name }) {
            habitRepo.upsertHabitCategory(
                HabitCategory(
                    name = name,
                    index = habitRepo.getHabitCategories().size + index,
                    color = color.color,
                )
            )
        }
    }
    val habitCategoryIds = habitRepo.getHabitCategories().associate { it.name to it.id }

    val startIndex = habitRepo.getHabits().size
    HABITS.forEachIndexed { i, seed ->
        val start = today.minus(random.nextInt(300, 365), DateTimeUnit.DAY)
        val habit =
            Habit(
                title = seed.title,
                description = seed.description,
                time =
                    LocalDateTime(
                        start,
                        LocalTime(seed.hour, listOf(0, 15, 30, 45).random(random)),
                    ),
                days = seed.days,
                index = startIndex + i,
                reminder = false,
                targetValue = seed.target,
                targetUnit = seed.unit,
                categoryId = habitCategoryIds[seed.category],
            )
        val habitId = habitRepo.upsertHabit(habit)
        if (habitId <= 0L) return@forEachIndexed

        for (status in generateHistory(habitId, seed, start, today, random)) {
            habitRepo.insertHabitStatus(status)
        }
    }

    TASK_CATEGORIES.forEachIndexed { index, (name, color) ->
        if (taskRepo.getCategories().none { it.name == name }) {
            taskRepo.upsertCategory(
                Category(
                    name = name,
                    index = taskRepo.getCategories().size + index,
                    color = color.color,
                )
            )
        }
    }
    val taskCategoryIds = taskRepo.getCategories().associate { it.name to it.id }

    TASKS.forEach { (categoryName, tasks) ->
        val categoryId = taskCategoryIds[categoryName] ?: return@forEach
        tasks.forEachIndexed { index, (title, subTasks) ->
            val done = random.nextDouble() < 0.33
            val taskId =
                taskRepo.upsertTask(
                    Task(categoryId = categoryId, title = title, index = index, status = done)
                )
            if (taskId <= 0L) return@forEachIndexed
            subTasks.forEachIndexed { subIndex, subTitle ->
                taskRepo.upsertSubTask(
                    SubTask(
                        taskId = taskId,
                        title = subTitle,
                        index = subIndex,
                        status = done || random.nextDouble() < 0.45,
                    )
                )
            }
        }
    }
}

private fun generateHistory(
    habitId: Long,
    seed: HabitSeed,
    start: LocalDate,
    today: LocalDate,
    random: Random,
): List<HabitStatus> {
    val totalDays = (today.toEpochDays() - start.toEpochDays()).toInt().coerceAtLeast(1)

    val slumps =
        List(random.nextInt(1, 3)) {
            val from = random.nextInt(20, (totalDays - 20).coerceAtLeast(21))
            from until from + random.nextInt(5, 15)
        }

    val statuses = mutableListOf<HabitStatus>()
    var doneLast = random.nextBoolean()
    var day = start
    var dayNumber = 0

    while (day <= today) {
        if (day.dayOfWeek in seed.days) {
            val trend = 0.12 * dayNumber / totalDays
            val momentum = if (doneLast) 0.12 else -0.1
            val weekend =
                if (day.dayOfWeek == DayOfWeek.SATURDAY || day.dayOfWeek == DayOfWeek.SUNDAY) -0.08
                else 0.0
            val slump = if (slumps.any { dayNumber in it }) -0.45 else 0.0
            val todayBias = if (day == today) -0.25 else 0.0

            val chance =
                (seed.reliability + trend + momentum + weekend + slump + todayBias).coerceIn(
                    0.03,
                    0.97,
                )
            val done = random.nextDouble() < chance

            if (done) {
                statuses +=
                    HabitStatus(habitId = habitId, date = day, value = loggedValue(seed, random))
            }
            doneLast = done
        }
        day = day.plus(1, DateTimeUnit.DAY)
        dayNumber++
    }
    return statuses
}

private fun loggedValue(seed: HabitSeed, random: Random): Double {
    if (seed.target <= 0.0) return 1.0
    val factor =
        when (random.nextDouble()) {
            in 0.0..0.25 -> random.nextDouble(0.3, 0.95)
            in 0.25..0.85 -> 1.0
            else -> random.nextDouble(1.05, 1.6)
        }
    val raw = seed.target * factor
    return if (seed.target % 1.0 == 0.0 && seed.unit != "km")
        raw.roundToInt().toDouble().coerceAtLeast(1.0)
    else (raw * 10).roundToInt() / 10.0
}
