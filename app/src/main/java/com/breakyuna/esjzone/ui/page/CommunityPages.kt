@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.page

import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.lifecycle.viewModelScope
import com.breakyuna.esjzone.app.PresentationAccess

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.NoAdultContent
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.LegacyRoute
import com.breakyuna.esjzone.ui.navigation.token
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.loadFailureKind
import com.breakyuna.esjzone.network.features.getForumCategories
import com.breakyuna.esjzone.network.features.getForumBoard
import com.breakyuna.esjzone.network.features.getForumPost
import com.breakyuna.esjzone.network.features.getForumThreads
import com.breakyuna.esjzone.network.features.ForumBoardResult
import com.breakyuna.esjzone.novellibrary.community.FORUM_GROUP_ESJ
import com.breakyuna.esjzone.novellibrary.community.FORUM_GROUP_TIANKONG
import com.breakyuna.esjzone.novellibrary.community.ESJ_FORUM_CATEGORY_IDS
import com.breakyuna.esjzone.novellibrary.community.ForumCategory
import com.breakyuna.esjzone.novellibrary.community.ForumPost
import com.breakyuna.esjzone.novellibrary.community.ForumTopic
import com.breakyuna.esjzone.novellibrary.community.ForumThread
import com.breakyuna.esjzone.novellibrary.community.groupForumCategories
import com.breakyuna.esjzone.novellibrary.novel.CategoryNovel
import com.breakyuna.esjzone.ui.component.SelectableProse
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppElevation
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTouchTarget
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.appStateColors
import com.breakyuna.esjzone.ui.designsystem.rememberAppAdaptiveMetrics
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.LoadingSkeleton
import com.breakyuna.esjzone.ui.product.OfflineState
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

object ForumPage : AppDestination {
    override val key: String = "ForumPage"
    private fun readResolve(): Any = ForumPage

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val model = rememberAppViewModel { ForumPageModel(authorization) }
        val state by model.state.collectAsStateWithLifecycle()
        val metrics = rememberAppAdaptiveMetrics()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CommunityTopBar(
                title = stringResource(id = R.string.forum),
                onBack = { navigator.pop() }
            )

            PullToRefreshBox(
                isRefreshing = state is CommunityState.Loading,
                onRefresh = model::retry,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                CommunityStateContent(
                    state = state,
                    emptyText = stringResource(id = R.string.forum_empty),
                    onRetry = model::retry,
                    modifier = Modifier.fillMaxSize(),
                ) { categories ->
                    val allowed by PresentationAccess.settings.adult
                    val grouped = groupForumCategories(categories.filter { allowed || !it.isAdultBoard() })
                    if (grouped.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                title = stringResource(R.string.home_adult_hidden),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        return@CommunityStateContent
                    }
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = metrics.contentMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(
                            start = metrics.horizontalPadding,
                            end = metrics.horizontalPadding,
                            top = AppSpacing.lg,
                            bottom = AppSpacing.xxl
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                    ) {
                        grouped.forEach { (groupName, groupCategories) ->
                            item(key = "group-$groupName", contentType = "forum-group") {
                                ForumGroupHeader(
                                    name = when (groupName) {
                                        FORUM_GROUP_ESJ -> stringResource(R.string.forum_group_esj)
                                        FORUM_GROUP_TIANKONG -> stringResource(R.string.forum_group_tiankong)
                                        else -> groupName.ifBlank { stringResource(R.string.forum) }
                                    },
                                    boardCount = groupCategories.size
                                )
                            }
                            itemsIndexed(
                                groupCategories,
                                key = { _, category -> "forum-category-${category.id}" },
                                contentType = { _, _ -> "forum-category" }
                            ) { _, category ->
                                ForumCategoryCard(category = category) {
                                    navigator.pushIfNotCurrent(ForumCategoryPage(category))
                                }
                            }
                            item(key = "group-spacer-$groupName", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(AppSpacing.lg))
                            }
                        }
                    }
                }
            }
        }

        LaunchedEffect(Unit) { model.load() }
    }
}

class ForumCategoryPage(private val category: ForumCategory) : AppDestination {
    override val navKey = AppNavKey.Legacy(
        LegacyRoute.ForumCategory(
            category.id, EsjzoneUrls.canonicalPageKey(category.url).ifBlank { category.url.trim() }
                .ifBlank { "/forum/${category.id}/" }, category.name.trim()
        )
    )

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val adultAllowed by PresentationAccess.settings.adult
        if (category.isAdultBoard() && !adultAllowed) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                CommunityTopBar(title = category.name, onBack = { navigator.pop() })
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = stringResource(R.string.home_adult_hidden),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return
        }
        val authorization = LocalAuthorization.current
        val model = rememberAppViewModel { ForumCategoryPageModel(authorization, category) }
        val state by model.state.collectAsStateWithLifecycle()
        val metrics = rememberAppAdaptiveMetrics()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CommunityTopBar(title = category.name, onBack = { navigator.pop() })
            PullToRefreshBox(
                isRefreshing = state is CommunityState.Loading,
                onRefresh = model::retry,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                CommunityStateContent(
                    state = state,
                    emptyText = stringResource(id = R.string.forum_threads_empty),
                    onRetry = model::retry,
                    modifier = Modifier.fillMaxSize(),
                ) { threads ->
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = metrics.contentMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(bottom = AppSpacing.xxl)
                    ) {
                        items(
                            threads,
                            key = { "forum-thread-${it.categoryId}-${it.id}" },
                            contentType = { "forum-thread" }
                        ) { thread ->
                            ForumThreadCard(thread) {
                                // A board can be either a novel forum or a nested
                                // topic board; ForumBoardPage detects the template.
                                navigator.pushIfNotCurrent(
                                    ForumBoardPage(thread)
                                )
                            }
                        }
                        item(key = "forum-threads-footer", contentType = "spacer") {
                            Spacer(modifier = Modifier.height(AppSpacing.xxl))
                        }
                    }
                }
            }
        }

        LaunchedEffect(Unit) { model.load() }
    }
}

class ForumBoardPage(private val thread: ForumThread) : AppDestination {
    override val navKey = AppNavKey.Legacy(
        LegacyRoute.ForumBoard(
            EsjzoneUrls.canonicalPageKey(thread.url).ifBlank { thread.id }
        )
    )

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val model = rememberAppViewModel { ForumBoardPageModel(authorization, thread) }
        val state by model.state.collectAsStateWithLifecycle()
        val esjNovelBoard = (state as? CommunityState.Result)
            ?.data
            ?.let { it as? ForumBoardResult.Novel }

        LaunchedEffect(esjNovelBoard?.detailUrl) {
            val board = esjNovelBoard ?: return@LaunchedEffect
            if (thread.categoryId !in ESJ_FORUM_CATEGORY_IDS) return@LaunchedEffect
            navigator.replace(
                NovelPage(
                    CategoryNovel(
                        name = thread.title,
                        url = board.detailUrl,
                        forumUrl = thread.url
                    )
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CommunityTopBar(title = thread.title, onBack = { navigator.pop() })
            PullToRefreshBox(
                isRefreshing = state is CommunityState.Loading,
                onRefresh = model::retry,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                CommunityStateContent(
                    state = state,
                    emptyText = stringResource(id = R.string.forum_board_empty),
                    onRetry = model::retry,
                    modifier = Modifier.fillMaxSize()
                ) { board ->
                    when (board) {
                        is ForumBoardResult.Novel -> {
                            if (thread.categoryId in ESJ_FORUM_CATEGORY_IDS) {
                                // This route is immediately replaced by NovelPage above, so the
                                // obsolete ESJ board never becomes a visible navigation level.
                                LoadingSkeleton(modifier = Modifier.fillMaxWidth())
                            } else {
                                ForumNovelBoardContent(
                                    board = board,
                                    thread = thread,
                                    onOpenNovel = {
                                        navigator.pushIfNotCurrent(
                                            NovelPage(
                                                CategoryNovel(
                                                    name = thread.title,
                                                    url = board.detailUrl,
                                                    forumUrl = thread.url
                                                )
                                            )
                                        )
                                    },
                                    onTopicClick = { topic ->
                                        navigator.pushIfNotCurrent(ForumPostPage(topic))
                                    }
                                )
                            }
                        }

                        is ForumBoardResult.Topics -> {
                            ForumTopicsContent(board.items) { topic ->
                                navigator.pushIfNotCurrent(ForumPostPage(topic))
                            }
                        }
                    }
                }
            }
        }

        LaunchedEffect(Unit) { model.load() }
    }
}

class ForumPostPage(private val topic: ForumTopic) : AppDestination {
    override val navKey = AppNavKey.Legacy(
        LegacyRoute.ForumPost(
            EsjzoneUrls.canonicalPageKey(topic.url).ifBlank { "${topic.boardId}-${topic.id}" }
        )
    )

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val model = rememberAppViewModel { ForumPostPageModel(authorization, topic) }
        val commentsModel = rememberAppViewModel {
            CommentPageModel(authorization, topic.url)
        }
        val state by model.state.collectAsStateWithLifecycle()
        val commentsState by commentsModel.state.collectAsStateWithLifecycle()
        val openLink = rememberCommunityLinkOpener(navigator)
        val postScrollState = rememberScrollState()
        val metrics = rememberAppAdaptiveMetrics()
        var showSyncStatusMenu by remember { mutableStateOf(false) }

        val isWaterCooler = remember(topic) {
            (topic.boardId == EsjzoneUrls.WATER_COOLER_BOARD_ID && topic.id == EsjzoneUrls.WATER_COOLER_TOPIC_ID) ||
                topic.url.contains(EsjzoneUrls.WATER_COOLER_PATH)
        }

        val postResult = state as? CommunityState.Result
        val commentsResult = commentsState as? CommunityState.Result
        val postEmpty = state as? CommunityState.Empty
        val commentsEmpty = commentsState as? CommunityState.Empty

        val syncRunning = state is CommunityState.Loading || commentsState is CommunityState.Loading ||
            postResult?.isSyncing == true || commentsResult?.isSyncing == true
        val syncFailed = state is CommunityState.Error || commentsState is CommunityState.Error ||
            postResult?.syncFailure != null || commentsResult?.syncFailure != null
        val syncSuccess = !syncRunning && !syncFailed &&
            (postResult?.isSyncSuccess == true || postEmpty?.isSyncSuccess == true) &&
            (commentsResult?.isSyncSuccess == true || commentsEmpty?.isSyncSuccess == true)

        val runningRes = if (isWaterCooler) R.string.water_cooler_sync_running else R.string.community_sync_running
        val successRes = if (isWaterCooler) R.string.water_cooler_sync_success else R.string.community_sync_success
        val failedRes = if (isWaterCooler) R.string.water_cooler_sync_failed else R.string.community_sync_failed
        val detailRes = if (isWaterCooler) R.string.water_cooler_sync_detail else R.string.community_sync_detail
        val idleRes = if (isWaterCooler) R.string.water_cooler_sync_idle else R.string.community_sync_idle

        val displayTitle = (state as? CommunityState.Result)?.data?.title?.takeIf { it.isNotBlank() }
            ?: topic.title.takeIf { it.isNotBlank() }
            ?: if (isWaterCooler) "灌水楼" else ""

        fun refreshAll() {
            model.load(forceRefresh = true)
            commentsModel.load(forceRefresh = true)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CommunityTopBar(
                title = displayTitle,
                onBack = { navigator.pop() },
                titleIndicator = {
                    CommunitySyncStatusIndicator(
                        syncing = syncRunning,
                        isSyncSuccess = syncSuccess,
                        isSyncFailed = syncFailed,
                        expanded = showSyncStatusMenu,
                        onExpandedChange = { showSyncStatusMenu = it },
                        runningRes = runningRes,
                        successRes = successRes,
                        failedRes = failedRes,
                        detailRes = detailRes,
                        idleRes = idleRes
                    )
                }
            )
            PullToRefreshBox(
                isRefreshing = syncRunning,
                onRefresh = ::refreshAll,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
            AppStateContent(state) { snapshot ->
                when (snapshot) {
                    is CommunityState.Loading -> LoadingSkeleton(modifier = Modifier.fillMaxWidth())
                    is CommunityState.Error ->
                        if (snapshot.failure == LoadFailureKind.NETWORK) {
                            OfflineState(modifier = Modifier.fillMaxWidth(), onRetry = model::retry)
                        } else {
                            ErrorState(
                                title = stringResource(R.string.community_load_failed),
                                message = stringResource(R.string.community_empty_guidance),
                                modifier = Modifier.fillMaxWidth(),
                                onRetry = model::retry,
                            )
                        }
                    is CommunityState.Removed ->
                        EmptyState(
                            title = stringResource(R.string.novel_removed_title),
                            message = stringResource(R.string.novel_removed_desc),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    is CommunityState.Empty ->
                        EmptyState(
                            title = stringResource(R.string.forum_threads_empty),
                            message = stringResource(R.string.community_empty_guidance),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    is CommunityState.Result ->
                        Column(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier =
                                    Modifier.weight(1f)
                                        .widthIn(max = metrics.contentMaxWidth)
                                        .fillMaxWidth()
                                        .align(Alignment.CenterHorizontally)
                                        .verticalScroll(postScrollState)
                            ) {
                                ForumPostCard(snapshot.data, openLink)
                                CommentSectionContent(
                                    model = commentsModel,
                                    showHeader = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    scrollState = postScrollState,
                                    onLinkClick = openLink,
                                )
                            }
                            CommentComposerHost(model = commentsModel)
                        }
                }
            }
            }
        }

        LaunchedEffect(Unit) { model.load(forceRefresh = false) }
    }
}

object GuestbookPage : AppDestination {
    private fun readResolve(): Any = GuestbookPage

    // Keep this static route stable across process recreation. Relying on the object class name
    // made the saved Navigation 3 key dependent on Kotlin's generated object name.
    override val key: String = "GuestbookPage"

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        // Resolve the page once while this NavEntry is alive. The explicit relative route avoids
        // a partially restored domain value producing a different ViewModel identity mid-compose.
        val pageUrl = EsjzoneUrls.resolve("/guestbook/")
        val model = rememberAppViewModel {
            CommentPageModel(authorization, pageUrl)
        }
        val state by model.state.collectAsStateWithLifecycle()
        var showSyncStatusMenu by remember { mutableStateOf(false) }

        // Read the pre-synced cache and refresh while the entry animation runs.
        LaunchedEffect(model) { model.load(forceRefresh = false) }

        // Read/refresh in the background, but never replace the skeleton with a
        // whole page of comments while the entry container is still transforming.
        val transitionSettled by rememberPageTransitionSettled()
        var contentReady by remember(model) { mutableStateOf(false) }
        LaunchedEffect(model, transitionSettled) {
            if (transitionSettled) contentReady = true
        }

        CommentListPage(
            navigator = navigator,
            title = stringResource(id = R.string.guestbook),
            model = model,
            contentReady = contentReady,
            titleIndicator = {
                CommunitySyncStatusIndicator(
                    state = state,
                    expanded = showSyncStatusMenu,
                    onExpandedChange = { showSyncStatusMenu = it },
                    runningRes = R.string.guestbook_sync_running,
                    successRes = R.string.guestbook_sync_success,
                    failedRes = R.string.guestbook_sync_failed,
                    detailRes = R.string.guestbook_sync_detail,
                    idleRes = R.string.guestbook_sync_idle
                )
            },
            onRefresh = { model.load(forceRefresh = true) },
            refreshing = state is CommunityState.Loading || (state as? CommunityState.Result)?.isSyncing == true
        )
    }
}

class ChapterCommentsPage(
    private val chapterName: String,
    private val chapterUrl: String
) : AppDestination {
    override val navKey = AppNavKey.Legacy(
        LegacyRoute.ChapterComments(
            EsjzoneUrls.canonicalPageKey(chapterUrl).ifBlank { chapterName.trim() }
        )
    )

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val model = rememberAppViewModel {
            CommentPageModel(authorization, chapterUrl)
        }
        CommentListPage(navigator, title = chapterName, model = model)
    }
}

@Composable
private fun ForumGroupHeader(name: String, boardCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        Text(
            text = name,
            style = AppTypography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = AppShapes.pill,
            color = appStateColors().containerRaised
        ) {
            Text(
                text = stringResource(R.string.forum_board_count, boardCount),
                style = AppTypography.labelMedium,
                color = appStateColors().contentMuted,
                modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs)
            )
        }
    }
}

private fun ForumCategory.isAdultBoard(): Boolean =
    name.contains("R18", ignoreCase = true) || name.contains("成人") || name.contains("限制")

@Composable
private fun ForumCategoryCard(
    category: ForumCategory,
    onClick: () -> Unit
) {
    val isAdult = category.isAdultBoard()
    val categoryIcon = when {
        isAdult -> Icons.Filled.NoAdultContent
        category.name.contains("戀") || category.name.contains("恋") -> Icons.Filled.FavoriteBorder
        category.name.contains("原創") || category.name.contains("原创") -> Icons.Filled.AutoStories
        category.name.contains("冒險") || category.name.contains("战斗") ||
            category.name.contains("戰鬥") -> Icons.Filled.Build
        category.name.contains("異世界") || category.name.contains("异世界") -> Icons.Filled.Bolt
        else -> Icons.Filled.Forum
    }
    val cardShape = AppShapes.standard
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = appStateColors().containerRaised),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.raised)
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.lg),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Box(
                modifier = Modifier.size(AppTouchTarget.minimum),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                Text(
                    text = category.name,
                    style = AppTypography.titleMedium,
                    maxLines = 2
                )
                category.description?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = AppTypography.bodyMedium,
                        color = appStateColors().contentMuted,
                        maxLines = 2
                    )
                }
                category.postCount?.let { count ->
                    Text(
                        text = stringResource(R.string.forum_post_count, count),
                        style = AppTypography.labelMedium,
                        color = appStateColors().contentMuted,
                        modifier = Modifier.padding(top = AppSpacing.xs)
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = appStateColors().contentMuted,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

@Composable
private fun ForumThreadCard(thread: ForumThread, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.xs),
        shape = AppShapes.standard,
        colors = CardDefaults.cardColors(containerColor = appStateColors().containerRaised),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.raised)
    ) {
        Column(modifier = Modifier.padding(AppSpacing.lg)) {
            Text(
                text = thread.title,
                style = AppTypography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                thread.topicCount?.let {
                    Text(
                        text = stringResource(id = R.string.forum_topic_count, it),
                        style = AppTypography.labelMedium,
                        color = appStateColors().contentMuted
                    )
                }
                thread.replyCount?.let {
                    Text(
                        text = stringResource(id = R.string.forum_reply_count, it),
                        style = AppTypography.labelMedium,
                        color = appStateColors().contentMuted
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                thread.lastPostDate?.let {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = appStateColors().contentMuted
                    )
                    Text(
                        text = it,
                        style = AppTypography.bodySmall,
                        color = appStateColors().contentMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ForumTopicsContent(
    topics: List<ForumTopic>,
    onTopicClick: (ForumTopic) -> Unit
) {
    val metrics = rememberAppAdaptiveMetrics()
    if (topics.isEmpty()) {
        EmptyState(
            title = stringResource(id = R.string.forum_board_empty),
            message = stringResource(R.string.forum_board_empty_guidance),
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = metrics.contentMaxWidth)
                .fillMaxWidth()
                .fillMaxHeight(),
            contentPadding = PaddingValues(bottom = AppSpacing.xxl)
        ) {
            items(
                topics,
                key = { "forum-topic-${it.boardId}-${it.id}" },
                contentType = { "forum-topic" }
            ) { topic ->
                ForumTopicCard(topic) { onTopicClick(topic) }
            }
            item(key = "forum-topics-footer", contentType = "spacer") {
                Spacer(modifier = Modifier.height(AppSpacing.xxl))
            }
        }
    }
}

@Composable
private fun ForumNovelBoardContent(
    board: ForumBoardResult.Novel,
    thread: ForumThread,
    onOpenNovel: () -> Unit,
    onTopicClick: (ForumTopic) -> Unit
) {
    val metrics = rememberAppAdaptiveMetrics()
    LazyColumn(
        modifier = Modifier
            .widthIn(max = metrics.contentMaxWidth)
            .fillMaxWidth()
            .fillMaxHeight(),
        contentPadding = PaddingValues(bottom = AppSpacing.xxl)
    ) {
        item(key = "forum-novel-info", contentType = "novel-board-header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
                shape = AppShapes.standard,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.raised)
            ) {
                Column(modifier = Modifier.padding(AppSpacing.lg)) {
                    Text(
                        text = thread.title,
                        style = AppTypography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(id = R.string.forum_novel_board),
                        style = AppTypography.bodySmall,
                        color = appStateColors().contentMuted,
                        modifier = Modifier.padding(top = AppSpacing.xs)
                    )
                    OutlinedButton(
                        onClick = onOpenNovel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = AppSpacing.md)
                    ) {
                        Text(text = stringResource(id = R.string.forum_open_novel))
                    }
                }
            }
        }
        if (board.items.isEmpty()) {
            item(key = "forum-novel-empty", contentType = "empty-state") {
                EmptyState(
                    title = stringResource(id = R.string.forum_board_empty),
                    message = stringResource(R.string.forum_board_empty_guidance),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(
                board.items,
                key = { "forum-topic-${it.boardId}-${it.id}" },
                contentType = { "forum-topic" }
            ) { topic ->
                ForumTopicCard(topic) { onTopicClick(topic) }
            }
        }
        item(key = "forum-novel-footer", contentType = "spacer") {
            Spacer(modifier = Modifier.height(AppSpacing.xxl))
        }
    }
}

@Composable
private fun ForumTopicCard(topic: ForumTopic, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.xs),
        shape = AppShapes.standard,
        colors = CardDefaults.cardColors(containerColor = appStateColors().containerRaised),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.raised)
    ) {
        Column(modifier = Modifier.padding(AppSpacing.lg)) {
            Text(
                text = topic.title,
                style = AppTypography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            val authorAndDate = listOfNotNull(topic.author, topic.createdAt)
                .joinToString(" · ")
            if (authorAndDate.isNotBlank()) {
                Text(
                    text = authorAndDate,
                    style = AppTypography.bodySmall,
                    color = appStateColors().contentMuted,
                    modifier = Modifier.padding(top = AppSpacing.sm)
                )
            }
            val stats = listOfNotNull(
                topic.replyCount?.let { stringResource(R.string.forum_reply_count, it) },
                topic.viewCount?.let { stringResource(R.string.forum_view_count, it) }
            ).joinToString(" · ")
            if (stats.isNotBlank() || !topic.lastReplyAt.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stats.isNotBlank()) {
                        Text(
                            text = stats,
                            style = AppTypography.labelMedium,
                            color = appStateColors().contentMuted
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    topic.lastReplyAt?.let {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = appStateColors().contentMuted
                        )
                        Text(
                            text = it,
                            style = AppTypography.bodySmall,
                            color = appStateColors().contentMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumPostCard(post: ForumPost, onLinkClick: (String) -> Unit) {
    val hasHtmlLinks = hasCommunityHtmlLink(post.contentHtml)
    val linkedBody = if (hasHtmlLinks) {
        rememberCommunityLinkedText(post.contentText, post.contentHtml, post.url, onLinkClick)
    } else null
    val bodyStyle = AppTypography.bodyLarge.copy(lineHeight = 27.sp, letterSpacing = 0.1.sp)
    // The post card has no row gesture: title, author line and body share one selection.
    SelectableProse {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md)
        ) {
            Text(
                text = post.title,
                style = AppTypography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            val authorAndDate = listOfNotNull(post.author, post.createdAt)
                .joinToString(" · ")
            if (authorAndDate.isNotBlank()) {
                Text(
                    text = authorAndDate,
                    style = AppTypography.bodySmall,
                    color = appStateColors().contentMuted,
                    modifier = Modifier.padding(top = AppSpacing.sm)
                )
            }
            if (linkedBody != null || post.contentText.isNotBlank()) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.lg),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
                ) {
                    if (linkedBody != null) {
                        Text(text = linkedBody, style = bodyStyle, color = MaterialTheme.colorScheme.onSurface)
                    } else {
                        post.contentText.lineSequence()
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .forEach { paragraph ->
                                val linked = rememberCommunityLinkedText(paragraph, onLinkClick = onLinkClick)
                                Text(text = linked, style = bodyStyle, color = MaterialTheme.colorScheme.onSurface)
                            }
                    }
                }
            }
        }
    }
}

private class ForumPageModel(
    private val authorization: Authorization
) : AppStateViewModel<CommunityState<List<ForumCategory>>>(CommunityState.Loading) {
    private var loadJob: Job? = null

    fun retry() = load(forceRefresh = true)

    fun load(forceRefresh: Boolean = false) {
        if (!forceRefresh && (loadJob?.isActive == true || mutableState.value !is CommunityState.Loading)) return
        loadJob?.cancel()
        mutableState.value = CommunityState.Loading
        loadJob = viewModelScope.launch {
            try {
                mutableState.value = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    PresentationAccess.client.getForumCategories(
                        authorization,
                        forceRefresh = forceRefresh
                    ).toCommunityState(isSyncSuccess = true)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                AppLogger.e("ForumPageModel", "Failed to load forum categories", error)
                mutableState.value = CommunityState.Error(error.loadFailureKind())
            }
        }
    }
}

private class ForumCategoryPageModel(
    private val authorization: Authorization,
    private val category: ForumCategory
) : AppStateViewModel<CommunityState<List<ForumThread>>>(CommunityState.Loading) {
    private var loadJob: Job? = null

    fun retry() = load(forceRefresh = true)

    fun load(forceRefresh: Boolean = false) {
        if (!forceRefresh && (loadJob?.isActive == true || mutableState.value !is CommunityState.Loading)) return
        loadJob?.cancel()
        mutableState.value = CommunityState.Loading
        loadJob = viewModelScope.launch {
            try {
                mutableState.value = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    PresentationAccess.client.getForumThreads(
                        authorization,
                        category,
                        forceRefresh = forceRefresh
                    ).toCommunityState(isSyncSuccess = true)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                AppLogger.e(
                    "ForumCategoryPageModel",
                    "Failed to load forum category ${category.id}",
                    error
                )
                mutableState.value = CommunityState.Error(error.loadFailureKind())
            }
        }
    }
}

private class ForumBoardPageModel(
    private val authorization: Authorization,
    private val thread: ForumThread
) : AppStateViewModel<CommunityState<com.breakyuna.esjzone.network.features.ForumBoardResult>>(
    CommunityState.Loading
) {
    private var loadJob: Job? = null

    fun retry() = load(forceRefresh = true)

    fun load(forceRefresh: Boolean = false) {
        if (!forceRefresh && (loadJob?.isActive == true || mutableState.value !is CommunityState.Loading)) return
        loadJob?.cancel()
        mutableState.value = CommunityState.Loading
        loadJob = viewModelScope.launch {
            try {
                mutableState.value = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    CommunityState.Result(
                        PresentationAccess.client.getForumBoard(authorization, thread),
                        isSyncSuccess = true
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                AppLogger.e(
                    "ForumBoardPageModel",
                    "Failed to load forum board ${thread.id}",
                    error
                )
                mutableState.value = CommunityState.Error(error.loadFailureKind())
            }
        }
    }
}

private class ForumPostPageModel(
    private val authorization: Authorization,
    private val topic: ForumTopic
) : AppStateViewModel<CommunityState<ForumPost>>(CommunityState.Loading) {
    private var loadJob: Job? = null
    private var loadStarted = false
    @Volatile private var loadGeneration = 0L

    fun retry() = load(forceRefresh = true)

    fun load(forceRefresh: Boolean = false) {
        if (!forceRefresh && loadStarted) return
        loadStarted = true
        val generation = ++loadGeneration
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            val currentResult = mutableState.value as? CommunityState.Result
            val cachedPost = if (!forceRefresh && currentResult == null) {
                runCatching {
                    PresentationAccess.client.getForumPost(
                        authorization,
                        topic,
                        forceRefresh = false
                    )
                }.getOrNull()
            } else null

            if (cachedPost != null) {
                mutableState.value = CommunityState.Result(
                    data = cachedPost,
                    isSyncSuccess = false,
                    isSyncing = true
                )
            } else if (currentResult != null) {
                mutableState.value = currentResult.copy(isSyncing = true, isSyncSuccess = false, syncFailure = null)
            } else {
                mutableState.value = CommunityState.Loading
            }

            try {
                val freshPost = PresentationAccess.client.getForumPost(
                    authorization,
                    topic,
                    forceRefresh = true
                )
                ensureActive()
                mutableState.value = CommunityState.Result(
                    data = freshPost,
                    isSyncSuccess = true,
                    isSyncing = false
                )
            } catch (error: CancellationException) {
                if (generation != loadGeneration) throw error
                val existing = mutableState.value as? CommunityState.Result
                if (existing != null) {
                    mutableState.value = existing.copy(
                        isSyncing = false,
                        isSyncSuccess = false,
                        syncFailure = LoadFailureKind.NETWORK
                    )
                } else {
                    mutableState.value = CommunityState.Error(LoadFailureKind.NETWORK)
                }
                throw error
            } catch (error: Exception) {
                if (generation != loadGeneration) return@launch
                AppLogger.e(
                    "ForumPostPageModel",
                    "Failed to load forum topic ${topic.id}",
                    error
                )
                val existing = mutableState.value as? CommunityState.Result
                if (existing != null) {
                    mutableState.value = existing.copy(
                        isSyncing = false,
                        isSyncSuccess = false,
                        syncFailure = error.loadFailureKind()
                    )
                } else {
                    mutableState.value = CommunityState.Error(error.loadFailureKind())
                }
            } finally {
                if (generation == loadGeneration) loadStarted = false
            }
        }
    }
}

private fun <T> List<T>.toCommunityState(isSyncSuccess: Boolean = false): CommunityState<List<T>> =
    if (isEmpty()) CommunityState.Empty(isSyncSuccess = isSyncSuccess) else CommunityState.Result(this, isSyncSuccess = isSyncSuccess)
