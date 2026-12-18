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
package com.yugentech.nudge.shared.ui.habit.ui.sections

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.now
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.getGridMinWidth
import com.yugentech.nudge.shared.ui.components.CategoryTabs
import com.yugentech.nudge.shared.ui.components.LazierBlur
import com.yugentech.nudge.shared.ui.components.LazierGrid
import com.yugentech.nudge.shared.ui.components.expressive.ShapeBadge
import com.yugentech.nudge.shared.ui.components.settings.SubpageTopBar
import com.yugentech.nudge.shared.ui.components.settings.subpageBottomPadding
import com.yugentech.nudge.shared.ui.habit.HabitState
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import com.yugentech.nudge.shared.ui.habit.filterByCategory
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.HabitHeatMap
import com.yugentech.nudge.shared.ui.habit.ui.component.stats.WeekDayBreakdown
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlin.math.roundToInt
import kotlinx.datetime.YearMonth
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun OverallAnalytics(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToCalendarHeatMap: () -> Unit,
    showNavigateBack: Boolean = true,
    isUserSubscribed: Boolean,
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val currentMonth = remember { YearMonth.now() }
    val heatMapState =
        rememberHeatMapCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )
    val scoped = state.habitsWithAnalytics.filterByCategory(state.analyticsCategoryId)

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = colorScheme.background,
        topBar = {
            Column {
                SubpageTopBar(
                    title = stringResource(Res.string.overall_analytics),
                    subtitle = "${scoped.size} " + stringResource(Res.string.habits),
                    onNavigateBack = if (showNavigateBack) onNavigateBack else null,
                    scrollBehavior = scrollBehavior,
                )
                if (state.habitCategories.isNotEmpty()) {
                    val scopes = listOf<Long?>(null) + state.habitCategories.map { it.id }
                    CategoryTabs(
                        labels =
                            listOf(stringResource(Res.string.all)) +
                                state.habitCategories.map { it.name },
                        selectedIndex = scopes.indexOf(state.analyticsCategoryId).coerceAtLeast(0),
                        onSelect = { onAction(HabitsAction.ChangeAnalyticsCategory(scopes[it])) },
                    )
                }
            }
        },
    ) { scaffoldPadding ->
        val maxWidth = windowSizeClass.getGridMinWidth()
        LazierGrid(
            modifier = Modifier.fillMaxSize(),
            columns = StaggeredGridCells.Adaptive(minSize = maxWidth),
            contentPadding = PaddingValues(top = scaffoldPadding.calculateTopPadding()),
            extraPadding =
                PaddingValues(
                    start = MaterialTheme.spacing.m,
                    end = MaterialTheme.spacing.m,
                    top = MaterialTheme.spacing.m,
                    bottom = subpageBottomPadding(),
                ),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalItemSpacing = MaterialTheme.spacing.m,
            blur = LazierBlur.None,
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                ConsistencyHero(consistency = state.overallAnalytics.consistency)
            }

            if (state.overallAnalytics.topHabits.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Podium(
                        ranking =
                            state.overallAnalytics.topHabits.map { it.title to it.consistency }
                    )
                }
            }

            item {
                HabitHeatMap(
                    heatMapState = heatMapState,
                    heatMapData = state.overallAnalytics.heatMapData,
                    modifier = Modifier.widthIn(max = maxWidth),
                    totalHabits = scoped.size,
                    onNavigateToCalendarHeatMap = onNavigateToCalendarHeatMap,
                )
            }

            item {
                WeekDayBreakdown(
                    canSeeContent = isUserSubscribed,
                    weekDayData = state.overallAnalytics.weekDayFrequencyData,
                    onNavigateToPaywall = onNavigateToPaywall,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }
        }
    }
}

@Composable
private fun ConsistencyHero(consistency: Float) {
    val animated by
        animateFloatAsState(
            targetValue = consistency,
            animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
            label = "overallConsistency",
        )
    val percent = (consistency * 100).roundToInt()
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(MaterialTheme.corners.large))
                .background(colorScheme.primaryContainer)
                .padding(MaterialTheme.spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
            ShapeBadge(
                polygon = MaterialShapes.Cookie12Sided,
                color = colorScheme.primary,
                size = 104.dp,
                spinning = true,
            )
            CircularProgressIndicator(
                progress = { animated },
                modifier = Modifier.size(150.dp),
                color = colorScheme.primary,
                trackColor = colorScheme.surfaceContainerHighest,
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onPrimary,
            )
        }
        Column(modifier = Modifier.padding(start = MaterialTheme.spacing.m)) {
            Text(
                text = stringResource(Res.string.consistency),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onPrimaryContainer,
            )
            Text(
                text =
                    when {
                        percent >= 80 -> "On fire. Keep the chain going."
                        percent >= 50 -> "Solid. A few more days to lock it in."
                        percent > 0 -> "Warming up. Small wins count."
                        else -> "No data yet. Start today."
                    },
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun Podium(ranking: List<Pair<String, Float>>) {
    val order = listOf(1, 0, 2).filter { it < ranking.size }
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(MaterialTheme.corners.large))
                .background(colorScheme.surfaceContainerHighest)
                .padding(MaterialTheme.spacing.m)
    ) {
        Text(text = "Top habits", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            order.forEach { rank ->
                val (title, consistency) = ranking[rank]
                val (shape, container, onContainer, height) =
                    when (rank) {
                        0 ->
                            PodiumStyle(
                                MaterialShapes.VerySunny,
                                colorScheme.tertiary,
                                colorScheme.onTertiary,
                                150,
                            )
                        1 ->
                            PodiumStyle(
                                MaterialShapes.Cookie9Sided,
                                colorScheme.secondary,
                                colorScheme.onSecondary,
                                120,
                            )
                        else ->
                            PodiumStyle(
                                MaterialShapes.Clover4Leaf,
                                colorScheme.primary,
                                colorScheme.onPrimary,
                                100,
                            )
                    }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ShapeBadge(
                        polygon = shape,
                        color = container,
                        size = 64.dp,
                        spinning = rank == 0,
                    ) {
                        Text(
                            text = "${rank + 1}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = onContainer,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(height.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 24.dp,
                                        topEnd = 24.dp,
                                        bottomStart = 12.dp,
                                        bottomEnd = 12.dp,
                                    )
                                )
                                .background(container.copy(alpha = 0.18f))
                                .padding(MaterialTheme.spacing.s),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${(consistency * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = container,
                        )
                    }
                }
            }
        }
    }
}

private data class PodiumStyle(
    val shape: androidx.graphics.shapes.RoundedPolygon,
    val container: Color,
    val onContainer: Color,
    val height: Int,
)
