package com.breakyuna.esjzone.ui.page

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.breakyuna.esjzone.ui.designsystem.selectionFeedback
import com.breakyuna.esjzone.ui.designsystem.AppDialog
import com.breakyuna.esjzone.ui.designsystem.inkLandscape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.AndroidRuntimeException
import com.breakyuna.esjzone.ui.designsystem.wideListColumns
import com.breakyuna.esjzone.ui.designsystem.PreserveAdaptiveListAnchor
import com.breakyuna.esjzone.ui.designsystem.adaptiveItems
import com.breakyuna.esjzone.novellibrary.novel.validNovelTitle

import androidx.lifecycle.viewModelScope

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.breakyuna.esjzone.ui.designsystem.AppSelectionReveal
import com.breakyuna.esjzone.ui.designsystem.AppAnimatedTitle
import com.breakyuna.esjzone.ui.designsystem.contentArrival
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.designsystem.accountContentWidth
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.offline.DownloadedNovelSummary
import com.breakyuna.esjzone.storage.UserStorage
import com.breakyuna.esjzone.novellibrary.novel.CoverState
import com.breakyuna.esjzone.ui.component.AppNovelCover
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.LoadingSkeleton
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay

/** Local download inventory. Deleting it never touches bookshelf/history/bookmarks. */
object DownloadPage : AppDestination {
    private fun readResolve(): Any = DownloadPage
    override val key: String = "DownloadPage"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navigator: AppNavigator) {
        val context = LocalContext.current
        val activity = LocalActivity.current
        val scope = rememberCoroutineScope()
        val model = rememberAppViewModel { DownloadPageModel() }
        val state by model.state.collectAsStateWithLifecycle()
        val scanModel = rememberAppViewModel { StorageLocationModel() }
        val scanState by scanModel.state.collectAsStateWithLifecycle()
        val transfer by PresentationAccess.storage.transfer.collectAsStateWithLifecycle()
        val activeLocation by PresentationAccess.storage.activeLocation.collectAsStateWithLifecycle()
        val migrationLocked by PresentationAccess.downloads.migrating.collectAsStateWithLifecycle()
        val snackbarHost = remember { SnackbarHostState() }
        val folderUnavailable = stringResource(R.string.storage_open_folder_unavailable)
        val folderOpenFailed = stringResource(R.string.storage_open_folder_failed)
        val scanResult = scanState.result?.let { stringResource(it) }
        LaunchedEffect(scanState.result) {
            if (scanState.result == R.string.storage_reindex_done) model.refresh()
            if (scanResult != null) {
                snackbarHost.showSnackbar(scanResult)
                scanModel.dismissResult()
            }
        }
        val adult by PresentationAccess.settings.adult
        val feedback = LocalHapticFeedback.current
        var editing by rememberSaveable { mutableStateOf(false) }
        var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
        var pendingDelete by remember { mutableStateOf<List<String>>(emptyList()) }
        var deleteFromSelection by remember { mutableStateOf(false) }
        var showDelete by remember { mutableStateOf(false) }
        var deleteFailed by remember { mutableStateOf(false) }
        val deleteDone = stringResource(R.string.download_delete_done)
        val deleteOutcome by model.deleteOutcome.collectAsStateWithLifecycle()

        val titleChanges by com.breakyuna.esjzone.database.NovelTitleRepository.titleChanges.collectAsStateWithLifecycle()
        val downloadChanges by PresentationAccess.downloads.changes.collectAsStateWithLifecycle()
        val entries = (state as? DownloadPageModel.State.Content)?.novels.orEmpty().filter { adult || !it.manifest.isAdult }
        val deleting = (state as? DownloadPageModel.State.Content)?.deleting == true
        LaunchedEffect(activeLocation, titleChanges, downloadChanges, deleting) {
            if (!deleting) model.refresh()
        }
        LaunchedEffect(entries) { selected = selected.intersect(entries.mapTo(LinkedHashSet()) { it.novelUrl }) }
        LaunchedEffect(deleteOutcome, deleting) {
            val outcome = deleteOutcome ?: return@LaunchedEffect
            if (deleting) return@LaunchedEffect
            model.consumeDeleteOutcome(outcome.id)
            if (state is DownloadPageModel.State.Content) {
                val succeeded = outcome.requested.toSet() - outcome.failed.toSet()
                pendingDelete = outcome.failed
                deleteFailed = outcome.failed.isNotEmpty()
                showDelete = deleteFailed
                if (editing) {
                    selected = selected - succeeded
                    if (outcome.fromSelection && !deleteFailed) editing = false
                }
                if (!deleteFailed) snackbarHost.showSnackbar(deleteDone)
            } else {
                showDelete = false
                editing = false
                selected = emptySet()
            }
        }
        BackHandler(enabled = editing && !showDelete) {
            if (!deleting) { editing = false; selected = emptySet() }
        }

        fun requestDelete(urls: Collection<String>, fromSelection: Boolean) {
            deleteFailed = false
            deleteFromSelection = fromSelection
            pendingDelete = urls.distinct().filter(String::isNotBlank)
            showDelete = pendingDelete.isNotEmpty()
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                TopAppBar(
                    title = { AppAnimatedTitle(if (editing) "${stringResource(R.string.download_edit)} (${selected.size})" else stringResource(R.string.downloads), style = AppTypography.titleLarge) },
                    navigationIcon = { BackIconButton { if (editing) { editing = false; selected = emptySet() } else navigator.pop() } },
                    actions = {
                        AnimatedContent(
                            targetState = editing,
                            transitionSpec = { fadeIn(tween(AppMotion.standard)) togetherWith fadeOut(tween(AppMotion.quick)) },
                            label = "SelectionActions"
                        ) { displayedEditing ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (displayedEditing) {
                                    IconButton(onClick = { selected = if (selected.size == entries.size) emptySet() else entries.mapTo(LinkedHashSet()) { it.novelUrl } }, enabled = entries.isNotEmpty() && !deleting && !migrationLocked) {
                                        Icon(Icons.Filled.SelectAll, stringResource(R.string.download_select_all))
                                    }
                                    IconButton(onClick = { requestDelete(selected, fromSelection = true) }, enabled = selected.isNotEmpty() && !deleting && !migrationLocked) {
                                        Icon(Icons.Filled.DeleteOutline, stringResource(R.string.download_delete_selected), tint = MaterialTheme.colorScheme.error)
                                    }
                                    IconButton(onClick = { editing = false; selected = emptySet() }, enabled = !deleting) {
                                        Icon(Icons.Filled.Done, stringResource(R.string.download_edit_done))
                                    }
                                } else {
                                    TooltipBox(
                                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                        tooltip = { PlainTooltip { Text(stringResource(R.string.storage_reindex)) } },
                                        state = rememberTooltipState()
                                    ) {
                                        IconButton(onClick = scanModel::reindex, enabled = !scanState.busy && !deleting && !transfer.running) {
                                            if (scanState.busy) {
                                                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(Icons.Filled.Refresh, stringResource(R.string.storage_reindex))
                                            }
                                        }
                                    }
                                    IconButton(onClick = { editing = true }, enabled = entries.isNotEmpty() && !scanState.busy && !migrationLocked) { Icon(Icons.Filled.Edit, stringResource(R.string.download_edit)) }
                                    TooltipBox(
                                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                        tooltip = { PlainTooltip { Text(stringResource(R.string.storage_open_folder)) } },
                                        state = rememberTooltipState()
                                    ) {
                                        IconButton(onClick = {
                                            // Use the committed root while a different destination is migrating.
                                            val location = PresentationAccess.storage.activeLocation.value
                                            val failure = if (location.isBlank() || location == UserStorage.PRIVATE_LOCATION) {
                                                folderUnavailable
                                            } else try {
                                                val tree = Uri.parse(location)
                                                val folder = DocumentsContract.buildDocumentUriUsingTree(
                                                    tree, DocumentsContract.getTreeDocumentId(tree)
                                                )
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(folder, DocumentsContract.Document.MIME_TYPE_DIR)
                                                    // Child-list and child-document URIs share the tree prefix,
                                                    // not the root document URI used to open the folder.
                                                    clipData = ClipData.newRawUri("shared-folder", tree)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                                        Intent.FLAG_GRANT_PREFIX_URI_PERMISSION)
                                                    if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                (activity ?: context).startActivity(intent)
                                                null
                                            } catch (_: ActivityNotFoundException) {
                                                folderOpenFailed
                                            } catch (_: SecurityException) {
                                                folderOpenFailed
                                            } catch (_: IllegalArgumentException) {
                                                folderOpenFailed
                                            } catch (_: AndroidRuntimeException) {
                                                folderOpenFailed
                                            }
                                            if (failure != null) scope.launch { snackbarHost.showSnackbar(failure) }
                                        }) {
                                            Icon(Icons.Filled.FolderOpen, stringResource(R.string.storage_open_folder))
                                        }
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
            Column(Modifier.fillMaxSize().padding(padding)) {
                StorageTransferStatus(transfer, onRetry = scanModel::retryTransfer)
                when (val current = state) {
                    DownloadPageModel.State.Loading -> LoadingSkeleton(Modifier.fillMaxWidth(), stringResource(R.string.downloads))
                    is DownloadPageModel.State.Error -> ErrorState(
                        title = stringResource(R.string.load_client_error),
                        message = current.message.ifBlank { stringResource(R.string.load_client_error) },
                        retryLabel = stringResource(R.string.retry),
                        onRetry = model::refresh,
                        modifier = Modifier.fillMaxSize().accountContentWidth()
                    )
                    is DownloadPageModel.State.Content -> if (entries.isEmpty()) {
                        EmptyState(
                            title = stringResource(R.string.download_empty),
                            message = stringResource(R.string.download_empty_hint),
                            modifier = Modifier.fillMaxSize().accountContentWidth()
                        )
                    } else {
                        DownloadList(
                            novels = entries,
                            selected = selected,
                            editing = editing,
                            deleting = deleting || migrationLocked,
                            onToggle = { url ->
                                if (editing) {
                                    feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selected = if (url in selected) selected - url else selected + url
                                } else {
                                    selected = setOf(url)
                                    editing = true
                                }
                            },
                            onDelete = { requestDelete(listOf(it), fromSelection = false) },
                            onOpen = { navigator.pushIfNotCurrent(DownloadedNovelPage(it)) },
                            modifier = Modifier.fillMaxSize().accountContentWidth()
                        )
                    }
                }
            }
        }

        AppDialog(
            visible = showDelete,
            onDismissRequest = { showDelete = false },
            title = stringResource(R.string.download_delete_title, pendingDelete.size),
            message = stringResource(R.string.download_delete_confirm),
            confirmLabel = stringResource(R.string.download_delete_confirm_action),
            dismissLabel = stringResource(android.R.string.cancel),
            destructive = true,
            busy = deleting,
            confirmEnabled = !migrationLocked && pendingDelete.isNotEmpty(),
            error = if (deleteFailed) stringResource(R.string.download_delete_failed) else null,
            onConfirm = {
                deleteFailed = false
                model.delete(pendingDelete, fromSelection = deleteFromSelection)
            }
        )
    }
}

@Composable
private fun DownloadList(
    novels: List<DownloadedNovelSummary>,
    selected: Set<String>,
    editing: Boolean,
    deleting: Boolean,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val columns = wideListColumns()
    val totalBytes = remember(novels) { novels.sumOf { it.storageBytes } }
    val listState = rememberLazyGridState()
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = listState,
        modifier = modifier.contentArrival(),
        contentPadding = PaddingValues(AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)
    ) {
        item(key = "download_summary", contentType = "download_summary", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(R.string.download_total_summary, novels.size, if (novels.any { it.storageBytes < 0 }) stringResource(R.string.storage_size_calculating) else formatBytes(totalBytes)),
                style = AppTypography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().clip(AppShapes.prominent)
                    .background(MaterialTheme.colorScheme.surface).inkLandscape().padding(AppSpacing.xl)
            )
        }
        items(novels, key = { it.novelUrl }, contentType = { "download" }) { summary ->
            DownloadCard(
                summary, editing, summary.novelUrl in selected, deleting,
                { onToggle(summary.novelUrl) }, { onDelete(summary.novelUrl) },
                { onOpen(summary.novelUrl) },
                if (LocalReduceMotion.current) Modifier else Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun DownloadCard(
    summary: DownloadedNovelSummary,
    editing: Boolean,
    selected: Boolean,
    deleting: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectionFeedback(editing, selected)
            .clip(AppShapes.standard)
            .then(
                if (selected) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), AppShapes.standard)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.62f), AppShapes.standard)
                } else {
                    Modifier.background(MaterialTheme.colorScheme.surface, AppShapes.standard)
                }
            )
            .combinedClickable(
                enabled = !deleting,
                onClick = if (editing) onToggle else onOpen,
                onLongClickLabel = stringResource(R.string.download_edit),
                onLongClick = if (editing) null else onToggle
            )
            .semantics { if (editing) role = Role.Button }
            .padding(AppSpacing.md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        AppSelectionReveal(editing) { Checkbox(checked = selected, onCheckedChange = null, enabled = !deleting) }
        AppNovelCover(
            coverUrl = summary.coverUrl,
            coverState = if (summary.coverUrl.isBlank()) CoverState.Unknown else null,
            title = validNovelTitle(summary.novelName, novelUrl = summary.novelUrl),
            modifier = Modifier.size(width = 64.dp, height = 88.dp)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(validNovelTitle(summary.novelName, novelUrl = summary.novelUrl).ifBlank { stringResource(R.string.download_unknown_novel) }, style = AppTypography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (summary.manifest.catalogComplete && summary.manifest.chapters.isNotEmpty()) {
                LinearProgressIndicator(
                    progress = { (summary.downloadedChapterCount.toFloat() / summary.manifest.chapters.size).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs)
                )
            }
            if (summary.manifest.pendingImageChapterCount > 0) Text(
                stringResource(R.string.novel_download_pending_images_count, summary.manifest.pendingImageChapterCount),
                style = AppTypography.bodyMedium)
            Text(if (summary.manifest.catalogComplete) stringResource(R.string.local_download_count, summary.downloadedChapterCount, summary.manifest.chapters.size)
                else stringResource(R.string.download_chapters_count, summary.downloadedChapterCount), style = AppTypography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text(if (summary.storageBytes < 0) stringResource(R.string.storage_size_calculating) else formatBytes(summary.storageBytes), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (editing) IconButton(onClick = onDelete, enabled = !deleting) { Icon(Icons.Filled.DeleteOutline, stringResource(R.string.download_delete), tint = MaterialTheme.colorScheme.error) }
    }
}

private class DownloadPageModel : AppStateViewModel<DownloadPageModel.State>(State.Loading) {
    sealed class State {
        data object Loading : State()
        data class Content(val novels: List<DownloadedNovelSummary>, val deleting: Boolean = false) : State()
        data class Error(val message: String) : State()
    }

    data class DeleteOutcome(
        val id: Long,
        val requested: List<String>,
        val failed: List<String>,
        val fromSelection: Boolean
    )

    private var refreshJob: Job? = null
    private val refreshLock = Any()
    private var refreshGeneration = 0L
    private var deleteGeneration = 0L
    private val mutableDeleteOutcome = MutableStateFlow<DeleteOutcome?>(null)
    val deleteOutcome: StateFlow<DeleteOutcome?> = mutableDeleteOutcome.asStateFlow()

    fun consumeDeleteOutcome(id: Long) {
        if (mutableDeleteOutcome.value?.id == id) mutableDeleteOutcome.value = null
    }

    private fun publish(generation: Long, state: State) = synchronized(refreshLock) {
        if (generation == refreshGeneration) mutableState.value = state
    }

    fun refresh() { startRefresh(allowDeleting = false) }

    private fun startRefresh(allowDeleting: Boolean) {
        synchronized(refreshLock) {
            if (!allowDeleting && (mutableState.value as? State.Content)?.deleting == true) return
            val generation = ++refreshGeneration
            refreshJob?.cancel()
            if (mutableState.value !is State.Content) mutableState.value = State.Loading
            refreshJob = viewModelScope.launch(Dispatchers.IO) {
                try {
                    val context = currentCoroutineContext()
                    val previous = (mutableState.value as? State.Content)?.novels.orEmpty().associateBy { it.novelUrl }
                    val metadata = PresentationAccess.downloads.listDownloadedMetadata { context.ensureActive() }
                    ensureActive()
                    publish(generation, State.Content(metadata.map { row ->
                        previous[row.novelUrl]?.takeIf { it.manifest == row.manifest } ?: row
                    }))
                    // Keep counts/status live, but coalesce expensive exact-size scans during downloads.
                    delay(500)
                    val novels = runInterruptible {
                        PresentationAccess.downloads.listDownloadedNovels(
                            onMetadata = {
                                context.ensureActive()
                                publish(generation, State.Content(it))
                            },
                            checkActive = { context.ensureActive() }
                        )
                    }
                    ensureActive()
                    publish(generation, State.Content(novels))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLogger.e("DownloadPageModel", "Failed to list downloaded novels", e)
                    publish(generation, State.Error(e.message.orEmpty()))
                }
            }
        }
    }

    fun delete(urls: Iterable<String>, fromSelection: Boolean): Boolean {
        val targets = urls.distinct().filter(String::isNotBlank)
        if (targets.isEmpty()) return false
        val outcomeId: Long
        synchronized(refreshLock) {
            val current = mutableState.value as? State.Content ?: return false
            if (current.deleting) return false
            ++refreshGeneration
            outcomeId = ++deleteGeneration
            refreshJob?.cancel()
            mutableState.value = current.copy(deleting = true)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val failed = mutableListOf<String>()
            for (url in targets) {
                val ok = try {
                    PresentationAccess.downloads.delete(url)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLogger.e("DownloadPageModel", "Failed to delete downloaded novel: $url", e)
                    false
                }
                if (!ok) failed += url
            }
            startRefresh(allowDeleting = true)
            mutableDeleteOutcome.value = DeleteOutcome(outcomeId, targets, failed, fromSelection)
        }
        return true
    }
}
