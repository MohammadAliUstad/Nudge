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
package com.yugentech.nudge.shared.ui.setting.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.theme.SheetTheme
import kotlinx.coroutines.launch
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.get_app
import nudge.shared.ui.generated.resources.hajime_app_icon
import nudge.shared.ui.generated.resources.hajime_tagline
import nudge.shared.ui.generated.resources.more_apps_coming_soon
import nudge.shared.ui.generated.resources.more_apps_sheet_subtitle
import nudge.shared.ui.generated.resources.more_from_us
import nudge.shared.ui.generated.resources.mynt_app_icon
import nudge.shared.ui.generated.resources.mynt_tagline
import nudge.shared.ui.generated.resources.quill_app_icon
import nudge.shared.ui.generated.resources.quill_tagline
import nudge.shared.ui.generated.resources.ryori_app_icon
import nudge.shared.ui.generated.resources.ryori_tagline
import nudge.shared.ui.generated.resources.sessions_app_icon
import nudge.shared.ui.generated.resources.sessions_tagline
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

private class SheetEntry(
    val name: String,
    val tagline: String,
    val storeUrl: String?,
    val icon: DrawableResource,
    val iconBackground: Color,
    val iconSize: Dp,
)

private fun storeUrl(packageName: String) =
    "https://play.google.com/store/apps/details?id=$packageName"

@Composable
fun MoreFromUsSheet(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val apps =
        listOf(
            SheetEntry(
                "Sessions",
                stringResource(Res.string.sessions_tagline),
                storeUrl("com.yugentech.sessions"),
                Res.drawable.sessions_app_icon,
                Color(0xFFFFE6C7),
                84.dp,
            ),
            SheetEntry(
                "Quill",
                stringResource(Res.string.quill_tagline),
                storeUrl("com.yugentech.quill"),
                Res.drawable.quill_app_icon,
                Color(0xFF576421),
                41.dp,
            ),
            SheetEntry(
                "Mynt",
                stringResource(Res.string.mynt_tagline),
                null,
                Res.drawable.mynt_app_icon,
                Color(0xFFFBF6E4),
                84.dp,
            ),
            SheetEntry(
                "Hajime",
                stringResource(Res.string.hajime_tagline),
                null,
                Res.drawable.hajime_app_icon,
                Color(0xFFF5F0E8),
                100.dp,
            ),
            SheetEntry(
                "Ryori",
                stringResource(Res.string.ryori_tagline),
                null,
                Res.drawable.ryori_app_icon,
                Color(0xFFFDDCB5),
                56.dp,
            ),
        )

    SheetTheme {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            dragHandle = {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier.size(width = 32.dp, height = 6.dp)
                                .background(
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.4f
                                        ),
                                    shape = CircleShape,
                                )
                    )
                }
            },
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.more_from_us),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(Res.string.more_apps_sheet_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )

                Column(
                    modifier = Modifier.padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    apps.forEachIndexed { index, app ->
                        SheetAppRow(
                            app = app,
                            index = index,
                            count = apps.size,
                            onGetApp = app.storeUrl?.let { url -> { uriHandler.openUri(url) } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetAppRow(app: SheetEntry, index: Int, count: Int, onGetApp: (() -> Unit)?) {
    val scope = rememberCoroutineScope()
    val bounce = remember { Animatable(1f) }
    val large = 20.dp
    val small = 6.dp

    Surface(
        shape =
            RoundedCornerShape(
                topStart = if (index == 0) large else small,
                topEnd = if (index == 0) large else small,
                bottomStart = if (index == count - 1) large else small,
                bottomEnd = if (index == count - 1) large else small,
            ),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier.size(56.dp)
                        .graphicsLayer {
                            scaleX = bounce.value
                            scaleY = bounce.value
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(app.iconBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            scope.launch {
                                bounce.snapTo(0.85f)
                                bounce.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 400f))
                            }
                        },
            ) {
                Image(
                    imageVector = nudgeIcon(app.icon),
                    contentDescription = null,
                    modifier = Modifier.requiredSize(app.iconSize),
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = app.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (onGetApp == null) {
                ComingSoonLabel()
            } else {
                FilledTonalButton(
                    onClick = onGetApp,
                    contentPadding = PaddingValues(horizontal = 18.dp),
                ) {
                    Text(stringResource(Res.string.get_app))
                }
            }
        }
    }
}

@Composable
private fun ComingSoonLabel() {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = stringResource(Res.string.more_apps_coming_soon),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
