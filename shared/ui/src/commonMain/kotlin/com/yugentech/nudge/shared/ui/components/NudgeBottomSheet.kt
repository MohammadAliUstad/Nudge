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
package com.yugentech.nudge.shared.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.getSheetMaxWidth
import com.yugentech.nudge.shared.ui.theme.SheetTheme
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

@Composable
fun NudgeBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    modifier: Modifier = Modifier,
    padding: Dp = 32.dp,
    focusRequester: FocusRequester? = null,
    content: @Composable (ColumnScope.() -> Unit),
) {
    if (focusRequester != null) {
        LaunchedEffect(Unit) {
            snapshotFlow { sheetState.currentValue }.filter { it == SheetValue.Expanded }.first()
            focusRequester.requestFocus()
        }
    }

    SheetTheme {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetMaxWidth = LocalWindowSizeClass.current.getSheetMaxWidth(),
            modifier = modifier,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            dragHandle = { SheetDragHandle() },
        ) {
            Column(
                modifier = Modifier.padding(padding).animateContentSize().fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

@Composable
fun SheetDragHandle() {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier.size(width = 32.dp, height = 6.dp)
                    .background(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        shape = CircleShape,
                    )
        )
    }
}

@Composable
fun SheetTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun sheetTextFieldColors(): TextFieldColors =
    TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
    )

@Composable
fun SheetActions(
    canSave: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    saveLabel: String,
    cancelLabel: String,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    val defaultSaveColors = ButtonDefaults.buttonColors()
    val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val saveContainerColor by
        animateColorAsState(
            targetValue =
                if (canSave) defaultSaveColors.containerColor
                else defaultSaveColors.disabledContainerColor,
            animationSpec = colorSpec,
            label = "saveContainer",
        )
    val saveContentColor by
        animateColorAsState(
            targetValue =
                if (canSave) defaultSaveColors.contentColor
                else defaultSaveColors.disabledContentColor,
            animationSpec = colorSpec,
            label = "saveContent",
        )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(modifier = Modifier.weight(1f))
        TextButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                onCancel()
            }
        ) {
            Text(cancelLabel)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onSave()
            },
            enabled = canSave,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = saveContainerColor,
                    contentColor = saveContentColor,
                    disabledContainerColor = saveContainerColor,
                    disabledContentColor = saveContentColor,
                ),
        ) {
            Text(saveLabel)
        }
    }
}
