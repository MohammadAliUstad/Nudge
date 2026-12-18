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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.DriveFolderUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlagCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

private val MaterialIconFor: Map<DrawableResource, ImageVector> by lazy {
    mapOf(
        Res.drawable.add to Icons.Default.Add,
        Res.drawable.alarm to Icons.Default.Alarm,
        Res.drawable.analytics to Icons.Default.Analytics,
        Res.drawable.apps to Icons.Default.Apps,
        Res.drawable.arrow_back to Icons.AutoMirrored.Filled.ArrowBack,
        Res.drawable.arrow_forward to Icons.AutoMirrored.Filled.ArrowForward,
        Res.drawable.brightness_6 to Icons.Default.Brightness6,
        Res.drawable.bug_report to Icons.Default.BugReport,
        Res.drawable.bulleted_list to Icons.AutoMirrored.Filled.FormatListBulleted,
        Res.drawable.calendar_month to Icons.Default.CalendarMonth,
        Res.drawable.chart_data to Icons.Default.BarChart,
        Res.drawable.check to Icons.Default.Check,
        Res.drawable.check_circle to Icons.Default.CheckCircle,
        Res.drawable.check_list to Icons.Default.Checklist,
        Res.drawable.chevron_right to Icons.AutoMirrored.Filled.KeyboardArrowRight,
        Res.drawable.circle_border to Icons.Default.RadioButtonUnchecked,
        Res.drawable.clock to Icons.Default.AccessTime,
        Res.drawable.close to Icons.Default.Close,
        Res.drawable.collapse to Icons.Default.UnfoldLess,
        Res.drawable.contrast to Icons.Default.Contrast,
        Res.drawable.dark_mode to Icons.Default.DarkMode,
        Res.drawable.delete to Icons.Default.Delete,
        Res.drawable.description to Icons.Default.Description,
        Res.drawable.download to Icons.Default.Backup,
        Res.drawable.drag_indicator to Icons.Default.DragIndicator,
        Res.drawable.drive_folder_upload to Icons.Default.DriveFolderUpload,
        Res.drawable.edit to Icons.Default.Edit,
        Res.drawable.email to Icons.Default.Email,
        Res.drawable.expand to Icons.Default.UnfoldMore,
        Res.drawable.favorite to Icons.Default.Favorite,
        Res.drawable.flag to Icons.Default.Flag,
        Res.drawable.flag_circle to Icons.Default.FlagCircle,
        Res.drawable.font to Icons.Default.TextFields,
        Res.drawable.heat to Icons.Default.LocalFireDepartment,
        Res.drawable.info to Icons.Default.Info,
        Res.drawable.keyboard to Icons.Default.Keyboard,
        Res.drawable.language to Icons.Default.Language,
        Res.drawable.license to Icons.Default.Policy,
        Res.drawable.light_mode to Icons.Default.LightMode,
        Res.drawable.map to Icons.Default.Map,
        Res.drawable.nav_arrow_back to Icons.AutoMirrored.Filled.ArrowBack,
        Res.drawable.notifications to Icons.Default.Notifications,
        Res.drawable.open_link to Icons.AutoMirrored.Filled.OpenInNew,
        Res.drawable.palette to Icons.Default.Palette,
        Res.drawable.play_arrow to Icons.Default.PlayArrow,
        Res.drawable.reorder to Icons.Default.Reorder,
        Res.drawable.schedule to Icons.Default.Schedule,
        Res.drawable.settings to Icons.Default.Settings,
        Res.drawable.share to Icons.Default.Share,
        Res.drawable.sprint to Icons.Default.DirectionsRun,
        Res.drawable.star to Icons.Default.Star,
        Res.drawable.target to Icons.Default.TrackChanges,
        Res.drawable.translate to Icons.Default.Translate,
        Res.drawable.tune to Icons.Default.Tune,
        Res.drawable.vibration to Icons.Default.Vibration,
        Res.drawable.view_day to Icons.Default.ViewDay,
        Res.drawable.view_week to Icons.Default.ViewWeek,
        Res.drawable.warning to Icons.Default.Warning,
    )
}

@Composable
fun nudgeIcon(resource: DrawableResource): ImageVector =
    MaterialIconFor[resource] ?: vectorResource(resource)

@Composable
fun nudgePainter(resource: DrawableResource): Painter {
    val icon = MaterialIconFor[resource]
    return if (icon != null) rememberVectorPainter(icon) else painterResource(resource)
}
