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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.ContentMaxWidth
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.Res
import nudge.shared.ui.generated.resources.back
import nudge.shared.ui.generated.resources.nav_arrow_back
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubpageTopBar(
    title: String,
    subtitle: String?,
    onNavigateBack: (() -> Unit)?,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit = {},
) {
    LargeTopAppBar(
        title = {
            Column {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = nudgeIcon(Res.drawable.nav_arrow_back),
                        contentDescription = stringResource(Res.string.back),
                    )
                }
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
            ),
    )
}

@Composable
fun subpageBottomPadding(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp

@Composable
fun SettingsSubpage(
    title: String,
    subtitle: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            SubpageTopBar(
                title = title,
                subtitle = subtitle,
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { scaffoldPadding ->
        SettingsList(
            scaffoldPadding = scaffoldPadding,
            bottomExtra = 8.dp,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }
}

@Composable
fun SettingsList(
    scaffoldPadding: PaddingValues,
    bottomExtra: Dp,
    verticalArrangement: Arrangement.Vertical,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    underTopBar: Boolean = false,
    content: LazyListScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    val topPadding = scaffoldPadding.calculateTopPadding()

    Box(
        modifier = Modifier.fillMaxSize().padding(top = if (underTopBar) 0.dp else topPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxHeight().fillMaxWidth().widthIn(max = ContentMaxWidth),
            contentPadding =
                PaddingValues(
                    top = if (underTopBar) topPadding else 0.dp,
                    bottom = navBarPadding.calculateBottomPadding() + bottomExtra,
                    start =
                        MaterialTheme.spacing.m +
                            scaffoldPadding.calculateStartPadding(layoutDirection),
                    end =
                        MaterialTheme.spacing.m +
                            scaffoldPadding.calculateEndPadding(layoutDirection),
                ),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }
}

@Composable
fun ScrimTopAppBar(
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val surface = MaterialTheme.colorScheme.surface
    val scrolledUnder = (scrollBehavior?.state?.overlappedFraction ?: 0f) > 0.01f
    val scrimAlpha by
        animateFloatAsState(if (scrolledUnder) 1f else 0f, tween(300), label = "topBarScrim")
    val brush = remember(surface) { smoothScrimBrush(surface) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier.matchParentSize().graphicsLayer { alpha = scrimAlpha }.background(brush)
        )

        TopAppBar(
            title = title,
            windowInsets = WindowInsets.statusBars,
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
    }
}

private const val SCRIM_STEPS = 16

fun smoothScrimBrush(color: Color, topAlpha: Float = 0.9f): Brush =
    Brush.verticalGradient(
        colorStops =
            Array(SCRIM_STEPS + 1) { i ->
                val t = i / SCRIM_STEPS.toFloat()
                val eased = t * t * (3f - 2f * t)
                t to color.copy(alpha = topAlpha * (1f - eased))
            }
    )

/** The same smooth fade flipped: clear at the top, [color] at [bottomAlpha] along the bottom. */
fun smoothBottomScrimBrush(color: Color, bottomAlpha: Float = 0.9f): Brush =
    Brush.verticalGradient(
        colorStops =
            Array(SCRIM_STEPS + 1) { i ->
                val t = i / SCRIM_STEPS.toFloat()
                val eased = t * t * (3f - 2f * t)
                t to color.copy(alpha = bottomAlpha * eased)
            }
    )

const val PRESSED_SCALE = 0.97f

fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = PRESSED_SCALE,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) pressedScale else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
            label = "pressScale",
        )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.pressClickable(
    shape: Shape? = null,
    enabled: Boolean = true,
    pressedScale: Float = PRESSED_SCALE,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressScale(source, pressedScale)
        .then(if (shape != null) Modifier.clip(shape) else Modifier)
        .clickable(
            interactionSource = source,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick,
        )
}

@Composable
fun subpageContentPadding(scaffoldPadding: PaddingValues): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        top = scaffoldPadding.calculateTopPadding(),
        bottom = scaffoldPadding.calculateBottomPadding() + 8.dp,
        start = MaterialTheme.spacing.m + scaffoldPadding.calculateStartPadding(layoutDirection),
        end = MaterialTheme.spacing.m + scaffoldPadding.calculateEndPadding(layoutDirection),
    )
}
