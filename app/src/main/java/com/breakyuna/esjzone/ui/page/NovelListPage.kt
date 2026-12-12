@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.page

import com.breakyuna.esjzone.ui.designsystem.appItemMotion
import com.breakyuna.esjzone.ui.component.novelClickModifier
import com.breakyuna.esjzone.ui.navigation.rememberNovelCoverSource
import com.breakyuna.esjzone.ui.designsystem.AppPagedContent
import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import com.breakyuna.esjzone.ui.designsystem.PreserveAdaptiveListAnchor
import com.breakyuna.esjzone.ui.designsystem.adaptiveItems
import com.breakyuna.esjzone.ui.designsystem.wideContentWidth
import com.breakyuna.esjzone.ui.designsystem.wideListColumns
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import androidx.compose.ui.platform.LocalConfiguration
import com.breakyuna.esjzone.ui.designsystem.AppRefreshBox
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import com.breakyuna.esjzone.ui.designsystem.contentArrival
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.network.PageableRequester
import com.breakyuna.esjzone.network.features.novels
import com.breakyuna.esjzone.network.loadFailureKind
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.ui.discovery.DiscoveryErrorState
import com.breakyuna.esjzone.ui.discovery.DiscoveryFilterMenu
import com.breakyuna.esjzone.ui.discovery.DiscoveryFilterOption
import com.breakyuna.esjzone.ui.discovery.DiscoveryNovelCard
import com.breakyuna.esjzone.ui.discovery.DiscoveryOfflineBanner
import com.breakyuna.esjzone.ui.discovery.DiscoveryScaffold
import com.breakyuna.esjzone.ui.discovery.DiscoveryLoadingState
import com.breakyuna.esjzone.ui.discovery.discoveryLoadingFooter
import com.breakyuna.esjzone.ui.component.AppNovelCover
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.LegacyRoute
import com.breakyuna.esjzone.ui.navigation.token
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import com.breakyuna.esjzone.network.cancellablePageRequest
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

private fun typeResource(type: Int): Int = when (type) {
    1 -> R.string.novel_list_japanese
    2 -> R.string.novel_list_original
    3 -> R.string.novel_list_korean
    else -> R.string.novel_list_all
}

private fun sortResource(type: Int): Int = when (type) {
    2 -> R.string.novel_filter_recentlyupload
    3 -> R.string.novel_filter_highestrating
    4 -> R.string.novel_filter_mostviews
    5 -> R.string.novel_filter_mostchapters
    6 -> R.string.novel_filter_mostcomments
    7 -> R.string.novel_filter_mostfavorites
    8 -> R.string.novel_filter_mostwords
    else -> R.string.novel_filter_recentlyupdate
}

class NovelListPage(
    private val initializedNovelType: Int,
    private val initializedSortType: Int,
    private val initializedAdultOnly: Boolean
) : AppDestination {
    override val navKey = AppNavKey.Legacy(LegacyRoute.NovelList(initializedNovelType, initializedSortType, initializedAdultOnly))

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val settings = PresentationAccess.settings
        val rememberedGridView by settings.novelListGridViewFlow.collectAsStateWithLifecycle()
        val rememberedAdultOnly by settings.novelListAdultOnlyFlow.collectAsStateWithLifecycle()
        val model = rememberAppViewModel {
            NovelListPageModel(authorization, initializedNovelType, initializedSortType)
        }
        val novelType = rememberSaveable { mutableIntStateOf(model.novelType) }
        val sortType = rememberSaveable { mutableIntStateOf(model.sortType) }
        var adultOnly by rememberSaveable {
            mutableStateOf(initializedAdultOnly || rememberedAdultOnly)
        }
        var gridView by rememberSaveable { mutableStateOf(rememberedGridView) }
        var gridViewChangedHere by rememberSaveable { mutableStateOf(false) }
        var adultOnlyChangedHere by rememberSaveable { mutableStateOf(initializedAdultOnly) }
        val state by model.state.collectAsStateWithLifecycle()
        val adult by PresentationAccess.settings.adult
        val listState = rememberLazyListState()
        val gridListState = rememberLazyListState()
        val scrollFilters = listOf(novelType.intValue, sortType.intValue, adult, adultOnly)
        var previousScrollFilters by remember { mutableStateOf(scrollFilters) }
        if (previousScrollFilters != scrollFilters) {
            // Reset before either layout measures a different result set. Initial
            // composition keeps its saved scroll position when returning to the page.
            listState.requestScrollToItem(0)
            gridListState.requestScrollToItem(0)
            SideEffect { previousScrollFilters = scrollFilters }
        }

        DiscoveryScaffold(
            title = stringResource(R.string.novel_list),
            onBack = { navigator.pop() },
            actions = {
                IconButton(onClick = {
                    gridView = !gridView
                    gridViewChangedHere = true
                    settings.setNovelListGridView(gridView)
                }) {
                    AppStateContent(gridView, contentKey = { it }) { grid ->
                        Icon(
                            imageVector = if (grid) Icons.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = "切换小说列表展示方式",
                        )
                    }
                }
            }
        ) { padding ->
            AppRefreshBox(
                isRefreshing = model.isRefreshing,
                onRefresh = model::retry,
                modifier = Modifier.fillMaxSize()
            ) {
            AppStateContent(state) { snapshot ->
                when (snapshot) {
                    NovelListPageModel.State.Loading ->
                        DiscoveryLoadingState(modifier = Modifier.fillMaxSize().padding(padding))
                    is NovelListPageModel.State.Error -> {
                        val contentModifier = Modifier.fillMaxSize().padding(padding)
                        if (snapshot.failure == LoadFailureKind.NETWORK) {
                            DiscoveryOfflineBanner(modifier = contentModifier.padding(16.dp))
                        } else {
                            DiscoveryErrorState(
                                message = stringResource(listFailureMessage(snapshot.failure)),
                                onRetry = model::retry,
                                modifier = contentModifier,
                            )
                        }
                    }
                    is NovelListPageModel.State.Result -> {
                        NovelListResult(
                            result = snapshot,
                            listState = listState,
                            gridListState = gridListState,
                            model = model,
                            novelType = novelType,
                            sortType = sortType,
                            adult = adult,
                            adultOnly = adultOnly,
                            onAdultOnlyChange = {
                                adultOnly = it
                                adultOnlyChangedHere = true
                                settings.setNovelListAdultOnly(it)
                            },
                            onFilterChanged = {
                                model.updateFilters(novelType.intValue, sortType.intValue)
                            },
                            gridView = gridView,
                            navigator = navigator,
                            modifier = Modifier.fillMaxSize().padding(padding),
                        )
                    }
                }
            }
            }
        }

        LaunchedEffect(Unit) {
            model.getRequester()
        }
        LaunchedEffect(rememberedGridView) {
            if (!gridViewChangedHere) gridView = rememberedGridView
        }
        LaunchedEffect(rememberedAdultOnly) {
            if (!adultOnlyChangedHere) adultOnly = rememberedAdultOnly
        }
    }
}

@Composable
private fun NovelListResult(
    result: NovelListPageModel.State.Result,
    listState: androidx.compose.foundation.lazy.LazyListState,
    gridListState: androidx.compose.foundation.lazy.LazyListState,
    model: NovelListPageModel,
    novelType: androidx.compose.runtime.MutableIntState,
    sortType: androidx.compose.runtime.MutableIntState,
    adult: Boolean,
    adultOnly: Boolean,
    onAdultOnlyChange: (Boolean) -> Unit,
    onFilterChanged: () -> Unit,
    gridView: Boolean,
    navigator: com.breakyuna.esjzone.ui.navigation.AppNavigator,
    modifier: Modifier
) {
    val scope = rememberCoroutineScope()
    val items = result.items
    val visibleItems by remember(items, adult, adultOnly) {
        derivedStateOf {
            items.asSequence()
                .filter { adult && (!adultOnly || it.isAdult) || !adult && !it.isAdult }
                .distinctBy { it.url.trim().ifBlank { it.name.trim() } }
                .toList()
        }
    }
    val page = result.nextPage
    var loading by remember(result.requester) { mutableStateOf(false) }
    var pageFailure by remember(result.requester) { mutableStateOf<LoadFailureKind?>(null) }
    val maxPage = result.requester.pages()
    val pageErrorMessage = pageFailure?.let { stringResource(listFailureMessage(it)) }

    fun loadMore() {
        if (loading || model.isRefreshing || page > maxPage) return
        if (!result.requester.isCurrent()) {
            model.getRequester()
            return
        }
        val targetPage = page
        loading = true
        pageFailure = null
        scope.launch {
            try {
                val loaded = cancellablePageRequest { result.requester.more(targetPage) }
                if (!result.requester.isCurrent()) {
                    model.getRequester()
                    return@launch
                }
                val existing = items.mapTo(mutableSetOf()) { novelKey(it) }
                loaded.forEach { novel -> if (existing.add(novelKey(novel))) items.add(novel) }
                result.nextPage = targetPage + 1
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (!result.requester.isCurrent()) model.getRequester()
                else pageFailure = error.loadFailureKind()
                com.breakyuna.esjzone.util.AppLogger.e(
                    "NovelListPage",
                    "Failed to load novel page $targetPage",
                    error
                )
            } finally {
                loading = false
            }
        }
    }

    val rowState = listState
    val gridState = gridListState
    var previousGridView by remember { mutableStateOf(gridView) }
    AppPagedContent(if (gridView) 1 else 0) { layoutMode ->
        val displayGrid = layoutMode == 1
        val listState = if (displayGrid) gridState else rowState
        BoxWithConstraints(modifier = modifier.wideContentWidth()) {
            val gridColumns = bookshelfColumnCount(
                availableWidth = maxWidth.value - 32.dp.value,
                gap = AppSpacing.md.value,
                minCellWidth = if (appUsesWideLayout())
                    140f * LocalConfiguration.current.fontScale.coerceAtLeast(1f) else 96f,
            )
            val rowColumns = wideListColumns(maxWidth = 1280f)
            val columns = if (displayGrid) gridColumns else rowColumns
            val rows = remember(visibleItems, columns) { visibleItems.chunked(columns) }
            PreserveAdaptiveListAnchor(
                listState,
                visibleItems,
                columns,
                leadingItemCount = if (model.refreshFailure != null) 1 else 0,
                key = ::novelKey,
            )
            if (displayGrid == gridView && previousGridView != gridView) {
                val sourceState = if (previousGridView) gridState else rowState
                val sourceColumns = if (previousGridView) gridColumns else rowColumns
                listState.requestScrollToItem(novelListAnchorRow(
                    sourceState.firstVisibleItemIndex, sourceColumns, columns,
                    leadingItemCount = if (model.refreshFailure != null) 1 else 0
                ))
                SideEffect { previousGridView = gridView }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    NovelListFilters(
                        novelType = novelType,
                        sortType = sortType,
                        adult = adult,
                        adultOnly = adultOnly,
                        onAdultOnlyChange = onAdultOnlyChange,
                        onFilterChanged = onFilterChanged,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = AppSpacing.xs),
                    )
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding =
                        PaddingValues(
                            start = 16.dp,
                            top = AppSpacing.sm,
                            end = 16.dp,
                            bottom = 12.dp,
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(if (displayGrid) AppSpacing.lg else 10.dp),
                ) {
                    model.refreshFailure?.let { failure ->
                        item(key = "novel-list-refresh-error", contentType = "error") {
                            DiscoveryErrorState(
                                message = stringResource(listFailureMessage(failure)),
                                onRetry = model::retry,
                            )
                        }
                    }
                    if (visibleItems.isEmpty() && page > maxPage && !loading && !model.isRefreshing) {
                        item(key = "novel-list-empty", contentType = "empty") {
                            com.breakyuna.esjzone.ui.discovery.DiscoveryEmptyState(
                                title = stringResource(R.string.search_no_results),
                                message = stringResource(R.string.search_no_results_message),
                            )
                        }
                    } else if (displayGrid) {
                        items(
                            items = rows,
                            key = { row -> "novel-list-grid:${novelKey(row.first())}" },
                            contentType = { "novel-grid-row:$columns" },
                        ) { row ->
                            Row(
                                modifier = appItemMotion().fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            ) {
                                row.forEach { novel ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        NovelListGridCard(
                                            novel = novel,
                                            onClick = {
                                                navigator.pushIfNotCurrent(NovelPage(novel))
                                            },
                                        )
                                    }
                                }
                                repeat(columns - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        adaptiveItems(
                            items = visibleItems,
                            columns = columns,
                            key = { novel -> "novel-list:${novelKey(novel)}" },
                            contentType = { "novel" },
                        ) { novel ->
                            DiscoveryNovelCard(
                                novel = novel,
                                onClick = { navigator.pushIfNotCurrent(NovelPage(novel)) },
                            )
                        }
                    }
                    discoveryLoadingFooter(
                        loading = loading,
                        hasMore = page <= maxPage,
                        onRetry = if (pageFailure != null) ::loadMore else null,
                        errorMessage = pageErrorMessage,
                    )
                }
            }
        }

        LaunchedEffect(
            listState,
            visibleItems.size,
            page,
            pageFailure,
            model.isRefreshing,
            gridView,
        ) {
            if (displayGrid != gridView) return@LaunchedEffect
            snapshotFlow {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val total = listState.layoutInfo.totalItemsCount
                last >= total - 3
            }
                .collect { nearEnd ->
                    if (nearEnd && pageFailure == null) loadMore()
                }
        }
    }
}

@Composable
private fun NovelListFilters(
    novelType: androidx.compose.runtime.MutableIntState,
    sortType: androidx.compose.runtime.MutableIntState,
    adult: Boolean,
    adultOnly: Boolean,
    onAdultOnlyChange: (Boolean) -> Unit,
    onFilterChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeOptions = listOf(0, 2, 1, 3).map {
        DiscoveryFilterOption(it, stringResource(typeResource(it)))
    }
    val sortOptions = (1..8).map {
        DiscoveryFilterOption(it, stringResource(sortResource(it)))
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DiscoveryFilterMenu(
            label = stringResource(R.string.novel_list_type),
            selected = typeOptions.firstOrNull { it.value == novelType.intValue } ?: typeOptions.first(),
            options = typeOptions,
            onSelected = {
                novelType.intValue = it
                onFilterChanged()
            },
            compact = true,
            modifier = Modifier.weight(1f)
        )
        DiscoveryFilterMenu(
            label = stringResource(R.string.novel_list_sort),
            selected = sortOptions.firstOrNull { it.value == sortType.intValue } ?: sortOptions.first(),
            options = sortOptions,
            onSelected = {
                sortType.intValue = it
                onFilterChanged()
            },
            compact = true,
            modifier = Modifier.weight(1.15f)
        )
        if (adult) {
            FilterChip(
                selected = adultOnly,
                onClick = { onAdultOnlyChange(!adultOnly) },
                shape = AppShapes.compact,
                label = {
                    Text(
                        stringResource(R.string.novel_list_adultonly),
                        style = AppTypography.labelMedium,
                        maxLines = 1
                    )
                },
                modifier = Modifier.height(48.dp)
            )
        }
    }
}

@Composable
private fun NovelListGridCard(
    novel: CoveredNovel,
    onClick: () -> Unit
) {
    val coverSource = rememberNovelCoverSource(novel.url, novel.coverUrl, novel.coverState)
    Column(
        modifier = Modifier.fillMaxWidth().then(novelClickModifier { coverSource.open(onClick) }),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppNovelCover(
            coverUrl = novel.coverUrl,
            coverState = novel.coverState,
            title = novel.name,
            initialImage = coverSource.initialImage,
            onImageLoaded = coverSource.onImageLoaded,
            modifier = Modifier.then(coverSource.modifier)
                .fillMaxWidth()
                .aspectRatio(0.7f),
            isAdult = novel.isAdult
        )
        Text(
            text = novel.name,
            style = AppTypography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.sm, start = AppSpacing.xs, end = AppSpacing.xs)
        )
    }
}

private fun novelKey(novel: CoveredNovel): String = novel.url.trim().ifBlank { novel.name.trim() }

/** Preserve the first visible book's row when switching layouts; feedback is a full-width item. */
internal fun novelListAnchorRow(firstVisibleRow: Int, sourceColumns: Int, targetColumns: Int,
    leadingItemCount: Int = 0): Int {
    if (firstVisibleRow < leadingItemCount) return 0
    return leadingItemCount + (firstVisibleRow - leadingItemCount) * sourceColumns / targetColumns
}

private fun listFailureMessage(failure: LoadFailureKind): Int = when (failure) {
    LoadFailureKind.NETWORK -> R.string.load_network_error
    LoadFailureKind.CLIENT -> R.string.load_client_error
}

class NovelListPageModel(
    private val authorization: Authorization,
    initialNovelType: Int,
    initialSortType: Int
) : AppStateViewModel<NovelListPageModel.State>(State.Loading) {
    var novelType: Int = initialNovelType
        private set
    var sortType: Int = initialSortType
        private set
    private var requestJob: kotlinx.coroutines.Job? = null
    private var initialRequestStarted = false
    private var generation = 0L
    private var displayedNovelType = initialNovelType
    private var displayedSortType = initialSortType
    var isRefreshing by mutableStateOf(false)
        private set
    var refreshFailure by mutableStateOf<LoadFailureKind?>(null)
        private set

    sealed class State {
        data object Loading : State()
        data class Error(val failure: LoadFailureKind) : State()
        data class Result(
            val requester: PageableRequester<CoveredNovel>,
            val firstPage: List<CoveredNovel>
        ) : State() {
            val items = mutableStateListOf<CoveredNovel>().apply { addAll(firstPage) }
            var nextPage by mutableIntStateOf(2)
        }
    }

    fun updateFilters(newNovelType: Int, newSortType: Int) {
        if (novelType == newNovelType && sortType == newSortType && initialRequestStarted) return
        novelType = newNovelType
        sortType = newSortType
        getRequester(forceRefresh = true)
    }

    fun getRequester(forceRefresh: Boolean = false) {
        if (!forceRefresh && initialRequestStarted && (requestJob?.isActive == true ||
                (mutableState.value as? State.Result)?.requester?.isCurrent() == true)) return
        val requestedNovelType = novelType
        val requestedSortType = sortType
        val previous = (mutableState.value as? State.Result)?.takeIf {
            displayedNovelType == requestedNovelType && displayedSortType == requestedSortType
        }
        generation += 1
        val token = generation
        initialRequestStarted = true
        requestJob?.cancel()
        isRefreshing = true
        refreshFailure = null
        if (previous == null) mutableState.value = State.Loading
        requestJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val (requester, firstPage) = cancellablePageRequest {
                    PresentationAccess.client.novels(
                        authorization = authorization,
                        novelType = requestedNovelType,
                        sortType = requestedSortType,
                        forceRefresh = forceRefresh
                    )
                }
                ensureActive()
                if (token != generation) return@launch
                displayedNovelType = requestedNovelType
                displayedSortType = requestedSortType
                refreshFailure = requester.fallbackFailure()
                if (refreshFailure == null || previous == null || !previous.requester.isCurrent()) {
                    mutableState.value = State.Result(requester, firstPage)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (token != generation) return@launch
                initialRequestStarted = previous != null
                refreshFailure = e.loadFailureKind()
                mutableState.value = previous ?: State.Error(e.loadFailureKind())
                com.breakyuna.esjzone.util.AppLogger.e(
                    "NovelListPageModel",
                    "Failed to load novel list for type=$novelType, sort=$sortType",
                    e
                )
            } finally {
                if (token == generation) isRefreshing = false
            }
        }
    }

    fun retry() = getRequester(forceRefresh = true)
}
