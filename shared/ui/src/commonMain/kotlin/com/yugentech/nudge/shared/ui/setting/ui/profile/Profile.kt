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
package com.yugentech.nudge.shared.ui.setting.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.yugentech.nudge.shared.ui.components.NudgeBottomSheet
import com.yugentech.nudge.shared.ui.components.SheetActions
import com.yugentech.nudge.shared.ui.components.SheetTitle
import com.yugentech.nudge.shared.ui.components.sheetTextFieldColors
import com.yugentech.nudge.shared.ui.theme.tokens.corners
import com.yugentech.nudge.shared.ui.theme.tokens.icons
import com.yugentech.nudge.shared.ui.theme.tokens.spacing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch
import nudge.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

data class Avatar(
    val id: Int,
    val name: StringResource,
    val drawable: DrawableResource,
    val category: AvatarCategory,
)

enum class AvatarCategory(val displayName: StringResource) {
    EVERYDAY_VIBES(Res.string.avatar_category_everyday),
    PROFESSIONAL(Res.string.avatar_category_professional),
    COFFEE_CONTEMPLATION(Res.string.avatar_category_coffee),
}

object AvatarRepository {
    private val avatars by lazy {
        listOf(
            Avatar(
                1,
                Res.string.avatar_chill_vibes,
                Res.drawable.peep_8,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                2,
                Res.string.avatar_easy_going,
                Res.drawable.peep_82,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                3,
                Res.string.avatar_weekender,
                Res.drawable.peep_92,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                4,
                Res.string.avatar_cool_singh,
                Res.drawable.peep_85,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                5,
                Res.string.avatar_hands_up,
                Res.drawable.peep_16,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                6,
                Res.string.avatar_beard_mod,
                Res.drawable.peep_51,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                7,
                Res.string.avatar_simple_soul,
                Res.drawable.peep_91,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(8, Res.string.avatar_karen, Res.drawable.peep_86, AvatarCategory.EVERYDAY_VIBES),
            Avatar(
                9,
                Res.string.avatar_studious,
                Res.drawable.peep_33,
                AvatarCategory.EVERYDAY_VIBES,
            ),
            Avatar(
                10,
                Res.string.avatar_corporate,
                Res.drawable.peep_11,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                11,
                Res.string.avatar_clean_cut,
                Res.drawable.peep_79,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                12,
                Res.string.avatar_dapper_gent,
                Res.drawable.peep_17,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                13,
                Res.string.avatar_beard_boss,
                Res.drawable.peep_27,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                14,
                Res.string.avatar_doc_life,
                Res.drawable.peep_101,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                15,
                Res.string.avatar_open_collar,
                Res.drawable.peep_63,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                16,
                Res.string.avatar_smart_hijabi,
                Res.drawable.peep_6,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                17,
                Res.string.avatar_teeth_grind,
                Res.drawable.peep_47,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                18,
                Res.string.avatar_wise_elder,
                Res.drawable.peep_100,
                AvatarCategory.PROFESSIONAL,
            ),
            Avatar(
                19,
                Res.string.avatar_vibing,
                Res.drawable.peep_59,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                20,
                Res.string.avatar_late_night,
                Res.drawable.peep_87,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                21,
                Res.string.avatar_wise_one,
                Res.drawable.peep_102,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                22,
                Res.string.avatar_lost_soul,
                Res.drawable.peep_2,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                23,
                Res.string.avatar_unbothered,
                Res.drawable.peep_53,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                24,
                Res.string.avatar_minimalist,
                Res.drawable.peep_98,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                25,
                Res.string.avatar_black_tee,
                Res.drawable.peep_61,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                26,
                Res.string.avatar_caffeinated,
                Res.drawable.peep_34,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
            Avatar(
                27,
                Res.string.avatar_bored_bun,
                Res.drawable.peep_93,
                AvatarCategory.COFFEE_CONTEMPLATION,
            ),
        )
    }

    fun getAvatarsByCategory(category: AvatarCategory): List<Avatar> =
        avatars.filter { it.category == category }

    fun getAvatarById(id: Int?): Avatar? = avatars.find { it.id == id }

    fun getDefaultAvatar(): Avatar = avatars.first { it.id == 1 }
}

private val ButtonSmall = 40.dp
private val ButtonHeight = 48.dp

@Composable
fun ProfileCard(
    name: String?,
    avatarId: Int,
    streakCount: Int,
    onEditName: () -> Unit,
    onEditAvatar: () -> Unit,
    onViewInsights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val openAvatarSheet = {
        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
        onEditAvatar()
    }
    val avatarSize = 120.dp
    val avatarDrawSize = 140.dp
    val avatarImageSize = 160.dp
    val avatarImageOffsetY = (-4).dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(MaterialTheme.corners.extraLarge),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier.size(avatarSize)
                            .clickable(
                                interactionSource = null,
                                indication = ripple(bounded = false, radius = avatarDrawSize / 2),
                                onClickLabel = stringResource(Res.string.cd_change_avatar),
                                onClick = openAvatarSheet,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(
                        modifier = Modifier.requiredSize(avatarDrawSize),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    )
                    AnimatedContent(
                        targetState = avatarId,
                        transitionSpec = {
                            ((fadeIn(tween(220, delayMillis = 60)) +
                                    scaleIn(
                                        tween(320, delayMillis = 60),
                                        initialScale = 0.85f,
                                    )) togetherWith
                                    (fadeOut(tween(150)) +
                                        scaleOut(tween(150), targetScale = 1.08f)))
                                .using(SizeTransform(clip = false))
                        },
                        modifier =
                            Modifier.offset(y = avatarImageOffsetY).requiredSize(avatarImageSize),
                        label = "avatar",
                    ) { id ->
                        AvatarPortrait(
                            avatarId = id,
                            size = avatarImageSize,
                            contentDescription = stringResource(Res.string.cd_profile_avatar),
                        )
                    }

                    Surface(
                        onClick = openAvatarSheet,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier =
                            Modifier.align(Alignment.BottomEnd)
                                .offset(x = 8.dp, y = 8.dp)
                                .size(36.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier.fillMaxSize()
                                    .padding(3.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(Res.string.cd_change_avatar),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(MaterialTheme.spacing.m))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
                ) {
                    AnimatedContent(
                        targetState = name,
                        transitionSpec = {
                            if (initialState.isNullOrEmpty()) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                (fadeIn(tween(220, delayMillis = 90)) +
                                    scaleIn(
                                        tween(220, delayMillis = 90),
                                        initialScale = 0.92f,
                                    )) togetherWith fadeOut(tween(90))
                            }
                        },
                        label = "name",
                    ) { shownName ->
                        Text(
                            text = shownName ?: stringResource(Res.string.profile_default_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    AnimatedContent(
                        targetState = avatarId,
                        transitionSpec = {
                            (fadeIn(tween(220, delayMillis = 60)) +
                                slideInVertically(tween(260, delayMillis = 60)) {
                                    it / 2
                                }) togetherWith
                                (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 2 })
                        },
                        label = "avatarName",
                    ) { id ->
                        Text(
                            text =
                                stringResource(
                                    (AvatarRepository.getAvatarById(id)
                                            ?: AvatarRepository.getDefaultAvatar())
                                        .name
                                ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        onEditName()
                    },
                    modifier = Modifier.size(ButtonSmall),
                    colors =
                        IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(Res.string.cd_change_name),
                        modifier = Modifier.size(MaterialTheme.icons.mediumSmall),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
            ) {
                FilledTonalButton(
                    onClick = onViewInsights,
                    modifier = Modifier.weight(1f).height(ButtonHeight),
                    shape = RoundedCornerShape(MaterialTheme.corners.extraLarge),
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ShowChart,
                        contentDescription = null,
                        modifier = Modifier.size(MaterialTheme.icons.mediumSmall),
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.s))
                    Text(
                        text = stringResource(Res.string.profile_insights),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                FilledTonalButton(
                    onClick = {},
                    modifier = Modifier.weight(1f).height(ButtonHeight),
                    shape = RoundedCornerShape(MaterialTheme.corners.extraLarge),
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        modifier = Modifier.size(MaterialTheme.icons.mediumSmall),
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.s))
                    Text(
                        text =
                            if (streakCount > 0) {
                                pluralStringResource(
                                    Res.plurals.profile_streak_days,
                                    streakCount,
                                    streakCount,
                                )
                            } else {
                                stringResource(Res.string.profile_no_streak)
                            },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun AvatarImage(
    avatarId: Int?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    imageSize: Dp = size,
    imageOffsetY: Dp = 0.dp,
    contentDescription: String? = null,
) {
    val avatar = AvatarRepository.getAvatarById(avatarId) ?: AvatarRepository.getDefaultAvatar()
    Box(modifier = modifier.size(size).clip(CircleShape), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(avatar.drawable),
            contentDescription = contentDescription ?: stringResource(avatar.name),
            modifier = Modifier.requiredSize(imageSize).offset(y = imageOffsetY),
        )
    }
}

@Composable
fun AvatarPortrait(
    avatarId: Int?,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val avatar = AvatarRepository.getAvatarById(avatarId) ?: AvatarRepository.getDefaultAvatar()
    Image(
        painter = painterResource(avatar.drawable),
        contentDescription = contentDescription ?: stringResource(avatar.name),
        modifier = modifier.size(size),
    )
}

internal val AvatarOptionSize = 112.dp

private const val SelectedSpin = 40f
private const val LabelWeightRest = 400
private const val LabelWeightSelected = 600

private val SelectedShapes by lazy {
    listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie7Sided,
        MaterialShapes.Cookie12Sided,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.SoftBurst,
        MaterialShapes.Sunny,
    )
}

@Composable
fun AvatarOption(avatar: Avatar, isSelected: Boolean, onSelect: () -> Unit) {
    val lastShape = remember { intArrayOf(Random.nextInt(SelectedShapes.size)) }
    val shapeIndex =
        remember(isSelected) {
            if (isSelected) {
                val next = Random.nextInt(SelectedShapes.size - 1)
                (if (next >= lastShape[0]) next + 1 else next).also { lastShape[0] = it }
            } else {
                lastShape[0]
            }
        }
    val morph = remember(shapeIndex) { Morph(MaterialShapes.Circle, SelectedShapes[shapeIndex]) }

    val progress by
        animateFloatAsState(
            targetValue = if (isSelected) 1f else 0f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "avatarShapeMorph",
        )
    val rotation by
        animateFloatAsState(
            targetValue = if (isSelected) SelectedSpin else 0f,
            animationSpec =
                spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
            label = "avatarShapeSpin",
        )
    val backdrop by
        animateColorAsState(
            targetValue =
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
            label = "avatarShapeColor",
        )
    val labelColor by
        animateColorAsState(
            targetValue =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            label = "avatarLabelColor",
        )
    val shape = RotatingMorphShape(morph, progress, rotation)

    Column(
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        Box(
            modifier =
                Modifier.size(AvatarOptionSize)
                    .clip(shape)
                    .background(backdrop)
                    .clickable(onClick = onSelect),
            contentAlignment = Alignment.Center,
        ) {
            AvatarImage(
                avatarId = avatar.id,
                size = AvatarOptionSize,
                imageSize = 134.dp,
                imageOffsetY = 6.dp,
            )
        }

        val labelWeight =
            (LabelWeightRest + (LabelWeightSelected - LabelWeightRest) * progress)
                .roundToInt()
                .let { (it + 5) / 10 * 10 }

        Text(
            text = stringResource(avatar.name),
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            fontWeight = FontWeight(labelWeight),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.basicMarquee(animationMode = MarqueeAnimationMode.Immediately),
        )
    }
}

private class RotatingMorphShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotation: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radians = rotation * PI / 180.0
        val c = cos(radians).toFloat()
        val s = sin(radians).toFloat()
        fun x(px: Float, py: Float) = ((px - 0.5f) * c - (py - 0.5f) * s + 0.5f) * size.width
        fun y(px: Float, py: Float) = ((px - 0.5f) * s + (py - 0.5f) * c + 0.5f) * size.height

        val path = Path()
        morph.asCubics(progress).forEachIndexed { i, cubic ->
            if (i == 0)
                path.moveTo(x(cubic.anchor0X, cubic.anchor0Y), y(cubic.anchor0X, cubic.anchor0Y))
            path.cubicTo(
                x(cubic.control0X, cubic.control0Y),
                y(cubic.control0X, cubic.control0Y),
                x(cubic.control1X, cubic.control1Y),
                y(cubic.control1X, cubic.control1Y),
                x(cubic.anchor1X, cubic.anchor1Y),
                y(cubic.anchor1X, cubic.anchor1Y),
            )
        }
        path.close()
        return Outline.Generic(path)
    }
}

@Composable
fun AvatarSection(
    selectedAvatarId: Int,
    onAvatarSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories = remember { AvatarCategory.entries }
    val scope = rememberCoroutineScope()
    val initialPage =
        remember(selectedAvatarId) {
            val category =
                AvatarRepository.getAvatarById(selectedAvatarId)?.category ?: categories.first()
            categories.indexOf(category)
        }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { categories.size })
    val maxRows = remember {
        categories.maxOf { (AvatarRepository.getAvatarsByCategory(it).size + 2) / 3 }
    }
    val labelHeight =
        with(LocalDensity.current) { MaterialTheme.typography.labelMedium.lineHeight.toDp() }
    val rowHeight = AvatarOptionSize + MaterialTheme.spacing.s + labelHeight

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
    ) {
        MaterialTheme(motionScheme = MotionScheme.standard()) {
            SecondaryScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 24.dp,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                },
            ) {
                categories.forEachIndexed { index, category ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        modifier =
                            Modifier.clip(
                                RoundedCornerShape(
                                    topStart = MaterialTheme.corners.medium,
                                    topEnd = MaterialTheme.corners.medium,
                                )
                            ),
                        text = {
                            Text(
                                text = stringResource(category.displayName),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            userScrollEnabled = false,
            verticalAlignment = Alignment.Top,
        ) { pageIndex ->
            val category = categories[pageIndex]
            val categoryAvatars =
                remember(category) { AvatarRepository.getAvatarsByCategory(category) }

            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = MaterialTheme.spacing.s),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.l),
            ) {
                val rows = categoryAvatars.chunked(3)
                rows.forEach { rowAvatars ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(rowHeight),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        rowAvatars.forEach { avatar ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                AvatarOption(
                                    avatar = avatar,
                                    isSelected = selectedAvatarId == avatar.id,
                                    onSelect = { onAvatarSelected(avatar.id) },
                                )
                            }
                        }
                        repeat(3 - rowAvatars.size) { Box(modifier = Modifier.weight(1f)) }
                    }
                }
                repeat(maxRows - rows.size) { Spacer(modifier = Modifier.height(rowHeight)) }
            }
        }
    }
}

@Composable
fun AvatarPickerSheet(
    selectedAvatarId: Int,
    onAvatarSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var shownAvatarId by remember { mutableIntStateOf(selectedAvatarId) }

    NudgeBottomSheet(onDismissRequest = onDismiss, padding = 0.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
        ) {
            SheetTitle(
                text = stringResource(Res.string.avatar_sheet_title),
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            AvatarSection(
                selectedAvatarId = shownAvatarId,
                onAvatarSelected = { avatarId ->
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    shownAvatarId = avatarId
                    onAvatarSelected(avatarId)
                },
            )
        }
    }
}

private const val MAX_NAME_LENGTH = 20
private val NameAllowed = Regex("^[a-zA-Z0-9\\s._-]+$")

@Composable
fun EditNameSheet(currentName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(text = currentName, selection = TextRange(currentName.length))
        )
    }
    val focusRequester = remember { FocusRequester() }
    val currentText = textFieldValue.text
    val error =
        when {
            currentText.isBlank() -> stringResource(Res.string.display_name_is_required)
            currentText.trim().length < 2 -> stringResource(Res.string.at_least_2_characters_please)
            !currentText.matches(NameAllowed) ->
                stringResource(Res.string.letters_numbers_and_basic_symbols_only)
            else -> null
        }
    val canSave = error == null && currentText.trim() != currentName.trim()
    val save = { onSave(currentText.trim()) }

    NudgeBottomSheet(
        onDismissRequest = onDismiss,
        padding = 0.dp,
        focusRequester = focusRequester,
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .imePadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SheetTitle(stringResource(Res.string.name_sheet_title))

            TextField(
                value = textFieldValue,
                onValueChange = { if (it.text.length <= MAX_NAME_LENGTH) textFieldValue = it },
                label = { Text(stringResource(Res.string.name_sheet_label)) },
                supportingText = {
                    val showError = error != null && currentText != currentName
                    Text(
                        text =
                            if (showError) error.orEmpty()
                            else "${currentText.length} / $MAX_NAME_LENGTH",
                        color =
                            if (showError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                shape = RoundedCornerShape(MaterialTheme.corners.medium),
                colors = sheetTextFieldColors(),
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions = KeyboardActions(onDone = { if (canSave) save() }),
            )

            SheetActions(
                canSave = canSave,
                onCancel = onDismiss,
                onSave = save,
                saveLabel = stringResource(Res.string.save),
                cancelLabel = stringResource(Res.string.cancel),
            )
        }
    }
}
