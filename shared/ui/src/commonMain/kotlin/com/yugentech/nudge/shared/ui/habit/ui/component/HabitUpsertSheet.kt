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
package com.yugentech.nudge.shared.ui.habit.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.core.habits.HabitCategory
import com.yugentech.nudge.core.now
import com.yugentech.nudge.core.toFormattedString
import com.yugentech.nudge.shared.ui.components.ExpressiveSwitch
import com.yugentech.nudge.shared.ui.components.NudgeBottomSheet
import com.yugentech.nudge.shared.ui.components.NudgeTimePicker
import com.yugentech.nudge.shared.ui.components.SheetActions
import com.yugentech.nudge.shared.ui.components.SheetTitle
import com.yugentech.nudge.shared.ui.components.expressive.categoryTone
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.sheetTextFieldColors
import com.yugentech.nudge.shared.ui.theme.NudgeTheme
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private const val TITLE_STRING_LIMIT = 50
private const val DESCRIPTION_STRING_LIMIT = 200
private const val UNIT_STRING_LIMIT = 20
private const val MAX_TARGET_VALUE = 999_999.0
private const val MIN_TARGET_VALUE = 0.01

private enum class HabitType {
    YES_NO,
    MEASURE_ABLE,
}

@Composable
expect fun HabitUpsertSheet(
    habit: Habit,
    categories: List<HabitCategory>,
    onDismissRequest: () -> Unit,
    onUpsertHabit: (Habit) -> Unit,
    is24Hr: Boolean,
    modifier: Modifier = Modifier,
    isEditSheet: Boolean = false,
)

@Composable
fun HabitUpsertSheetContent(
    modifier: Modifier = Modifier,
    newHabit: Habit,
    categories: List<HabitCategory>,
    updateHabit: (Habit) -> Unit,
    onDismissRequest: () -> Unit,
    onUpsertHabit: (Habit) -> Unit,
    is24Hr: Boolean,
    isEditSheet: Boolean = false,
    notificationPermission: Boolean,
    onRequestPermission: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var timePickerDialog by rememberSaveable { mutableStateOf(false) }
    var habitType by remember {
        mutableStateOf(if (newHabit.isMeasurable) HabitType.MEASURE_ABLE else HabitType.YES_NO)
    }

    val title = rememberTextFieldState(newHabit.title, TextRange(newHabit.title.length))
    val desc = rememberTextFieldState(newHabit.description, TextRange(newHabit.description.length))
    val targetValue =
        rememberTextFieldState(
            if (newHabit.targetValue <= 0.0) "" else newHabit.targetValue.pretty()
        )
    val targetUnit = rememberTextFieldState(newHabit.targetUnit)

    LaunchedEffect(habitType) {
        if (habitType == HabitType.YES_NO) {
            updateHabit(newHabit.copy(targetValue = 0.0, targetUnit = ""))
        }
    }

    val targetOk =
        habitType != HabitType.MEASURE_ABLE ||
            ((targetValue.text.toString().toDoubleOrNull()?.let {
                it in MIN_TARGET_VALUE..MAX_TARGET_VALUE
            } ?: false) &&
                targetUnit.text.isNotBlank() &&
                targetUnit.text.length <= UNIT_STRING_LIMIT)
    val canSave =
        title.text.isNotBlank() &&
            title.text.length <= TITLE_STRING_LIMIT &&
            desc.text.length <= DESCRIPTION_STRING_LIMIT &&
            targetOk

    NudgeBottomSheet(
        onDismissRequest = onDismissRequest,
        padding = 0.dp,
        modifier = modifier,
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
                stringResource(if (isEditSheet) Res.string.edit_habit else Res.string.add_habit)
            )

            BigField(
                state = title,
                placeholder = stringResource(Res.string.title),
                isError = title.text.length > TITLE_STRING_LIMIT,
                textStyle = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp),
                modifier = Modifier.focusRequester(focusRequester),
            )
            BigField(
                state = desc,
                placeholder = stringResource(Res.string.description),
                isError = desc.text.length > DESCRIPTION_STRING_LIMIT,
                textStyle = MaterialTheme.typography.bodyLarge,
                imeAction = ImeAction.Done,
            )

            Section(title = stringResource(Res.string.select_days)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { day ->
                        val checked = day in newHabit.days
                        val locked = checked && newHabit.days.size == 1
                        DayBlob(
                            label = day.name.take(1),
                            checked = checked,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (!locked) {
                                    updateHabit(
                                        newHabit.copy(
                                            days =
                                                if (checked) newHabit.days - day
                                                else newHabit.days + day
                                        )
                                    )
                                }
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPick("Every day") {
                        updateHabit(newHabit.copy(days = DayOfWeek.entries.toSet()))
                    }
                    QuickPick("Weekdays") {
                        updateHabit(
                            newHabit.copy(
                                days =
                                    DayOfWeek.entries.toSet() -
                                        DayOfWeek.SATURDAY -
                                        DayOfWeek.SUNDAY
                            )
                        )
                    }
                    QuickPick("Weekends") {
                        updateHabit(
                            newHabit.copy(days = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                        )
                    }
                }
            }

            if (!isEditSheet) {
                Section(title = stringResource(Res.string.habit_type)) {
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        ToggleButton(
                            checked = habitType == HabitType.YES_NO,
                            onCheckedChange = { habitType = HabitType.YES_NO },
                            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                            modifier = Modifier.weight(1f).height(56.dp),
                        ) {
                            Icon(nudgeIcon(Res.drawable.check_circle), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.yes_or_no))
                        }
                        ToggleButton(
                            checked = habitType == HabitType.MEASURE_ABLE,
                            onCheckedChange = { habitType = HabitType.MEASURE_ABLE },
                            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                            modifier = Modifier.weight(1f).height(56.dp),
                        ) {
                            Icon(nudgeIcon(Res.drawable.target), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.measure_able))
                        }
                    }
                }
            }

            AnimatedVisibility(visible = habitType == HabitType.MEASURE_ABLE) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(MaterialTheme.corners.large))
                            .background(colorScheme.tertiaryContainer)
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BigField(
                        state = targetValue,
                        placeholder = "10",
                        isError =
                            targetValue.text.isNotBlank() &&
                                (targetValue.text.toString().toDoubleOrNull()?.let {
                                    it !in MIN_TARGET_VALUE..MAX_TARGET_VALUE
                                } ?: true),
                        textStyle = MaterialTheme.typography.displaySmall,
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        label = stringResource(Res.string.target_value),
                    )
                    BigField(
                        state = targetUnit,
                        placeholder = "pages",
                        isError = targetUnit.text.length > UNIT_STRING_LIMIT,
                        textStyle = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        label = stringResource(Res.string.target_unit),
                    )
                }
            }

            if (categories.isNotEmpty()) {
                Section(title = stringResource(Res.string.category)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CategoryBlob(
                            label = stringResource(Res.string.no_category),
                            color = colorScheme.outline,
                            selected = newHabit.categoryId == null,
                            onClick = { updateHabit(newHabit.copy(categoryId = null)) },
                        )
                        categories.forEach { category ->
                            CategoryBlob(
                                label = category.name,
                                color = categoryTone(category.color).accent,
                                selected = newHabit.categoryId == category.id,
                                onClick = { updateHabit(newHabit.copy(categoryId = category.id)) },
                            )
                        }
                    }
                }
            }

            val reminderBg by
                animateColorAsState(
                    if (newHabit.reminder) colorScheme.primaryContainer
                    else colorScheme.surfaceContainerHigh,
                    label = "reminderBg",
                )
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(MaterialTheme.corners.large))
                        .background(reminderBg)
                        .padding(MaterialTheme.spacing.m)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        nudgeIcon(Res.drawable.alarm),
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(MaterialTheme.icons.medium),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(Res.string.add_reminder),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            stringResource(Res.string.add_reminder_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    ExpressiveSwitch(
                        checked = newHabit.reminder,
                        onCheckedChange = { checked ->
                            when {
                                !checked -> updateHabit(newHabit.copy(reminder = false))
                                notificationPermission ->
                                    updateHabit(newHabit.copy(reminder = true))
                                else -> onRequestPermission()
                            }
                        },
                    )
                }
                AnimatedVisibility(visible = newHabit.reminder) {
                    Text(
                        text = newHabit.time.time.toFormattedString(is24Hr = is24Hr),
                        style =
                            MaterialTheme.typography.displaySmall.copy(
                                color = colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            ),
                        modifier =
                            Modifier.padding(top = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(role = Role.Button) { timePickerDialog = true }
                                .padding(horizontal = 8.dp),
                    )
                }
            }

            SheetActions(
                canSave = canSave,
                onCancel = onDismissRequest,
                onSave = {
                    val measurable = habitType == HabitType.MEASURE_ABLE
                    onUpsertHabit(
                        newHabit.copy(
                            title = title.text.toString().trim(),
                            description = desc.text.toString().trim(),
                            targetValue =
                                if (measurable) targetValue.text.toString().toDoubleOrNull() ?: 1.0
                                else 0.0,
                            targetUnit = if (measurable) targetUnit.text.toString() else "",
                        )
                    )
                    onDismissRequest()
                },
                saveLabel = stringResource(Res.string.save),
                cancelLabel = stringResource(Res.string.cancel),
            )
        }

        if (timePickerDialog) {
            val timeState =
                rememberTimePickerState(
                    initialHour = newHabit.time.hour,
                    initialMinute = newHabit.time.minute,
                    is24Hour = is24Hr,
                )
            NudgeTimePicker(
                onDismissRequest = { timePickerDialog = false },
                state = timeState,
                onConfirm = {
                    updateHabit(
                        newHabit.copy(
                            time =
                                LocalDateTime(
                                    date = newHabit.time.date,
                                    time =
                                        LocalTime(hour = timeState.hour, minute = timeState.minute),
                                )
                        )
                    )
                    timePickerDialog = false
                },
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary,
        )
        content()
    }
}

@Composable
private fun BigField(
    state: TextFieldState,
    placeholder: String,
    isError: Boolean,
    @Suppress("UNUSED_PARAMETER") textStyle: TextStyle,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Text,
    label: String? = null,
) {
    val labelText = label ?: placeholder
    TextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        lineLimits = TextFieldLineLimits.SingleLine,
        isError = isError,
        label = { Text(labelText) },
        keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction,
                keyboardType = keyboardType,
            ),
        shape = RoundedCornerShape(MaterialTheme.corners.medium),
        colors = sheetTextFieldColors(),
    )
}

@Composable
private fun DayBlob(label: String, checked: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = CircleShape
    val bg by
        animateColorAsState(
            if (checked) colorScheme.primary else colorScheme.surfaceContainerHighest,
            label = "dayBg",
        )
    Box(
        modifier =
            modifier
                .aspectRatio(1f)
                .clip(shape)
                .background(bg)
                .clickable(role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (checked) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuickPick(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = colorScheme.onSecondaryContainer,
        modifier =
            Modifier.clip(RoundedCornerShape(50))
                .background(colorScheme.secondaryContainer)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun CategoryBlob(label: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    val shape = CircleShape
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.clip(RoundedCornerShape(50))
                .background(
                    if (selected) color.copy(alpha = 0.22f) else colorScheme.surfaceContainerHigh
                )
                .clickable(role = Role.RadioButton, onClick = onClick)
                .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Box(modifier = Modifier.size(22.dp).clip(shape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview
@Composable
private fun Preview() {
    NudgeTheme {
        HabitUpsertSheet(
            habit =
                Habit(
                    id = 1,
                    title = "Read",
                    description = "A few pages",
                    time = LocalDateTime.now(),
                    days = DayOfWeek.entries.toSet(),
                    index = 1,
                    reminder = false,
                ),
            categories = emptyList(),
            onDismissRequest = {},
            onUpsertHabit = {},
            is24Hr = true,
            isEditSheet = true,
        )
    }
}
