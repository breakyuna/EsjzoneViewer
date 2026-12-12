package com.breakyuna.esjzone.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.designsystem.bookSpine
import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import com.breakyuna.esjzone.ui.navigation.rememberNovelCoverSource
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.novellibrary.novel.CoverSource
import com.breakyuna.esjzone.novellibrary.novel.CoverState
import com.breakyuna.esjzone.ui.designsystem.AppContentType
import com.breakyuna.esjzone.ui.designsystem.AppCoverImage
import com.breakyuna.esjzone.ui.designsystem.AppLoadedImage
import com.breakyuna.esjzone.ui.designsystem.AppLayout
import com.breakyuna.esjzone.ui.designsystem.AppElevation
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.appAdultColors
import com.breakyuna.esjzone.ui.navigation.LocalContainerTransformScope

/** A compact semantic tag used for genres, content warnings, and filters. */
@Composable
fun AppTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier
                    .semantics { role = Role.Button }
                    .clickable(onClick = onClick)
            } else Modifier
        ),
        shape = AppShapes.pill,
        color = containerColor,
        border = border
    ) {
        Text(
            text = text,
            style = AppTypography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs)
        )
    }
}

/**
 * Cover image facade. URL normalization stays in the component boundary while
 * the actual loader and state handling remain inside [AppCoverImage].
 */
@Composable
fun AppNovelCover(
    coverUrl: String,
    title: String,
    modifier: Modifier,
    isAdult: Boolean = false,
    coverState: CoverState? = null,
    onImageLoaded: ((AppLoadedImage) -> Unit)? = null,
    elevated: Boolean = true,
    initialImage: AppLoadedImage? = null
) {
    val sharedTransition = LocalContainerTransformScope.current
    // A returned detail image must remain stable through both navigation and shared motion.
    val replacementEnabled = if (initialImage != null && sharedTransition != null) {
        val transition = LocalNavAnimatedContentScope.current.transition
        transition.currentState == EnterExitState.Visible &&
            transition.targetState == EnterExitState.Visible &&
            transition.pendingTargetState == null &&
            !transition.isRunning && !sharedTransition.isTransitionActive
    } else true
    Box(
        modifier = modifier
            .then(
                if (elevated) Modifier.shadow(
                    elevation = AppElevation.cover,
                    shape = AppShapes.cover,
                    ambientColor = Color.Black.copy(alpha = 0.10f),
                    spotColor = Color.Black.copy(alpha = 0.22f)
                ) else Modifier
            )
            .clip(AppShapes.cover)
            .border(AppLayout.hairline, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), AppShapes.cover)
            .bookSpine()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        val cover = CoverSource.fromUrl(coverUrl, coverState ?: CoverState.Missing)
        AppCoverImage(
            model = cover.url,
            initialImage = initialImage,
            onImageLoaded = onImageLoaded,
            replacementEnabled = replacementEnabled,
            sourceState = coverState ?: cover.state,
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (isAdult) {
            val adultColors = appAdultColors()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(AppSpacing.xs)
                    .clip(RoundedCornerShape(4.dp))
                    .background(adultColors.container)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.adult_badge),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = adultColors.content
                )
            }
        }
    }
}

/** A metric with an icon and a visible value; callers may provide an accessible label. */
@Composable
fun AppMetric(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    contentDescription: String? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(16.dp), tint = tint)
        Text(value, style = AppTypography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Borderless portrait tile used by the home discovery rails.
 *
 * This intentionally stays separate from list/detail previews: home content is a visual
 * cover shelf with a short title, not a compressed metadata card.
 */
@Composable
fun AppHomeNovelTile(
    novel: CoveredNovel,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val coverSource = rememberNovelCoverSource(novel.url, novel.coverUrl, novel.coverState)
    val open = onClick?.let { action -> { coverSource.open(action) } }
    Column(
        modifier = modifier
            .widthIn(min = AppLayout.homeTileWidth, max = AppLayout.homeTileWidth)
            .then(novelClickModifier(open)),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        AppNovelCover(
            coverUrl = novel.coverUrl,
            onImageLoaded = coverSource.onImageLoaded,
            initialImage = coverSource.initialImage,
            coverState = novel.coverState,
            title = novel.name,
            modifier = Modifier.then(coverSource.modifier)
                .fillMaxWidth()
                .height(AppLayout.homeTileCoverHeight),
            isAdult = novel.isAdult
        )
        Text(
            text = novel.name,
            style = AppTypography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Borderless featured composition for a horizontal discovery rail. */
@Composable
fun AppFeaturedNovelCard(
    novel: CoveredNovel,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val coverSource = rememberNovelCoverSource(novel.url, novel.coverUrl, novel.coverState)
    val open = onClick?.let { action -> { coverSource.open(action) } }
    Column(
        modifier = modifier
            .widthIn(min = AppLayout.featureCoverWidth + 160.dp, max = 320.dp)
            .then(novelClickModifier(open))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            AppNovelCover(
                coverUrl = novel.coverUrl,
                onImageLoaded = coverSource.onImageLoaded,
                initialImage = coverSource.initialImage,
                coverState = novel.coverState,
                title = novel.name,
                modifier = Modifier.then(coverSource.modifier).size(AppLayout.featureCoverWidth, AppLayout.featureCoverHeight),
                isAdult = novel.isAdult
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(AppLayout.featureCoverHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = novel.name,
                    style = AppTypography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                novel.author?.trim()?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = AppTypography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppMetric(Icons.Filled.RemoveRedEye, formatNovelCount(novel.views), tint = MaterialTheme.colorScheme.primary)
            AppMetric(Icons.Filled.ThumbUp, formatNovelCount(novel.likes), tint = MaterialTheme.colorScheme.tertiary)
        }
    }
}

/** Standard list card for search, category, and history-like destinations. */
@Composable
fun AppNovelListItem(
    novel: CoveredNovel,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
    summary: String? = null
) {
    val coverSource = rememberNovelCoverSource(novel.url, novel.coverUrl, novel.coverState)
    val open = onClick?.let { action -> { coverSource.open(action) } }
    val coverWidth = if (compact) AppLayout.listCoverWidth - 4.dp else AppLayout.listCoverWidth + 8.dp
    val coverHeight = if (compact) AppLayout.listCoverHeight - 4.dp else AppLayout.listCoverHeight + 12.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .novelSurfaceClick(AppShapes.standard, MaterialTheme.colorScheme.surface, open)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) AppSpacing.sm else AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            AppNovelCover(
                coverUrl = novel.coverUrl,
                onImageLoaded = coverSource.onImageLoaded,
                initialImage = coverSource.initialImage,
                coverState = novel.coverState,
                title = novel.name,
                modifier = Modifier.then(coverSource.modifier).size(coverWidth, coverHeight),
                isAdult = novel.isAdult
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = coverHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = novel.name,
                    style = if (compact) AppTypography.titleSmall else AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (compact) 3 else if (summary.isNullOrBlank()) 4 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!summary.isNullOrBlank()) {
                    Text(
                        text = summary,
                        style = AppTypography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = AppSpacing.xs)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppMetric(Icons.Filled.RemoveRedEye, formatNovelCount(novel.views), tint = MaterialTheme.colorScheme.primary)
                    AppMetric(Icons.Filled.ThumbUp, formatNovelCount(novel.likes), tint = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}

/** Shared discovery card for a home rail or a search result. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNovelPreviewCard(
    novel: CoveredNovel,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showLatestChapter: Boolean = compact,
    onClick: (() -> Unit)? = null
) {
    val coverSource = rememberNovelCoverSource(novel.url, novel.coverUrl, novel.coverState)
    val open = onClick?.let { action -> { coverSource.open(action) } }
    val coverWidth = if (compact) 76.dp else 96.dp
    val coverHeight = if (compact) 108.dp else 136.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .novelSurfaceClick(AppShapes.standard, MaterialTheme.colorScheme.surface, open)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) AppSpacing.sm else AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            AppNovelCover(
                coverUrl = novel.coverUrl,
                onImageLoaded = coverSource.onImageLoaded,
                initialImage = coverSource.initialImage,
                coverState = novel.coverState,
                title = novel.name,
                modifier = Modifier.then(coverSource.modifier).size(coverWidth, coverHeight),
                isAdult = novel.isAdult
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = coverHeight),
                verticalArrangement = Arrangement.spacedBy(if (compact) AppSpacing.xs else AppSpacing.sm)
            ) {
                Text(
                    text = novel.name,
                    style = if (compact) AppTypography.titleSmall else AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (compact) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )
                novel.author?.trim()?.takeIf(String::isNotBlank)?.let {
                    Text(it, style = AppTypography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                }
                if (showLatestChapter) {
                    novel.latestTitle?.trim()?.takeIf(String::isNotBlank)?.let {
                        Text(it, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
                Spacer(Modifier.weight(1f, fill = true))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                ) {
                    novel.views.takeIf { it > 0 }?.let {
                        AppMetric(Icons.Filled.RemoveRedEye, formatNovelCount(it), tint = MaterialTheme.colorScheme.primary)
                    }
                    novel.likes.takeIf { it > 0 }?.let {
                        AppMetric(Icons.Filled.ThumbUp, formatNovelCount(it), tint = MaterialTheme.colorScheme.tertiary)
                    }
                    novel.words?.takeIf { it > 0 }?.let {
                        AppMetric(Icons.Filled.Description, formatNovelCount(it))
                    }
                    novel.articleCount?.takeIf { it > 0 }?.let {
                        AppMetric(Icons.Filled.MenuBook, formatNovelCount(it))
                    }
                    novel.discussionCount?.takeIf { it > 0 }?.let {
                        AppMetric(Icons.Filled.ChatBubbleOutline, formatNovelCount(it))
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.novelSurfaceClick(
    shape: Shape,
    color: Color,
    onClick: (() -> Unit)?
): Modifier {
    if (onClick == null) return clip(shape).background(color)
    if (LocalReduceMotion.current) return clip(shape).background(color).clickable(role = Role.Button, onClick = onClick)
    val source = remember { MutableInteractionSource() }
    val pressed = source.collectIsPressedAsState()
    val scale = animateFloatAsState(
        if (pressed.value) .965f else 1f,
        animationSpec = if (pressed.value) AppMotion.spatialFast() else AppMotion.spatialDefault(),
        label = "NovelPress"
    )
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }.clip(shape).background(color)
        .clickable(interactionSource = source, indication = ripple(), role = Role.Button, onClick = onClick)
}

@Composable
internal fun novelClickModifier(onClick: (() -> Unit)?): Modifier {
    if (onClick == null) return Modifier
    if (LocalReduceMotion.current) return Modifier.clickable(role = Role.Button, onClick = onClick)
    val source = remember { MutableInteractionSource() }
    val pressed = source.collectIsPressedAsState()
    val scale = animateFloatAsState(
        if (pressed.value) .965f else 1f,
        animationSpec = if (pressed.value) AppMotion.spatialFast() else AppMotion.spatialDefault(),
        label = "NovelPress"
    )
    return Modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }.clickable(interactionSource = source, indication = ripple(), role = Role.Button, onClick = onClick)
}

/** Stable key for `LazyColumn`/`LazyVerticalGrid` items. */
fun appNovelKey(novel: CoveredNovel): String =
    novel.url.trim().ifBlank { error("Novel URL must not be blank when used as a list key") }

/** Content type for lazy item reuse; pair with [appNovelKey]. */
fun appNovelContentType(compact: Boolean): String =
    if (compact) AppContentType.novelCompact else AppContentType.novel

private fun formatNovelCount(count: Int): String = when {
    count >= 1_000_000 -> "%.1fM".format(count / 1_000_000.0)
    count >= 1_000 -> "%.1fK".format(count / 1_000.0)
    else -> count.toString()
}
