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
package com.yugentech.nudge.shared.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yugentech.nudge.core.AnalyticsEvent
import com.yugentech.nudge.core.habits.HabitRepo
import com.yugentech.nudge.core.interfaces.AnalyticsWrapper
import com.yugentech.nudge.core.interfaces.BiometricUtils
import com.yugentech.nudge.core.interfaces.ChangelogManager
import com.yugentech.nudge.core.interfaces.SettingsDatastore
import com.yugentech.nudge.core.interfaces.ThemeDatastore
import com.yugentech.nudge.core.settings.backup.ExportRepo
import com.yugentech.nudge.core.settings.backup.RestoreRepo
import com.yugentech.nudge.core.tasks.TaskRepo
import com.yugentech.nudge.shared.ui.setting.BackupState
import com.yugentech.nudge.shared.ui.setting.DummyDataState
import com.yugentech.nudge.shared.ui.setting.SettingsAction
import com.yugentech.nudge.shared.ui.setting.SettingsState
import com.yugentech.nudge.shared.ui.setting.fillDummyData
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
class SettingsViewModel(
    @Provided private val exportRepo: ExportRepo,
    @Provided private val restoreRepo: RestoreRepo,
    @Provided private val themeDatastore: ThemeDatastore,
    @Provided private val settingsDatastore: SettingsDatastore,
    @Provided private val changelogManager: ChangelogManager,
    @Provided private val biometricUtils: BiometricUtils,
    @Provided private val analytics: AnalyticsWrapper,
    @Provided private val habitRepo: HabitRepo,
    @Provided private val taskRepo: TaskRepo,
) : ViewModel() {
    private var observeJob: Job? = null

    private val _state = MutableStateFlow(SettingsState())

    val state =
        _state
            .asStateFlow()
            .onStart {
                observeJob()
                getChangeLogs()
                getBiometricStatus()
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsState())

    fun onAction(action: SettingsAction) =
        viewModelScope.launch {
            when (action) {
                is ChangeAmoled -> {
                    analytics.trackEvent(
                        AnalyticsEvent.LOOK_AND_FEEL_UPDATED,
                        mapOf("setting" to "ChangeAmoled", "value" to action.pref),
                    )
                    themeDatastore.setAmoledPref(action.pref)
                }

                is ChangeAppTheme -> {
                    analytics.trackEvent(
                        AnalyticsEvent.LOOK_AND_FEEL_UPDATED,
                        mapOf("setting" to "ChangeAppTheme", "value" to action.appTheme.name),
                    )
                    themeDatastore.setAppTheme(action.appTheme)
                }

                is ChangeIs24Hr -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeIs24Hr", "value" to action.pref),
                    )
                    settingsDatastore.setIs24Hr(action.pref)
                }

                is ChangeColorTheme -> {
                    analytics.trackEvent(
                        AnalyticsEvent.LOOK_AND_FEEL_UPDATED,
                        mapOf("setting" to "ChangeColorTheme", "value" to action.colorTheme.name),
                    )
                    themeDatastore.setColorTheme(action.colorTheme)
                }

                is ChangeStartOfTheWeek -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeStartOfTheWeek", "value" to action.pref.name),
                    )
                    settingsDatastore.setStartOfWeek(action.pref)
                }

                is ChangeStartingPage -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeStartingPage", "value" to action.page.name),
                    )
                    settingsDatastore.setStartingPage(action.page)
                }

                OnResetBackupState -> {
                    _state.update { it.copy(backupState = BackupState()) }
                }

                OnExport -> {
                    _state.update {
                        it.copy(backupState = it.backupState.copy(exportState = EXPORTING))
                    }

                    exportRepo.exportToJson()
                    analytics.trackEvent(
                        AnalyticsEvent.BACKUP_CREATED,
                        mapOf("status" to "success"),
                    )

                    _state.update {
                        it.copy(backupState = it.backupState.copy(exportState = EXPORTED))
                    }
                }

                OnRestore -> {
                    _state.update {
                        it.copy(backupState = it.backupState.copy(restoreState = RESTORING))
                    }

                    val result = restoreRepo.restoreData()
                    analytics.trackEvent(
                        AnalyticsEvent.BACKUP_RESTORED,
                        mapOf("status" to result.toString()),
                    )

                    _state.update {
                        it.copy(
                            backupState =
                                it.backupState.copy(
                                    restoreState =
                                        when (result) {
                                            is Failure -> FAILURE
                                            Success -> RESTORED
                                        }
                                )
                        )
                    }
                }

                is ChangePauseNotifications -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangePauseNotifications", "value" to action.pref),
                    )
                    settingsDatastore.setNotifications(action.pref)
                }

                is ChangeFontPref -> {
                    analytics.trackEvent(
                        AnalyticsEvent.LOOK_AND_FEEL_UPDATED,
                        mapOf("setting" to "ChangeFontPref", "value" to action.font.name),
                    )
                    themeDatastore.setFontPref(action.font)
                }

                is ChangeHaptics -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeHaptics", "value" to action.pref),
                    )
                    settingsDatastore.setHapticsPref(action.pref)
                }

                is ChangeBiometricLock -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeBiometricLock", "value" to action.pref),
                    )
                    settingsDatastore.setBiometricPref(action.pref)
                }

                is ChangeReorderTasks -> {
                    analytics.trackEvent(
                        AnalyticsEvent.SETTINGS_UPDATED,
                        mapOf("setting" to "ChangeReorderTasks", "value" to action.pref),
                    )
                    settingsDatastore.setTaskReorderPref(action.pref)
                }

                OnSettingsOpened -> {
                    analytics.trackEvent(AnalyticsEvent.SETTINGS_OPENED, emptyMap())
                }

                OnAboutViewed -> {
                    analytics.trackEvent(AnalyticsEvent.ABOUT_VIEWED, emptyMap())
                }

                OnChangelogViewed -> {
                    analytics.trackEvent(AnalyticsEvent.CHANGELOG_VIEWED, emptyMap())
                }

                is ChangeProfileName -> settingsDatastore.setProfileName(action.name)

                is ChangeAvatar -> settingsDatastore.setAvatarId(action.avatarId)

                FillDummyData -> {
                    if (_state.value.dummyDataState == DummyDataState.FILLING) return@launch
                    _state.update { it.copy(dummyDataState = DummyDataState.FILLING) }
                    fillDummyData(habitRepo = habitRepo, taskRepo = taskRepo)
                    _state.update { it.copy(dummyDataState = DummyDataState.DONE) }
                }
            }
        }

    private fun getBiometricStatus() {
        _state.update {
            it.copy(isBiometricLockAvailable = biometricUtils.authenticationAvailable())
        }
    }

    private suspend fun getChangeLogs() {
        val currentChangelog = changelogManager.changelogs.first()
        _state.update {
            it.copy(
                changelog = currentChangelog,
                currentVersion = currentChangelog.firstOrNull()?.version,
            )
        }
    }

    private fun observeJob() =
        viewModelScope.launch {
            observeJob?.cancel()
            observeJob = launch {
                settingsDatastore
                    .getProfileNamePref()
                    .onEach { name -> _state.update { it.copy(profileName = name) } }
                    .launchIn(this)

                settingsDatastore
                    .getAvatarIdPref()
                    .onEach { id -> _state.update { it.copy(avatarId = id) } }
                    .launchIn(this)

                habitRepo
                    .getHabitsWithAnalytics()
                    .onEach { habits ->
                        _state.update { s ->
                            s.copy(streak = habits.maxOfOrNull { it.currentStreak } ?: 0)
                        }
                    }
                    .launchIn(this)

                settingsDatastore
                    .getTaskReorderPref()
                    .onEach { pref -> _state.update { it.copy(reorderTasks = pref) } }
                    .launchIn(this)

                settingsDatastore
                    .getNotificationsFlow()
                    .onEach { pref -> _state.update { it.copy(pauseNotifications = pref) } }
                    .launchIn(this)

                themeDatastore
                    .getAppThemeFlow()
                    .onEach { flow ->
                        _state.update { it.copy(theme = it.theme.copy(appTheme = flow)) }
                    }
                    .launchIn(this)

                themeDatastore
                    .getFontPrefFlow()
                    .onEach { flow ->
                        _state.update { it.copy(theme = it.theme.copy(font = flow)) }
                    }
                    .launchIn(this)

                themeDatastore
                    .getColorThemeFlow()
                    .onEach { flow ->
                        _state.update { it.copy(theme = it.theme.copy(colorTheme = flow)) }
                    }
                    .launchIn(this)

                themeDatastore
                    .getAmoledPref()
                    .onEach { flow ->
                        _state.update { it.copy(theme = it.theme.copy(isAmoled = flow)) }
                    }
                    .launchIn(this)

                settingsDatastore
                    .getHapticsPref()
                    .onEach { flow -> _state.update { it.copy(hapticsEnabled = flow) } }
                    .launchIn(this)

                settingsDatastore
                    .getIs24Hr()
                    .onEach { flow -> _state.update { it.copy(is24Hr = flow) } }
                    .launchIn(this)

                settingsDatastore
                    .getStartingSectionPref()
                    .onEach { flow -> _state.update { it.copy(startingPage = flow) } }
                    .launchIn(this)

                settingsDatastore
                    .getStartOfTheWeekPref()
                    .onEach { flow -> _state.update { it.copy(startOfTheWeek = flow) } }
                    .launchIn(this)

                settingsDatastore
                    .getBiometricLockPref()
                    .onEach { flow -> _state.update { it.copy(isBiometricLockOn = flow) } }
                    .launchIn(this)
            }
        }
}
