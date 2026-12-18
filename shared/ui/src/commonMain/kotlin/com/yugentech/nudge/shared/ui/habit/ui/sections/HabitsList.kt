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
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.habits.HabitCategory
import com.yugentech.nudge.core.habits.HabitWithAnalytics
import com.yugentech.nudge.core.now
import com.yugentech.nudge.core.tasks.CategoryColors
import com.yugentech.nudge.shared.ui.ContentMaxWidth
import com.yugentech.nudge.shared.ui.components.CategoryTabs
import com.yugentech.nudge.shared.ui.components.CompletionConfetti
import com.yugentech.nudge.shared.ui.components.DialogAction
import com.yugentech.nudge.shared.ui.components.NudgeAlertDialog
import com.yugentech.nudge.shared.ui.components.NudgeBottomSheet
import com.yugentech.nudge.shared.ui.components.PageFill
import com.yugentech.nudge.shared.ui.components.SheetTitle
import com.yugentech.nudge.shared.ui.components.expressive.categoryTone
import com.yugentech.nudge.shared.ui.components.fabListBottomPadding
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.rememberFabScrollState
import com.yugentech.nudge.shared.ui.components.settings.ScrimTopAppBar
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.components.settings.itemShape
import com.yugentech.nudge.shared.ui.habit.HabitFilter
import com.yugentech.nudge.shared.ui.habit.HabitState
import com.yugentech.nudge.shared.ui.habit.HabitsAction
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitCard
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitCategoryUpsertSheet
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitListFABs
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitStatusDialog
import com.yugentech.nudge.shared.ui.habit.ui.component.HabitUpsertSheet
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private data class AddMeasuredHabitStatus(val habit: Habit, val date: LocalDate, val value: Double)

@Composable
fun HabitsList(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToOverallAnalytics: () -> Unit,
    isUserSubscribed: Boolean,
    onNavigateToPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) =
    PageFill(modifier = modifier.fillMaxSize()) {
        var showCategoryAddSheet by rememberSaveable { mutableStateOf(false) }
        var showCategoryEditor by rememberSaveable { mutableStateOf(false) }
        var measuredDialog: AddMeasuredHabitStatus? by retain { mutableStateOf(null) }

        val habits =
            remember(state.habitsWithAnalytics, state.selectedFilter, state.editState) {
                if (state.editState) state.habitsWithAnalytics
                else state.habitsWithAnalytics.filterBy(state.selectedFilter)
            }
        val doneCount = habits.count { it.habit.id in state.completedHabitIds }

        val filters =
            listOf<HabitFilter>(HabitFilter.Today, HabitFilter.All) +
                state.habitCategories.map { HabitFilter.Category(it.id) }
        val filterLabels =
            listOf(stringResource(Res.string.today), stringResource(Res.string.all)) +
                state.habitCategories.map { it.name }
        val selectedFilterIndex = filters.indexOf(state.selectedFilter).coerceAtLeast(0)

        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        val listState = rememberLazyListState()
        val fabScroll = rememberFabScrollState()
        val reorderState =
            rememberReorderableLazyListState(listState) { from, to ->
                val fromIndex = state.habitsWithAnalytics.indexOfFirst { it.habit.id == from.key }
                val toIndex = state.habitsWithAnalytics.indexOfFirst { it.habit.id == to.key }
                if (fromIndex >= 0 && toIndex >= 0) {
                    onAction(HabitsAction.OnTransientHabitReorder(fromIndex, toIndex))
                }
            }

        Scaffold(
            modifier =
                Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    .nestedScroll(fabScroll.connection),
            containerColor = colorScheme.background,
            topBar = {
                HabitsTopBar(
                    state = state,
                    onAction = onAction,
                    onInsights = onNavigateToOverallAnalytics,
                    onAddCategory = {
                        onAction(HabitsAction.OnHabitCategorySheetOpened)
                        showCategoryAddSheet = true
                    },
                    onEditCategories = {
                        onAction(HabitsAction.OnHabitCategorySheetOpened)
                        showCategoryEditor = true
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            floatingActionButton = {
                HabitListFABs(
                    state = state,
                    fabVisible = !state.editState,
                    isScrollingDown = fabScroll.isScrollingDown,
                    onAction = onAction,
                    onNavigateToPaywall = onNavigateToPaywall,
                    isUserSubscribed = isUserSubscribed,
                )
            },
        ) { padding ->
            val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxHeight().fillMaxWidth().widthIn(max = ContentMaxWidth),
                contentPadding =
                    PaddingValues(
                        top = padding.calculateTopPadding(),
                        bottom = navBar + fabListBottomPadding(),
                        start = MaterialTheme.spacing.m,
                        end = MaterialTheme.spacing.m,
                    ),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
            ) {
                if (filters.size > 2 || state.habitsWithAnalytics.isNotEmpty()) {
                    item(key = "tabs") {
                        CategoryTabs(
                            labels = filterLabels,
                            selectedIndex = selectedFilterIndex,
                            onSelect = { onAction(HabitsAction.ChangeFilter(filters[it])) },
                            enabled = !state.editState,
                        )
                    }
                }

                if (habits.isNotEmpty() && !state.editState) {
                    item(key = "summary") {
                        Spacer(Modifier.height(MaterialTheme.spacing.m))
                        TodaySummary(done = doneCount, total = habits.size)
                    }
                }

                if (habits.isNotEmpty()) {
                    item(key = "header") {
                        SectionHeader(
                            icon = Res.drawable.check_list,
                            title =
                                if (state.editState) "Reorder"
                                else filterLabels[selectedFilterIndex],
                            trailingText = "$doneCount/${habits.size}",
                        )
                    }
                }

                itemsIndexed(habits, key = { _, it -> it.habit.id }) { index, item ->
                    ReorderableItem(reorderState, key = item.habit.id) {
                        val categoryColor =
                            state.habitCategories
                                .find { it.id == item.habit.categoryId }
                                ?.let { categoryTone(it.color).accent }
                        HabitCard(
                            habitWithAnalytics = item,
                            completed = item.habit.id in state.completedHabitIds,
                            onInsertStatus = { habit, date, value ->
                                if (habit.isMeasurable) {
                                    measuredDialog = AddMeasuredHabitStatus(habit, date, value)
                                } else onAction(HabitsAction.InsertStatus(habit, date))
                            },
                            onPrepareAnalytics = { onAction(HabitsAction.PrepareAnalytics(it)) },
                            onNavigateToAnalytics = onNavigateToAnalytics,
                            editState = state.editState,
                            compactView = state.compactHabitView,
                            startingDay = state.startingDay,
                            is24Hr = state.is24Hr,
                            shape = itemShape(index, habits.size),
                            categoryColor = categoryColor,
                            reorderHandle = {
                                Icon(
                                    imageVector = nudgeIcon(Res.drawable.drag_indicator),
                                    contentDescription = "Drag",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier =
                                        Modifier.draggableHandle(
                                            onDragStopped = { onAction(HabitsAction.ReorderHabits) }
                                        ),
                                )
                            },
                        )
                    }
                }

                if (habits.isEmpty()) {
                    item(key = "empty") { EmptyHabits() }
                }
            }
        }

        if (state.showHabitAddSheet) {
            HabitUpsertSheet(
                habit =
                    Habit(
                        title = "",
                        description = "",
                        time = LocalDateTime.now(),
                        days = DayOfWeek.entries.toSet(),
                        index = state.habitsWithAnalytics.size,
                        reminder = false,
                        categoryId = (state.selectedFilter as? HabitFilter.Category)?.categoryId,
                    ),
                categories = state.habitCategories,
                onDismissRequest = { onAction(HabitsAction.DismissAddHabitDialog) },
                onUpsertHabit = { onAction(HabitsAction.AddHabit(it)) },
                is24Hr = state.is24Hr,
            )
        }

        measuredDialog?.let { dialog ->
            HabitStatusDialog(
                onDismissRequest = { measuredDialog = null },
                habit = dialog.habit,
                value = dialog.value,
                onAddStatus = { value ->
                    onAction(HabitsAction.InsertMeasuredStatus(dialog.habit, dialog.date, value))
                },
            )
        }

        if (showCategoryAddSheet) {
            HabitCategoryUpsertSheet(
                category = HabitCategory(name = "", color = CategoryColors.GRAY.color),
                onDismiss = {
                    onAction(HabitsAction.OnHabitCategorySheetDismissed)
                    showCategoryAddSheet = false
                },
                onUpsertCategory = {
                    onAction(HabitsAction.AddHabitCategory(it))
                    onAction(HabitsAction.OnHabitCategorySheetDismissed)
                    showCategoryAddSheet = false
                },
            )
        }

        if (showCategoryEditor) {
            HabitCategoryEditSheet(
                state = state,
                onAction = onAction,
                onDismissRequest = {
                    onAction(HabitsAction.OnHabitCategorySheetDismissed)
                    showCategoryEditor = false
                },
            )
        }

        CompletionConfetti(
            completedIds = state.completedHabitIds,
            relevantIds =
                remember(state.habitsWithAnalytics) {
                    val today = LocalDate.now().dayOfWeek
                    state.habitsWithAnalytics.filter { today in it.habit.days }.map { it.habit.id }
                },
            isLoaded = state.habitsWithAnalytics.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
        )
    }

@Composable
private fun HabitsTopBar(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onInsights: () -> Unit,
    onAddCategory: () -> Unit,
    onEditCategories: () -> Unit,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior,
) {
    val haptic = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }

    ScrimTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = nudgeIcon(Res.drawable.alarm),
                    contentDescription = null,
                    modifier = Modifier.size(MaterialTheme.icons.mediumLarge),
                    tint = colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.s))
                Text(
                    text = stringResource(Res.string.habits),
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        scrollBehavior = scrollBehavior,
        actions = {
            if (state.editState) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        onAction(HabitsAction.OnToggleEditState(false))
                    }
                ) {
                    Icon(
                        imageVector = nudgeIcon(Res.drawable.check),
                        contentDescription = stringResource(Res.string.done),
                        tint = colorScheme.primary,
                    )
                }
                return@ScrimTopAppBar
            }

            if (state.habitsWithAnalytics.isNotEmpty()) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        onInsights()
                    }
                ) {
                    Icon(
                        imageVector = nudgeIcon(Res.drawable.analytics),
                        contentDescription = stringResource(Res.string.overall_analytics),
                        tint = colorScheme.primary,
                    )
                }
            }

            IconButton(
                onClick = {
                    showMenu = true
                    haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = colorScheme.primary,
                )
            }

            SessionsMenu(expanded = showMenu, onDismiss = { showMenu = false }) { item ->
                if (state.habitsWithAnalytics.isNotEmpty()) {
                    item("Reorder", nudgeIcon(Res.drawable.reorder)) {
                        onAction(HabitsAction.OnToggleEditState(true))
                    }
                    item(
                        if (state.compactHabitView) "Show week" else "Compact view",
                        nudgeIcon(
                            if (state.compactHabitView) Res.drawable.expand
                            else Res.drawable.collapse
                        ),
                    ) {
                        onAction(HabitsAction.OnToggleCompactView(!state.compactHabitView))
                    }
                }
                item(stringResource(Res.string.add_category), nudgeIcon(Res.drawable.add)) {
                    onAddCategory()
                }
                if (state.habitCategories.isNotEmpty()) {
                    item(stringResource(Res.string.edit_categories), nudgeIcon(Res.drawable.edit)) {
                        onEditCategories()
                    }
                }
            }
        },
    )
}

@Composable
private fun SessionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    content: @Composable (item: @Composable (String, ImageVector, () -> Unit) -> Unit) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(180.dp),
        shape = RoundedCornerShape(24.dp),
        containerColor = colorScheme.surfaceContainer,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            content { label, icon, onClick ->
                DropdownMenuItem(
                    text = { Text(text = label, fontWeight = FontWeight.Medium) },
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        onDismiss()
                        onClick()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colorScheme.primary,
                        )
                    },
                    modifier =
                        Modifier.padding(horizontal = 8.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHighest),
                )
            }
        }
    }
}

@Composable
private fun TodaySummary(done: Int, total: Int) {
    val progress by
        animateFloatAsState(
            targetValue = if (total == 0) 0f else done.toFloat() / total,
            animationSpec = tween(900),
            label = "todayProgress",
        )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(MaterialTheme.corners.large))
                .background(colorScheme.surfaceContainerHighest)
                .padding(MaterialTheme.spacing.m),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
            CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(56.dp))
            Text(
                text = "$done",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(MaterialTheme.spacing.m))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$done of $total done",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
            )
            Spacer(Modifier.height(MaterialTheme.spacing.xxs))
            Text(
                text =
                    when {
                        done == total -> "Everything done for today."
                        done == 0 -> "A fresh day. Pick one to start."
                        else -> "${total - done} to go."
                    },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyHabits() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        Icon(
            imageVector = nudgeIcon(Res.drawable.alarm),
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = "No habits here yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(Res.string.add_habit),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun List<HabitWithAnalytics>.filterBy(habitFilter: HabitFilter): List<HabitWithAnalytics> =
    when (habitFilter) {
        HabitFilter.All -> this
        HabitFilter.Today -> filter { LocalDate.now().dayOfWeek in it.habit.days }
        is HabitFilter.Category -> filter { it.habit.categoryId == habitFilter.categoryId }
    }

@Composable
private fun HabitCategoryEditSheet(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onDismissRequest: () -> Unit,
) {
    NudgeBottomSheet(onDismissRequest = onDismissRequest, padding = 0.dp) {
        var categories by remember(state.habitCategories) { mutableStateOf(state.habitCategories) }
        var editing by remember { mutableStateOf<HabitCategory?>(null) }
        var deleting by remember { mutableStateOf<HabitCategory?>(null) }
        val listState = rememberLazyListState()
        val reorderState =
            rememberReorderableLazyListState(listState) { from, to ->
                categories =
                    categories.toMutableList().apply { add(to.index, removeAt(from.index)) }
                onAction(
                    HabitsAction.ReorderHabitCategories(
                        categories.mapIndexed { index, category -> index to category }
                    )
                )
            }

        SheetTitle(
            text = stringResource(Res.string.edit_categories),
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.l),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
            contentPadding =
                PaddingValues(
                    start = MaterialTheme.spacing.m,
                    end = MaterialTheme.spacing.m,
                    top = MaterialTheme.spacing.m,
                    bottom = MaterialTheme.spacing.l,
                ),
        ) {
            itemsIndexed(categories, key = { _, it -> it.id }) { index, category ->
                val count = state.habitsWithAnalytics.count { it.habit.categoryId == category.id }
                ReorderableItem(reorderState, key = category.id) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(itemShape(index, categories.size))
                                .background(colorScheme.surfaceContainer),
                    ) {
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = "$count " + stringResource(Res.string.habits),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            },
                            leadingContent = {
                                Box(
                                    modifier =
                                        Modifier.size(12.dp)
                                            .clip(CircleShape)
                                            .background(categoryTone(category.color).accent)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { editing = category }) {
                            Icon(nudgeIcon(Res.drawable.edit), contentDescription = "Edit")
                        }
                        IconButton(onClick = { deleting = category }) {
                            Icon(nudgeIcon(Res.drawable.delete), contentDescription = "Delete")
                        }
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.drag_indicator),
                            contentDescription = "Drag",
                            tint = colorScheme.onSurfaceVariant,
                            modifier =
                                Modifier.padding(end = MaterialTheme.spacing.m).draggableHandle(),
                        )
                    }
                }
            }
        }

        deleting?.let { category ->
            NudgeAlertDialog(
                title = stringResource(Res.string.delete) + " \"" + category.name + "\"?",
                message = stringResource(Res.string.delete_habit_category),
                icon = nudgeIcon(Res.drawable.warning),
                destructive = true,
                primaryLabel = stringResource(Res.string.delete),
                onPrimary = {
                    onAction(HabitsAction.DeleteHabitCategory(category))
                    deleting = null
                    if (categories.size == 1) onDismissRequest()
                },
                onDismiss = { deleting = null },
                secondaryActions =
                    listOf(DialogAction(stringResource(Res.string.cancel), { deleting = null })),
            )
        }

        editing?.let { category ->
            HabitCategoryUpsertSheet(
                isEditSheet = true,
                category = category,
                onDismiss = { editing = null },
                onUpsertCategory = {
                    onAction(HabitsAction.AddHabitCategory(it))
                    editing = null
                },
            )
        }
    }
}
