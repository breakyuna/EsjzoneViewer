@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.page

import com.breakyuna.esjzone.ui.designsystem.wideContentWidth
import com.breakyuna.esjzone.ui.designsystem.wideListColumns
import com.breakyuna.esjzone.ui.designsystem.PreserveAdaptiveListAnchor
import com.breakyuna.esjzone.ui.designsystem.adaptiveItems
import com.breakyuna.esjzone.novellibrary.novel.validNovelTitle

import androidx.activity.compose.BackHandler
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.lifecycle.viewModelScope

import android.text.format.DateUtils
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.rememberNovelCoverSource
import com.breakyuna.esjzone.ui.designsystem.AppSelectionReveal
import com.breakyuna.esjzone.ui.designsystem.AppAnimatedTitle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import com.breakyuna.esjzone.ui.navigation.LocalFloatingNavPadding
import com.breakyuna.esjzone.ui.navigation.LocalFloatingNavSuppression
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.EsjzoneApplication
import com.breakyuna.esjzone.app.CoverLoadingPolicy
import com.breakyuna.esjzone.app.LocalCoverPage
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.database.BookshelfCoverStore
import com.breakyuna.esjzone.database.BookshelfRepository
import com.breakyuna.esjzone.database.NovelTitleRepository
import com.breakyuna.esjzone.database.entity.LocalReadingActivity
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.network.RemovedNovels
import com.breakyuna.esjzone.network.cancellablePageRequest
import com.breakyuna.esjzone.network.features.getNovelDetail
import com.breakyuna.esjzone.network.isNovelRemoved
import com.breakyuna.esjzone.network.loadFailureKind
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel
import com.breakyuna.esjzone.novellibrary.novel.HistoryNovel
import com.breakyuna.esjzone.novellibrary.novel.CoverSource
import com.breakyuna.esjzone.novellibrary.novel.CoverState
import com.breakyuna.esjzone.novellibrary.novel.coverFailure
import com.breakyuna.esjzone.ui.component.AppNovelCover
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppSyncStatusDot
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.AppLoadedImage
import com.breakyuna.esjzone.ui.designsystem.imageFailure
import com.breakyuna.esjzone.ui.designsystem.mirrorImageRequest
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.ui.navigation.ChapterStateHolder
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppShimmerPlaceholder
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.OfflineState
import com.breakyuna.esjzone.util.AppLogger
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.size.Scale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Hold the visible order while navigation is moving, without delaying history writes. */
@Composable
internal fun rememberLocalHistoryPresentationState(
    source: kotlinx.coroutines.flow.StateFlow<LocalHistoryPageModel.State>
): State<LocalHistoryPageModel.State> =
    source.collectAsStateWithLifecycle(minActiveState = Lifecycle.State.RESUMED)

/** Local and cloud history remain separate sources. */
object HistoryPage : AppDestination {
    private fun readResolve(): Any = HistoryPage

    override val key: String = "HistoryPage"

    @OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navigator: AppNavigator) = Content(navigator, showBack = true)

    @OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
    @Composable
    fun Content(navigator: AppNavigator, showBack: Boolean) {
        val authorization = LocalAuthorization.current
        val localModel = rememberAppViewModel { LocalHistoryPageModel(authorization) }
        val cloudModel = rememberAppViewModel { HistoryPageModel(authorization) }
        val cloudDetailLoader = rememberAppViewModel { NovelDetailLoader(authorization) }
        val localState by rememberLocalHistoryPresentationState(localModel.state)
        val cloudState by cloudModel.state.collectAsStateWithLifecycle()
        var selectedPage by rememberSaveable { mutableIntStateOf(0) }
        var searchOpen by rememberSaveable { mutableStateOf(false) }
        var query by rememberSaveable { mutableStateOf("") }
        var localEditing by rememberSaveable { mutableStateOf(false) }
        var localSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
        var pendingLocalDelete by remember { mutableStateOf<Set<String>>(emptySet()) }
        var showLocalDeleteDialog by remember { mutableStateOf(false) }
        var localDeleteError by remember { mutableStateOf(false) }
        var deletingLocal by remember { mutableStateOf(false) }
        var cloudEditing by rememberSaveable { mutableStateOf(false) }
        var cloudSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
        var pendingCloudDelete by remember { mutableStateOf<Set<String>>(emptySet()) }
        var showCloudDeleteDialog by remember { mutableStateOf(false) }
        var cloudDeleteError by remember { mutableStateOf(false) }
        var showCloudSyncStatusMenu by remember { mutableStateOf(false) }

        BackHandler(enabled = (localEditing || cloudEditing) && !showLocalDeleteDialog && !showCloudDeleteDialog) {
            localEditing = false
            localSelected = emptySet()
            cloudEditing = false
            cloudSelected = emptySet()
        }
        val suppressFloatingNav = LocalFloatingNavSuppression.current
        val suppressNav = localEditing || cloudEditing || showLocalDeleteDialog || showCloudDeleteDialog
        DisposableEffect(suppressNav, suppressFloatingNav) {
            suppressFloatingNav(suppressNav)
            onDispose { suppressFloatingNav(false) }
        }
        val pager = rememberPagerState(initialPage = 0, pageCount = { 2 })

        val localRows = (localState as? LocalHistoryPageModel.State.Result)
            ?.activities
            ?.filter { query.isBlank() || it.novelName.contains(query, true) || it.chapterName.contains(query, true) }
            .orEmpty()
        val adultAllowed by PresentationAccess.settings.adult
        val localRowIds = localRows.filter { historyContentVisible(adultAllowed, it.isAdult) }
            .mapTo(linkedSetOf()) { it.activityId }
        val cloudRows = (cloudState as? HistoryPageModel.State.Result)?.historyNovels.orEmpty()
            .distinctBy { it.url.ifBlank { it.name } }.filterByHistoryQuery(query)
        val cloudRowIds = cloudRows.filter { history ->
            val detail = cloudDetailLoader.details[cloudDetailLoader.key(history)]
            history.vid.isNotBlank() && (PresentationAccess.settings.adult.value || (detail?.adultStatusKnown == true && !detail.isAdult))
        }.mapTo(linkedSetOf()) { it.vid }

        // This destination's ViewModels outlive recompositions. Start the one
        // cloud refresh when the screen enters, rather than from page content.
        LaunchedEffect(Unit) {
            localModel.observe()
            cloudModel.getNovels(forceRefresh = true)
        }
        LaunchedEffect(selectedPage) {
            if (selectedPage == 0) {
                cloudEditing = false
                cloudSelected = emptySet()
            } else {
                localEditing = false
                localSelected = emptySet()
            }
            if (pager.currentPage != selectedPage) pager.animateScrollToPage(selectedPage)
        }
        LaunchedEffect(pager) { snapshotFlow { pager.currentPage }.collect { selectedPage = it } }
        LaunchedEffect(localRowIds) { localSelected = localSelected.intersect(localRowIds) }
        LaunchedEffect(cloudRowIds) { cloudSelected = cloudSelected.intersect(cloudRowIds) }

        fun finishLocalEditing() {
            localEditing = false
            localSelected = emptySet()
            pendingLocalDelete = emptySet()
            showLocalDeleteDialog = false
        }

        fun requestLocalDelete() {
            pendingLocalDelete = localSelected
            localDeleteError = false
            showLocalDeleteDialog = localSelected.isNotEmpty()
        }

        fun finishCloudEditing() {
            cloudEditing = false
            cloudSelected = emptySet()
            pendingCloudDelete = emptySet()
            showCloudDeleteDialog = false
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            AppAnimatedTitle(
                                if (localEditing || cloudEditing) stringResource(
                                    R.string.bookshelf_selected_header,
                                    if (selectedPage == 0) localSelected.size else cloudSelected.size
                                ) else stringResource(R.string.history),
                                style = AppTypography.titleLarge
                            )
                            HistoryCloudSyncStatusIndicator(
                                state = cloudState,
                                expanded = showCloudSyncStatusMenu,
                                onExpandedChange = { showCloudSyncStatusMenu = it }
                            )
                        }
                    },
                    navigationIcon = { if (showBack) BackIconButton { navigator.pop() } },
                    actions = {
                        AnimatedContent(
                            targetState = if (selectedPage == 0) localEditing else cloudEditing,
                            transitionSpec = { fadeIn(tween(AppMotion.standard)) togetherWith fadeOut(tween(AppMotion.quick)) },
                            label = "SelectionActions"
                        ) { displayedEditing ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) {
                                    Icon(if (searchOpen) Icons.Filled.Close else Icons.Filled.Search, stringResource(R.string.history_search))
                                }
                                if (selectedPage == 0) {
                                    if (displayedEditing) {
                                        IconButton(
                                            onClick = {
                                                localSelected = if (localSelected == localRowIds) emptySet() else localRowIds
                                            },
                                            enabled = localRowIds.isNotEmpty()
                                        ) {
                                            Icon(Icons.Filled.SelectAll, stringResource(R.string.history_local_select_all))
                                        }
                                        IconButton(onClick = ::requestLocalDelete, enabled = localSelected.isNotEmpty()) {
                                            Icon(Icons.Filled.Delete, stringResource(R.string.history_local_delete_selected))
                                        }
                                        IconButton(onClick = ::finishLocalEditing) {
                                            Icon(Icons.Filled.Check, stringResource(R.string.history_local_edit_done))
                                        }
                                    } else {
                                        IconButton(onClick = { localEditing = true; localSelected = emptySet() }) {
                                            Icon(Icons.Filled.Edit, stringResource(R.string.history_local_edit))
                                        }
                                    }
                                } else if (displayedEditing) {
                                    IconButton(
                                        onClick = { cloudSelected = if (cloudSelected == cloudRowIds) emptySet() else cloudRowIds },
                                        enabled = cloudRowIds.isNotEmpty() && !cloudModel.deleting
                                    ) {
                                        Icon(Icons.Filled.SelectAll, stringResource(R.string.history_cloud_select_all))
                                    }
                                    IconButton(
                                        onClick = {
                                            pendingCloudDelete = cloudSelected
                                            cloudDeleteError = false
                                            showCloudDeleteDialog = true
                                        },
                                        enabled = cloudSelected.isNotEmpty() && !cloudModel.deleting
                                    ) {
                                        Icon(Icons.Filled.Delete, stringResource(R.string.history_cloud_delete_selected))
                                    }
                                    IconButton(onClick = ::finishCloudEditing, enabled = !cloudModel.deleting) {
                                        Icon(Icons.Filled.Check, stringResource(R.string.history_local_edit_done))
                                    }
                                } else {
                                    IconButton(
                                        onClick = { cloudEditing = true; cloudSelected = emptySet() },
                                        enabled = cloudRowIds.isNotEmpty() && !cloudModel.deleting
                                    ) {
                                        Icon(Icons.Filled.Edit, stringResource(R.string.history_cloud_edit))
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().wideContentWidth().padding(top = padding.calculateTopPadding())) {
                if (searchOpen) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.history_search_placeholder)) },
                        leadingIcon = { Icon(Icons.Filled.Search, null) }
                    )
                }
                TabRow(
                    selectedTabIndex = selectedPage,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    Tab(
                        selected = selectedPage == 0,
                        onClick = { selectedPage = 0 },
                        text = { Text(stringResource(R.string.history_local)) },
                        icon = { Icon(Icons.Filled.AutoStories, null) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Tab(
                        selected = selectedPage == 1,
                        onClick = { selectedPage = 1 },
                        text = { Text(stringResource(R.string.history_cloud)) },
                        icon = { Icon(Icons.Filled.CloudSync, null) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    if (page == 0) {
                        LocalHistoryContent(
                            state = localState,
                            query = query,
                            model = localModel,
                            navigator = navigator,
                            editing = localEditing,
                            selected = localSelected,
                            onToggleSelected = { id ->
                                localSelected = if (id in localSelected) localSelected - id else localSelected + id
                            },
                            onSelect = { id ->
                                localSelected = if (localEditing) localSelected + id else setOf(id)
                                localEditing = true
                            }
                        )
                    } else {
                        PullToRefreshBox(
                            isRefreshing = cloudState.isSyncing(),
                            onRefresh = { if (!cloudEditing) cloudModel.reload() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CloudHistoryContent(
                                state = cloudState,
                                query = query,
                                model = cloudModel,
                                detailLoader = cloudDetailLoader,
                                navigator = navigator,
                                editing = cloudEditing,
                                selected = cloudSelected,
                                onToggleSelected = { id ->
                                    cloudSelected = if (id in cloudSelected) cloudSelected - id else cloudSelected + id
                                },
                                onSelect = { id ->
                                    cloudSelected = if (cloudEditing) cloudSelected + id else setOf(id)
                                    cloudEditing = true
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showCloudDeleteDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { if (!cloudModel.deleting) showCloudDeleteDialog = false },
                title = { Text(stringResource(R.string.history_cloud_delete_title, pendingCloudDelete.size)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        Text(stringResource(
                            if (cloudDeleteError) R.string.history_cloud_delete_failed else R.string.history_cloud_delete_confirm
                        ))
                        if (cloudModel.deleting) CircularProgressIndicator()
                    }
                },
                confirmButton = {
                    TextButton(enabled = !cloudModel.deleting, onClick = {
                        if (cloudDeleteError) {
                            finishCloudEditing()
                            cloudModel.reload()
                        } else {
                            cloudModel.delete(pendingCloudDelete) { deleted ->
                                pendingCloudDelete = pendingCloudDelete - deleted
                                cloudSelected = cloudSelected - deleted
                                if (pendingCloudDelete.isEmpty()) finishCloudEditing()
                                else cloudDeleteError = true
                            }
                        }
                    }) {
                        Text(stringResource(
                            if (cloudDeleteError) R.string.history_cloud_refresh_and_done else R.string.history_cloud_delete_selected
                        ))
                    }
                },
                dismissButton = {
                    TextButton(enabled = !cloudModel.deleting, onClick = { showCloudDeleteDialog = false }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        }

        if (showLocalDeleteDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showLocalDeleteDialog = false },
                title = { Text(stringResource(R.string.history_local_delete_title, pendingLocalDelete.size)) },
                text = {
                    Column {
                        Text(stringResource(R.string.history_local_delete_confirm))
                        if (localDeleteError) Text(
                            stringResource(R.string.history_local_delete_failed),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                confirmButton = {
                    TextButton(enabled = !deletingLocal, onClick = {
                        deletingLocal = true
                        localDeleteError = false
                        localModel.delete(pendingLocalDelete) { succeeded ->
                            deletingLocal = false
                            if (succeeded) finishLocalEditing()
                            else localDeleteError = true
                        }
                    }) {
                        Text(stringResource(R.string.history_local_delete_confirm_action), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLocalDeleteDialog = false }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        }
    }
}

@Composable
private fun HistoryCloudSyncStatusIndicator(
    state: HistoryPageModel.State,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    val syncing = state.isSyncing()
    val result = state as? HistoryPageModel.State.Result
    val failed = state is HistoryPageModel.State.Error || result?.lastSyncFailure != null
    val isSuccess = !syncing && !failed && result?.isSyncSuccess == true
    val statusRes = when {
        syncing -> R.string.history_cloud_sync_running
        failed -> R.string.history_cloud_sync_failed
        isSuccess -> R.string.history_cloud_sync_success
        else -> R.string.history_cloud_sync_idle
    }
    val detailRes = when {
        failed -> R.string.history_cloud_sync_failed
        isSuccess -> R.string.history_cloud_separate
        else -> R.string.history_cloud_sync_offline
    }
    Box {
        Box(
            modifier = Modifier
                .size(AppSpacing.xl)
                .clip(CircleShape)
                .clickable(onClickLabel = stringResource(statusRes)) { onExpandedChange(true) },
            contentAlignment = Alignment.Center
        ) {
            AppSyncStatusDot(syncing = syncing, isSuccess = isSuccess)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.widthIn(min = 200.dp, max = 280.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    AppSyncStatusDot(syncing = syncing, isSuccess = isSuccess)
                    Text(
                        text = stringResource(statusRes),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(detailRes),
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LocalHistoryContent(
    state: LocalHistoryPageModel.State,
    query: String,
    model: LocalHistoryPageModel,
    navigator: com.breakyuna.esjzone.ui.navigation.AppNavigator,
    editing: Boolean,
    selected: Set<String>,
    onToggleSelected: (String) -> Unit,
    onSelect: (String) -> Unit
) {
    val columns = wideListColumns(maxWidth = 1280f)
    when (val current = state) {
        LocalHistoryPageModel.State.Loading -> HistoryListSkeleton()
        is LocalHistoryPageModel.State.Error -> ErrorState(
            title = stringResource(R.string.load_client_error),
            message = stringResource(R.string.history_local_load_failed),
            onRetry = model::retry,
            modifier = Modifier.fillMaxSize()
        )
        is LocalHistoryPageModel.State.Result -> {
            val adultAllowed by PresentationAccess.settings.adult
            val rows = current.activities.filter {
                historyRowIncluded(adultAllowed, it.isAdult) &&
                    (it.novelName.contains(query, true) || it.chapterName.contains(query, true) || query.isBlank())
            }
            if (rows.isEmpty()) {
                EmptyState(
                    title = stringResource(if (query.isBlank()) R.string.history_local_empty else R.string.history_search_empty),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val navPadding = LocalFloatingNavPadding.current
                val layoutDirection = LocalLayoutDirection.current
                val listState = rememberLazyListState()
                PreserveAdaptiveListAnchor(listState, rows, columns, key = { it.activityId })
                LazyColumn(
                    Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(
                        start = AppSpacing.lg + navPadding.calculateStartPadding(layoutDirection),
                        end = AppSpacing.lg,
                        top = AppSpacing.lg,
                        bottom = AppSpacing.lg + navPadding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    adaptiveItems(rows, columns = columns, key = { it.activityId }, contentType = { "history" }) { activity ->
                        LaunchedEffect(activity.activityId, activity.isAdult, adultAllowed) {
                            if (!adultAllowed && activity.isAdult == null) model.loadAdultStatus(activity)
                        }
                        if (!adultAllowed && activity.isAdult == null) {
                            if (model.adultStatusFailures[activity.activityId] != null) {
                                if (model.isRemoved(activity)) {
                                    EmptyState(title = stringResource(R.string.novel_removed_title))
                                } else ErrorState(
                                    title = stringResource(R.string.history_load_failed),
                                    message = stringResource(R.string.load_network_error),
                                    onRetry = { model.loadAdultStatus(activity) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else CloudHistoryDetailLoading()
                        } else LocalHistoryCard(
                            modifier = Modifier.animateItem(),
                            activity = activity,
                            model = model,
                            onOpen = {
                                if (editing) {
                                    onToggleSelected(activity.activityId)
                                } else {
                                    val chapterUrl = EsjzoneUrls.resolve(activity.chapterUrl).ifBlank { activity.chapterUrl }
                                    val novelUrl = EsjzoneUrls.resolve(activity.novelUrl).ifBlank { activity.novelUrl }
                                    val chapter = Chapter(activity.chapterName, chapterUrl, true)
                                    navigator.pushIfNotCurrent(ChapterPage(
                                        novelId = activity.novelId.ifBlank { chapter.novelId() },
                                        chapter = chapter,
                                        history = ChapterStateHolder(chapter),
                                        novelName = validNovelTitle(activity.novelName, activity.novelId, activity.novelUrl, activity.chapterName),
                                        novelUrl = novelUrl,
                                        novelCoverUrl = activity.novelCoverUrl,
                                        resumeChapterProgress = activity.chapterProgress
                                    ))
                                }
                            },
                            onLongClick = { onSelect(activity.activityId) },
                            editing = editing,
                            selected = activity.activityId in selected
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalHistoryCard(
    activity: LocalReadingActivity,
    model: LocalHistoryPageModel,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
    editing: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val coverWidth = 72.dp
    val coverHeight = 100.dp
    val widthPx = with(LocalDensity.current) { coverWidth.roundToPx() }
    val heightPx = with(LocalDensity.current) { coverHeight.roundToPx() }
    val coverUrl = activity.novelCoverUrl
    val policy by CoverLoadingPolicy.state.collectAsStateWithLifecycle()
    val page = LocalCoverPage.current
    val allowNetwork = page.isBlank() || policy.allowNetwork(page)
    var cover by remember(model, activity.novelUrl, activity.novelId, coverUrl, widthPx, heightPx) {
        mutableStateOf(LocalHistoryCover(CoverSource(state = CoverState.Resolving)))
    }
    LaunchedEffect(model, activity.novelUrl, activity.novelId, coverUrl, widthPx, heightPx, allowNetwork) {
        if (cover.image == null) {
            cover = model.loadCover(activity, widthPx, heightPx, allowNetwork)
        }
    }
    val progress = ((activity.bookProgress ?: fullBookProgress(activity.chapterIndex, activity.totalChapters, activity.chapterProgress)) * 100).roundToInt()
    val position = if (activity.chapterIndex >= 0 && activity.totalChapters > 0) {
        stringResource(R.string.history_local_position, activity.chapterIndex + 1, activity.totalChapters, progress)
    } else stringResource(R.string.history_local_percent, progress)
    val relative = DateUtils.getRelativeTimeSpanString(activity.lastReadAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.standard)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                AppShapes.standard
            )
            .combinedClickable(
                onClick = onOpen,
                onLongClickLabel = stringResource(R.string.history_local_edit),
                onLongClick = onLongClick
            )
            .semantics { role = Role.Button }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            key(cover.image) {
                AppNovelCover(
                    coverUrl = cover.source.url,
                    coverState = cover.source.state,
                    initialImage = cover.image,
                    title = validNovelTitle(activity.novelName, activity.novelId, activity.novelUrl, activity.chapterName),
                    modifier = Modifier.size(width = coverWidth, height = coverHeight)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(validNovelTitle(activity.novelName, activity.novelId, activity.novelUrl, activity.chapterName).ifBlank { stringResource(R.string.download_unknown_novel) }, style = AppTypography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(activity.chapterName, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                androidx.compose.material3.LinearProgressIndicator(progress = (activity.bookProgress ?: fullBookProgress(activity.chapterIndex, activity.totalChapters, activity.chapterProgress)), modifier = Modifier.fillMaxWidth())
                Text(position, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.history_local_meta, relative, localDurationText(activity.durationMs)), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            AppSelectionReveal(editing) {
                androidx.compose.material3.Checkbox(checked = selected, onCheckedChange = { onOpen() })
            }
        }
    }
}

@Composable
private fun CloudHistoryContent(
    state: HistoryPageModel.State,
    query: String,
    model: HistoryPageModel,
    detailLoader: NovelDetailLoader,
    navigator: com.breakyuna.esjzone.ui.navigation.AppNavigator,
    editing: Boolean,
    selected: Set<String>,
    onToggleSelected: (String) -> Unit,
    onSelect: (String) -> Unit
) {
    val columns = wideListColumns(maxWidth = 1280f)
    when (state) {
        HistoryPageModel.State.Loading -> CloudHistoryLoadingState()
        is HistoryPageModel.State.Error -> if (state.failure == LoadFailureKind.NETWORK) {
            OfflineState(
                title = stringResource(R.string.load_network_error),
                message = stringResource(R.string.history_cloud_separate),
                onRetry = model::reload,
                modifier = Modifier.fillMaxSize()
            )
        } else ErrorState(
            title = stringResource(R.string.history_load_failed),
            message = stringResource(R.string.history_cloud_separate),
            onRetry = model::reload,
            modifier = Modifier.fillMaxSize()
        )
        is HistoryPageModel.State.Result -> {
            val adultAllowed by PresentationAccess.settings.adult
            val rows = state.historyNovels.distinctBy { it.url.ifBlank { it.name } }.filter {
                val detail = detailLoader.details[detailLoader.key(it)]
                val status = detail?.takeIf { novel -> novel.adultStatusKnown }?.isAdult
                historyRowIncluded(adultAllowed, status) &&
                    (it.name.contains(query, true) || it.chapter.name.contains(query, true) || query.isBlank())
            }
            if (rows.isEmpty()) {
                EmptyState(stringResource(if (query.isBlank()) R.string.history_cloud_empty else R.string.history_search_empty), stringResource(R.string.history_cloud_separate), Modifier.fillMaxSize())
            } else {
                val navPadding = LocalFloatingNavPadding.current
                val layoutDirection = LocalLayoutDirection.current
                val listState = rememberLazyListState()
                PreserveAdaptiveListAnchor(listState, rows, columns, key = { "cloud-history:${detailLoader.key(it)}" })
                LazyColumn(
                    Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(
                        start = AppSpacing.lg + navPadding.calculateStartPadding(layoutDirection),
                        end = AppSpacing.lg,
                        top = AppSpacing.lg,
                        bottom = AppSpacing.lg + navPadding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    adaptiveItems(rows, columns = columns, key = { "cloud-history:${detailLoader.key(it)}" }, contentType = { "history" }) { history ->
                        val key = detailLoader.key(history)
                        val detail = detailLoader.details[key]
                        LaunchedEffect(key, adultAllowed) {
                            detailLoader.load(history, requireAdultStatus = !adultAllowed)
                        }
                        if (detail == null || (!adultAllowed && !detail.adultStatusKnown)) {
                            if (adultAllowed) {
                                // The history itself already supplies a usable title, chapter and destination.
                                CloudHistoryCard(
                                    modifier = Modifier.animateItem(), history = history, coverUrl = "",
                                    chapterIndex = null, totalChapters = 0,
                                    editing = editing, selected = history.vid in selected,
                                    onLongClick = { onSelect(history.vid) },
                                    onOpen = {
                                        if (editing) {
                                            if (history.vid.isNotBlank()) onToggleSelected(history.vid)
                                        } else navigator.pushIfNotCurrent(cloudHistoryDestination(history))
                                    }
                                )
                            } else if (detailLoader.failures[key] != null) {
                                if (RemovedNovels.isRemoved(history.url)) {
                                    EmptyState(title = stringResource(R.string.novel_removed_title))
                                } else ErrorState(
                                    title = stringResource(R.string.history_load_failed),
                                    message = stringResource(R.string.load_network_error),
                                    onRetry = { detailLoader.retry(history, requireAdultStatus = !adultAllowed) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else CloudHistoryDetailLoading()
                        } else if (adultAllowed || !detail.isAdult) {
                            val domain by PresentationAccess.settings.domain
                            val chapterUrl = history.chapter.url
                            val chapterList = detail.chapterList
                            val chapterIndex = remember(chapterList, chapterUrl, domain) { mutableStateOf<Int?>(null) }
                            LaunchedEffect(chapterIndex) {
                                chapterIndex.value = withContext(Dispatchers.Default) {
                                    cloudHistoryChapterIndex(chapterList.orderedChapters, chapterUrl)
                                }
                            }
                            CloudHistoryCard(
                                modifier = Modifier.animateItem(),
                                history = history,
                                coverUrl = detail.coverUrl,
                                chapterIndex = chapterIndex.value,
                                totalChapters = detail.chapterList.orderedChapters.size,
                                editing = editing,
                                selected = history.vid in selected,
                                onLongClick = { onSelect(history.vid) },
                                onOpen = {
                                    if (editing) {
                                        if (history.vid.isNotBlank()) onToggleSelected(history.vid)
                                    } else {
                                        val chapterOrder = detail.chapterList.orderedChapters
                                            .takeIf { chapters ->
                                                chapterIndex.value?.let { index -> chapters.getOrNull(index) }?.let {
                                                    chapterIdentity(it) == chapterIdentity(history.chapter)
                                                } == true
                                            }
                                            .orEmpty()
                                        navigator.pushIfNotCurrent(
                                            cloudHistoryDestination(history, detail.coverUrl, chapterOrder)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The cloud record identifies a chapter, while any within-chapter position is local. */
internal fun cloudHistoryDestination(
    history: HistoryNovel,
    coverUrl: String = "",
    chapterOrder: List<Chapter> = emptyList()
): AppDestination {
    if (history.chapter.url.isBlank()) {
        return NovelPage(history, history = ChapterStateHolder(history.chapter))
    }
    val chapter = history.chapter.copy(
        url = EsjzoneUrls.resolve(history.chapter.url).ifBlank { history.chapter.url }
    )
    val novelUrl = EsjzoneUrls.resolve(history.url).ifBlank { history.url }
    val novelId = chapter.novelId()
    return ChapterPage(
        novelId = novelId,
        chapter = chapter,
        history = ChapterStateHolder(chapter),
        chapterOrder = chapterOrder,
        novelName = validNovelTitle(history.name, novelId, novelUrl, chapter.name),
        novelUrl = novelUrl,
        novelCoverUrl = coverUrl,
        resumeChapterProgress = 0f,
        chapterOrderComplete = chapterOrder.isNotEmpty(),
        keepRequestedChapterOnRestore = true
    )
}

internal fun cloudHistoryChapterIndex(chapters: List<Chapter>, chapterUrl: String): Int {
    val targetKey = EsjzoneUrls.canonicalPageKey(chapterUrl)
    return chapters.indexOfFirst { EsjzoneUrls.canonicalPageKey(it.url) == targetKey }
}

internal fun cloudHistoryBookProgress(chapterIndex: Int?, totalChapters: Int): Float? =
    chapterIndex?.takeIf { it >= 0 && totalChapters > 0 }
        ?.let { fullBookProgress(it, totalChapters, 1f) }

@Composable
private fun CloudHistoryCard(
    history: HistoryNovel,
    coverUrl: String,
    chapterIndex: Int?,
    totalChapters: Int,
    editing: Boolean,
    selected: Boolean,
    onLongClick: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val opensDetail = history.chapter.url.isBlank()
    val coverSource = rememberNovelCoverSource(history.url, coverUrl, enableSharedElement = opensDetail)
    val open = { if (editing || !opensDetail) onOpen() else coverSource.open(onOpen) }
    val progress = cloudHistoryBookProgress(chapterIndex, totalChapters)
    val position = if (progress != null && chapterIndex != null) {
        stringResource(R.string.history_local_position, chapterIndex + 1, totalChapters, (progress * 100).roundToInt())
    } else {
        stringResource(R.string.history_cloud_position_unknown)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.standard)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                AppShapes.standard
            )
            .combinedClickable(
                onClick = open,
                onLongClickLabel = stringResource(R.string.history_cloud_edit),
                onLongClick = onLongClick.takeIf { history.vid.isNotBlank() }
            )
            .semantics { role = Role.Button }
            .padding(AppSpacing.md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        AppNovelCover(
            coverUrl = coverUrl,
            title = history.name,
            onImageLoaded = coverSource.onImageLoaded,
            initialImage = coverSource.initialImage,
            modifier = Modifier.then(coverSource.modifier).size(width = 96.dp, height = 132.dp)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(history.name, style = AppTypography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(history.chapter.name, style = AppTypography.bodyMedium, color = MaterialTheme.colorScheme.primary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (progress != null) {
                androidx.compose.material3.LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
            } else {
                Box(Modifier.fillMaxWidth().height(4.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape))
            }
            Text(position, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AppSelectionReveal(editing) {
            androidx.compose.material3.Checkbox(
                checked = selected,
                enabled = history.vid.isNotBlank(),
                onCheckedChange = { onOpen() }
            )
        }
    }
}

private fun HistoryPageModel.State.isSyncing(): Boolean =
    this is HistoryPageModel.State.Loading ||
        (this as? HistoryPageModel.State.Result)?.isSyncing == true

@Composable
private fun CloudHistoryLoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun CloudHistoryDetailLoading() {
    Box(
        modifier = Modifier.fillMaxWidth().height(132.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun HistoryListSkeleton(modifier: Modifier = Modifier) {
    val navPadding = LocalFloatingNavPadding.current
    val layoutDirection = LocalLayoutDirection.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AppSpacing.lg + navPadding.calculateStartPadding(layoutDirection),
            end = AppSpacing.lg,
            top = AppSpacing.lg,
            bottom = AppSpacing.lg + navPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        userScrollEnabled = false
    ) {
        items(6) {
            HistoryItemSkeleton()
        }
    }
}

@Composable
private fun HistoryItemSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        AppShimmerPlaceholder(
            modifier = Modifier.size(width = 72.dp, height = 100.dp),
            shape = AppShapes.cover
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            AppShimmerPlaceholder(
                modifier = Modifier.fillMaxWidth(0.72f).height(18.dp),
                shape = AppShapes.compact
            )
            AppShimmerPlaceholder(
                modifier = Modifier.fillMaxWidth(0.48f).height(14.dp),
                shape = AppShapes.compact
            )
            AppShimmerPlaceholder(
                modifier = Modifier.fillMaxWidth().height(4.dp),
                shape = AppShapes.compact
            )
            AppShimmerPlaceholder(
                modifier = Modifier.fillMaxWidth(0.32f).height(12.dp),
                shape = AppShapes.compact
            )
        }
    }
}

/** Maps a chapter-local fraction to the fraction of the complete book. */
internal fun fullBookProgress(chapterIndex: Int, totalChapters: Int, chapterProgress: Float): Float =
    com.breakyuna.esjzone.domain.reader.readerBookProgress(chapterIndex, totalChapters, chapterProgress)

private fun List<HistoryNovel>.filterByHistoryQuery(query: String): List<HistoryNovel> = filter { query.isBlank() || it.name.contains(query, true) || it.chapter.name.contains(query, true) }

@Composable
private fun localDurationText(durationMs: Long): String {
    val minutes = durationMs.coerceAtLeast(0) / 60_000
    return when {
        minutes >= 60 -> stringResource(R.string.history_local_duration_hours, minutes / 60, minutes % 60)
        minutes > 0 -> stringResource(R.string.history_local_duration_minutes, minutes)
        else -> stringResource(R.string.history_local_duration_seconds, durationMs.coerceAtLeast(0) / 1_000)
    }
}

class LocalHistoryPageModel(private val authorization: Authorization) : AppStateViewModel<LocalHistoryPageModel.State>(State.Loading) {
    sealed class State {
        data object Loading : State()
        data class Error(val failure: LoadFailureKind) : State()
        data class Result(val activities: List<LocalReadingActivity>) : State()
    }

    private var observeStarted = false
    private var observeJob: Job? = null
    private val coverPermits = Semaphore(2)
    private val detailCovers = mutableMapOf<String, Pair<Long, CoverSource>>()
    val adultStatusFailures = mutableStateMapOf<String, LoadFailureKind>()
    private val adultStatusJobs = mutableMapOf<String, Job>()

    fun isRemoved(activity: LocalReadingActivity): Boolean = RemovedNovels.isRemoved(coverLookupUrl(activity))

    fun loadAdultStatus(activity: LocalReadingActivity) {
        val target = coverLookupUrl(activity)
        if (adultStatusJobs[activity.activityId]?.isActive == true) return
        adultStatusFailures.remove(activity.activityId)
        adultStatusJobs[activity.activityId] = viewModelScope.launch {
            try {
                coverPermits.withPermit {
                    val status = withContext(Dispatchers.IO) {
                        require(target.isNotBlank())
                        try {
                            PresentationAccess.downloads.manifest(target)
                                ?.takeIf { it.adultStatusKnown }?.isAdult
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            null // An unavailable download directory must not prevent detail verification.
                        }
                    } ?: run {
                        if (RemovedNovels.isRemoved(target)) {
                            adultStatusFailures[activity.activityId] = LoadFailureKind.CLIENT
                            return@withPermit
                        }
                        cancellablePageRequest {
                            val detail = PresentationAccess.client.getNovelDetail(
                                authorization, FavoriteNovel(activity.novelName, target)
                            )
                            check(detail.adultStatusKnown)
                            detail.isAdult
                        }
                    }
                    withContext(Dispatchers.IO) {
                        PresentationAccess.database.localReadingActivityDao()
                            .updateAdultStatus(activity.novelId, activity.novelUrl, status)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                adultStatusFailures[activity.activityId] = error.loadFailureKind()
                if (error.isNovelRemoved()) {
                    AppLogger.i("LocalHistoryPageModel", "Skipped content classification for removed novel")
                } else {
                    AppLogger.w("LocalHistoryPageModel", "Unable to verify history content classification", error)
                }
            } finally {
                adultStatusJobs.remove(activity.activityId)
            }
        }
    }

    fun observe() {
        if (observeStarted) return
        observeStarted = true
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            try {
                // AppNavigation already schedules title repair after session/storage restoration.
                collectLocalHistory(
                    activities = PresentationAccess.database.localReadingActivityDao().observeAll(),
                    downloadChanges = PresentationAccess.downloads.changes,
                    storageWorkAllowed = com.breakyuna.esjzone.app.ReaderStartupWork.allowed,
                    refreshProgress = { rows ->
                        withContext(Dispatchers.IO) {
                            rows.map { activity ->
                                ensureActive()
                                PresentationAccess.downloads.refreshProgress(activity)
                            }
                        }
                    },
                    onResult = { mutableState.value = State.Result(it) },
                    onProgressFailure = {
                        AppLogger.w("LocalHistoryPageModel", "Download progress is unavailable; keeping local history", it)
                    }
                )
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { observeStarted = false; mutableState.value = State.Error(e.loadFailureKind()); AppLogger.e("LocalHistoryPageModel", "Failed to load local history", e) }
        }
    }

    fun retry() { observeStarted = false; mutableState.value = State.Loading; observe() }

    fun clear() { viewModelScope.launch(Dispatchers.IO) { runCatching { PresentationAccess.database.localReadingActivityDao().deleteAll() }.onFailure { AppLogger.e("LocalHistoryPageModel", "Failed to clear local history", it) } } }

    fun delete(activityIds: Set<String>, onComplete: (Boolean) -> Unit) {
        if (activityIds.isEmpty()) {
            onComplete(true)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                PresentationAccess.database.localReadingActivityDao().deleteByIds(activityIds.toList())
                withContext(Dispatchers.Main) { onComplete(true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("LocalHistoryPageModel", "Failed to delete selected local history", e)
                withContext(Dispatchers.Main) { onComplete(false) }
            }
        }
    }

    internal suspend fun loadCover(
        activity: LocalReadingActivity,
        widthPx: Int,
        heightPx: Int,
        allowNetwork: Boolean,
        saveDetailToHistory: Boolean = true
    ): LocalHistoryCover {
        suspend fun loadImage(url: String, network: Boolean) = PresentationAccess.imageLoader.execute(
            mirrorImageRequest(EsjzoneApplication.instance, url, allowNetwork = network).newBuilder()
                .size(widthPx, heightPx)
                .scale(Scale.FILL)
                .precision(Precision.INEXACT)
                .diskCachePolicy(if (network) CachePolicy.ENABLED else CachePolicy.READ_ONLY)
                .build()
        )

        val loadRemoteImage: suspend (String) -> LocalHistoryCover = { url ->
            when (val result = loadImage(url, network = true)) {
                is SuccessResult -> LocalHistoryCover(CoverSource(), AppLoadedImage(result.image))
                is ErrorResult -> LocalHistoryCover(
                    CoverSource(state = CoverState.Failed(result.throwable.imageFailure()))
                )
            }
        }
        val target = coverLookupUrl(activity)
        return resolveLocalHistoryCover(
            stored = EsjzoneUrls.coverOrEmpty(activity.novelCoverUrl),
            shelf = {
                readCoverStorage(target) {
                    PresentationAccess.database.bookshelfDao()
                        .findAnyWithCover(BookshelfRepository.keyFor(target))?.let { entry ->
                            HistoryShelfCover(
                                local = BookshelfCoverStore.localOrRemote(entry).takeIf { it.startsWith("file:") },
                                remote = EsjzoneUrls.coverOrEmpty(entry.coverUrl)
                            )
                        }
                }
            },
            downloadedFile = {
                readCoverStorage(target) { PresentationAccess.downloads.findDownloadedCover(target)?.uriString }
            },
            downloadedUrl = {
                readCoverStorage(target) { EsjzoneUrls.coverOrEmpty(PresentationAccess.downloads.manifest(target)?.coverUrl) }
            },
            cachedImage = { url ->
                (loadImage(url, network = false) as? SuccessResult)?.image?.let(::AppLoadedImage)
            },
            remoteImage = if (allowNetwork) loadRemoteImage else null,
            detail = { loadDetailCover(activity, target, saveDetailToHistory) }
        )
    }

    private suspend fun <T> readCoverStorage(target: String, read: suspend () -> T?): T? {
        if (target.isBlank()) return null
        return try {
            withContext(Dispatchers.IO) { read() }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLogger.w("LocalHistoryPageModel", "Unable to read local cover metadata", error)
            null
        }
    }

    private suspend fun loadDetailCover(
        activity: LocalReadingActivity,
        target: String,
        saveDetailToHistory: Boolean
    ): CoverSource {
        if (target.isBlank()) return CoverSource()
        val key = BookshelfRepository.keyFor(target)
        return coverPermits.withPermit {
            synchronized(detailCovers) { detailCovers[key] }?.let { (time, source) ->
                if (source.url.isNotBlank() || System.currentTimeMillis() - time < 5 * 60_000L) return@withPermit source
            }
            val source = if (RemovedNovels.isRemoved(target)) {
                CoverSource(state = CoverState.Missing)
            } else try {
                val detail = cancellablePageRequest {
                    PresentationAccess.client.getNovelDetail(authorization, FavoriteNovel(activity.novelName, target))
                }
                val result = CoverSource.fromUrl(detail.coverUrl)
                if (saveDetailToHistory) {
                    viewModelScope.launch(Dispatchers.IO) {
                        if (detail.adultStatusKnown) {
                            PresentationAccess.database.localReadingActivityDao()
                                .updateAdultStatus(activity.novelId, activity.novelUrl, detail.isAdult)
                        }
                        if (result.url.isNotBlank()) readCoverStorage(target) {
                            PresentationAccess.database.localReadingActivityDao()
                                .updateCoverIfUnchanged(activity.activityId, activity.novelCoverUrl, result.url)
                        }
                        NovelTitleRepository.repair(activity.novelId, target, detail.name)
                    }
                }
                result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.isNovelRemoved()) {
                    AppLogger.i("LocalHistoryPageModel", "Skipped cover lookup for removed novel")
                    CoverSource(state = CoverState.Missing)
                } else {
                    AppLogger.w("LocalHistoryPageModel", "Failed to recover local history cover", e)
                    CoverSource(state = CoverState.Failed(e.coverFailure()))
                }
            }
            synchronized(detailCovers) { detailCovers[key] = System.currentTimeMillis() to source }
            source
        }
    }

    private fun coverLookupUrl(activity: LocalReadingActivity): String = EsjzoneUrls.resolve(activity.novelUrl)
        .ifBlank { activity.novelId.trim().takeIf(String::isNotBlank)?.let { "/detail/$it.html" }.orEmpty() }
}
