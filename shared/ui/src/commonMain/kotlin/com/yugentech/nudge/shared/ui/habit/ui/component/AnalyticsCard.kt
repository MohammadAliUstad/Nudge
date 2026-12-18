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

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.blurPossible
import com.yugentech.nudge.shared.ui.components.expressive.ShapeBadge
import com.yugentech.nudge.shared.ui.components.expressive.shapeFor
import com.yugentech.nudge.shared.ui.components.nudgePainter
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AnalyticsCard(
    title: String,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    canSeeContent: Boolean = true,
    onPlusClick: () -> Unit = {},
    header: @Composable (RowScope.() -> Unit) = {},
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(MaterialTheme.corners.large))
                .background(colorScheme.surfaceContainerHighest)
                .padding(bottom = MaterialTheme.spacing.m)
    ) {
        Row(
            modifier =
                Modifier.padding(
                        start = MaterialTheme.spacing.m,
                        end = MaterialTheme.spacing.s,
                        top = MaterialTheme.spacing.m,
                        bottom = MaterialTheme.spacing.s,
                    )
                    .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapeBadge(
                polygon = shapeFor(title.hashCode().toLong()),
                color = colorScheme.primaryContainer,
                size = 44.dp,
            ) {
                Icon(
                    painter = nudgePainter(icon),
                    contentDescription = null,
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.m))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = colorScheme.onSurface,
                modifier = Modifier.weight(1f).basicMarquee(),
            )
            header()
        }

        if (!canSeeContent) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.heightIn(300.dp).fillMaxWidth(),
            ) {
                if (blurPossible()) {
                    Column(
                        modifier =
                            Modifier.fillMaxSize()
                                .blur(
                                    radius = 10.dp,
                                    edgeTreatment = BlurredEdgeTreatment.Unbounded,
                                )
                                .clickable { onPlusClick() }
                    ) {
                        content()
                    }
                }
                Button(onClick = onPlusClick) {
                    Text(text = stringResource(Res.string.unlock_plus))
                }
            }
        } else {
            content()
        }
    }
}
