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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.habits.Habit
import com.yugentech.nudge.shared.ui.components.NudgeDialog
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.add_status
import nudge.shared.ui.generated.resources.done
import org.jetbrains.compose.resources.stringResource

private const val MAX_STATUS_VALUE = 999_999.0
private const val MIN_STATUS_VALUE = 0.0

@Composable
fun HabitStatusDialog(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    habit: Habit,
    value: Double,
    onAddStatus: (Double) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val field =
        rememberTextFieldState(
            initialText = if (value == 0.0) "" else value.pretty(),
            initialSelection = TextRange(value.pretty().length),
        )
    val parsed = field.text.toString().toDoubleOrNull()
    val isValid = parsed?.let { it in MIN_STATUS_VALUE..MAX_STATUS_VALUE } ?: false
    val step = if (habit.targetValue >= 10) (habit.targetValue / 10).coerceAtLeast(1.0) else 1.0
    val progress by
        animateFloatAsState(
            targetValue =
                ((parsed ?: 0.0) / habit.targetValue.coerceAtLeast(0.01))
                    .toFloat()
                    .coerceIn(0f, 1f),
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "statusProgress",
        )

    LaunchedEffect(Unit) {
        delay(400.milliseconds)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    NudgeDialog(onDismissRequest = onDismissRequest, modifier = modifier, padding = 24.dp) {
        Text(
            text = habit.title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text =
                stringResource(Res.string.add_status) +
                    " · ${habit.targetValue.pretty()} ${habit.targetUnit}",
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant,
        )

        Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(200.dp),
                color = colorScheme.tertiary,
                trackColor = colorScheme.surfaceContainerHighest,
            )
            TextField(
                state = field,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle =
                    MaterialTheme.typography.displayMedium.copy(
                        textAlign = TextAlign.Center,
                        color = colorScheme.onSurface,
                    ),
                placeholder = {
                    Text(
                        "0",
                        style = MaterialTheme.typography.displayMedium,
                        color = colorScheme.outline,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                isError = field.text.isNotBlank() && !isValid,
                keyboardOptions =
                    KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Decimal,
                    ),
                colors =
                    TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                modifier = Modifier.width(140.dp).focusRequester(focusRequester),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = {
                    val next = ((parsed ?: 0.0) - step).coerceAtLeast(0.0)
                    field.setTextAndPlaceCursorAtEnd(next.pretty())
                },
                modifier = Modifier.size(IconButtonDefaults.largeContainerSize()),
            ) {
                Text("−", style = MaterialTheme.typography.headlineMedium)
            }
            Text(text = habit.targetUnit, style = MaterialTheme.typography.titleMedium)
            FilledTonalIconButton(
                onClick = {
                    val next = ((parsed ?: 0.0) + step).coerceAtMost(MAX_STATUS_VALUE)
                    field.setTextAndPlaceCursorAtEnd(next.pretty())
                },
                modifier = Modifier.size(IconButtonDefaults.largeContainerSize()),
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }

        Button(
            onClick = {
                onAddStatus(parsed ?: 1.0)
                onDismissRequest()
            },
            enabled = isValid,
            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
            modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
        ) {
            Text(
                stringResource(Res.string.done),
                style = ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight),
            )
        }
    }
}
