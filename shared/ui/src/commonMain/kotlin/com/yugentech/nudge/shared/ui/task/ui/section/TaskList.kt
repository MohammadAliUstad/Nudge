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
package com.yugentech.nudge.shared.ui.task.ui.section

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.tasks.Category
import com.yugentech.nudge.core.tasks.CategoryColors
import com.yugentech.nudge.core.tasks.SubTask
import com.yugentech.nudge.core.tasks.Task
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.getDialogMaxHeight
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthCompact
import com.yugentech.nudge.shared.ui.WindowSize.Companion.isWidthExpanded
import com.yugentech.nudge.shared.ui.components.CategoryTabs
import com.yugentech.nudge.shared.ui.components.CompletionConfetti
import com.yugentech.nudge.shared.ui.components.DialogAction
import com.yugentech.nudge.shared.ui.components.Empty
import com.yugentech.nudge.shared.ui.components.LazierBlur
import com.yugentech.nudge.shared.ui.components.LazierColumn
import com.yugentech.nudge.shared.ui.components.LazierGrid
import com.yugentech.nudge.shared.ui.components.NudgeAlertDialog
import com.yugentech.nudge.shared.ui.components.NudgeDialog
import com.yugentech.nudge.shared.ui.components.NudgeFab
import com.yugentech.nudge.shared.ui.components.PageFill
import com.yugentech.nudge.shared.ui.components.detachedItemShape
import com.yugentech.nudge.shared.ui.components.endItemShape
import com.yugentech.nudge.shared.ui.components.fabDockLift
import com.yugentech.nudge.shared.ui.components.fabListBottomPadding
import com.yugentech.nudge.shared.ui.components.leadingItemShape
import com.yugentech.nudge.shared.ui.components.middleItemShape
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.rememberFabScrollState
import com.yugentech.nudge.shared.ui.components.settings.ScrimTopAppBar
import com.yugentech.nudge.shared.ui.components.settings.itemShape
import com.yugentech.nudge.shared.ui.task.TaskAction
import com.yugentech.nudge.shared.ui.task.TaskState
import com.yugentech.nudge.shared.ui.task.ui.component.CategoryUpsertSheet
import com.yugentech.nudge.shared.ui.task.ui.component.SubTaskUpsertSheet
import com.yugentech.nudge.shared.ui.task.ui.component.SubTasksFeaturePreview
import com.yugentech.nudge.shared.ui.task.ui.component.TaskCard
import com.yugentech.nudge.shared.ui.task.ui.component.TaskUpsertSheet
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.*
import nudge.shared.ui.generated.resources.add
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

sealed interface ShowTaskUpsertSheet {
    data object Add : ShowTaskUpsertSheet

    data class Edit(val task: Task) : ShowTaskUpsertSheet
}

sealed interface ShowSubTaskUpsertSheet {
    data class Add(val parentTask: Task) : ShowSubTaskUpsertSheet

    data class Edit(val subTask: SubTask) : ShowSubTaskUpsertSheet
}

sealed interface UpdateStatusTarget {
    data object TaskStatus : UpdateStatusTarget

    data class SubTaskStatus(val subTask: SubTask) : UpdateStatusTarget
}

@Composable
fun TaskList(
    modifier: Modifier = Modifier,
    isPlusUser: Boolean,
    onOpenPaywall: () -> Unit,
    state: TaskState,
    onAction: (TaskAction) -> Unit,
    onEditCategories: () -> Unit,
) =
    PageFill(modifier = modifier) {
        val windowSizeClass = LocalWindowSizeClass.current

        var showCategoryAddSheet by rememberSaveable { mutableStateOf(false) }
        var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
        var editState by rememberSaveable { mutableStateOf(false) }
        var showSubTasksFeaturePreview by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(windowSizeClass.isWidthCompact()) {
            if (!windowSizeClass.isWidthCompact()) {
                editState = false
            }
        }

        var showTaskUpsertSheet: ShowTaskUpsertSheet? by retain { mutableStateOf(null) }
        var showSubTaskUpsertSheet: ShowSubTaskUpsertSheet? by retain { mutableStateOf(null) }

        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

        val fabScroll = rememberFabScrollState()
        val isFabVisible = state.currentCategory != null && !editState

        Scaffold(
            modifier =
                Modifier.fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .nestedScroll(fabScroll.connection),
            topBar = {
                TaskListTopBar(
                    state = state,
                    scrollBehavior = scrollBehavior,
                    isReorderMode = editState,
                    onReorderToggle = { editState = it },
                    onDeleteClick = { showDeleteDialog = true },
                    isExpanded = !windowSizeClass.isWidthCompact(),
                    bottomContent = {
                        CategorySelector(
                            state = state,
                            isReorderMode = editState,
                            onAction = onAction,
                            onAddCategoryClick = {
                                onAction(TaskAction.OnTaskCategorySheetOpened)
                                showCategoryAddSheet = true
                            },
                            onEditCategoriesClick = onEditCategories,
                            isExpanded = !windowSizeClass.isWidthCompact(),
                            onReorderModeChange = { editState = it },
                        )
                    },
                )
            },
            floatingActionButton = {
                NudgeFab(
                    visible = isFabVisible,
                    isScrollingDown = fabScroll.isScrollingDown,
                    onClick = { showTaskUpsertSheet = ShowTaskUpsertSheet.Add },
                    icon = Res.drawable.add,
                    label = stringResource(Res.string.add_task),
                    modifier = Modifier.padding(bottom = fabDockLift()),
                )
            },
            floatingActionButtonPosition =
                if (windowSizeClass.isWidthExpanded()) FabPosition.Start else FabPosition.End,
        ) { padding ->
            if (windowSizeClass.isWidthCompact()) {
                CompactTasksView(
                    state = state,
                    isReorderMode = editState,
                    onAction = onAction,
                    onEditTask = { showTaskUpsertSheet = ShowTaskUpsertSheet.Edit(it) },
                    onShowSubTasksSheet = {
                        if (isPlusUser) {
                            showSubTaskUpsertSheet = it
                        } else {
                            showSubTasksFeaturePreview = true
                        }
                    },
                    contentPadding = padding,
                )
            } else {
                ExpandedTasksView(
                    state = state,
                    onAction = onAction,
                    onEditTask = { showTaskUpsertSheet = ShowTaskUpsertSheet.Edit(it) },
                    onShowSubTasksSheet = {
                        if (isPlusUser) {
                            showSubTaskUpsertSheet = it
                        } else {
                            showSubTasksFeaturePreview = true
                        }
                    },
                    contentPadding = padding,
                )
            }
        }

        if (showDeleteDialog) {
            DeleteTasksDialog(
                onDismiss = { showDeleteDialog = false },
                onConfirm = {
                    onAction(TaskAction.DeleteTasks)
                    showDeleteDialog = false
                },
            )
        }

        if (showCategoryAddSheet) {
            CategoryUpsertSheet(
                onDismiss = {
                    onAction(TaskAction.OnTaskCategorySheetDismissed)
                    showCategoryAddSheet = false
                },
                category = Category(name = "", color = CategoryColors.GRAY.color),
                onUpsertCategory = {
                    onAction(TaskAction.AddCategory(it))
                    onAction(TaskAction.OnTaskCategorySheetDismissed)
                    showCategoryAddSheet = false
                },
            )
        }

        showTaskUpsertSheet?.let { sheet ->
            if (state.currentCategory == null) return@let

            LaunchedEffect(sheet) { onAction(TaskAction.OnTaskSheetOpened) }

            TaskUpsertSheet(
                task =
                    when (sheet) {
                        Add ->
                            Task(
                                categoryId = state.currentCategory.id,
                                title = "",
                                index = state.tasks[state.currentCategory]?.size ?: 0,
                                status = false,
                                reminder = null,
                            )
                        is Edit -> sheet.task
                    },
                categories = state.tasks.keys.toList(),
                onDismissRequest = {
                    onAction(TaskAction.OnTaskSheetDismissed)
                    showTaskUpsertSheet = null
                },
                isEditSheet = sheet is ShowTaskUpsertSheet.Edit,
                is24Hr = state.is24Hour,
                onUpsert = {
                    onAction(TaskAction.UpsertTask(it))
                    onAction(TaskAction.OnTaskSheetDismissed)
                    showTaskUpsertSheet = null
                },
                onDelete = {
                    when (sheet) {
                        is Edit -> onAction(TaskAction.DeleteTask(sheet.task))
                        else -> {}
                    }
                    onAction(TaskAction.OnTaskSheetDismissed)
                    showTaskUpsertSheet = null
                },
            )
        }

        showSubTaskUpsertSheet?.let { sheet ->
            LaunchedEffect(Unit) { onAction(TaskAction.OnSubTaskSheetOpened) }

            SubTaskUpsertSheet(
                subTask =
                    when (sheet) {
                        is Add -> SubTask(taskId = sheet.parentTask.id, title = "", status = false)
                        is Edit -> sheet.subTask
                    },
                isEditSheet = sheet is ShowSubTaskUpsertSheet.Edit,
                onDismissRequest = {
                    onAction(TaskAction.OnSubTaskSheetDismissed)
                    showSubTaskUpsertSheet = null
                },
                is24Hr = state.is24Hour,
                onUpsert = {
                    onAction(TaskAction.UpsertSubTask(it))
                    showSubTaskUpsertSheet = null
                },
                onDelete = {
                    when (sheet) {
                        is Edit -> onAction(TaskAction.DeleteSubTask(sheet.subTask))
                        else -> {}
                    }
                    showSubTaskUpsertSheet = null
                },
            )
        }

        if (showSubTasksFeaturePreview) {
            LaunchedEffect(Unit) { onAction(OnSubTaskPreview) }

            SubTasksFeaturePreview(
                is24Hr = state.is24Hour,
                onOpenPaywall = {
                    onOpenPaywall()
                    showSubTasksFeaturePreview = false
                },
                onDismissRequest = { showSubTasksFeaturePreview = false },
            )
        }

        CompletionConfetti(
            completedIds = state.completedTasks.map { it.id },
            relevantIds =
                remember(state.tasks, state.currentCategory) {
                    state.tasks[state.currentCategory].orEmpty().map { it.task.id }
                },
            isLoaded = state.tasks.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
        )
    }

@Composable
private fun TaskListTopBar(
    state: TaskState,
    scrollBehavior: TopAppBarScrollBehavior,
    isReorderMode: Boolean,
    onReorderToggle: (Boolean) -> Unit,
    onDeleteClick: () -> Unit,
    isExpanded: Boolean,
    bottomContent: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = Modifier.background(colorScheme.background)) {
        ScrimTopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = nudgeIcon(Res.drawable.check_list),
                        contentDescription = null,
                        modifier = Modifier.size(MaterialTheme.icons.mediumLarge),
                        tint = colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.s))
                    Text(
                        text = stringResource(Res.string.tasks),
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            scrollBehavior = scrollBehavior,
            actions = {
                if (state.completedTasks.isNotEmpty() && !isReorderMode) {
                    IconButton(
                        onClick = {
                            onDeleteClick()
                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        }
                    ) {
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.delete),
                            contentDescription = stringResource(Res.string.delete),
                            tint = colorScheme.primary,
                        )
                    }
                }
                if (state.tasks.values.isNotEmpty() && !isExpanded) {
                    IconButton(
                        onClick = {
                            onReorderToggle(!isReorderMode)
                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        },
                        enabled = !state.tasks[state.currentCategory].isNullOrEmpty(),
                    ) {
                        Icon(
                            imageVector =
                                nudgeIcon(
                                    if (isReorderMode) Res.drawable.check else Res.drawable.reorder
                                ),
                            contentDescription = null,
                            tint = colorScheme.primary,
                        )
                    }
                }
            },
        )
        bottomContent()
    }
}

@Composable
private fun CategorySelector(
    state: TaskState,
    isReorderMode: Boolean,
    onAction: (TaskAction) -> Unit,
    onAddCategoryClick: () -> Unit,
    onEditCategoriesClick: () -> Unit,
    isExpanded: Boolean,
    onReorderModeChange: (Boolean) -> Unit,
) {
    val categories = state.tasks.keys.toList()
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (!isExpanded && categories.isNotEmpty()) {
            CategoryTabs(
                labels = categories.map { it.name },
                selectedIndex = categories.indexOf(state.currentCategory).coerceAtLeast(0),
                onSelect = {
                    onAction(TaskAction.ChangeCategory(categories[it]))
                    onReorderModeChange(false)
                },
                enabled = !isReorderMode,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        IconButton(onClick = onAddCategoryClick, enabled = !isReorderMode) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.add),
                contentDescription = stringResource(Res.string.add_category),
                tint = colorScheme.primary,
            )
        }
        IconButton(onClick = onEditCategoriesClick, enabled = !isReorderMode) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.edit),
                contentDescription = stringResource(Res.string.edit_categories),
                tint = colorScheme.primary,
            )
        }
        Spacer(Modifier.width(MaterialTheme.spacing.xs))
    }
}

@Composable
private fun CompactTasksView(
    state: TaskState,
    isReorderMode: Boolean,
    onAction: (TaskAction) -> Unit,
    onEditTask: (Task) -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
    contentPadding: PaddingValues,
) {
    val motionScheme = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = state.currentCategory?.id,
        transitionSpec = {
            fadeIn(motionScheme.fastEffectsSpec()) togetherWith
                fadeOut(motionScheme.fastEffectsSpec())
        },
        modifier = Modifier.fillMaxSize(),
    ) { categoryId ->
        val category = state.tasks.keys.firstOrNull { it.id == categoryId }
        if (category != null) {
            val lazyListState = rememberLazyListState()
            var reorderableTasks by
                remember(state.tasks.values) {
                    mutableStateOf(
                        (state.tasks[category] ?: emptyList()).run {
                            if (state.reorderTasks) {
                                filter { !it.task.status }
                            } else this
                        }
                    )
                }
            val reorderableListState =
                rememberReorderableLazyListState(lazyListState) { from, to ->
                    reorderableTasks =
                        reorderableTasks.toMutableList().apply {
                            add(to.index, removeAt(from.index))
                        }
                }
            LazierColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = contentPadding,
                extraPadding =
                    PaddingValues(
                        start = MaterialTheme.spacing.m,
                        end = MaterialTheme.spacing.m,
                        top = MaterialTheme.spacing.s,
                        bottom = fabListBottomPadding(),
                    ),
                blur = LazierBlur.None,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
            ) {
                itemsIndexed(items = reorderableTasks, key = { _, it -> it.task.id }) {
                    index,
                    taskWithSubTasks ->
                    ReorderableItem(reorderableListState, key = taskWithSubTasks.task.id) {
                        val cardShape = itemShape(index, reorderableTasks.size)

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = isReorderMode,
                            reorderIcon = {
                                Icon(
                                    imageVector = nudgeIcon(Res.drawable.drag_indicator),
                                    contentDescription = "Drag",
                                    modifier =
                                        Modifier.draggableHandle(
                                            onDragStopped = {
                                                onAction(
                                                    TaskAction.ReorderTasks(
                                                        reorderableTasks.mapIndexed { i, t ->
                                                            i to t.task
                                                        }
                                                    )
                                                )
                                            }
                                        ),
                                )
                            },
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        if (!isReorderMode) {
                                            val updatedTask =
                                                taskWithSubTasks.task.copy(
                                                    status = !taskWithSubTasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {
                                if (!isReorderMode && !taskWithSubTasks.task.status) {
                                    onEditTask(taskWithSubTasks.task)
                                }
                            },
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }
                }

                if (state.reorderTasks) {
                    val completedTasks =
                        (state.tasks[category] ?: emptyList()).filter { it.task.status }

                    if (reorderableTasks.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                    itemsIndexed(
                        items = completedTasks,
                        key = { _, it -> "completed_task_${it.task.id}" },
                    ) { index, taskWithSubTasks ->
                        val cardShape = itemShape(index, completedTasks.size)

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = false,
                            reorderIcon = {},
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        if (!isReorderMode) {
                                            val updatedTask =
                                                taskWithSubTasks.task.copy(
                                                    status = !taskWithSubTasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {},
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }
                }

                if (reorderableTasks.isEmpty()) {
                    item { Empty(modifier = Modifier.padding(top = 150.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ExpandedTasksView(
    state: TaskState,
    onAction: (TaskAction) -> Unit,
    onEditTask: (Task) -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
    contentPadding: PaddingValues,
) {
    val tasksAndCategories = state.tasks.toList()

    LazierGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 350.dp),
        contentPadding = contentPadding,
        extraPadding =
            PaddingValues(
                start = MaterialTheme.spacing.m,
                end = MaterialTheme.spacing.m,
                top = MaterialTheme.spacing.s,
                bottom = fabListBottomPadding(),
            ),
        blur = LazierBlur.None,
        verticalItemSpacing = MaterialTheme.spacing.m,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(tasksAndCategories, key = { it.first.id }) { (category, groups) ->
            val displayTasks = if (state.reorderTasks) groups.filter { !it.task.status } else groups
            var showReorderDialog by remember { mutableStateOf(false) }

            Surface(
                color = colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(MaterialTheme.corners.large),
                modifier =
                    Modifier.widthIn(max = 350.dp)
                        .heightIn(max = 1000.dp)
                        .animateContentSize(
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                        ),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.padding(end = 8.dp).weight(1f),
                            )

                            FilledTonalIconToggleButton(
                                checked = showReorderDialog,
                                onCheckedChange = { showReorderDialog = it },
                                enabled = displayTasks.size > 1,
                            ) {
                                Icon(
                                    imageVector = nudgeIcon(Res.drawable.reorder),
                                    contentDescription = null,
                                )
                            }
                        }
                    }

                    itemsIndexed(items = displayTasks, key = { _, it -> it.task.id }) {
                        index,
                        taskWithSubTasks ->
                        val cardShape = itemShape(index, displayTasks.size)

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = false,
                            reorderIcon = {},
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        val updatedTask =
                                            taskWithSubTasks.task.copy(
                                                status = !taskWithSubTasks.task.status
                                            )

                                        onAction(TaskAction.UpsertTask(updatedTask))
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {
                                if (!taskWithSubTasks.task.status) {
                                    onEditTask(taskWithSubTasks.task)
                                }
                            },
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }

                    if (state.reorderTasks) {
                        val completedTasks = groups.filter { it.task.status }

                        if (completedTasks.isNotEmpty()) {
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                        itemsIndexed(items = completedTasks, key = { _, it -> it.task.id }) {
                            index,
                            taskWithSubtasks ->
                            val cardShape = itemShape(index, completedTasks.size)

                            TaskCard(
                                taskWithSubTasks = taskWithSubtasks,
                                dragState = false,
                                reorderIcon = {},
                                is24Hr = state.is24Hour,
                                shape = cardShape,
                                onUpdateStatus = {
                                    when (it) {
                                        TaskStatus -> {
                                            val updatedTask =
                                                taskWithSubtasks.task.copy(
                                                    status = !taskWithSubtasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }

                                        is SubTaskStatus -> {
                                            onAction(
                                                TaskAction.UpsertSubTask(
                                                    it.subTask.copy(status = !it.subTask.status)
                                                )
                                            )
                                        }
                                    }
                                },
                                onEdit = {
                                    if (!taskWithSubtasks.task.status) {
                                        onEditTask(taskWithSubtasks.task)
                                    }
                                },
                                onShowSubTasksSheet = onShowSubTasksSheet,
                            )
                        }
                    }
                    if (groups.isEmpty()) {
                        item { Empty(modifier = Modifier.padding(32.dp)) }
                    }
                }
            }

            if (showReorderDialog) {
                NudgeDialog(onDismissRequest = { showReorderDialog = false }, padding = 0.dp) {
                    val windowSizeClass = LocalWindowSizeClass.current
                    var reorderableTasks = remember { displayTasks }

                    val listState = rememberLazyListState()
                    val reorderableListState =
                        rememberReorderableLazyListState(listState) { from, to ->
                            reorderableTasks =
                                reorderableTasks.toMutableList().apply {
                                    add(to.index, removeAt(from.index))
                                }

                            onAction(
                                TaskAction.ReorderTasks(
                                    reorderableTasks.mapIndexed { index, taskWithSubtasks ->
                                        index to taskWithSubtasks.task
                                    }
                                )
                            )
                        }

                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .heightIn(max = windowSizeClass.getDialogMaxHeight())
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.reorder),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp),
                        )

                        Text(
                            text = stringResource(Res.string.reorder_tasks),
                            style = MaterialTheme.typography.headlineSmall,
                        )

                        LazyColumn(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                            state = listState,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                        ) {
                            itemsIndexed(items = reorderableTasks, key = { _, it -> it.task.id }) {
                                index,
                                taskWithSubTasks ->
                                ReorderableItem(
                                    reorderableListState,
                                    key = taskWithSubTasks.task.id,
                                ) {
                                    val shape =
                                        when {
                                            reorderableTasks.size == 1 -> detachedItemShape()
                                            index == 0 -> leadingItemShape()
                                            index == reorderableTasks.size - 1 -> endItemShape()
                                            else -> middleItemShape()
                                        }

                                    ListItem(
                                        modifier = Modifier.clip(shape),
                                        colors =
                                            ListItemDefaults.colors(
                                                containerColor = colorScheme.surfaceContainerHigh
                                            ),
                                        content = {
                                            Text(
                                                text = taskWithSubTasks.task.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        trailingContent = {
                                            Icon(
                                                imageVector =
                                                    nudgeIcon(Res.drawable.drag_indicator),
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.padding(horizontal = 8.dp)
                                                        .draggableHandle(),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteTasksDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    NudgeAlertDialog(
        title = stringResource(Res.string.delete),
        message = stringResource(Res.string.delete_tasks),
        icon = nudgeIcon(Res.drawable.warning),
        destructive = true,
        primaryLabel = stringResource(Res.string.delete),
        onPrimary = onConfirm,
        onDismiss = onDismiss,
        secondaryActions = listOf(DialogAction(stringResource(Res.string.cancel), onDismiss)),
    )
}
