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
package com.yugentech.nudge.shared.ui.task.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.now
import com.yugentech.nudge.core.tasks.Category
import com.yugentech.nudge.core.tasks.Task
import com.yugentech.nudge.core.toFormattedString
import com.yugentech.nudge.shared.ui.components.ExpressiveSwitch
import com.yugentech.nudge.shared.ui.components.ListSelect
import com.yugentech.nudge.shared.ui.components.NudgeBottomSheet
import com.yugentech.nudge.shared.ui.components.NudgeTimePicker
import com.yugentech.nudge.shared.ui.components.SheetActions
import com.yugentech.nudge.shared.ui.components.SheetTitle
import com.yugentech.nudge.shared.ui.components.detachedItemShape
import com.yugentech.nudge.shared.ui.components.listItemColors
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.sheetTextFieldColors
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
expect fun TaskUpsertSheet(
    task: Task,
    categories: List<Category>,
    onDismissRequest: () -> Unit,
    onUpsert: (Task) -> Unit,
    onDelete: () -> Unit,
    is24Hr: Boolean,
    modifier: Modifier = Modifier,
    isEditSheet: Boolean = false,
)

@Composable
fun TaskUpsertSheetContent(
    modifier: Modifier = Modifier,
    task: Task,
    categories: List<Category>,
    onDismissRequest: () -> Unit,
    onUpsert: (Task) -> Unit,
    onDelete: () -> Unit,
    is24Hr: Boolean,
    isEditSheet: Boolean = false,
    notificationPermission: Boolean,
    showDateTimePicker: Boolean,
    updateDateTimePickerVisibility: (Boolean) -> Unit,
    onPermissionRequest: () -> Unit,
) {
    var newTask by retain(task) { mutableStateOf(task) }

    val textFieldState =
        rememberTextFieldState(
            initialText = newTask.title,
            initialSelection = TextRange(newTask.title.length),
        )

    val now = LocalDateTime.now()
    val timePickerState =
        rememberTimePickerState(
            initialHour = now.time.hour,
            initialMinute = now.time.minute,
            is24Hour = is24Hr,
        )
    val datePickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = now.toInstant(TimeZone.UTC).toEpochMilliseconds()
        )
    val isValidDateTime = newTask.reminder == null || newTask.reminder!! > LocalDateTime.now()

    val focusRequester = remember { FocusRequester() }
    val canSave =
        textFieldState.text.isNotBlank() &&
            textFieldState.text.length <= 100 &&
            isValidDateTime &&
            (newTask.reminder != task.reminder ||
                textFieldState.text.toString() != task.title ||
                newTask.categoryId != task.categoryId)

    NudgeBottomSheet(
        modifier = modifier,
        padding = 0.dp,
        onDismissRequest = onDismissRequest,
        focusRequester = focusRequester,
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .imePadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SheetTitle(
                stringResource(if (isEditSheet) Res.string.edit_task else Res.string.add_task)
            )

            TextField(
                state = textFieldState,
                label = { Text(text = stringResource(Res.string.title)) },
                isError = textFieldState.text.length > 100,
                shape = RoundedCornerShape(MaterialTheme.corners.medium),
                colors = sheetTextFieldColors(),
                keyboardOptions =
                    KeyboardOptions.Default.copy(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.None,
                    ),
                onKeyboardAction = { defaultAction ->
                    textFieldState.edit { append("\n") }
                    defaultAction()
                },
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )

            ListSelect(
                title = stringResource(Res.string.category),
                options = categories.map { it.id },
                selected = newTask.categoryId,
                onSelectedChange = { newTask = newTask.copy(categoryId = it) },
                labelProvider = { id -> Text(text = categories.find { it.id == id }?.name ?: "") },
            )

            ListItem(
                modifier = Modifier.clip(detachedItemShape()),
                colors = listItemColors(),
                leadingContent = {
                    Icon(imageVector = nudgeIcon(Res.drawable.alarm), contentDescription = null)
                },
                content = { Text(text = stringResource(Res.string.add_reminder)) },
                supportingContent = {
                    if (newTask.reminder != null) {
                        Column {
                            Text(text = newTask.reminder!!.toFormattedString(is24Hr = is24Hr))
                            if (!isValidDateTime) {
                                Text(
                                    text = stringResource(Res.string.invalid_date_time),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                },
                trailingContent = {
                    ExpressiveSwitch(
                        checked = newTask.reminder != null,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (notificationPermission) updateDateTimePickerVisibility(true)
                                else onPermissionRequest()
                            } else {
                                newTask = newTask.copy(reminder = null)
                            }
                        },
                    )
                },
            )

            SheetActions(
                canSave = canSave,
                onCancel = onDismissRequest,
                onSave = {
                    onUpsert(newTask.copy(title = textFieldState.text.toString()))
                    onDismissRequest()
                },
                saveLabel = stringResource(Res.string.save),
                cancelLabel = stringResource(Res.string.cancel),
                leading = {
                    if (isEditSheet) {
                        TextButton(onClick = onDelete) {
                            Text(
                                stringResource(Res.string.delete),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        }
    }

    if (showDateTimePicker) {
        var showTimePicker by rememberSaveable { mutableStateOf(false) }

        DatePickerDialog(
            onDismissRequest = { updateDateTimePickerVisibility(false) },
            confirmButton = {
                TextButton(
                    onClick = { showTimePicker = true },
                    enabled = datePickerState.selectedDateMillis != null,
                ) {
                    Text(stringResource(Res.string.select_time))
                }
            },
        ) {
            DatePicker(state = datePickerState)

            if (showTimePicker) {
                NudgeTimePicker(
                    onDismissRequest = { showTimePicker = false },
                    state = timePickerState,
                    onConfirm = {
                        if (datePickerState.selectedDateMillis != null) {
                            newTask =
                                newTask.copy(
                                    reminder =
                                        LocalDateTime(
                                            date =
                                                Instant.fromEpochMilliseconds(
                                                        datePickerState.selectedDateMillis!!
                                                    )
                                                    .toLocalDateTime(TimeZone.UTC)
                                                    .date,
                                            time =
                                                LocalTime(
                                                    hour = timePickerState.hour,
                                                    minute = timePickerState.minute,
                                                ),
                                        )
                                )

                            updateDateTimePickerVisibility(false)
                        }
                    },
                )
            }
        }
    }
}
