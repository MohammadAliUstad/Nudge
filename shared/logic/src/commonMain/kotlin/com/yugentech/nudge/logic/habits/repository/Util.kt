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
package com.yugentech.nudge.logic.habits.repository

import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.habits.HabitStatus
import com.yugentech.nudge.core.habits.MeasurableTargets
import com.yugentech.nudge.core.habits.Target
import com.yugentech.nudge.core.habits.WeekDayFrequencyData
import com.yugentech.nudge.core.habits.WeeklyComparisonData
import com.yugentech.nudge.core.now
import kotlin.math.roundToInt
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

fun countCurrentStreak(
    dates: List<LocalDate>,
    eligibleWeekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
): Int {
    if (dates.isEmpty()) return 0

    val today = LocalDate.now()
    val filteredDates = dates.filter { eligibleWeekdays.contains(it.dayOfWeek) }.sorted()

    if (filteredDates.isEmpty()) return 0

    val lastDate = filteredDates.last()

    val daysBetween = lastDate.daysUntil(today)
    if (daysBetween > 0) {
        var hasEligibleDayMissed = false
        for (i in 1..daysBetween) {
            val checkDate = lastDate.plus(DatePeriod(days = i))
            if (eligibleWeekdays.contains(checkDate.dayOfWeek) && checkDate < today) {
                hasEligibleDayMissed = true
                break
            }
        }
        if (hasEligibleDayMissed) return 0
    }

    var streak = 1
    for (i in filteredDates.size - 2 downTo 0) {
        val currentDate = filteredDates[i]
        val nextDate = filteredDates[i + 1]

        if (areConsecutiveEligibleDays(currentDate, nextDate, eligibleWeekdays)) {
            streak++
        } else {
            break
        }
    }
    return streak
}

fun countBestStreak(
    dates: List<LocalDate>,
    eligibleWeekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
): Int {
    if (dates.isEmpty()) return 0

    val filteredDates = dates.filter { eligibleWeekdays.contains(it.dayOfWeek) }.sorted()
    if (filteredDates.isEmpty()) return 0

    var maxConsecutive = 1
    var currentConsecutive = 1

    for (i in 1 until filteredDates.size) {
        val previousDate = filteredDates[i - 1]
        val currentDate = filteredDates[i]

        if (areConsecutiveEligibleDays(previousDate, currentDate, eligibleWeekdays)) {
            currentConsecutive++
        } else {
            maxConsecutive = maxOf(maxConsecutive, currentConsecutive)
            currentConsecutive = 1
        }
    }

    return maxOf(maxConsecutive, currentConsecutive)
}

fun prepareLineChartData(
    firstDay: DayOfWeek,
    habitStatuses: List<HabitStatus>,
): WeeklyComparisonData {
    val today = LocalDate.now()
    val totalWeeks = 52

    val startDateOfTodayWeek =
        today.minus(today.dayOfWeek.isoDayNumber - firstDay.isoDayNumber, DateTimeUnit.DAY)
    val startDateOfPeriod = startDateOfTodayWeek.minus(totalWeeks, DateTimeUnit.WEEK)

    val habitCompletionByWeek =
        habitStatuses
            .filter { it.date in startDateOfPeriod..today }
            .groupBy {
                val daysFromFirstDay =
                    (it.date.dayOfWeek.isoDayNumber - firstDay.isoDayNumber + 7) % 7
                it.date.minus(daysFromFirstDay, DateTimeUnit.DAY)
            }
            .mapValues { (_, habitStatuses) -> habitStatuses.size }

    val values =
        (0..totalWeeks).map { i ->
            val currentWeekStart = startDateOfPeriod.plus(i, DateTimeUnit.WEEK)

            val weekKey = currentWeekStart

            (habitCompletionByWeek[weekKey]?.toDouble() ?: 0.0).coerceIn(0.0, 7.0)
        }
    return values
}

fun prepareMeasurableLineChartData(
    firstDay: DayOfWeek,
    habitStatuses: List<HabitStatus>,
): WeeklyComparisonData {
    val today = LocalDate.now()
    val totalWeeks = 52

    val startDateOfTodayWeek =
        today.minus(
            (today.dayOfWeek.isoDayNumber - firstDay.isoDayNumber + 7) % 7,
            DateTimeUnit.DAY,
        )
    val startDateOfPeriod = startDateOfTodayWeek.minus(totalWeeks, DateTimeUnit.WEEK)

    val habitSumByWeek =
        habitStatuses
            .filter { it.date in startDateOfPeriod..today }
            .groupBy {
                val daysFromFirstDay =
                    (it.date.dayOfWeek.isoDayNumber - firstDay.isoDayNumber + 7) % 7
                it.date.minus(daysFromFirstDay, DateTimeUnit.DAY)
            }
            .mapValues { (_, habitStatuses) -> habitStatuses.sumOf { it.value } }

    val values =
        (0..totalWeeks).map { i ->
            val currentWeekStart = startDateOfPeriod.plus(i, DateTimeUnit.WEEK)

            habitSumByWeek[currentWeekStart] ?: 0.0
        }
    return values
}

fun prepareWeekDayFrequencyData(dates: List<LocalDate>): WeekDayFrequencyData {
    val dayFrequency = dates.groupingBy { it.dayOfWeek }.eachCount()

    return DayOfWeek.entries.associate { dayOfWeek ->
        val weekName = DayOfWeekNames.ENGLISH_ABBREVIATED.names[dayOfWeek.isoDayNumber - 1]

        weekName to (dayFrequency[dayOfWeek] ?: 0)
    }
}

fun prepareMeasurableWeekDayData(habitStatuses: List<HabitStatus>): WeekDayFrequencyData {
    val daySum =
        habitStatuses
            .groupBy { it.date.dayOfWeek }
            .mapValues { (_, statuses) -> statuses.sumOf { it.value }.roundToInt() }

    return DayOfWeek.entries.associate { dayOfWeek ->
        val weekName = DayOfWeekNames.ENGLISH_ABBREVIATED.names[dayOfWeek.isoDayNumber - 1]

        weekName to (daySum[dayOfWeek] ?: 0)
    }
}

fun prepareHeatMapData(habitData: List<HabitStatus>): Map<LocalDate, Int> {
    val allDates = habitData.map { it.date }
    val dateFrequency = allDates.groupingBy { it }.eachCount()

    return dateFrequency
}

private fun areConsecutiveEligibleDays(
    date1: LocalDate,
    date2: LocalDate,
    eligibleWeekdays: Set<DayOfWeek>,
): Boolean {
    var checkDate = date1.plus(1, DAY)
    while (checkDate < date2) {
        if (eligibleWeekdays.contains(checkDate.dayOfWeek)) {
            return false
        }
        checkDate = checkDate.plus(1, DAY)
    }
    return checkDate == date2
}

fun calculateConsistency(dates: List<LocalDate>, eligibleWeekdays: Set<DayOfWeek>): Float {
    val eligibleDates = dates.filter { it.dayOfWeek in eligibleWeekdays }
    val firstCompletionDate = eligibleDates.minOrNull() ?: return 0f
    val today = LocalDate.now()

    var totalEligibleDays = 0
    var current = firstCompletionDate
    while (current <= today) {
        if (current.dayOfWeek in eligibleWeekdays) {
            totalEligibleDays++
        }
        current = current.plus(1, DAY)
    }

    return if (totalEligibleDays > 0) eligibleDates.size.toFloat() / totalEligibleDays else 0f
}

fun calculateMeasurableTargets(
    habit: Habit,
    statuses: List<HabitStatus>,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
): MeasurableTargets {
    if (!habit.isMeasurable) return emptyMeasurableTargets()

    val today = LocalDate.now()
    val statusMap = statuses.associateBy { it.date }

    fun getTargetForRange(startDate: LocalDate, endDate: LocalDate): Target {
        var progress = 0.0
        var targetDays = 0

        var current = startDate
        while (current <= endDate) {
            if (current.dayOfWeek in habit.days) {
                targetDays++
                progress += statusMap[current]?.value ?: 0.0
            }
            current = current.plus(1, DateTimeUnit.DAY)
        }

        return Target(progress = progress, target = targetDays * habit.targetValue)
    }

    val dailyTarget = getTargetForRange(today, today)

    val startOfWeek =
        today.minus(
            (today.dayOfWeek.isoDayNumber - firstDayOfWeek.isoDayNumber + 7) % 7,
            DateTimeUnit.DAY,
        )
    val endOfWeek = startOfWeek.plus(6, DateTimeUnit.DAY)
    val weeklyTarget = getTargetForRange(startOfWeek, endOfWeek)

    val startOfMonth = LocalDate(today.year, today.month, 1)
    val endOfMonth = startOfMonth.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
    val monthlyTarget = getTargetForRange(startOfMonth, endOfMonth)

    val quarterStartMonth = ((today.month.number - 1) / 3) * 3 + 1
    val startOfQuarter = LocalDate(today.year, quarterStartMonth, 1)
    val endOfQuarter = startOfQuarter.plus(3, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
    val quarterlyTarget = getTargetForRange(startOfQuarter, endOfQuarter)

    val startOfYear = LocalDate(today.year, 1, 1)
    val endOfYear = LocalDate(today.year, 12, 31)
    val yearlyTarget = getTargetForRange(startOfYear, endOfYear)

    return MeasurableTargets(
        dailyTarget = dailyTarget,
        weeklyTarget = weeklyTarget,
        monthlyTarget = monthlyTarget,
        quarterlyTarget = quarterlyTarget,
        yearlyTarget = yearlyTarget,
    )
}

private fun emptyMeasurableTargets() =
    MeasurableTargets(
        dailyTarget = Target(0.0, 0.0),
        weeklyTarget = Target(0.0, 0.0),
        monthlyTarget = Target(0.0, 0.0),
        quarterlyTarget = Target(0.0, 0.0),
        yearlyTarget = Target(0.0, 0.0),
    )
