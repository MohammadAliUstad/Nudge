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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.core.settings.Sections
import com.yugentech.nudge.shared.ui.LocalBiometricAuth
import com.yugentech.nudge.shared.ui.NudgePreviewWrapper
import com.yugentech.nudge.shared.ui.components.LazierDefaults
import com.yugentech.nudge.shared.ui.components.NudgeDialog
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.ScrimTopAppBar
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.components.settings.SettingsList
import com.yugentech.nudge.shared.ui.components.settings.SettingsListItem
import com.yugentech.nudge.shared.ui.components.settings.SettingsSwitchItem
import com.yugentech.nudge.shared.ui.platform.rememberPlatformActions
import com.yugentech.nudge.shared.ui.setting.DummyDataState
import com.yugentech.nudge.shared.ui.setting.SettingsAction
import com.yugentech.nudge.shared.ui.setting.SettingsState
import com.yugentech.nudge.shared.ui.setting.ui.component.MoreFromUsSheet
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private sealed interface SettingRow {
    data class Switch(
        val title: String,
        val subtitle: String?,
        val checked: Boolean,
        val enabled: Boolean = true,
        val checkedIcon: DrawableResource? = Res.drawable.check,
        val onCheckedChange: (Boolean) -> Unit,
    ) : SettingRow

    data class Link(val title: String, val subtitle: String?, val onClick: () -> Unit) : SettingRow
}

@Composable
fun RootPage(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onNavigateToLookAndFeel: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToChangelog: () -> Unit,
    onNavigateToAppInfo: () -> Unit,
) {
    var isAuthenticating by remember { mutableStateOf(false) }
    var showMoreFromUs by rememberSaveable { mutableStateOf(false) }
    var showDummyDataDialog by rememberSaveable { mutableStateOf(false) }
    val platform = rememberPlatformActions()

    val authenticate = LocalBiometricAuth.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val notifications = buildList {
        add(
            SettingRow.Switch(
                title = stringResource(Res.string.settings_enable_notifications),
                subtitle = stringResource(Res.string.settings_enable_notifications_subtitle),
                checked = !state.pauseNotifications,
                onCheckedChange = { onAction(SettingsAction.ChangePauseNotifications(!it)) },
            )
        )
        val openSystem = platform.openNotificationSettings
        if (openSystem != null) {
            add(
                SettingRow.Link(
                    title = stringResource(Res.string.settings_notification_system),
                    subtitle = stringResource(Res.string.settings_notification_system_subtitle),
                    onClick = openSystem,
                )
            )
        }
    }

    val haptics =
        listOf(
            SettingRow.Switch(
                title = stringResource(Res.string.settings_haptic_feedback),
                subtitle = stringResource(Res.string.settings_haptic_feedback_subtitle),
                checked = state.hapticsEnabled,
                onCheckedChange = { onAction(SettingsAction.ChangeHaptics(it)) },
            )
        )

    val general = buildList {
        add(
            SettingRow.Switch(
                title = stringResource(Res.string.reorder_tasks),
                subtitle = stringResource(Res.string.reorder_tasks_desc),
                checked = state.reorderTasks,
                onCheckedChange = { onAction(SettingsAction.ChangeReorderTasks(it)) },
            )
        )
        add(
            SettingRow.Switch(
                title = stringResource(Res.string.show_habits),
                subtitle = stringResource(Res.string.show_habits_desc),
                checked = state.startingPage == Sections.Habits,
                onCheckedChange = {
                    onAction(
                        SettingsAction.ChangeStartingPage(
                            if (it) Sections.Habits else Sections.Tasks
                        )
                    )
                },
            )
        )
        add(
            SettingRow.Switch(
                title = stringResource(Res.string.staring_day),
                subtitle = null,
                checked = state.startOfTheWeek == DayOfWeek.SUNDAY,
                onCheckedChange = {
                    onAction(
                        SettingsAction.ChangeStartOfTheWeek(
                            if (it) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
                        )
                    )
                },
            )
        )
        add(
            SettingRow.Switch(
                title = stringResource(Res.string.use_24Hr),
                subtitle = stringResource(Res.string.use_24Hr_desc),
                checked = state.is24Hr,
                onCheckedChange = { onAction(SettingsAction.ChangeIs24Hr(it)) },
            )
        )
        if (state.isBiometricLockAvailable) {
            add(
                SettingRow.Switch(
                    title = stringResource(Res.string.biometric_lock),
                    subtitle = stringResource(Res.string.biometric_lock_desc),
                    checked = state.isBiometricLockOn == true,
                    enabled = !isAuthenticating,
                    onCheckedChange = { checked ->
                        scope.launch {
                            isAuthenticating = true
                            try {
                                if (authenticate()) {
                                    onAction(SettingsAction.ChangeBiometricLock(checked))
                                }
                            } finally {
                                isAuthenticating = false
                            }
                        }
                    },
                )
            )
        }
    }

    val languageName = currentLanguageName()
    val lookAndFeel = buildList {
        add(
            SettingRow.Link(
                title = stringResource(Res.string.settings_theme_colors),
                subtitle = stringResource(Res.string.settings_theme_colors_subtitle),
                onClick = onNavigateToLookAndFeel,
            )
        )
        if (languageName != null) {
            add(
                SettingRow.Link(
                    title = stringResource(Res.string.language),
                    subtitle = languageName,
                    onClick = onNavigateToLanguage,
                )
            )
        }
    }

    val data =
        listOf(
            SettingRow.Link(
                title = stringResource(Res.string.backup),
                subtitle = stringResource(Res.string.backup_desc),
                onClick = onNavigateToBackup,
            ),
            SettingRow.Link(
                title = "Fill with dummy data",
                subtitle =
                    when (state.dummyDataState) {
                        DummyDataState.IDLE ->
                            "Adds about a year of random habits, history and tasks"
                        DummyDataState.FILLING -> "Filling… this takes a few seconds"
                        DummyDataState.DONE -> "Done. Open Habits to see a year of history"
                    },
                onClick = {
                    if (state.dummyDataState != DummyDataState.FILLING) showDummyDataDialog = true
                },
            ),
        )

    val about =
        listOf(
            SettingRow.Link(
                title = stringResource(Res.string.settings_about_nudge),
                subtitle = state.currentVersion?.let { "Version $it" },
                onClick = onNavigateToAppInfo,
            ),
            SettingRow.Link(
                title = stringResource(Res.string.settings_whats_new),
                subtitle = stringResource(Res.string.settings_whats_new_subtitle),
                onClick = onNavigateToChangelog,
            ),
            SettingRow.Link(
                title = stringResource(Res.string.settings_more_from_us),
                subtitle = stringResource(Res.string.settings_more_from_us_subtitle),
                onClick = { showMoreFromUs = true },
            ),
        )

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ScrimTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = nudgeIcon(Res.drawable.settings),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(MaterialTheme.icons.mediumLarge),
                        )
                        Spacer(Modifier.width(MaterialTheme.spacing.sm))
                        Text(
                            text = stringResource(Res.string.settings),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        SettingsList(
            scaffoldPadding = padding,
            bottomExtra = LazierDefaults.navBarClearance() + 8.dp,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
            underTopBar = true,
        ) {
            section(
                Res.drawable.notifications,
                Res.string.settings_section_notifications,
                notifications,
            )
            section(Res.drawable.vibration, Res.string.settings_section_haptics, haptics)
            section(Res.drawable.tune, Res.string.settings_section_general, general)
            section(Res.drawable.palette, Res.string.settings_section_appearance, lookAndFeel)
            section(Res.drawable.download, Res.string.settings_section_data, data)
            section(Res.drawable.info, Res.string.settings_section_about, about)
        }
    }

    if (showMoreFromUs) {
        MoreFromUsSheet(onDismiss = { showMoreFromUs = false })
    }
    if (showDummyDataDialog) {
        NudgeDialog(onDismissRequest = { showDummyDataDialog = false }, padding = 24.dp) {
            Text(
                text = "Fill with dummy data?",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text =
                    "This adds 10 habits with close to a year of randomised history, plus task " +
                        "categories and tasks. It adds to what you already have and can only be " +
                        "removed by deleting the items.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showDummyDataDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
                TextButton(
                    onClick = {
                        onAction(SettingsAction.FillDummyData)
                        showDummyDataDialog = false
                    }
                ) {
                    Text("Fill")
                }
            }
        }
    }
}

private fun LazyListScope.section(
    icon: DrawableResource,
    title: StringResource,
    rows: List<SettingRow>,
) {
    item { SectionHeader(icon = icon, title = stringResource(title)) }
    rows.forEachIndexed { index, row ->
        item {
            when (row) {
                is SettingRow.Switch ->
                    SettingsSwitchItem(
                        title = row.title,
                        subtitle = row.subtitle,
                        checked = row.checked,
                        enabled = row.enabled,
                        checkedIcon = row.checkedIcon,
                        index = index,
                        totalCount = rows.size,
                        onCheckedChange = row.onCheckedChange,
                    )
                is SettingRow.Link ->
                    SettingsListItem(
                        title = row.title,
                        subtitle = row.subtitle,
                        index = index,
                        totalCount = rows.size,
                        onClick = row.onClick,
                    )
            }
        }
    }
}

@Composable expect fun currentLanguageName(): String?

@PreviewWrapper(NudgePreviewWrapper::class)
@PreviewLightDark
@Composable
private fun Preview() {
    RootPage(
        state = SettingsState(),
        onAction = {},
        onNavigateToLookAndFeel = {},
        onNavigateToLanguage = {},
        onNavigateToBackup = {},
        onNavigateToChangelog = {},
        onNavigateToAppInfo = {},
    )
}
