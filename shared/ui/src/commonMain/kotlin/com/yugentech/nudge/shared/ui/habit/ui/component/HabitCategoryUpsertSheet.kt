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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.habits.HabitCategory
import com.yugentech.nudge.core.tasks.CategoryColors
import com.yugentech.nudge.shared.ui.components.NudgeBottomSheet
import com.yugentech.nudge.shared.ui.components.SheetActions
import com.yugentech.nudge.shared.ui.components.SheetTitle
import com.yugentech.nudge.shared.ui.components.expressive.categoryTone
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.sheetTextFieldColors
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private const val NAME_LIMIT = 20

@Composable
fun HabitCategoryUpsertSheet(
    isEditSheet: Boolean = false,
    modifier: Modifier = Modifier,
    category: HabitCategory,
    onDismiss: () -> Unit,
    onUpsertCategory: (HabitCategory) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var newCategory by retain(category) { mutableStateOf(category) }
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(category.name, TextRange(category.name.length)))
    }
    val focusRequester = remember { FocusRequester() }

    val name = textFieldValue.text
    val isError = name.length > NAME_LIMIT
    val canSave =
        name.isNotBlank() &&
            !isError &&
            (!isEditSheet || name.trim() != category.name || newCategory.color != category.color)
    val save = { onUpsertCategory(newCategory.copy(name = name.trim())) }

    NudgeBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        padding = 0.dp,
        focusRequester = focusRequester,
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .imePadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SheetTitle(
                stringResource(
                    if (isEditSheet) Res.string.edit_categories else Res.string.add_category
                )
            )

            TextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                label = { Text(stringResource(Res.string.category)) },
                isError = isError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                shape = RoundedCornerShape(MaterialTheme.corners.medium),
                colors = sheetTextFieldColors(),
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            if (canSave) {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                save()
                            }
                        }
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CategoryColors.entries.forEach { entry ->
                    val selected = newCategory.color == entry.color
                    val shape = CircleShape
                    val scale by
                        animateFloatAsState(
                            if (selected) 1f else 0.8f,
                            MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "swatchScale",
                        )
                    Box(
                        modifier =
                            Modifier.weight(1f)
                                .aspectRatio(1f)
                                .scale(scale)
                                .clip(shape)
                                .background(categoryTone(entry.color).accent)
                                .clickable(role = Role.RadioButton) {
                                    newCategory = newCategory.copy(color = entry.color)
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                nudgeIcon(Res.drawable.check),
                                contentDescription = entry.name,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            SheetActions(
                canSave = canSave,
                onCancel = onDismiss,
                onSave = save,
                saveLabel = stringResource(Res.string.save),
                cancelLabel = stringResource(Res.string.cancel),
            )
        }
    }
}
