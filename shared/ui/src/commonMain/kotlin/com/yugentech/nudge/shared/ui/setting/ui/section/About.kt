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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yugentech.nudge.shared.ui.components.nudgeIcon
import com.yugentech.nudge.shared.ui.components.settings.SectionHeader
import com.yugentech.nudge.shared.ui.components.settings.SettingsListItem
import com.yugentech.nudge.shared.ui.components.settings.SettingsSubpage
import com.yugentech.nudge.shared.ui.platform.AppLinks
import com.yugentech.nudge.shared.ui.platform.rememberPlatformActions
import com.yugentech.nudge.shared.ui.setting.ui.component.DonationDialog
import com.yugentech.nudge.shared.ui.setting.ui.component.LicenseBottomSheet
import com.yugentech.nudge.shared.ui.setting.ui.component.MoreFromUsSheet
import com.yugentech.nudge.shared.ui.theme.NudgeSeedColor
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlinx.coroutines.launch
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class AboutOption(
    val title: String,
    val subtitle: String,
    val icon: DrawableResource,
    val onClick: () -> Unit,
)

@Composable
fun About(versionName: String, onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val platform = rememberPlatformActions()
    var showLicenseBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showDonationDialog by rememberSaveable { mutableStateOf(false) }
    var showMoreFromUs by rememberSaveable { mutableStateOf(false) }
    val shareMessage = stringResource(Res.string.share_message)

    val connect =
        listOf(
            AboutOption(
                title = stringResource(Res.string.contact_developer),
                subtitle = stringResource(Res.string.about_contact_subtitle),
                icon = Res.drawable.email,
                onClick = { uriHandler.openUri(AppLinks.EMAIL) },
            ),
            AboutOption(
                title = stringResource(Res.string.about_donate),
                subtitle = stringResource(Res.string.about_donate_subtitle),
                icon = Res.drawable.coffee,
                onClick = { showDonationDialog = true },
            ),
            AboutOption(
                title = stringResource(Res.string.visit_github),
                subtitle = stringResource(Res.string.view_source_code_and_contribute),
                icon = Res.drawable.github,
                onClick = { uriHandler.openUri(AppLinks.GITHUB) },
            ),
            AboutOption(
                title = stringResource(Res.string.report_bug),
                subtitle = stringResource(Res.string.report_bug_subtitle),
                icon = Res.drawable.bug_report,
                onClick = { uriHandler.openUri(AppLinks.ISSUES) },
            ),
            AboutOption(
                title = stringResource(Res.string.more_from_us),
                subtitle = stringResource(Res.string.about_more_apps_subtitle),
                icon = Res.drawable.apps,
                onClick = { showMoreFromUs = true },
            ),
        )

    val spread = buildList {
        add(
            AboutOption(
                title = stringResource(Res.string.about_rate),
                subtitle = stringResource(Res.string.about_rate_subtitle),
                icon = Res.drawable.star,
                onClick = { uriHandler.openUri(AppLinks.STORE) },
            )
        )
        val share = platform.share
        if (share != null) {
            add(
                AboutOption(
                    title = stringResource(Res.string.about_share),
                    subtitle = stringResource(Res.string.about_share_subtitle),
                    icon = Res.drawable.share,
                    onClick = { share(shareMessage) },
                )
            )
        }
    }

    val legal =
        listOf(
            AboutOption(
                title = stringResource(Res.string.licence),
                subtitle = stringResource(Res.string.licence_desc),
                icon = Res.drawable.license,
                onClick = { showLicenseBottomSheet = true },
            ),
            AboutOption(
                title = stringResource(Res.string.based_on_grit),
                subtitle = stringResource(Res.string.based_on_grit_desc),
                icon = Res.drawable.open_link,
                onClick = { uriHandler.openUri(AppLinks.GRIT) },
            ),
            AboutOption(
                title = stringResource(Res.string.attributions_title),
                subtitle = stringResource(Res.string.about_attributions_subtitle),
                icon = Res.drawable.description,
                onClick = { uriHandler.openUri(AppLinks.LORDICON) },
            ),
        )

    SettingsSubpage(
        title = stringResource(Res.string.about),
        subtitle = stringResource(Res.string.about_subtitle),
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) {
        item { AppInfoCard(versionName = versionName) }
        aboutSection(Res.drawable.favorite, Res.string.about_section_connect, connect)
        aboutSection(Res.drawable.share, Res.string.about_section_spread, spread)
        aboutSection(Res.drawable.license, Res.string.about_section_legal, legal)
    }

    if (showLicenseBottomSheet) {
        LicenseBottomSheet(onDismissRequest = { showLicenseBottomSheet = false })
    }
    if (showDonationDialog) {
        DonationDialog(
            onDismiss = { showDonationDialog = false },
            onKofiClick = {
                showDonationDialog = false
                uriHandler.openUri(AppLinks.KOFI)
            },
            onGithubClick = {
                showDonationDialog = false
                uriHandler.openUri(AppLinks.GITHUB)
            },
        )
    }
    if (showMoreFromUs) {
        MoreFromUsSheet(onDismiss = { showMoreFromUs = false })
    }
}

private fun LazyListScope.aboutSection(
    icon: DrawableResource,
    title: StringResource,
    options: List<AboutOption>,
) {
    item { SectionHeader(icon = icon, title = stringResource(title)) }
    options.forEachIndexed { index, option ->
        item {
            SettingsListItem(
                title = option.title,
                subtitle = option.subtitle,
                leadingIcon = option.icon,
                index = index,
                totalCount = options.size,
                onClick = option.onClick,
            )
        }
    }
}

@Composable
private fun AppInfoCard(versionName: String) {
    val scope = rememberCoroutineScope()
    val bounce = remember { Animatable(1f) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        shape = RoundedCornerShape(MaterialTheme.corners.medium),
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(
                        vertical = MaterialTheme.spacing.xl,
                        horizontal = MaterialTheme.spacing.l,
                    ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Box(
                modifier =
                    Modifier.size(88.dp)
                        .graphicsLayer {
                            scaleX = bounce.value
                            scaleY = bounce.value
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(NudgeSeedColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            scope.launch {
                                bounce.snapTo(0.85f)
                                bounce.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 400f))
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = nudgeIcon(Res.drawable.nudge_icon),
                    contentDescription = null,
                    modifier = Modifier.requiredSize(120.dp),
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.l))

            Text(
                text = "Nudge",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xs))

            Text(
                text = versionName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.m))

            Text(
                text = stringResource(Res.string.app_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.s),
            )
        }
    }
}
