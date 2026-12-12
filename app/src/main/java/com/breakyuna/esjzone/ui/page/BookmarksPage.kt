package com.breakyuna.esjzone.ui.page

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Checkbox
import com.breakyuna.esjzone.ui.designsystem.AppTouchTarget
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.breakyuna.esjzone.ui.designsystem.selectionFeedback
import com.breakyuna.esjzone.ui.designsystem.AppDialog
import com.breakyuna.esjzone.ui.designsystem.AppPageTabs
import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import com.breakyuna.esjzone.ui.designsystem.AppPagedContent
import com.breakyuna.esjzone.ui.designsystem.wideListColumns
import com.breakyuna.esjzone.ui.designsystem.PreserveAdaptiveListAnchor
import com.breakyuna.esjzone.ui.designsystem.adaptiveItems
import com.breakyuna.esjzone.novellibrary.novel.validNovelTitle

import androidx.lifecycle.viewModelScope

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import com.breakyuna.esjzone.ui.designsystem.accountContentWidth
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.database.BookmarkCoverStore
import com.breakyuna.esjzone.database.entity.Bookmark as LocalBookmark
import com.breakyuna.esjzone.domain.reader.ReaderAnchor
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.CoverSource
import com.breakyuna.esjzone.novellibrary.novel.CoverState
import com.breakyuna.esjzone.novellibrary.novel.CoverFailure
import com.breakyuna.esjzone.novellibrary.novel.coverFailure
import com.breakyuna.esjzone.ui.component.AppNovelCover
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.ui.navigation.ChapterStateHolder
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.LoadingSkeleton
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Device-only bookmarks; opening one restores its saved paragraph in the reader. */
object BookmarksPage : AppDestination {
    private fun readResolve(): Any = BookmarksPage
    override val key: String = "BookmarksPage"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navigator: AppNavigator) {
        val columns = wideListColumns()
        val model = rememberAppViewModel { BookmarksPageModel() }
        val underlineModel = rememberAppViewModel { UnderlinesPageModel() }
        val state by model.state.collectAsStateWithLifecycle()
        val underlineState by underlineModel.state.collectAsStateWithLifecycle()
        val bookmarkListState = rememberLazyListState()
        val underlineListState = rememberLazyListState()
        var tab by rememberSaveable { mutableStateOf(0) }
        val feedback = LocalHapticFeedback.current
        var editing by remember { mutableStateOf(false) }
        var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
        var pendingDelete by remember { mutableStateOf<List<LocalBookmark>>(emptyList()) }
        var pendingUnderlineDelete by remember { mutableStateOf<List<UnderlineListRow>>(emptyList()) }
        var deletingUnderlines by remember { mutableStateOf(false) }
        var showDeleteDialog by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf(false) }
        var deleting by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { model.load() }
        LaunchedEffect(tab) { if (tab == 1) underlineModel.load() }

        val bookmarks = (state as? BookmarksPageModel.State.Result)?.bookmarks.orEmpty()
        val underlines = (underlineState as? UnderlinesPageModel.State.Result)?.rows.orEmpty()
        val bookmarkIds = remember(bookmarks) { bookmarks.mapTo(LinkedHashSet()) { it.id } }
        val underlineIds = remember(underlines) { underlines.mapTo(LinkedHashSet()) { it.id } }
        val visibleIds = if (tab == 0) bookmarkIds else underlineIds
        LaunchedEffect(visibleIds, tab) { selected = selected.intersect(visibleIds) }

        fun requestDelete(bookmarksToDelete: List<LocalBookmark>) {
            pendingDelete = bookmarksToDelete
            deletingUnderlines = false
            deleteError = false
            showDeleteDialog = bookmarksToDelete.isNotEmpty()
        }

        fun requestUnderlineDelete(rows: List<UnderlineListRow>) {
            pendingUnderlineDelete = rows
            deletingUnderlines = true
            deleteError = false
            showDeleteDialog = rows.isNotEmpty()
        }

        fun exitEditing() {
            editing = false
            selected = emptySet()
        }

        androidx.activity.compose.BackHandler(enabled = editing && !showDeleteDialog) { exitEditing() }
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text(stringResource(if (tab == 0) R.string.bookmarks else R.string.reader_underlines),
                            style = AppTypography.titleLarge) },
                        navigationIcon = { BackIconButton { if (editing) exitEditing() else navigator.pop() } },
                        actions = {
                            if (editing) {
                                IconButton(
                                    onClick = { selected = if (selected == visibleIds) emptySet() else visibleIds },
                                    enabled = visibleIds.isNotEmpty()
                                ) {
                                    Icon(Icons.Filled.SelectAll, contentDescription = stringResource(
                                        if (tab == 0) R.string.bookmark_select_all else R.string.underline_select_all))
                                }
                                IconButton(
                                    onClick = {
                                        if (tab == 0) requestDelete(bookmarks.filter { it.id in selected })
                                        else requestUnderlineDelete(underlines.filter { it.id in selected })
                                    },
                                    enabled = selected.isNotEmpty()
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(
                                        if (tab == 0) R.string.bookmark_delete_selected else R.string.underline_delete_selected))
                                }
                                IconButton(onClick = ::exitEditing) {
                                    Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.bookmark_edit_done))
                                }
                            } else {
                                IconButton(onClick = { editing = true }) {
                                    Icon(Icons.Filled.Edit, contentDescription = stringResource(
                                        if (tab == 0) R.string.bookmark_edit else R.string.underline_edit))
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                    AppPageTabs(
                        labels = listOf(stringResource(R.string.reader_bookmark_action), stringResource(R.string.reader_underline_tab)),
                        selected = tab,
                        modifier = Modifier.padding(horizontal = AppSpacing.lg)
                    ) { tab = it; exitEditing() }
                }
            }
        ) { padding ->
            AppPagedContent(tab) { displayedTab ->
                if (displayedTab == 0)
                    AppStateContent(state) { current ->
                        when (current) {
                            BookmarksPageModel.State.Loading ->
                                LoadingSkeleton(
                                    Modifier.fillMaxWidth().padding(padding),
                                    stringResource(R.string.bookmarks),
                                )
                            is BookmarksPageModel.State.Error ->
                                ErrorState(
                                    title = stringResource(R.string.load_client_error),
                                    message = stringResource(R.string.history_local_load_failed),
                                    onRetry = model::retry,
                                    modifier =
                                        Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                )
                            is BookmarksPageModel.State.Result ->
                                if (current.bookmarks.isEmpty()) {
                                    EmptyState(
                                        title = stringResource(R.string.bookmarks_empty),
                                        message = stringResource(R.string.bookmarks_description),
                                        modifier =
                                            Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                    )
                                } else {
                                    val listState = bookmarkListState
                                    PreserveAdaptiveListAnchor(
                                        listState,
                                        current.bookmarks,
                                        columns,
                                        key = { "bookmark:${it.id}" },
                                    )
                                    LazyColumn(
                                        state = listState,
                                        modifier =
                                            Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                        contentPadding = PaddingValues(AppSpacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                                    ) {
                                        adaptiveItems(
                                            current.bookmarks,
                                            columns = columns,
                                            key = { "bookmark:${it.id}" },
                                            contentType = { "bookmark" },
                                        ) { bookmark ->
                                            BookmarkCard(
                                                bookmark = bookmark,
                                                cover = model.coverFor(bookmark),
                                                onSelect = {
                                                    selected = setOf(bookmark.id)
                                                    editing = true
                                                },
                                                onOpen = {
                                                    if (editing) {
                                                        feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selected =
                                                            if (bookmark.id in selected)
                                                                selected - bookmark.id
                                                            else selected + bookmark.id
                                                    } else {
                                                        val chapter =
                                                            Chapter(
                                                                bookmark.chapterName,
                                                                bookmarkChapterIdentity(bookmark),
                                                                false,
                                                            )
                                                        val cleanId =
                                                            BookmarkCoverStore.cleanNovelId(
                                                                bookmark.novelId,
                                                                bookmark.chapterUrl,
                                                            )
                                                        navigator.pushIfNotCurrent(
                                                            ChapterPage(
                                                                novelId = cleanId,
                                                                chapter = chapter,
                                                                history = ChapterStateHolder(chapter),
                                                                novelName =
                                                                    validNovelTitle(
                                                                        bookmark.novelName,
                                                                        bookmark.novelId,
                                                                        bookmark.chapterUrl,
                                                                        bookmark.chapterName,
                                                                    ),
                                                                novelUrl = "/detail/$cleanId.html",
                                                                novelCoverUrl =
                                                                    model.coverFor(bookmark).url,
                                                                bookmarkAnchor =
                                                                    ReaderAnchor.decode(bookmark.anchor),
                                                            )
                                                        )
                                                    }
                                                },
                                                onDelete = { requestDelete(listOf(bookmark)) },
                                                editing = editing,
                                                selected = bookmark.id in selected,
                                            )
                                        }
                                    }
                                }
                        }
                    }
                else
                    AppStateContent(underlineState) { current ->
                        when (current) {
                            UnderlinesPageModel.State.Loading ->
                                LoadingSkeleton(
                                    Modifier.fillMaxWidth().padding(padding),
                                    stringResource(R.string.reader_underlines),
                                )
                            UnderlinesPageModel.State.Error ->
                                ErrorState(
                                    title = stringResource(R.string.load_client_error),
                                    message = stringResource(R.string.underline_load_failed),
                                    onRetry = underlineModel::retry,
                                    modifier =
                                        Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                )
                            is UnderlinesPageModel.State.Result ->
                                if (current.rows.isEmpty()) {
                                    EmptyState(
                                        title = stringResource(R.string.reader_underlines_empty),
                                        modifier =
                                            Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                    )
                                } else {
                                    val listState = underlineListState
                                    PreserveAdaptiveListAnchor(
                                        listState,
                                        current.rows,
                                        columns,
                                        key = { "underline:${it.id}" },
                                    )
                                    LazyColumn(
                                        state = listState,
                                        modifier =
                                            Modifier.fillMaxSize().accountContentWidth().padding(padding),
                                        contentPadding = PaddingValues(AppSpacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                                    ) {
                                        adaptiveItems(
                                            current.rows,
                                            columns = columns,
                                            key = { "underline:${it.id}" },
                                            contentType = { "underline" },
                                        ) { row ->
                                            UnderlineCard(
                                                row,
                                                editing,
                                                row.id in selected,
                                                onSelect = {
                                                    selected = setOf(row.id)
                                                    editing = true
                                                },
                                                onOpen = {
                                                    if (editing) {
                                                        feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selected =
                                                            if (row.id in selected) selected - row.id
                                                            else selected + row.id
                                                    } else {
                                                        val chapter =
                                                            Chapter(row.chapterName, row.chapterKey, false)
                                                        navigator.pushIfNotCurrent(
                                                            ChapterPage(
                                                                novelId = row.novelId,
                                                                chapter = chapter,
                                                                history = ChapterStateHolder(chapter),
                                                                novelName = row.novelName,
                                                                novelUrl = row.novelUrl,
                                                                novelCoverUrl = row.coverUrl,
                                                                initialUnderline = row.mark,
                                                            )
                                                        )
                                                    }
                                                },
                                                onDelete = { requestUnderlineDelete(listOf(row)) },
                                            )
                                        }
                                    }
                                }
                        }
                    }
            }
        }

        AppDialog(
            visible = showDeleteDialog,
            onDismissRequest = { showDeleteDialog = false },
            title = stringResource(
                if (deletingUnderlines) R.string.underline_delete_title else R.string.bookmark_delete_title,
                if (deletingUnderlines) pendingUnderlineDelete.size else pendingDelete.size
            ),
            message = stringResource(R.string.bookmark_delete_confirm),
            confirmLabel = stringResource(R.string.bookmark_delete_action),
            dismissLabel = stringResource(android.R.string.cancel),
            destructive = true,
            busy = deleting,
            error = if (deleteError) stringResource(
                if (deletingUnderlines) R.string.underline_delete_failed else R.string.bookmark_delete_failed
            ) else null,
            onConfirm = {
                deleting = true
                deleteError = false
                val complete: (Boolean) -> Unit = { succeeded ->
                    deleting = false
                    if (succeeded) {
                        showDeleteDialog = false
                        exitEditing()
                    } else deleteError = true
                }
                if (deletingUnderlines) underlineModel.delete(pendingUnderlineDelete, complete)
                else model.delete(pendingDelete, complete)
            }
        )
    }
}

@Composable
private fun BookmarkCard(
    bookmark: LocalBookmark,
    cover: CoverSource,
    onSelect: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    editing: Boolean,
    selected: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectionFeedback(editing, selected)
            .clip(AppShapes.standard)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surface,
                AppShapes.standard
            )
            .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, AppShapes.standard) else Modifier)
            .combinedClickable(
                onClick = onOpen,
                onLongClickLabel = stringResource(R.string.bookmark_edit),
                onLongClick = if (editing) null else onSelect
            )
            .semantics { role = Role.Button }
            .padding(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        AppNovelCover(
            coverUrl = cover.url,
            coverState = cover.state,
            title = validNovelTitle(bookmark.novelName, bookmark.novelId, bookmark.chapterUrl, bookmark.chapterName).ifBlank { stringResource(R.string.download_unknown_novel) },
            modifier = Modifier.size(width = 56.dp, height = 76.dp)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(validNovelTitle(bookmark.novelName, bookmark.novelId, bookmark.chapterUrl, bookmark.chapterName).ifBlank { stringResource(R.string.download_unknown_novel) }, style = AppTypography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val excerpt = bookmark.excerpt?.takeIf { it.isNotBlank() }
            Text(bookmark.chapterName, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.primary,
                maxLines = if (excerpt == null) 2 else 1, overflow = TextOverflow.Ellipsis)
            if (excerpt != null) Text(excerpt, style = AppTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary.copy(alpha = .07f),
                    AppShapes.compact).padding(AppSpacing.sm))
        }
        if (editing) {
            Box(Modifier.size(AppTouchTarget.minimum), contentAlignment = Alignment.Center) {
                Checkbox(checked = selected, onCheckedChange = null)
            }
        } else {
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.bookmark_remove))
            }
        }
    }
}

private class BookmarksPageModel : AppStateViewModel<BookmarksPageModel.State>(State.Loading) {
    sealed class State {
        data object Loading : State()
        data class Result(val bookmarks: List<LocalBookmark>) : State()
        data object Error : State()
    }

    private var loadStarted = false
    private val resolvedCovers = mutableStateMapOf<String, CoverSource>()

    fun load() {
        if (loadStarted) return
        loadStarted = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                coroutineScope {
                    val coverRows = MutableStateFlow<List<LocalBookmark>?>(null)
                    launch {
                        // Cancellation waits for an in-progress synchronous copy to leave before
                        // starting the next batch, independently of the database observer.
                        coverRows.filterNotNull().collectLatest { ensureCovers(it) }
                    }
                    PresentationAccess.database.bookmarkDao().observeAll().collect { bookmarks ->
                        mutableState.value = State.Result(bookmarks)
                        coverRows.value = bookmarks
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadStarted = false
                mutableState.value = State.Error
                AppLogger.e("BookmarksPageModel", "Failed to load local bookmarks", e)
            }
        }
    }

    private suspend fun ensureCovers(bookmarks: List<LocalBookmark>) {
        for (bookmark in bookmarks.distinctBy {
            BookmarkCoverStore.cleanNovelId(it.novelId, it.chapterUrl)
        }) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val cleanId = BookmarkCoverStore.cleanNovelId(bookmark.novelId, bookmark.chapterUrl)
            val cover = try {
                val uri = BookmarkCoverStore.getCoverUri(bookmark.novelId, bookmark.chapterUrl)
                    ?: BookmarkCoverStore.saveCoverFromCacheOrDownload(
                        novelId = bookmark.novelId,
                        chapterUrl = bookmark.chapterUrl
                    )
                // A missing local copy says nothing about the site's actual cover.
                CoverSource.fromUrl(uri, CoverState.Failed(CoverFailure.UNAVAILABLE))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                CoverSource(state = CoverState.Failed(error.coverFailure()))
            }
            withContext(Dispatchers.Main) {
                resolvedCovers[cleanId] = cover
            }
        }
    }

    fun coverFor(bookmark: LocalBookmark): CoverSource {
        val cleanId = BookmarkCoverStore.cleanNovelId(bookmark.novelId, bookmark.chapterUrl)
        return resolvedCovers[cleanId] ?: CoverSource(state = CoverState.Resolving)
    }

    fun retry() {
        loadStarted = false
        mutableState.value = State.Loading
        load()
    }

    fun delete(bookmarks: List<LocalBookmark>, onComplete: (Boolean) -> Unit) {
        if (bookmarks.isEmpty()) {
            onComplete(true)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                PresentationAccess.database.bookmarkDao().deleteAll(bookmarks)
                bookmarks.forEach { bookmark ->
                    runCatching { BookmarkCoverStore.cleanupIfUnused(bookmark.novelId, bookmark.chapterUrl) }
                        .onFailure { AppLogger.w("BookmarksPageModel", "Failed to clean up bookmark cover", it) }
                }
                withContext(Dispatchers.Main) { onComplete(true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("BookmarksPageModel", "Failed to delete local bookmark", e)
                withContext(Dispatchers.Main) { onComplete(false) }
            }
        }
    }
}
