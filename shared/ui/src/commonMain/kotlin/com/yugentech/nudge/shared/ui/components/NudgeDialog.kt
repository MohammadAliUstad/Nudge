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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing

private val ButtonLarge = 56.dp

@Composable
fun NudgeDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    padding: Dp = 24.dp,
    content: @Composable (ColumnScope.() -> Unit),
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = modifier.fillMaxWidth(0.86f),
    ) {
        Card(
            shape = RoundedCornerShape(MaterialTheme.corners.extraLarge),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            modifier = Modifier.wrapContentHeight(),
        ) {
            Column(
                modifier = Modifier.padding(padding).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
                content = content,
            )
        }
    }
}

data class DialogAction(val label: String, val onClick: () -> Unit, val color: Color? = null)

@Composable
fun NudgeAlertDialog(
    title: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    onDismiss: () -> Unit,
    icon: ImageVector? = null,
    message: String? = null,
    destructive: Boolean = false,
    secondaryActions: List<DialogAction> = emptyList(),
    secondaryActionsInRow: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    val accent =
        if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val onAccent =
        if (destructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary

    NudgeDialog(onDismissRequest = onDismiss) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(56.dp),
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.s),
            )
        }

        content?.invoke(this)

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xs))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onPrimary()
                },
                modifier = Modifier.fillMaxWidth().height(ButtonLarge),
                shape = CircleShape,
                colors =
                    ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
            ) {
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            @Composable
            fun SecondaryButton(action: DialogAction, modifier: Modifier) {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        action.onClick()
                    },
                    modifier = modifier,
                    shape = RoundedCornerShape(MaterialTheme.corners.medium),
                ) {
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = action.color ?: MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (secondaryActionsInRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
                ) {
                    secondaryActions.forEach { SecondaryButton(it, Modifier.weight(1f)) }
                }
            } else {
                secondaryActions.forEach { SecondaryButton(it, Modifier.fillMaxWidth()) }
            }
        }
    }
}
