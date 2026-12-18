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
package com.yugentech.nudge.widgets.common

import androidx.glance.ColorFilter
import androidx.glance.GlanceComposable
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import com.yugentech.nudge.R

enum class ListSlot {
    Single,
    Top,
    Middle,
    Bottom,
}

fun slotOf(index: Int, count: Int): ListSlot =
    when {
        count <= 1 -> ListSlot.Single
        index <= 0 -> ListSlot.Top
        index >= count - 1 -> ListSlot.Bottom
        else -> ListSlot.Middle
    }

@GlanceComposable
fun GlanceModifier.connectedBackground(slot: ListSlot, color: ColorProvider): GlanceModifier =
    this.background(
        imageProvider =
            ImageProvider(
                when (slot) {
                    ListSlot.Single -> R.drawable.widget_list_single
                    ListSlot.Top -> R.drawable.rounded_list_top
                    ListSlot.Middle -> R.drawable.widget_list_middle
                    ListSlot.Bottom -> R.drawable.widget_list_bottom
                }
            ),
        colorFilter = ColorFilter.tint(color),
    )
