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
package com.yugentech.nudge.shared.ui.app.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.navigation.screen.BottomBarScreen
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.animateLottieCompositionAsState
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.delay
import nudge.shared.ui.generated.resources.Res
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

private val DockHeight = 64.dp

private val TabHeight = 48.dp

/** The floating dock of tabs, for compact windows. */
@Composable
fun BottomNavBar(
    items: List<BottomBarScreen>,
    currentScreen: BottomBarScreen,
    onSelected: (BottomBarScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier.fillMaxWidth().zIndex(1f).navigationBarsPadding().padding(bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.height(DockHeight),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                items.forEach { screen ->
                    val selected = currentScreen == screen
                    DockTab(
                        screen = screen,
                        isSelected = selected,
                        onClick = { if (!selected) onSelected(screen) },
                    )
                }
            }
        }
    }
}

/** The same tabs as a rail, for medium and expanded windows. */
@Composable
fun SideNavRail(
    items: List<BottomBarScreen>,
    currentScreen: BottomBarScreen,
    onSelected: (BottomBarScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(modifier = modifier) {
        Spacer(modifier = Modifier.height(16.dp))
        items.forEach { screen ->
            val selected = currentScreen == screen

            NavigationRailItem(
                selected = selected,
                onClick = { if (!selected) onSelected(screen) },
                icon = { Icon(imageVector = nudgeIcon(screen.icon), contentDescription = null) },
                label = { Text(text = stringResource(screen.title)) },
                alwaysShowLabel = false,
            )
        }
    }
}

@Composable
private fun DockTab(screen: BottomBarScreen, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val container by
        animateColorAsState(
            targetValue = if (isSelected) colors.primaryContainer else Color.Transparent,
            animationSpec = motion.fastEffectsSpec(),
            label = "dockTabContainer",
        )
    val content by
        animateColorAsState(
            targetValue = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            animationSpec = motion.fastEffectsSpec(),
            label = "dockTabContent",
        )
    val horizontalPad by
        animateDpAsState(
            targetValue = if (isSelected) 16.dp else 12.dp,
            animationSpec = motion.fastSpatialSpec(),
            label = "dockTabPad",
        )
    val title = stringResource(screen.title)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier.height(TabHeight)
                .clip(CircleShape)
                .background(container)
                .selectable(
                    selected = isSelected,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                )
                .semantics { contentDescription = title }
                .padding(horizontal = horizontalPad),
    ) {
        AnimatedNavIcon(
            animation = screen.animation,
            fallback = screen.icon,
            shouldPlay = isSelected,
            tint = content,
        )
        AnimatedVisibility(
            visible = isSelected,
            enter =
                fadeIn(motion.fastEffectsSpec()) +
                    expandHorizontally(motion.fastSpatialSpec(), expandFrom = Alignment.Start),
            exit =
                fadeOut(motion.fastEffectsSpec()) +
                    shrinkHorizontally(motion.fastSpatialSpec(), shrinkTowards = Alignment.Start),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = content,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun AnimatedNavIcon(
    animation: String,
    fallback: DrawableResource,
    shouldPlay: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    var isAnimating by remember { mutableStateOf(false) }
    LaunchedEffect(shouldPlay) { if (shouldPlay) isAnimating = true }

    val composition by
        rememberLottieComposition(animation) {
            LottieCompositionSpec.JsonString(Res.readBytes(animation).decodeToString())
        }
    val progress =
        animateLottieCompositionAsState(composition, isPlaying = isAnimating, iterations = 1)

    LaunchedEffect(isAnimating, composition) {
        val loaded = composition
        if (isAnimating && loaded != null) {
            delay(loaded.duration)
            isAnimating = false
        }
    }

    if (composition == null) {
        Icon(
            imageVector = nudgeIcon(fallback),
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(24.dp),
        )
    } else {
        Image(
            painter =
                rememberLottiePainter(composition = composition, progress = { progress.value }),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = modifier.size(24.dp),
        )
    }
}
