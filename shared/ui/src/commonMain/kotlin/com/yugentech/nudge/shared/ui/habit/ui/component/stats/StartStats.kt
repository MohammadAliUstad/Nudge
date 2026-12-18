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
package com.yugentech.nudge.shared.ui.habit.ui.component.stats

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.toFormattedString
import com.yugentech.nudge.shared.ui.LocalWindowSizeClass
import com.yugentech.nudge.shared.ui.WindowSize.Companion.getStatCardMaxWidth
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun StartStats(
    consistency: Float,
    startDate: LocalDate,
    bestStreak: Int,
    currentStreak: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .widthIn(max = LocalWindowSizeClass.current.getStatCardMaxWidth()),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        StreakCard(streak = currentStreak)

        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
            MetricCard(
                title = stringResource(Res.string.consistency),
                value = "${(consistency * 100).roundToInt()}%",
                icon = nudgeIcon(Res.drawable.analytics),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = stringResource(Res.string.best_streak),
                value = bestStreak.toString(),
                icon = nudgeIcon(Res.drawable.star),
                modifier = Modifier.weight(1f),
            )
        }

        MetricCard(
            title = "Started",
            value = startDate.toFormattedString(),
            icon = nudgeIcon(Res.drawable.flag),
            smallValue = true,
        )
    }
}

@Composable
private fun StreakCard(streak: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(MaterialTheme.corners.large))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(MaterialTheme.spacing.m),
    ) {
        StreakBadge(streak = streak, active = streak > 0)
        Spacer(Modifier.width(MaterialTheme.spacing.m))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.streak),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(MaterialTheme.spacing.xxs))
            Text(
                text =
                    when {
                        streak == 0 -> "Getting started. Do it today to begin a streak."
                        streak < 7 -> "Building up. Keep it going."
                        streak < 30 -> "This is becoming a habit."
                        else -> "Locked in. Keep the chain alive."
                    },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StreakBadge(streak: Int, active: Boolean) {
    val rotation by
        rememberInfiniteTransition(label = "streakBadge")
            .animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec =
                    infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
                label = "streakBadgeRotation",
            )
    val container =
        if (active) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val content =
        if (active) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
        Box(
            modifier =
                Modifier.matchParentSize()
                    .graphicsLayer { rotationZ = if (active) rotation else 0f }
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(container)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.heat),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = streak.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = content,
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    smallValue: Boolean = false,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(MaterialTheme.corners.large),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.m),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = value,
                    style =
                        if (smallValue) MaterialTheme.typography.headlineMedium
                        else MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(MaterialTheme.icons.medium),
            )
        }
    }
}
