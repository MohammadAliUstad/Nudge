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
package com.yugentech.nudge.shared.ui.components.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.check
import nudge.shared.ui.generated.resources.chevron_right
import nudge.shared.ui.generated.resources.close
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun itemShape(index: Int, count: Int): Shape {
    val large = MaterialTheme.corners.large
    val small = MaterialTheme.corners.small

    return when {
        count == 1 -> RoundedCornerShape(large)
        index == 0 ->
            RoundedCornerShape(
                topStart = large,
                topEnd = large,
                bottomStart = small,
                bottomEnd = small,
            )
        index == count - 1 ->
            RoundedCornerShape(
                topStart = small,
                topEnd = small,
                bottomStart = large,
                bottomEnd = large,
            )
        else -> RoundedCornerShape(small)
    }
}

@Composable
fun SectionHeader(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacing.s, top = MaterialTheme.spacing.m),
    ) {
        Icon(
            imageVector = nudgeIcon(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(MaterialTheme.icons.mediumSmall),
        )

        Spacer(modifier = Modifier.width(MaterialTheme.spacing.sm))

        AnimatedContent(
            targetState = title,
            transitionSpec = {
                (slideInVertically { height -> height } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut())
                    .using(SizeTransform(clip = false))
            },
            label = "sectionTitle",
            modifier = Modifier.weight(1f),
        ) { targetTitle ->
            Text(
                text = targetTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }

        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
fun SettingsListItem(
    title: String,
    index: Int,
    totalCount: Int,
    onClick: () -> Unit,
    subtitle: String? = null,
    leadingIcon: DrawableResource? = null,
    showArrow: Boolean = true,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.fillMaxWidth()
                .clip(itemShape(index, totalCount))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onClick),
    ) {
        ListItem(
            content = { SettingsTitle(title) },
            supportingContent = subtitle?.let { { SettingsSubtitle(it) } },
            leadingContent =
                leadingIcon?.let {
                    {
                        Icon(
                            imageVector = nudgeIcon(it),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(MaterialTheme.icons.medium),
                        )
                    }
                },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.weight(1f),
        )

        if (showArrow) {
            Icon(
                imageVector = nudgeIcon(Res.drawable.chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(end = 16.dp).size(MaterialTheme.icons.medium),
            )
        }
    }
}

@Composable
fun SettingsSwitchItem(
    title: String,
    checked: Boolean,
    index: Int,
    totalCount: Int,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedIcon: DrawableResource? = null,
) {
    val contentAlpha by
        animateFloatAsState(
            targetValue = if (enabled) 1f else 0.45f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
            label = "settingsSwitchContentAlpha",
        )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.fillMaxWidth()
                .clip(itemShape(index, totalCount))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .graphicsLayer { alpha = contentAlpha }
                .clickable(enabled = enabled) { onCheckedChange(!checked) },
    ) {
        ListItem(
            content = { SettingsTitle(title) },
            supportingContent = subtitle?.let { { SettingsSubtitle(it) } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.weight(1f),
        )

        NudgeSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            checkedIcon = checkedIcon,
            modifier = Modifier.padding(end = 16.dp),
        )
    }
}

@Composable
fun NudgeSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedIcon: DrawableResource? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors =
            SwitchDefaults.colors(
                checkedThumbColor = scheme.onPrimaryContainer,
                checkedTrackColor = scheme.primaryContainer,
                uncheckedThumbColor = scheme.onSurfaceVariant,
                uncheckedTrackColor = scheme.surfaceVariant,
                checkedIconColor = scheme.primaryContainer,
                uncheckedIconColor = scheme.surfaceVariant,
                disabledCheckedThumbColor = scheme.onPrimaryContainer,
                disabledCheckedTrackColor = scheme.primaryContainer,
                disabledUncheckedThumbColor = scheme.onSurfaceVariant,
                disabledUncheckedTrackColor = scheme.surfaceVariant,
                disabledCheckedIconColor = scheme.primaryContainer,
                disabledUncheckedIconColor = scheme.surfaceVariant,
            ),
        thumbContent = {
            Icon(
                imageVector =
                    nudgeIcon(
                        if (checked) checkedIcon ?: Res.drawable.check else Res.drawable.close
                    ),
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
    )
}

@Composable
private fun SettingsTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = MaterialTheme.spacing.s, top = MaterialTheme.spacing.s),
    )
}

@Composable
private fun SettingsSubtitle(subtitle: String) {
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier.padding(start = MaterialTheme.spacing.s, bottom = MaterialTheme.spacing.s),
    )
}
