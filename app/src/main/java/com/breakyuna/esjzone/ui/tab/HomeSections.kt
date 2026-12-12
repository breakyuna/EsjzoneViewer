package com.breakyuna.esjzone.ui.tab

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalDensity
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.designsystem.rememberTouchExplorationEnabled
import kotlinx.coroutines.launch
import com.breakyuna.esjzone.ui.designsystem.appViewportSize
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.IconButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.pager.PageSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import com.breakyuna.esjzone.ui.designsystem.contentArrival
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.novellibrary.data.WeeklyPopularNovel
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.ui.component.AppNovelCover
import com.breakyuna.esjzone.ui.component.AppSectionTitle
import com.breakyuna.esjzone.ui.designsystem.AppCoverBackdrop
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.appSemanticColors
import com.breakyuna.esjzone.ui.discovery.DiscoveryEmptyState
import com.breakyuna.esjzone.ui.navigation.ContainerTransformTarget
import com.breakyuna.esjzone.ui.navigation.HomeCarouselElement
import com.breakyuna.esjzone.ui.navigation.homeCarouselSharedElement
import com.breakyuna.esjzone.ui.navigation.homeCarouselForeground
import com.breakyuna.esjzone.ui.navigation.containerTransformContent
import com.breakyuna.esjzone.ui.navigation.containerTransformSource
import com.breakyuna.esjzone.ui.navigation.rememberNovelCoverSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

internal val HOME_WEEKLY_POPULAR_CARD_HEIGHT = 248.dp
internal val HOME_WEEKLY_POPULAR_INDICATOR_SIZE = 4.dp
private const val HOME_WEEKLY_POPULAR_AUTO_PLAY_MS = 6_000L
private const val HOME_WEEKLY_POPULAR_ANIMATION_MS = AppMotion.carousel
private const val HOME_COLLECTION_MAX_ITEMS = 16

internal fun prepareHomeSectionRows(
    novels: List<CoveredNovel>,
    adult: Boolean,
    columns: Int = HOME_GRID_COLUMNS
): List<List<CoveredNovel>> = novels
    .asSequence()
    .filter { adult || !it.isAdult }
    .distinctBy { it.url.trim().ifBlank { it.name.trim() } }
    .take(HOME_COLLECTION_MAX_ITEMS)
    .chunked(columns)
    .toList()

internal fun LazyListScope.weeklyPopularCarousel(
    novels: List<WeeklyPopularNovel>,
    onNovelClick: (CoveredNovel, Int) -> Unit,
    enrichmentEnabled: Boolean = false,
    onVisible: suspend (List<WeeklyPopularNovel>) -> Unit = {}
) {
    val visible = novels.take(10)
    if (visible.isEmpty()) return

    item(key = "home-weekly-popular", contentType = "home-weekly-popular") {
        val pageCount = Int.MAX_VALUE
        val initialPage = Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2 % visible.size)
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { pageCount }
        )
        val wide = appUsesWideLayout()
        val scope = rememberCoroutineScope()
        val cardWidth = ((minOf(appViewportSize().width, 1280f) - 40f) / 2).dp
        val lifecycleOwner = LocalLifecycleOwner.current
        var enriching by remember { mutableStateOf(false) }
        LaunchedEffect(enrichmentEnabled, pagerState.settledPage, visible.map { it.url }) {
            if (enrichmentEnabled) {
                lifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                    enriching = true
                    try {
                        onVisible(listOf(visible[pagerState.settledPage % visible.size],
                            visible[(pagerState.settledPage + 1) % visible.size]).distinctBy { it.url })
                    } finally { enriching = false }
                }
            }
        }

        val cardInteractions = remember(visible.size) { List(visible.size) { MutableInteractionSource() } }
        val presses = cardInteractions.map { it.collectIsPressedAsState() }
        val reducedMotion = LocalReduceMotion.current
        val touchExploration = rememberTouchExplorationEnabled()
        LaunchedEffect(pagerState, visible.size, lifecycleOwner, reducedMotion, touchExploration) {
            if (visible.size == 1 || reducedMotion || touchExploration) return@LaunchedEffect
            lifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                // Navigation can cancel an auto-play animation between pages. The
                // saveable pager state retains that offset, so settle it on return.
                if (pagerState.currentPageOffsetFraction != 0f) {
                    pagerState.scrollToPage(pagerState.currentPage)
                }
                while (true) {
                    val manualScrollStarted = withTimeoutOrNull(HOME_WEEKLY_POPULAR_AUTO_PLAY_MS) {
                        snapshotFlow { pagerState.isScrollInProgress }
                            .filter { it }
                            .first()
                    } != null
                    if (manualScrollStarted) {
                        if (pagerState.isScrollInProgress) {
                            snapshotFlow { pagerState.isScrollInProgress }
                                .filter { !it }
                                .first()
                        }
                        continue
                    }
                    if (enriching || presses.any { it.value }) continue
                    try {
                        pagerState.animateScrollToPage(
                            page = pagerState.currentPage + 1,
                            animationSpec = tween(HOME_WEEKLY_POPULAR_ANIMATION_MS, easing = AppMotion.standardEasing)
                        )
                    } catch (_: CancellationException) {
                        currentCoroutineContext().ensureActive()
                    }
                }
            }
        }
        val cardHeight = HOME_WEEKLY_POPULAR_CARD_HEIGHT * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
        Column(modifier = Modifier.contentArrival(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            HorizontalPager(
                state = pagerState,
                pageSize = if (wide) PageSize.Fixed(cardWidth) else PageSize.Fill,
                pageSpacing = AppSpacing.sm,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val novel = visible[page % visible.size]
                val target = ContainerTransformTarget.homeCarousel(
                    EsjzoneUrls.canonicalPageKey(novel.url).ifBlank { novel.name.trim() },
                    page
                )
                val interaction = if (visible.size == 1) {
                    remember(page) { MutableInteractionSource() }
                } else {
                    cardInteractions[page % visible.size]
                }
                WeeklyPopularCard(
                    novel = novel,
                    target = target,
                    cardHeight = cardHeight,
                    interactionSource = interaction,
                    modifier = Modifier.graphicsLayer {
                        if (!reducedMotion && !wide) {
                            val distance = kotlin.math.abs(
                                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).coerceIn(0f, 1f)
                            scaleY = 1f - .08f * distance
                            alpha = 1f - .32f * distance
                        }
                    }.containerTransformSource(target),
                    onClick = { onNovelClick(novel, page) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (wide) {
                    IconButton(onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.home_carousel_previous))
                    }
                }
                val colors = MaterialTheme.colorScheme
                Canvas(Modifier.width(132.dp).height(HOME_WEEKLY_POPULAR_INDICATOR_SIZE)) {
                    val position = (pagerState.currentPage % visible.size) + pagerState.currentPageOffsetFraction
                    val slot = size.width / visible.size
                    val gap = minOf(4.dp.toPx(), slot * .3f)
                    visible.indices.forEach { index ->
                        val distance = kotlin.math.abs(position - index)
                        val wrapped = minOf(distance, kotlin.math.abs(distance - visible.size))
                        val strength = if (visible.size == 1) 1f else (1f - wrapped).coerceIn(0f, 1f)
                        drawRoundRect(
                            color = androidx.compose.ui.graphics.lerp(colors.outlineVariant, colors.primary, strength),
                            topLeft = Offset(slot * index + gap / 2f, 0f),
                            size = Size(slot - gap, size.height),
                            cornerRadius = CornerRadius(size.height / 2f)
                        )
                    }
                }
                if (wide) {
                    IconButton(onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.home_carousel_next))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyPopularCard(
    novel: WeeklyPopularNovel,
    target: ContainerTransformTarget,
    cardHeight: Dp,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val coverSource = rememberNovelCoverSource(
        novel.url, novel.coverUrl, novel.coverState, enableSharedElement = false
    )
    val heat = appSemanticColors()
    Card(
        onClick = { coverSource.open(onClick) },
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth().height(cardHeight),
        shape = AppShapes.prominent,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        AppCoverBackdrop(
            coverUrl = novel.coverUrl,
            coverState = novel.coverState,
            initialImage = coverSource.initialImage,
            backgroundModifier = Modifier.homeCarouselSharedElement(target, HomeCarouselElement.BACKDROP),
            modifier = Modifier.fillMaxWidth().height(cardHeight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(cardHeight)
                    .homeCarouselForeground(target).containerTransformContent()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text(
                        stringResource(R.string.home_weekly_popular_badge, novel.rank),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = heat.onHeat,
                        modifier = Modifier.background(heat.heat, RoundedCornerShape(5.dp))
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs)
                    )
                    Text(
                        novel.name, modifier = Modifier.homeCarouselSharedElement(target, HomeCarouselElement.TITLE),
                        style = MaterialTheme.typography.headlineSmall, color = Color.White,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        listOfNotNull(novel.author, novel.type).filter { it.isNotBlank() }.joinToString("  ·  "),
                        modifier = Modifier.homeCarouselSharedElement(target, HomeCarouselElement.AUTHOR),
                        style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = .9f),
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        novel.descriptionPreview.ifBlank { stringResource(R.string.home_weekly_popular_no_description) },
                        style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .88f),
                        maxLines = 3, overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        Icon(Icons.Filled.Whatshot, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(
                            stringResource(R.string.home_weekly_popular_heat, formatWeeklyHeat(novel.weeklyViews)),
                            style = MaterialTheme.typography.labelMedium, color = Color.White,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                AppNovelCover(
                    coverUrl = novel.coverUrl, onImageLoaded = coverSource.onImageLoaded,
                    initialImage = coverSource.initialImage, coverState = novel.coverState,
                    title = novel.name, isAdult = novel.isAdult,
                    modifier = Modifier.fillMaxWidth(.41f).widthIn(max = 144.dp)
                        .aspectRatio(.7f).homeCarouselSharedElement(target, HomeCarouselElement.COVER)
                )
            }
        }
    }
}

private fun formatWeeklyHeat(value: Int): String = when {
    value >= 10_000 -> "%.1f万".format(value / 10_000f)
    else -> value.toString()
}

internal fun homeGridRowKey(title: String, row: List<CoveredNovel>): String =
    "home-grid-$title-row:${novelKey(row.first())}"

internal fun LazyListScope.homeCollection(
    title: String,
    rows: List<List<CoveredNovel>>,
    showDivider: Boolean,
    onMore: (() -> Unit)?,
    onNovelClick: (CoveredNovel) -> Unit,
    browseMoreLabel: String,
    emptyTitle: String,
    emptyMessage: String
) {
    item(key = "home-section-$title", contentType = "home-section") {
        AppSectionTitle(
            title = title,
            actionLabel = browseMoreLabel.takeIf { onMore != null },
            onAction = onMore,
            modifier = Modifier.padding(top = if (showDivider) AppSpacing.md else AppSpacing.zero)
        )
    }
    if (rows.isEmpty()) {
        item(key = "home-empty-$title", contentType = "empty") {
            DiscoveryEmptyState(
                title = emptyTitle,
                message = emptyMessage
            )
        }
    } else {
        items(
            count = rows.size,
            key = { rowIndex -> homeGridRowKey(title, rows[rowIndex]) },
            contentType = { rowIndex -> if (rows[rowIndex].size == 1) "home-grid-single" else "home-grid-row" }
        ) { rowIndex ->
            val row = rows[rowIndex]
            val rowModifier = Modifier.contentArrival()
                .padding(bottom = if (rowIndex < rows.size - 1) AppSpacing.lg else AppSpacing.zero)
                .then(
                    if (row.size > 1) Modifier.semantics { contentDescription = "$title row $rowIndex" }
                    else Modifier
                )
            NovelGridRow(
                row = row,
                showLatestTitle = false,
                onNovelClick = onNovelClick,
                modifier = rowModifier
            )
        }
    }
}
