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
package com.yugentech.nudge.shared.ui.setting.ui.section

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.components.SelectionMark
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.components.settings.itemShape
import com.yugentech.nudge.shared.ui.localization.AppLanguage
import com.yugentech.nudge.shared.ui.localization.AppLocale
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun LanguagePage(onNavigateBack: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current
    var selected by remember { mutableStateOf(AppLocale.current(context)) }
    val systemLanguageName = remember {
        val locale = AppLocale.systemLocale(context)
        locale.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }
    }

    fun pick(language: AppLanguage?) {
        if (language == selected) return
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        selected = language
        (context as? Activity)?.let { AppLocale.set(it, language) }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(stringResource(Res.string.language_title))
                        Text(
                            stringResource(Res.string.language_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.nav_arrow_back),
                            contentDescription = stringResource(Res.string.back),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { scaffoldPadding ->
        val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = scaffoldPadding.calculateTopPadding()),
            contentPadding =
                PaddingValues(
                    bottom = navBarPadding.calculateBottomPadding(),
                    start =
                        MaterialTheme.spacing.m +
                            scaffoldPadding.calculateStartPadding(layoutDirection),
                    end =
                        MaterialTheme.spacing.m +
                            scaffoldPadding.calculateEndPadding(layoutDirection),
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                SectionHeader(
                    icon = Res.drawable.apps,
                    title = stringResource(Res.string.language_section_device),
                )
            }
            item {
                LanguageRow(
                    title = stringResource(Res.string.language_system_default),
                    subtitle = systemLanguageName,
                    selected = selected == null,
                    index = 0,
                    count = 1,
                    onClick = { pick(null) },
                )
            }

            item {
                SectionHeader(
                    icon = Res.drawable.translate,
                    title = stringResource(Res.string.language_section_languages),
                )
            }
            itemsIndexed(AppLanguage.entries, key = { _, language -> language.tag }) {
                index,
                language ->
                LanguageRow(
                    title = language.nativeName,
                    subtitle = stringResource(language.displayName),
                    selected = selected == language,
                    index = index,
                    count = AppLanguage.entries.size,
                    onClick = { pick(language) },
                )
            }

            item {
                Spacer(Modifier.height(MaterialTheme.spacing.m))
                FooterNote(
                    icon = Res.drawable.language,
                    text = stringResource(Res.string.language_footer),
                )
            }
        }
    }
}

@Composable
private fun LanguageRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    index: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by
        animateColorAsState(
            if (selected) colors.secondaryContainer else colors.surfaceContainer,
            tween(250),
            label = "languageRow",
        )
    val ring by
        animateColorAsState(
            if (selected) colors.primary else colors.outline,
            tween(250),
            label = "languageRing",
        )
    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier =
                    Modifier.padding(start = MaterialTheme.spacing.s, top = MaterialTheme.spacing.s),
            )
        },
        supportingContent = {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier =
                    Modifier.padding(
                        start = MaterialTheme.spacing.s,
                        bottom = MaterialTheme.spacing.s,
                    ),
            )
        },
        trailingContent = { SelectionMark(selected = selected, ring = ring) },
        modifier =
            Modifier.animateContentSize(
                    animationSpec =
                        spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
                )
                .clip(itemShape(index, count))
                .background(container)
                .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun FooterNote(icon: DrawableResource, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.s),
    ) {
        Icon(
            imageVector = nudgeIcon(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp).size(16.dp),
        )
        Spacer(Modifier.size(MaterialTheme.spacing.s))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
