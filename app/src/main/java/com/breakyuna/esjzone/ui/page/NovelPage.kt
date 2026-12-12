package com.breakyuna.esjzone.ui.page
import com.breakyuna.esjzone.ui.designsystem.contentArrival
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.animation.core.snap
import com.breakyuna.esjzone.ui.designsystem.AppDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.platform.testTag
import com.breakyuna.esjzone.ui.designsystem.AppLayout
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.fillMaxHeight
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.network.features.getChapterDetail
import com.breakyuna.esjzone.network.cancellablePageRequest

import android.annotation.SuppressLint
import android.content.Context
import java.io.File
import java.io.IOException
import java.io.OutputStream
import android.content.Intent
import android.net.Uri
import com.breakyuna.esjzone.ui.designsystem.GlobalToast as Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import com.breakyuna.esjzone.network.features.unlockPasswordProtectedChapter
import com.breakyuna.esjzone.ui.navigation.rememberSharedCoverOrigin
import com.breakyuna.esjzone.ui.navigation.SharedCoverOrigin
import com.breakyuna.esjzone.ui.navigation.novelCoverDestination
import com.breakyuna.esjzone.ui.navigation.LocalContainerTransformScope
import com.breakyuna.esjzone.ui.navigation.LocalHomeCarouselTransformTarget
import com.breakyuna.esjzone.ui.navigation.HomeCarouselElement
import com.breakyuna.esjzone.ui.navigation.homeCarouselSharedElement
import com.breakyuna.esjzone.ui.navigation.homeCarouselForeground
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.novellibrary.novel.CoverSource
import com.breakyuna.esjzone.novellibrary.novel.CoverState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.database.BookshelfRepository
import com.breakyuna.esjzone.database.BookmarkCoverStore
import com.breakyuna.esjzone.database.entity.BookshelfEntry
import com.breakyuna.esjzone.database.entity.LocalReadingActivity
import com.breakyuna.esjzone.database.entity.BookshelfSyncState
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.database.BookshelfCoverStore
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.novellibrary.component.ChapterItem
import com.breakyuna.esjzone.novellibrary.component.TextComponent
import com.breakyuna.esjzone.novellibrary.component.VisibleChapterItem
import com.breakyuna.esjzone.novellibrary.component.VisibleChapterGroup
import com.breakyuna.esjzone.novellibrary.component.initiallyExpandedChapterKeys
import com.breakyuna.esjzone.novellibrary.component.visibleChapterRows
import com.breakyuna.esjzone.novellibrary.novel.DetailedNovel
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.Novel
import com.breakyuna.esjzone.novellibrary.novel.preview
import com.breakyuna.esjzone.offline.BackgroundDownloadStatus
import com.breakyuna.esjzone.offline.DownloadProgress
import com.breakyuna.esjzone.offline.DownloadedChapterRecord
import com.breakyuna.esjzone.offline.DownloadedNovelManifest
import com.breakyuna.esjzone.offline.NovelDownloadManager
import com.breakyuna.esjzone.offline.NovelExporter
import com.breakyuna.esjzone.storage.StorageMigrationBusyException
import com.breakyuna.esjzone.storage.StorageFile
import com.breakyuna.esjzone.ui.component.AppSectionTitle
import com.breakyuna.esjzone.ui.component.Description
import com.breakyuna.esjzone.ui.component.SelectableProse
import com.breakyuna.esjzone.ui.component.copyPlainText
import com.breakyuna.esjzone.ui.designsystem.LocalGlobalScript
import com.breakyuna.esjzone.ui.reader.ReaderScriptConverter
import com.breakyuna.esjzone.novellibrary.novel.copyText
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppLottieAsset
import com.breakyuna.esjzone.ui.designsystem.AppLottieState
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.AppTouchTarget
import com.breakyuna.esjzone.ui.designsystem.appSemanticColors
import com.breakyuna.esjzone.ui.designsystem.appStateColors
import com.breakyuna.esjzone.ui.designsystem.AppWindowSizeClass
import com.breakyuna.esjzone.ui.designsystem.rememberAppAdaptiveMetrics
import com.breakyuna.esjzone.ui.designsystem.AppImageViewer
import com.breakyuna.esjzone.ui.product.NovelCoverModel
import com.breakyuna.esjzone.ui.product.NovelHero
import com.breakyuna.esjzone.ui.product.NovelMetadataModel
import com.breakyuna.esjzone.ui.product.NovelMetricModel
import com.breakyuna.esjzone.ui.product.NovelTag
import com.breakyuna.esjzone.ui.product.NovelTagModel
import com.breakyuna.esjzone.ui.product.LoadingSkeleton
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.OfflineState
import com.breakyuna.esjzone.ui.navigation.BooleanStateHolder
import com.breakyuna.esjzone.ui.navigation.ChapterStateHolder
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.LegacyRoute
import com.breakyuna.esjzone.ui.navigation.token
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class NovelPage(
    private val novel: Novel,
    private val history: ChapterStateHolder = ChapterStateHolder(),
    private val favorite: BooleanStateHolder = BooleanStateHolder()
) : AppDestination {

    override val navKey = AppNavKey.Legacy(LegacyRoute.Novel(EsjzoneUrls.canonicalPageKey(novel.url).ifBlank { novel.name.trim() }))

    override val key: String get() = navKey.route.token()

    @Composable
    override fun Content(navigator: AppNavigator) {
        val sourceCover = rememberSharedCoverOrigin(novel.url, releaseOnDispose = true)
        val authorization = LocalAuthorization.current
        val context = LocalContext.current
        val screenModel = rememberAppViewModel { NovelPageModel(authorization, novel) }
        val commentModel = rememberAppViewModel { CommentPageModel(authorization, novel.url) }
        val detailListState = rememberLazyListState()
        val state by rememberNovelDetailPresentationState(screenModel.state)
        val transitionSettled = rememberPageTransitionSettled()
        val cleanupState by screenModel.cleanupState.collectAsStateWithLifecycle()
        val snackbar = remember { SnackbarHostState() }
        val refreshFailure = (state as? NovelPageModel.State.Result)?.refreshFailure
        val removedRemotely = (state as? NovelPageModel.State.Result)?.removedRemotely == true
        val refreshFailedMessage = stringResource(R.string.member_refresh_failed)
        val retryLabel = stringResource(R.string.retry)
        LaunchedEffect(removedRemotely) {
            if (removedRemotely) commentModel.markNovelRemoved()
        }
        LaunchedEffect(refreshFailure) {
            if (refreshFailure != null && snackbar.showSnackbar(
                    message = refreshFailedMessage, actionLabel = retryLabel
                ) == SnackbarResult.ActionPerformed) screenModel.retry()
        }
        val cleanupPrompt = stringResource(R.string.novel_local_cleanup_prompt)
        val cleanupAction = stringResource(R.string.novel_local_cleanup_action)
        val cleanupBusy = stringResource(R.string.novel_local_cleanup_busy)
        val cleanupDone = stringResource(R.string.novel_local_cleanup_done)
        val cleanupFailed = stringResource(R.string.novel_local_cleanup_failed)
        LaunchedEffect(cleanupState) {
            when (cleanupState) {
                NovelPageModel.CleanupState.Idle -> snackbar.currentSnackbarData?.dismiss()
                NovelPageModel.CleanupState.Offered, NovelPageModel.CleanupState.Failed -> {
                    val result = snackbar.showSnackbar(
                        message = if (cleanupState == NovelPageModel.CleanupState.Failed) cleanupFailed else cleanupPrompt,
                        actionLabel = cleanupAction,
                        withDismissAction = true,
                        duration = SnackbarDuration.Indefinite
                    )
                    if (result == SnackbarResult.ActionPerformed) screenModel.clearLocalContent()
                    else screenModel.dismissCleanup()
                }
                NovelPageModel.CleanupState.Cleaning -> snackbar.showSnackbar(
                    message = cleanupBusy,
                    duration = SnackbarDuration.Indefinite
                )
                NovelPageModel.CleanupState.Completed -> snackbar.showSnackbar(cleanupDone)
            }
        }
        val localShelfEntry by remember(authorization, novel.url) {
            BookshelfRepository.observeEntry(authorization, novel.url)
        }.collectAsStateWithLifecycle(initialValue = null)
        LaunchedEffect(localShelfEntry != null) {
            if (localShelfEntry != null) screenModel.noteLocalShelfEntry()
        }
        val detailed = (state as? NovelPageModel.State.Result)?.detailed
        val readingId = detailed?.id()?.takeIf(String::isNotBlank)
            ?: BookshelfRepository.novelIdFor(novel.url)
        val readingUrl = detailed?.url ?: novel.url
        val localReading by remember(readingId, readingUrl) {
            PresentationAccess.database.localReadingActivityDao()
                .observeLatestForIdentity(readingId, readingUrl)
        }.collectAsStateWithLifecycle(initialValue = null)
        var downloaded by remember(novel.url) { mutableStateOf<DownloadedNovelManifest?>(null) }
        val downloadChanges by remember(novel.url) {
            PresentationAccess.downloads.observeNovelChanges(novel.url)
        }.collectAsStateWithLifecycle(initialValue = 0L)
        LaunchedEffect(novel.url, downloadChanges) {
            downloaded = withContext(Dispatchers.IO) {
                PresentationAccess.downloads.manifest(novel.url)
            }
        }
        var heroScrolledAway by remember(novel.url) { mutableStateOf(false) }
        var showMoreActions by rememberSaveable(novel.url) { mutableStateOf(false) }
        var exportFormat by rememberSaveable(novel.url) { mutableStateOf<NovelExportFormat?>(null) }
        var exportSelection by rememberSaveable(novel.url, stateSaver = DownloadChapterSelectionSaver) {
            mutableStateOf(emptySet<String>())
        }
        val detailedForExport = (state as? NovelPageModel.State.Result)?.detailed

        fun export(uri: Uri?, format: NovelExportFormat) {
            if (uri == null) return
            val detailed = detailedForExport
            // The page may have been recreated (process death) while the picker
            // was open; the document now exists, so remove it instead of leaving 0 bytes.
            if (detailed == null) {
                NovelExport.discard(uri, "${novel.name} as ${format.name}")
                return
            }
            val selected = exportSelection
            val shelfEntry = localShelfEntry
            val previewCoverUrl = detailPreviewCoverUrl(novel, sourceCover)
            NovelExport.start(uri, "${detailed.name} as ${format.name}") { output, checkActive ->
                writeNovelExport(detailed, output, format, selected, shelfEntry, previewCoverUrl, checkActive)
            }
        }

        fun requestExport(format: NovelExportFormat) {
            // One export at a time: a second picker would create a document we must then discard.
            if (NovelExport.isExporting.value) {
                Toast.makeText(context, R.string.novel_export_busy, Toast.LENGTH_SHORT).show()
            } else {
                exportFormat = format
            }
        }

        // Register launchers from the screen composition, not from a LazyColumn
        // item subcomposition.  The latter may not carry the ActivityResult
        // registry owner on some Android/Compose combinations.
        val txtLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri -> export(uri, NovelExportFormat.TXT) }
        val epubLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/epub+zip")
        ) { uri -> export(uri, NovelExportFormat.EPUB) }

        exportFormat?.let { format ->
            detailedForExport?.let { detailed ->
                ExportChapterSelectionDialog(
                    novelUrl = detailed.url,
                    title = stringResource(if (format == NovelExportFormat.TXT)
                        R.string.novel_export_txt else R.string.novel_export_epub),
                    initialSelection = exportSelection.takeIf { it.isNotEmpty() },
                    onDismiss = { exportFormat = null },
                    onExport = { selected ->
                        exportSelection = selected
                        exportFormat = null
                        when (format) {
                            NovelExportFormat.TXT -> txtLauncher.launch(NovelExporter.suggestedFileName(detailed.name, "txt"))
                            NovelExportFormat.EPUB -> epubLauncher.launch(NovelExporter.suggestedFileName(detailed.name, "epub"))
                        }
                    }
                )
            }
        }

        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                RebuiltDetailTopBar(
                    title = detailed?.name?.takeIf(String::isNotBlank) ?: novel.name,
                    showTitle = heroScrolledAway && state !is NovelPageModel.State.Error && state !is NovelPageModel.State.Removed,
                    onBack = { navigator.pop() },
                    onOpenExternal = {
                        openSystemBrowser(
                            context,
                            (state as? NovelPageModel.State.Result)?.detailed?.sourceUrl
                                ?.takeIf(String::isNotBlank)
                                ?: EsjzoneUrls.resolve(novel.url)
                        )
                    },
                    onMore = { showMoreActions = true }
                )

                val detailItems: NovelDetailContent = when (val snapshot = state) {
                    NovelPageModel.State.Loading -> {
                        NovelDetailContent(overview = {
                            item(key = "detail-loading", contentType = "loading") {
                                // A window-anchored shimmer drifts against the sliding page; start it once settled.
                                LoadingSkeleton(modifier = Modifier.fillMaxWidth(), animated = transitionSettled.value)
                            }
                        })
                    }
                    is NovelPageModel.State.Error, NovelPageModel.State.Removed -> NovelDetailContent()

                    is NovelPageModel.State.Result -> {
                        val detailed = snapshot.detailed
                        val chapterList = detailed.chapterList
                        val historyState = history.state()
                        val hasHistory = chapterList.hasHistory || historyState.value != null || localReading != null
                        val favoriteState = favorite.state()
                        var rememberedFavorite by rememberSaveable(novel.url) {
                            mutableStateOf(localShelfEntry?.visible ?: (favoriteState.value || detailed.isFavorite))
                        }
                        var descriptionExpanded by rememberSaveable(novel.url) {
                            mutableStateOf(false)
                        }
                        var showAllChapters by rememberSaveable(novel.url) {
                            mutableStateOf(false)
                        }
                        var chaptersDescending by rememberSaveable(novel.url) { mutableStateOf(false) }
                        val expandedChapterGroups = rememberSaveable(novel.url, snapshot.fromDownload) {
                            mutableStateOf(initiallyExpandedChapterKeys(chapterList.items))
                        }
                        val visibleRows = remember(chapterList, expandedChapterGroups.value, chaptersDescending) {
                            visibleChapterRows(chapterList.items, expandedChapterGroups.value, descending = chaptersDescending)
                        }
                        LaunchedEffect(chapterList, localReading) {
                            // A downloaded first chapter is a fallback, not a reading-history marker.
                            // Leave the holder empty so a later server history marker can still take effect.
                            if (historyState.value == null && chapterList.hasHistory) {
                                historyState.value = chapterList.toRead
                            }
                        }

                        LaunchedEffect(detailed, snapshot.fromDownload, snapshot.refreshing, localShelfEntry?.visible) {
                            // A local row is authoritative for the visual toggle;
                            // the detail response only supplements missing metadata.
                            if (!snapshot.fromDownload && (localShelfEntry?.visible == true || detailed.isFavorite)) {
                                screenModel.seedFavoriteMetadata(
                                    author = detailed.author,
                                    coverUrl = detailed.coverUrl,
                                    isAdult = detailed.isAdult,
                                    remoteFavorite = detailed.isFavorite && localShelfEntry == null &&
                                        !snapshot.refreshing && snapshot.refreshFailure == null && !snapshot.removedRemotely
                                )
                            }
                        }
                        LaunchedEffect(localShelfEntry?.operationVersion, localShelfEntry?.visible, detailed.isFavorite) {
                            localShelfEntry?.let {
                                screenModel.noteLocalShelfEntry()
                                favoriteState.value = it.visible
                                rememberedFavorite = it.visible
                            } ?: run {
                                if (!screenModel.hasFavoriteIntent) {
                                    if (screenModel.sawLocalShelfEntry) {
                                        favoriteState.value = false
                                        rememberedFavorite = false
                                    } else if (!snapshot.fromDownload) {
                                        rememberedFavorite = detailed.isFavorite
                                    }
                                }
                            }
                        }

                        novelDetailItems(
                            detailed = detailed,
                            onCommentPageChanged = {
                                detailListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "detail-comments" }
                                    ?.let { detailListState.requestScrollToItem(it.index) }
                            },
                            authorization = authorization,
                            history = history,
                            historyState = historyState,
                            localReading = localReading,
                            hasHistory = hasHistory,
                            onExportTxt = { requestExport(NovelExportFormat.TXT) },
                            onExportEpub = { requestExport(NovelExportFormat.EPUB) },
                            favorite = rememberedFavorite,
                            favoritePending = localShelfEntry?.syncState != null &&
                                localShelfEntry?.syncState != BookshelfSyncState.SYNCED,
                            favoriteFailed = !localShelfEntry?.lastError.isNullOrBlank(),
                            onToggleFavorite = {
                                val next = !rememberedFavorite
                                favoriteState.value = next
                                rememberedFavorite = next
                                screenModel.persistFavorite(next)
                            },
                            descriptionExpanded = descriptionExpanded,
                            onDescriptionExpandedChange = { descriptionExpanded = it },
                            showAllChapters = showAllChapters,
                            onShowAllChaptersChange = { showAllChapters = it },
                            chaptersDescending = chaptersDescending,
                            onToggleChapterOrder = {
                                detailListState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.key == "detail-chapters-heading" }
                                    ?.let { detailListState.requestScrollToItem(it.index) }
                                chaptersDescending = !chaptersDescending
                                showAllChapters = true
                            },
                            onGroupToggle = { key ->
                                expandedChapterGroups.value = expandedChapterGroups.value.toMutableSet().also {
                                    if (!it.add(key)) it.remove(key)
                                }
                            },
                            visibleRows = visibleRows,
                            commentModel = commentModel,
                            navigator = navigator,
                            context = context,
                            downloaded = downloaded,
                            onDownloadedChange = { downloaded = it },
                            removedRemotely = snapshot.removedRemotely
                        )
                    }
                }

                val error = state as? NovelPageModel.State.Error
                if (state is NovelPageModel.State.Removed) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            title = stringResource(R.string.novel_removed_title),
                            message = stringResource(R.string.novel_removed_desc),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (error != null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (error.failure == LoadFailureKind.NETWORK) {
                            OfflineState(modifier = Modifier.fillMaxWidth(), onRetry = screenModel::retry)
                        } else {
                            ErrorState(
                                title = stringResource(R.string.community_load_failed),
                                message = stringResource(R.string.community_empty_guidance),
                                modifier = Modifier.fillMaxWidth(),
                                onRetry = screenModel::retry
                            )
                        }
                    }
                } else {
                    // Keep the list and hero mounted when loading becomes readable content.
                    NovelDetailLayout(
                        hero = {
                            RebuiltNovelHero(novel, detailed, sourceCover, transitionSettled.value) { author ->
                                navigator.pushIfNotCurrent(SearchPage(author, originNovelKey = key))
                            }
                        },
                        onHeroScrolledAway = { heroScrolledAway = it },
                        contentState = detailListState,
                        modifier = Modifier.weight(1f),
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbar,
                                modifier = Modifier
                                    .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm)
                                    .widthIn(max = 560.dp)
                            ) { data ->
                                Snackbar(snackbarData = data, shape = AppShapes.standard)
                            }
                        },
                        overview = detailItems.overview,
                        content = detailItems.chapters
                    )
                }
                if (detailed != null && !removedRemotely) CommentComposerHost(model = commentModel)
            }
        }

        if (showMoreActions) {
            NovelMoreActionsSheet(
                detailed = (state as? NovelPageModel.State.Result)?.detailed,
                onDismiss = { showMoreActions = false },
                onOpenSource = {
                    showMoreActions = false
                    openSystemBrowser(
                        context,
                        (state as? NovelPageModel.State.Result)?.detailed?.sourceUrl
                            ?.takeIf(String::isNotBlank)
                            ?: EsjzoneUrls.resolve(novel.url)
                    )
                },
                onOpenForum = { forumUrl ->
                    showMoreActions = false
                    openSystemBrowser(context, EsjzoneUrls.resolve(forumUrl))
                }
            )
        }

        LaunchedEffect(Unit) { screenModel.getDetail() }
    }
}

@Composable
internal fun NovelDetailLayout(
    hero: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    overview: LazyListScope.() -> Unit = {},
    onHeroScrolledAway: (Boolean) -> Unit = {},
    contentState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit
) {
    val metrics = rememberAppAdaptiveMetrics()
    val wide = appUsesWideLayout()
    val overviewState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val heroState = if (wide) overviewState else contentState
    val showScrollToTop by remember(wide, heroState, contentState) {
        derivedStateOf {
            heroState.firstVisibleItemIndex > 0 ||
                (wide && (contentState.firstVisibleItemIndex > 0 || contentState.firstVisibleItemScrollOffset > 0))
        }
    }
    val reportHeroScrolledAway by rememberUpdatedState(onHeroScrolledAway)
    LaunchedEffect(heroState) {
        snapshotFlow { heroState.firstVisibleItemIndex > 0 }
            .distinctUntilChanged()
            .collect { reportHeroScrolledAway(it) }
    }
    val horizontalPadding = when (metrics.sizeClass) {
        AppWindowSizeClass.Compact -> AppSpacing.lg
        AppWindowSizeClass.Medium -> AppSpacing.md
        AppWindowSizeClass.Expanded -> AppSpacing.lg
    }
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        if (wide) {
            Row(
                Modifier.widthIn(max = AppLayout.wideContentMaxWidth).fillMaxSize().padding(horizontal = AppSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xl)
            ) {
                LazyColumn(
                    state = overviewState,
                    modifier = Modifier.weight(0.42f).fillMaxHeight().testTag("detail-overview-pane"),
                    contentPadding = PaddingValues(bottom = AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    item(key = "detail-hero", contentType = "novel-hero") { hero() }
                    overview()
                }
                LazyColumn(
                    state = contentState,
                    modifier = Modifier.weight(0.58f).fillMaxHeight().testTag("detail-content-pane"),
                    contentPadding = PaddingValues(bottom = AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    content = content
                )
            }
        } else {
            LazyColumn(
                state = contentState,
                modifier = Modifier.testTag("detail-compact-pane")
                    .then(
                        if (metrics.sizeClass != AppWindowSizeClass.Compact) {
                            Modifier.widthIn(max = metrics.contentMaxWidth)
                        } else {
                            Modifier
                        }
                    )
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    bottom = AppSpacing.lg
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                item(key = "detail-hero", contentType = "novel-hero") { hero() }
                overview()
                content()
            }
        }
        // The composer is outside this content area, including its system/IME insets.
        Box(Modifier.align(Alignment.BottomCenter)) { snackbarHost() }
        AnimatedVisibility(
            visible = showScrollToTop,
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(end = AppSpacing.md - 8.dp, bottom = AppSpacing.md - 8.dp),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            // Include the shadow inside the fading layer so it is not clipped to the button bounds.
            Box(Modifier.padding(8.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 4.dp) {
                    IconButton(onClick = {
                        scope.launch { contentState.animateScrollToItem(0) }
                        if (wide) scope.launch { overviewState.animateScrollToItem(0) }
                    }, modifier = Modifier.size(48.dp).testTag("detail-scroll-to-top")) {
                        Icon(Icons.Filled.ArrowUpward, stringResource(R.string.novel_scroll_to_top), modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

private data class NovelDetailContent(
    val overview: LazyListScope.() -> Unit = {},
    val chapters: LazyListScope.() -> Unit = {}
)

@Composable
private fun novelDetailItems(
    detailed: DetailedNovel,
    onCommentPageChanged: () -> Unit,
    authorization: Authorization,
    history: ChapterStateHolder,
    historyState: androidx.compose.runtime.MutableState<com.breakyuna.esjzone.novellibrary.novel.Chapter?>,
    localReading: LocalReadingActivity?,
    hasHistory: Boolean,
    onExportTxt: () -> Unit,
    onExportEpub: () -> Unit,
    favorite: Boolean,
    favoritePending: Boolean,
    favoriteFailed: Boolean,
    onToggleFavorite: () -> Unit,
    descriptionExpanded: Boolean,
    onDescriptionExpandedChange: (Boolean) -> Unit,
    showAllChapters: Boolean,
    onShowAllChaptersChange: (Boolean) -> Unit,
    chaptersDescending: Boolean,
    onToggleChapterOrder: () -> Unit,
    onGroupToggle: (String) -> Unit,
    visibleRows: List<com.breakyuna.esjzone.novellibrary.component.VisibleChapterRow>,
    commentModel: CommentPageModel,
    navigator: AppNavigator,
    context: Context,
    downloaded: DownloadedNovelManifest?,
    onDownloadedChange: (DownloadedNovelManifest?) -> Unit,
    removedRemotely: Boolean = false
): NovelDetailContent {
    val orderedChapters = detailed.chapterList.orderedChapters
    val passwordRequiredChapterKeys = remember(downloaded) {
        downloaded?.pendingPasswordChapters.orEmpty()
            .map { com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) }
            .toSet()
    }
    val localChapter = localReading?.let { activity ->
        orderedChapters.firstOrNull {
            EsjzoneUrls.canonicalPageKey(it.url) == EsjzoneUrls.canonicalPageKey(activity.chapterUrl)
        } ?: activity.chapterUrl.takeIf { it.isNotBlank() }
            ?.let { Chapter(activity.chapterName, it, true) }
    }
    val targetChapter = localChapter ?: historyState.value ?: detailed.chapterList.toRead
    var hasVisualOverflow by remember(detailed.description) {
        mutableStateOf(false)
    }
    val descriptionText = remember(detailed.description) {
        detailed.description.preview(Int.MAX_VALUE)
    }
    val copyDescriptionLabel = stringResource(R.string.novel_description_copy)
    val globalScript = LocalGlobalScript.current
    val hasRichDescription = remember(detailed.description) {
        detailed.description.components.any { it !is TextComponent }
    }
    val isExpandable = hasRichDescription ||
        detailed.description.components.size > 1 ||
        descriptionText.length > 120 ||
        hasVisualOverflow
    val isExpanded = descriptionExpanded || !isExpandable
    val showDescriptionToggle = isExpandable
    val previewChapters = remember(detailed.chapterList, targetChapter) {
        buildList {
            targetChapter?.let(::add)
            orderedChapters.lastOrNull()?.let(::add)
        }.distinctBy { it.url }
    }
    val latestChapter = orderedChapters.lastOrNull()
    val onChapterOpen: (Chapter) -> Unit = remember(detailed, history, orderedChapters, navigator, context) {
        { chapter: Chapter ->
            if (chapter.isExternal) {
                openExternal(context, EsjzoneUrls.resolve(chapter.url))
            } else {
                historyState.value = chapter
                navigator.pushIfNotCurrent(
                    ChapterPage(
                        novelId = detailed.id(),
                        chapter = chapter,
                        history = history,
                        chapterOrder = orderedChapters,
                        chapterOrderComplete = detailed.chapterOrderComplete,
                        novelName = detailed.name,
                        novelUrl = detailed.url,
                        novelCoverUrl = detailed.coverUrl
                    )
                )
            }
        }
    }

    return NovelDetailContent(overview = {
        if (removedRemotely) {
            item(key = "detail-removed-notice", contentType = "novel-removed-notice") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.standard,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.novel_removed_local_only),
                            style = AppTypography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item(key = "detail-actions", contentType = "novel-actions") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                Button(
                    enabled = targetChapter != null,
                    onClick = {
                        targetChapter?.let { chapter ->
                            if (chapter.isExternal) {
                                openExternal(context, EsjzoneUrls.resolve(chapter.url))
                            } else {
                                navigator.pushIfNotCurrent(
                                    ChapterPage(
                                        novelId = detailed.id(),
                                        chapter = chapter,
                                        history = history,
                                        chapterOrder = orderedChapters,
                                        chapterOrderComplete = detailed.chapterOrderComplete,
                                        novelName = detailed.name,
                                        novelUrl = detailed.url,
                                        novelCoverUrl = detailed.coverUrl,
                                        resumeChapterProgress = localReading?.chapterProgress
                                            ?.takeIf { localChapter != null &&
                                                EsjzoneUrls.canonicalPageKey(chapter.url) ==
                                                EsjzoneUrls.canonicalPageKey(localChapter.url) }
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = AppShapes.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f)
                    ),
                    contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(
                            if (hasHistory) R.string.continue_reading else R.string.start_reading
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    NovelFavoriteButton(
                        favorite = favorite,
                        pending = favoritePending,
                        failed = favoriteFailed,
                        onToggle = onToggleFavorite,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    NovelDownloadActions(
                        novel = detailed,
                        authorization = authorization,
                        downloaded = downloaded,
                        onDownloadedChange = onDownloadedChange,
                        onExportTxt = onExportTxt,
                        onExportEpub = onExportEpub,
                        removedRemotely = removedRemotely,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    if (detailed.forumUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                openSystemBrowser(context, EsjzoneUrls.resolve(detailed.forumUrl))
                            },
                            modifier = Modifier
                                .width(AppTouchTarget.minimum)
                                .heightIn(min = AppTouchTarget.minimum)
                                .fillMaxHeight(),
                            shape = AppShapes.standard,
                            contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forum,
                                contentDescription = stringResource(R.string.novel_open_forum),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        if (detailed.tags.isNotEmpty()) {
            item(key = "detail-tags", contentType = "novel-tags") {
                RebuiltNovelTags(
                    tags = detailed.tags,
                    onTagClick = { tag -> navigator.pushIfNotCurrent(SearchPage(tag)) }
                )
            }
        }

        if (descriptionText.isNotBlank() || detailed.description.components.isNotEmpty()) {
            item(key = "detail-description", contentType = "novel-description") {
                val reducedMotion = com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion.current
                val descriptionAngle by animateFloatAsState(
                    if (isExpanded) 180f else 0f,
                    animationSpec = if (reducedMotion) androidx.compose.animation.core.snap() else AppMotion.effectsDefault(),
                    label = "DescriptionChevron"
                )
                Column(
                    modifier = Modifier.fillMaxWidth().then(if (reducedMotion) Modifier else
                        Modifier.animateContentSize(AppMotion.spatialDefault()))
                ) {
                    RebuiltSectionHeading(title = stringResource(R.string.description))
                    Spacer(modifier = Modifier.height(AppSpacing.sm))
                    if (isExpanded || descriptionText.isBlank()) {
                        // The full synopsis has no row gesture, so native long-press selection applies.
                        SelectableProse {
                            Description(
                                description = detailed.description,
                                showHeader = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        // The collapsed preview keeps tap-to-expand; long press copies the whole synopsis.
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    enabled = showDescriptionToggle,
                                    onLongClickLabel = copyDescriptionLabel,
                                    onLongClick = {
                                        copyPlainText(
                                            context,
                                            copyDescriptionLabel,
                                            ReaderScriptConverter.convert(detailed.description.copyText(), globalScript)
                                        )
                                    },
                                    onClick = { onDescriptionExpandedChange(true) }
                                )
                        ) {
                            Text(
                                text = descriptionText,
                                style = AppTypography.bodyMedium.copy(
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis,
                                onTextLayout = { result ->
                                    if (result.hasVisualOverflow) {
                                        hasVisualOverflow = true
                                    }
                                }
                            )
                        }
                    }
                    if (showDescriptionToggle) {
                        TextButton(
                            onClick = {
                                onDescriptionExpandedChange(!descriptionExpanded)
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = descriptionAngle }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (isExpanded) {
                                        R.string.novel_description_collapse
                                    } else {
                                        R.string.novel_description_expand
                                    }
                                )
                            )
                        }
                    }
                }
            }
        }

    }, chapters = {
        item(key = "detail-chapters-heading", contentType = "chapter-heading") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.md)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RebuiltSectionHeading(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.novel_chapterlist),
                        supportingText = orderedChapters.takeIf { it.isNotEmpty() && detailed.chapterOrderComplete }?.let {
                            stringResource(R.string.novel_chapter_count, it.size)
                        },
                        actionLabel = if (orderedChapters.isNotEmpty()) {
                            stringResource(
                                if (showAllChapters) R.string.novel_show_fewer_chapters
                                else R.string.novel_show_all_chapters
                            )
                        } else null,
                        onAction = if (orderedChapters.isNotEmpty()) {
                            { onShowAllChaptersChange(!showAllChapters) }
                        } else null
                    )
                    if (orderedChapters.isNotEmpty()) {
                        IconButton(onClick = onToggleChapterOrder) {
                            Icon(
                                Icons.Filled.SwapVert,
                                stringResource(if (chaptersDescending) R.string.reader_toc_sort_ascending else R.string.reader_toc_sort_descending),
                                modifier = Modifier.graphicsLayer { rotationZ = if (chaptersDescending) 180f else 0f }
                            )
                        }
                    }
                }
            }
        }

        if (orderedChapters.isEmpty()) {
            item(key = "detail-chapters-empty", contentType = "chapter-empty") {
                Text(
                    text = stringResource(R.string.reader_contents_empty),
                    style = AppTypography.bodyMedium,
                    color = appStateColors().contentMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.lg)
                )
            }
        } else if (!showAllChapters) {
            item(key = "detail-chapter-preview", contentType = "chapter-preview") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    previewChapters.forEachIndexed { index, chapter ->
                        key("chapter-preview:${chapter.url}:$index") {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                when {
                                    hasHistory && targetChapter?.url == chapter.url -> {
                                        Text(
                                            text = stringResource(R.string.novel_last_read),
                                            style = AppTypography.labelMedium,
                                            color = appStateColors().contentMuted
                                        )
                                    }
                                    latestChapter?.url == chapter.url -> {
                                        Text(
                                            text = stringResource(R.string.novel_latest_chapter),
                                            style = AppTypography.labelMedium,
                                            color = appStateColors().contentMuted
                                        )
                                    }
                                }
                                val isPw = passwordRequiredChapterKeys.contains(
                                    com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(chapter.url)
                                )
                                RebuiltChapterRow(
                                    row = VisibleChapterItem(
                                        item = ChapterItem(chapter),
                                        key = "chapter-preview:${chapter.url}:$index",
                                        depth = 0
                                    ),
                                    currentChapter = historyState.value,
                                    hasHistory = hasHistory,
                                    onChapterOpen = onChapterOpen,
                                    onGroupToggle = {},
                                    isPasswordRequired = isPw
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(
                visibleRows,
                key = { it.key },
                contentType = { row ->
                    when (row) {
                        is VisibleChapterGroup -> "chapter-group"
                        is VisibleChapterItem -> "chapter-item"
                    }
                }
            ) { row ->
                val isPw = (row as? VisibleChapterItem)?.let { item ->
                    (item.item as? ChapterItem)?.let { ci ->
                        passwordRequiredChapterKeys.contains(
                            com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(ci.chapter.url)
                        )
                    }
                } == true
                Box(if (LocalReduceMotion.current) Modifier else Modifier.animateItem(
                    fadeInSpec = tween(AppMotion.quick),
                    placementSpec = null,
                    fadeOutSpec = tween(AppMotion.quick)
                )) {
                RebuiltChapterRow(
                    row = row,
                    currentChapter = historyState.value,
                    hasHistory = hasHistory,
                    onChapterOpen = onChapterOpen,
                    onGroupToggle = onGroupToggle,
                    isPasswordRequired = isPw
                )
                }
            }
            item(key = "detail-chapters-collapse", contentType = "chapter-collapse") {
                TextButton(
                    onClick = { onShowAllChaptersChange(false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.novel_show_fewer_chapters))
                }
            }
        }

        item(key = "detail-comments", contentType = "comments") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.md)
            ) {
                RebuiltSectionHeading(title = stringResource(R.string.comments))
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                CommentSectionContent(
                    model = commentModel,
                    onPageChanged = onCommentPageChanged,
                    onLinkClick = rememberCommunityLinkOpener(navigator),
                    showHeader = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    })
}

/** Feature-owned detail building blocks. They intentionally consume only the
 * rebuilt token/component layer; networking and domain models stay untouched. */
@Composable
private fun RebuiltNovelHero(
    preview: Novel,
    detailed: DetailedNovel?,
    sourceCover: SharedCoverOrigin?,
    replacementEnabled: Boolean,
    onAuthorClick: (String) -> Unit
) {
    val authorization = LocalAuthorization.current
    val carouselTarget = LocalHomeCarouselTransformTarget.current
    val previewCover = preview as? CoveredNovel
    val transitionActive = LocalContainerTransformScope.current?.isTransitionActive == true
    val previewCoverUrl = detailPreviewCoverUrl(preview, sourceCover)
    var entryCoverReleased by rememberSaveable(preview.url) { mutableStateOf(false) }
    LaunchedEffect(detailed != null, transitionActive) {
        if (detailed != null && !transitionActive) entryCoverReleased = true
    }
    val usePreviewCover = detailed == null ||
        (!entryCoverReleased && transitionActive && previewCoverUrl.isNotBlank())
    val coverUrl = if (usePreviewCover) {
        previewCoverUrl
    } else {
        EsjzoneUrls.coverOrEmpty(detailed?.coverUrl).ifBlank { previewCoverUrl }
    }
    val coverState = CoverSource.fromUrl(
        coverUrl,
        if (usePreviewCover) sourceCover?.state ?: previewCover?.coverState ?: CoverState.Unknown
        else detailed?.coverState ?: CoverState.Unknown
    ).state
    var refreshedCoverUrl by rememberSaveable(preview.url) { mutableStateOf<String?>(null) }
    // Keep this request stable after success; a restored lazy hero reuses the refreshed cache.
    val refreshCover = remember(coverUrl, detailed != null, usePreviewCover) {
        detailed != null && !usePreviewCover && refreshedCoverUrl != coverUrl
    }
    // Loading a newer detail response must not replace shared text mid-transition.
    val useEntryMetadata = carouselTarget != null && !entryCoverReleased
    val novel = if (useEntryMetadata) previewCover else detailed ?: previewCover
    val title = if (useEntryMetadata) preview.name else detailed?.name?.takeIf(String::isNotBlank) ?: preview.name
    val author = novel?.author?.trim()?.takeIf(String::isNotBlank)
    var viewingCover by rememberSaveable(coverUrl) { mutableStateOf(false) }
    val adultLabel = stringResource(R.string.adult_badge)
    val metadataDescription = listOfNotNull(
        detailed?.type?.trim()?.takeIf(String::isNotBlank),
        detailed?.updatedAt?.trim()?.takeIf(String::isNotBlank)
    ).joinToString(" · ").takeIf(String::isNotBlank)
    val stats = listOfNotNull(
        novel?.views?.takeIf { it > 0 }?.let {
            NovelMetricModel(
                label = stringResource(R.string.novel_views_label),
                value = it.toString()
            )
        },
        novel?.likes?.takeIf { it > 0 }?.let {
            NovelMetricModel(
                label = stringResource(R.string.novel_likes_label),
                value = it.toString()
            )
        },
        novel?.words?.takeIf { it > 0 }?.let {
            NovelMetricModel(
                label = stringResource(R.string.novel_words_label),
                value = it.toString()
            )
        }
    )
    NovelHero(
        novel = com.breakyuna.esjzone.ui.product.NovelCardModel(
            id = EsjzoneUrls.canonicalPageKey(preview.url),
            title = title,
            cover = NovelCoverModel(
                model = coverUrl,
                contentDescription = title,
                state = coverState,
                cachedModel = previewCoverUrl.takeIf(String::isNotBlank),
                initialImage = sourceCover?.image,
                onImageLoaded = { sourceCover?.image = it },
                refreshFromNetwork = refreshCover,
                replacementEnabled = replacementEnabled,
                onRefreshSuccess = {
                    refreshedCoverUrl = coverUrl
                    BookshelfCoverStore.writeBackFromDetail(
                        authorization, preview.url, coverUrl
                    )
                }
            ),
            metadata = NovelMetadataModel(
                author = author,
                description = metadataDescription,
                tags = listOfNotNull(
                    adultLabel.takeIf { novel?.isAdult == true }?.let { NovelTagModel(it) }
                ),
                metrics = stats
            )
        ),
        coverModifier = Modifier
            .homeCarouselSharedElement(carouselTarget, HomeCarouselElement.COVER)
            .novelCoverDestination(preview.url),
        titleModifier = Modifier.homeCarouselSharedElement(carouselTarget, HomeCarouselElement.TITLE),
        authorModifier = Modifier
            .homeCarouselSharedElement(carouselTarget, HomeCarouselElement.AUTHOR)
            .then(if (author != null) Modifier.clickable(role = Role.Button) { onAuthorClick(author) } else Modifier),
        backgroundModifier = Modifier.homeCarouselSharedElement(carouselTarget, HomeCarouselElement.BACKDROP),
        foregroundModifier = Modifier.homeCarouselForeground(carouselTarget),
        animateContentArrival = false,
        onCoverClick = if (coverUrl.isNotBlank()) ({ viewingCover = true }) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.sm)
    )
    if (viewingCover && coverUrl.isNotBlank()) {
        AppImageViewer(model = coverUrl, contentDescription = title,
            onDismiss = { viewingCover = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RebuiltDetailTopBar(
    title: String,
    showTitle: Boolean,
    onBack: () -> Unit,
    onOpenExternal: () -> Unit,
    onMore: () -> Unit
) {
    val dividerAlpha = animateFloatAsState(
        targetValue = if (showTitle) 1f else 0f,
        animationSpec = AppMotion.standardSpec(),
        label = "detailTopBarDivider"
    )
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    CenterAlignedTopAppBar(
        modifier = Modifier.drawWithContent {
            drawContent()
            val thickness = AppLayout.hairline.toPx()
            drawLine(
                color = dividerColor.copy(alpha = dividerColor.alpha * dividerAlpha.value),
                start = Offset(0f, size.height - thickness / 2),
                end = Offset(size.width, size.height - thickness / 2),
                strokeWidth = thickness
            )
        },
        title = {
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(AppMotion.quick)),
                exit = fadeOut(tween(AppMotion.quick))
            ) {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium)
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.size(AppTouchTarget.minimum)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.reader_back)
                )
            }
        },
        actions = {
            IconButton(onClick = onOpenExternal, modifier = Modifier.size(AppTouchTarget.minimum)) {
                Icon(
                    imageVector = Icons.Filled.OpenInNew,
                    contentDescription = stringResource(R.string.novel_open_source)
                )
            }
            IconButton(onClick = onMore, modifier = Modifier.size(AppTouchTarget.minimum)) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.novel_more_actions)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun RebuiltNovelTags(tags: List<String>, onTagClick: (String) -> Unit) {
    val visibleTags = remember(tags) {
        tags.map(String::trim).filter(String::isNotBlank).distinct()
    }
    if (visibleTags.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        visibleTags.forEach { tag ->
            key("novel-tag:$tag") {
                NovelTag(
                    tag = NovelTagModel(label = tag),
                    onClick = { onTagClick(tag) }
                )
            }
        }
    }
}

@Composable
private fun RebuiltSectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    AppSectionTitle(
        title = title,
        modifier = modifier,
        supportingText = supportingText,
        actionLabel = actionLabel,
        onAction = onAction
    )
}

@Composable
private fun RebuiltChapterRow(
    row: com.breakyuna.esjzone.novellibrary.component.VisibleChapterRow,
    currentChapter: Chapter?,
    hasHistory: Boolean,
    onChapterOpen: (Chapter) -> Unit,
    onGroupToggle: (String) -> Unit,
    isPasswordRequired: Boolean = false
) {
    when (row) {
        is VisibleChapterGroup -> Card(
            onClick = { onGroupToggle(row.key) },
            modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
            shape = AppShapes.standard,
            colors = CardDefaults.cardColors(containerColor = appStateColors().containerRaised)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(row.group.name.text, style = AppTypography.titleMedium, modifier = Modifier.weight(1f))
                val rotation = animateFloatAsState(
                    if (row.expanded) 180f else 0f,
                    tween(AppMotion.standard), label = "ChapterGroupArrow"
                )
                Icon(
                    modifier = Modifier.graphicsLayer { rotationZ = rotation.value },
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = stringResource(
                        if (row.expanded) R.string.chapter_group_collapse else R.string.chapter_group_expand
                    ),
                    tint = appStateColors().contentMuted
                )
            }
        }

        is VisibleChapterItem -> {
            val chapter = row.item as? ChapterItem
            if (chapter == null) {
                // Non-chapter source notes still use their domain renderer;
                // they are not made navigable or converted into fake chapters.
                row.item.Render(currentChapter, hasHistory, onChapterOpen)
            } else {
                val current = chapter.chapter.isHistory ||
                    (hasHistory && chapter.chapter == currentChapter)
                val isExternal = chapter.chapter.isExternal
                Card(
                    onClick = { onChapterOpen(chapter.chapter) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = AppSpacing.md * row.depth, top = AppSpacing.xs, bottom = AppSpacing.xs),
                    shape = AppShapes.compact,
                    colors = CardDefaults.cardColors(
                        containerColor = if (current) appStateColors().containerAccent else appStateColors().containerRaised
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                    ) {
                        if (current) Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.chapter_current), tint = MaterialTheme.colorScheme.primary)
                        if (isPasswordRequired) {
                            Text(
                                text = stringResource(R.string.chapter_password_required_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                        shape = AppShapes.compact
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            chapter.chapter.name.ifBlank { stringResource(R.string.untitled_chapter) },
                            style = AppTypography.bodyMedium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExternal) Icons.Filled.OpenInNew else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isExternal) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private enum class NovelExportFormat {
    TXT,
    EPUB
}

private fun detailPreviewCoverUrl(preview: Novel, sourceCover: SharedCoverOrigin?): String =
    EsjzoneUrls.coverOrEmpty(sourceCover?.coverUrl)
        .ifBlank { EsjzoneUrls.coverOrEmpty((preview as? CoveredNovel)?.coverUrl) }

/** Runs on the export controller's IO dispatcher; [checkActive] aborts on cancellation. */
private fun writeNovelExport(
    novel: DetailedNovel,
    stream: OutputStream,
    format: NovelExportFormat,
    selectedChapterUrls: Set<String>,
    shelfEntry: BookshelfEntry?,
    previewCoverUrl: String,
    checkActive: () -> Unit
) {
    val manifest = PresentationAccess.downloads.manifest(novel.url)
        ?: error("Novel download is unavailable")
    val exportManifest = manifest.copy(name = com.breakyuna.esjzone.novellibrary.novel.preferredNovelTitle(
        novel.name, manifest.name, novel.id(), novel.url
    ))
    val loader = { record: DownloadedChapterRecord ->
        checkActive()
        PresentationAccess.downloads.chapterContent(novel.url, record, migrateOnRead = false)
    }
    when (format) {
        NovelExportFormat.TXT -> NovelExporter.exportTxt(exportManifest, loader, stream, selectedChapterUrls)
        NovelExportFormat.EPUB -> NovelExporter.exportEpub(
            manifest = exportManifest,
            chapterLoader = loader,
            output = stream,
            imageLoader = { component ->
                checkActive()
                PresentationAccess.downloads.imageFile(novel.url, component)
            },
            selectedChapterUrls = selectedChapterUrls,
            coverFiles = sequence {
                checkActive()
                val coverUrls = listOf(novel.coverUrl, manifest.coverUrl, previewCoverUrl)
                    .map(EsjzoneUrls::coverOrEmpty).filter(String::isNotBlank).distinct()
                for (url in coverUrls) {
                    BookmarkCoverStore.findCoilCachedCover(url)?.let { yield(StorageFile(it)) }
                }
                val downloadedCover = try {
                    PresentationAccess.downloads.findDownloadedCover(novel.url)
                } catch (_: IOException) {
                    null
                }
                downloadedCover?.let { yield(it) }
                val shelfCover = shelfEntry?.let(BookshelfCoverStore::localOrRemote)?.let(Uri::parse)
                if (shelfCover?.scheme == "file") {
                    shelfCover.path?.let { yield(StorageFile(File(it))) }
                }
            }
        )
    }
}

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovelDownloadActions(
    novel: DetailedNovel,
    authorization: Authorization,
    downloaded: DownloadedNovelManifest?,
    onDownloadedChange: (DownloadedNovelManifest?) -> Unit,
    onExportTxt: () -> Unit,
    onExportEpub: () -> Unit,
    removedRemotely: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val defaultUnlockFailedText = stringResource(R.string.novel_download_unlock_failed, "")
    val writesPausedText = stringResource(R.string.storage_download_writes_paused)
    var showSheet by rememberSaveable(novel.url) { mutableStateOf(false) }
    var unlockingRecord by remember(novel.url) { mutableStateOf<DownloadedChapterRecord?>(null) }
    var showCommonPasswordDialog by rememberSaveable(novel.url) { mutableStateOf(false) }
    var batchUnlocking by remember(novel.url) { mutableStateOf(false) }
    var downloadStatus by remember(novel.url) { mutableStateOf<BackgroundDownloadStatus?>(null) }
    var downloading by remember(novel.url) { mutableStateOf(false) }
    var preflighting by remember(novel.url) { mutableStateOf(false) }
    var wenkuVerificationUrl by remember(novel.url) { mutableStateOf<String?>(null) }
    var pausing by remember(novel.url) { mutableStateOf(false) }
    var progress by remember(novel.url) { mutableStateOf<DownloadProgress?>(null) }
    var requestedWorkId by rememberSaveable(novel.url) { mutableStateOf<String?>(null) }
    var deletingDownload by remember(novel.url) { mutableStateOf(false) }
    var deleteFailed by remember(novel.url) { mutableStateOf(false) }
    var showDeleteDownloadDialog by rememberSaveable(novel.url) { mutableStateOf(false) }
    var showChapterSelection by rememberSaveable(novel.url) { mutableStateOf(false) }
    var selectedChapterUrls by rememberSaveable(novel.url, stateSaver = DownloadChapterSelectionSaver) {
        mutableStateOf<Set<String>>(emptySet())
    }
    var verificationSelection by remember(novel.url) { mutableStateOf<Set<String>?>(null) }
    val downloadScope = rememberCoroutineScope()

    LaunchedEffect(novel.url, requestedWorkId) {
        NovelDownloadManager.statusFlow(context, novel.url).collect { status ->
            downloadStatus = status
            if (!preflighting) progress = status?.progress
            if (status?.running != true) {
                pausing = false
            }
            val waitingForEnqueue = requestedWorkId != null &&
                (status == null || (status.id != requestedWorkId && !status.running))
            downloading = preflighting || (status?.running == true && !pausing) || waitingForEnqueue
            if (!preflighting && !waitingForEnqueue) {
                batchUnlocking = status?.running == true && status.unlockOnly && !pausing
            }
            // WorkManager keeps an already-running unique job when enqueue is
            // called again. In that case the returned request id can differ
            // from the job currently reported for this novel; the unique-job
            // status is still the source of truth for this page.
            if (status?.running == true && requestedWorkId != null && status.id != requestedWorkId) {
                requestedWorkId = status.id
            }
            if (status?.finished == true) {
                val updated = withContext(Dispatchers.IO) {
                    PresentationAccess.downloads.manifest(novel.url)
                }
                onDownloadedChange(updated)
                if (requestedWorkId == status.id && !status.cancelled) {
                    val pendingPasswordCount = updated?.pendingPasswordChapters?.size ?: 0
                    val pendingImageCount = updated?.pendingImageChapterCount ?: 0
                    if (status.unlockOnly) {
                        val message = when {
                            !status.succeeded || status.unlockedCount == 0 ->
                                appContext.getString(R.string.novel_download_batch_unlock_failed)
                            status.failedCount > 0 -> appContext.getString(
                                R.string.novel_download_batch_unlock_partial, status.unlockedCount, status.failedCount)
                            else -> appContext.getString(
                                R.string.novel_download_batch_unlock_success, status.unlockedCount)
                        }
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    } else if (status.succeeded && pendingPasswordCount > 0) {
                        Toast.makeText(
                            context,
                            appContext.getString(R.string.novel_download_completed_with_passwords, pendingPasswordCount),
                            Toast.LENGTH_LONG
                        ).show()
                    } else if (status.succeeded && pendingImageCount > 0) {
                        Toast.makeText(context, appContext.getString(
                            R.string.novel_download_saved_with_images, pendingImageCount),
                            Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(
                            context,
                            if (status.succeeded) R.string.novel_download_success
                            else R.string.novel_download_failed,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                if (requestedWorkId == status.id) {
                    requestedWorkId = null
                    downloading = preflighting
                }
            }
        }
    }

    fun enqueueDownload(selectedUrls: Set<String>? = null) {
        if (removedRemotely || downloading || preflighting || novel.chapterList.orderedChapters.isEmpty()) return
        pausing = false
        val selectedKeys = selectedUrls?.map(com.breakyuna.esjzone.offline.NovelDownloadStore::chapterKey)?.toSet()
        val targetChapters = novel.chapterList.orderedChapters.filter { chapter ->
            !chapter.isExternal && (selectedKeys == null ||
                com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(chapter.url) in selectedKeys)
        }.distinctBy { com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) }
        if (targetChapters.isEmpty()) return
        val targetKeys = targetChapters.map { com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) }.toSet()
        val existingCompleted = downloaded?.chapters.orEmpty().filter { record ->
            record.isSaved && com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(record.url) in targetKeys
        }.distinctBy { com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) }.size
        progress = DownloadProgress(
            completed = existingCompleted,
            total = targetChapters.size,
            chapterName = ""
        )
        downloading = true
        preflighting = true
        downloadScope.launch {
            var pendingWenku: com.breakyuna.esjzone.novellibrary.novel.Chapter? = null
            try {
                val completedKeys = downloaded?.chapters.orEmpty().filter { it.isSaved }
                    .map { com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) }.toSet()
                val wenkuChapters = targetChapters.filter {
                    it.source == com.breakyuna.esjzone.novellibrary.novel.ChapterSource.WENKU8 &&
                        com.breakyuna.esjzone.offline.NovelDownloadStore.chapterKey(it.url) !in completedKeys
                }
                val prefetchSlots = Semaphore(2)
                var prefetched = 0
                val failures = coroutineScope {
                    wenkuChapters.map { chapter ->
                        async {
                            prefetchSlots.withPermit {
                                val failure = try {
                                    cancellablePageRequest {
                                        com.breakyuna.esjzone.network.EsjzoneClient.getChapterDetail(
                                            authorization, chapter, preferDownloaded = false, forceRefresh = false
                                        )
                                    }
                                    null
                                } catch (error: CancellationException) {
                                    throw error
                                } catch (error: Exception) {
                                    error
                                }
                                if (failure == null) prefetched++
                                progress = DownloadProgress(prefetched, wenkuChapters.size, chapter.name)
                                failure?.let { chapter to it }
                            }
                        }
                    }.awaitAll().filterNotNull()
                }
                failures.firstOrNull()?.let { (chapter, error) ->
                    pendingWenku = chapter
                    throw error
                }
                requestedWorkId = NovelDownloadManager.enqueue(context, authorization, novel, selectedUrls).toString()
                preflighting = false
            } catch (error: CancellationException) {
                preflighting = false
                downloading = false
                throw error
            } catch (error: com.breakyuna.esjzone.network.external.CloudflareChallengeRequiredException) {
                preflighting = false
                downloading = false
                verificationSelection = selectedUrls
                wenkuVerificationUrl = pendingWenku?.url
            } catch (error: com.breakyuna.esjzone.network.external.WenkuCookieStoreUnavailableException) {
                preflighting = false
                downloading = false
                Toast.makeText(context, R.string.wenku_cookie_store_unavailable, Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                preflighting = false
                downloading = false
                AppLogger.e("NovelPage", "Unable to schedule background novel download", error)
                Toast.makeText(context, R.string.novel_download_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    wenkuVerificationUrl?.let { url ->
        WenkuVerificationDialog(
            url = EsjzoneUrls.resolve(url),
            acceptChapterContent = true,
            onVerified = { html ->
                val chapter = novel.chapterList.orderedChapters.firstOrNull { it.url == url }
                wenkuVerificationUrl = null
                downloadScope.launch {
                    if (html != null && chapter != null) {
                        withContext(Dispatchers.IO) {
                            com.breakyuna.esjzone.network.EsjzoneClient.importWenkuBrowserChapter(
                                chapter, EsjzoneUrls.resolve(url), html
                            )
                        }
                    }
                    enqueueDownload(verificationSelection)
                }
            },
            onUnavailable = {
                wenkuVerificationUrl = null
                Toast.makeText(context, R.string.wenku_cookie_store_unavailable, Toast.LENGTH_LONG).show()
            },
            onDismiss = { wenkuVerificationUrl = null }
        )
    }

    fun pauseDownload() {
        if (!downloading || pausing) return
        pausing = true
        downloading = false
        batchUnlocking = false
        requestedWorkId = null
        NovelDownloadManager.cancel(context, novel.url)
        downloadScope.launch {
            val updated = withContext(Dispatchers.IO) {
                PresentationAccess.downloads.manifest(novel.url)
            }
            onDownloadedChange(updated)
        }
        Toast.makeText(context, R.string.novel_download_paused, Toast.LENGTH_SHORT).show()
    }

    fun deleteDownload() {
        if (downloading || deletingDownload || downloaded == null) return
        deleteFailed = false
        deletingDownload = true
        downloadScope.launch {
            val deleted = try {
                withContext(Dispatchers.IO) { PresentationAccess.downloads.delete(novel.url) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                false
            } finally {
                deletingDownload = false
            }
            deleteFailed = !deleted
            if (deleted) {
                showDeleteDownloadDialog = false
                onDownloadedChange(null)
                Toast.makeText(
                    context,
                    context.getString(R.string.novel_download_deleted, novel.name),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    OutlinedButton(
        onClick = { showSheet = true },
        modifier = modifier.heightIn(min = AppTouchTarget.minimum),
        shape = AppShapes.standard,
        contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.sm)
    ) {
        if (downloading) {
            val current = progress
            if (current != null && current.total > 0) {
                val fraction = current.animatedFraction()
                CircularProgressIndicator(
                    progress = { fraction.value }, modifier = Modifier.size(19.dp), strokeWidth = 2.dp
                )
            } else if (!LocalReduceMotion.current) {
                CircularProgressIndicator(modifier = Modifier.size(19.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Download, null, modifier = Modifier.size(19.dp))
            }
        } else {
            Icon(
                imageVector = if (downloaded?.chaptersSaved == true) Icons.Filled.DownloadDone else Icons.Filled.Download,
                contentDescription = stringResource(R.string.novel_download),
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (downloading) {
                stringResource(
                    R.string.novel_downloading_count,
                    progress?.completed ?: 0,
                    progress?.total ?: novel.chapterList.orderedChapters.size
                )
            } else {
                val downloadedCount = downloaded?.savedChapterCount ?: 0
                stringResource(
                    when {
                        downloaded?.chaptersSaved == true && downloaded.pendingImageChapterCount > 0 -> R.string.novel_download_retry_images
                        downloaded?.chaptersSaved == true -> R.string.novel_download_update
                        downloadedCount > 0 -> R.string.novel_download_continue
                        else -> R.string.novel_download
                    }
                )
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }

    fun triggerBatchUnlock(password: String) {
        val trimmed = password.trim()
        if (trimmed.isBlank() || batchUnlocking || downloading || deletingDownload) return
        pausing = false
        batchUnlocking = true
        downloading = true
        preflighting = true
        progress = DownloadProgress(0, downloaded?.pendingPasswordChapters?.size ?: 0, "")
        downloadScope.launch {
            try {
                requestedWorkId = withContext(Dispatchers.IO) {
                    NovelDownloadManager.enqueueUnlock(appContext, authorization, novel, trimmed)?.toString()
                }
                onDownloadedChange(withContext(Dispatchers.IO) {
                    PresentationAccess.downloads.manifest(novel.url)
                })
                preflighting = false
                if (requestedWorkId == null) {
                    batchUnlocking = false
                    downloading = false
                }
            } catch (error: CancellationException) {
                preflighting = false
                batchUnlocking = false
                downloading = false
                throw error
            } catch (error: Exception) {
                preflighting = false
                batchUnlocking = false
                downloading = false
                AppLogger.e("NovelPage", "Unable to schedule background chapter unlock", error)
                Toast.makeText(context, R.string.novel_download_batch_unlock_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun clearCommonPassword() {
        if (downloading || batchUnlocking) return
        downloadScope.launch(Dispatchers.IO) {
            try {
                val updated = checkNotNull(PresentationAccess.downloads.updateCommonPassword(novel, null))
                withContext(Dispatchers.Main) {
                    onDownloadedChange(updated)
                    Toast.makeText(context, R.string.novel_download_common_password_cleared, Toast.LENGTH_SHORT).show()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val message = if (error is StorageMigrationBusyException || PresentationAccess.downloads.migrating.value)
                    R.string.storage_download_writes_paused else R.string.novel_download_common_password_clear_failed
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showSheet) {
        NovelDownloadSheet(
            novel = novel,
            manifest = downloaded,
            status = downloadStatus,
            progress = progress,
            downloading = downloading,
            preparing = preflighting,
            batchUnlocking = batchUnlocking,
            removedRemotely = removedRemotely,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            onDismiss = { showSheet = false },
            onDownload = { enqueueDownload() },
            onSelectChapters = {
                selectedChapterUrls = emptySet()
                showChapterSelection = true
            },
            onPauseDownload = ::pauseDownload,
            onDeleteDownload = {
                if (!downloading && !deletingDownload && downloaded != null) {
                    deleteFailed = false
                    showDeleteDownloadDialog = true
                }
            },
            onExportTxt = {
                showSheet = false
                onExportTxt()
            },
            onExportEpub = {
                showSheet = false
                onExportEpub()
            },
            onUnlockChapter = { unlockingRecord = it },
            onSetCommonPassword = { showCommonPasswordDialog = true },
            onBatchUnlock = {
                val common = downloaded?.commonPassword
                if (common.isNullOrBlank()) {
                    showCommonPasswordDialog = true
                } else {
                    triggerBatchUnlock(common)
                }
            },
            onClearCommonPassword = ::clearCommonPassword
        )
    }

    if (showChapterSelection && !removedRemotely) {
        DownloadChapterSelectionDialog(
            novel = novel,
            downloaded = downloaded,
            selectedUrls = selectedChapterUrls,
            onSelectionChange = { selectedChapterUrls = it },
            onDismiss = { showChapterSelection = false },
            onDownload = { selected ->
                showChapterSelection = false
                enqueueDownload(selected)
            }
        )
    }

    AppDialog(
        visible = showDeleteDownloadDialog,
        onDismissRequest = { showDeleteDownloadDialog = false },
        title = stringResource(R.string.novel_download_delete_title),
        message = stringResource(R.string.novel_download_delete_message, novel.name),
        confirmLabel = stringResource(R.string.remove),
        dismissLabel = stringResource(R.string.close),
        destructive = true,
        busy = deletingDownload,
        error = if (deleteFailed) stringResource(R.string.download_delete_failed) else null,
        confirmEnabled = !downloading && downloaded != null,
        onConfirm = ::deleteDownload
    )

    if (showCommonPasswordDialog && !removedRemotely) {
        var passwordInput by rememberSaveable(novel.url) { mutableStateOf(downloaded?.commonPassword.orEmpty()) }
        AlertDialog(
            modifier = Modifier.contentArrival(),
            onDismissRequest = { if (!batchUnlocking) showCommonPasswordDialog = false },
            title = { Text(stringResource(R.string.novel_download_common_password_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(stringResource(R.string.reader_password_label)) },
                        singleLine = true,
                        enabled = !batchUnlocking
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = passwordInput.isNotBlank() && !batchUnlocking,
                    onClick = {
                        val submitted = passwordInput.trim()
                        showCommonPasswordDialog = false
                        triggerBatchUnlock(submitted)
                    }
                ) {
                    Text(stringResource(R.string.novel_download_save_and_unlock))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !batchUnlocking,
                    onClick = { showCommonPasswordDialog = false }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (unlockingRecord != null && !removedRemotely) {
        val defaultPassword = remember(unlockingRecord) { downloaded?.commonPassword.orEmpty() }
        var passwordInput by remember(unlockingRecord) { mutableStateOf(defaultPassword) }
        var saveAsCommon by remember(unlockingRecord) { mutableStateOf(false) }
        var unlocking by remember { mutableStateOf(false) }
        var unlockError by remember { mutableStateOf<String?>(null) }
        val record = unlockingRecord!!

        AlertDialog(
            modifier = Modifier.contentArrival(),
            onDismissRequest = {
                if (!unlocking) unlockingRecord = null
            },
            title = { Text(record.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text(stringResource(R.string.reader_password_message))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(stringResource(R.string.reader_password_label)) },
                        singleLine = true,
                        enabled = !unlocking
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(enabled = !unlocking) { saveAsCommon = !saveAsCommon }
                    ) {
                        Checkbox(
                            checked = saveAsCommon,
                            onCheckedChange = { saveAsCommon = it },
                            enabled = !unlocking
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.xs))
                        Text(
                            text = stringResource(R.string.novel_download_save_as_common_password),
                            style = AppTypography.bodySmall
                        )
                    }
                    unlockError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = AppTypography.bodySmall)
                    }
                    if (unlocking) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = passwordInput.isNotBlank() && !unlocking,
                    onClick = {
                        unlocking = true
                        unlockError = null
                        val submittedPassword = passwordInput.trim()
                        val shouldSaveCommon = saveAsCommon
                        downloadScope.launch(Dispatchers.IO) {
                            try {
                                if (PresentationAccess.downloads.migrating.value) throw StorageMigrationBusyException()
                                val detail = PresentationAccess.client.unlockPasswordProtectedChapter(
                                    authorization,
                                    Chapter(record.name, record.url, false),
                                    submittedPassword,
                                    baseUrl = EsjzoneUrls.resolve(
                                        novel.url,
                                        EsjzoneUrls.baseForDomain(
                                            authorization.domain.ifBlank { EsjzoneUrls.BaseWithoutProtocol }
                                        )
                                    )
                                )
                                val saved = PresentationAccess.downloads.saveChapter(
                                    novelName = novel.name,
                                    novelUrl = novel.url,
                                    coverUrl = novel.coverUrl,
                                    chapterOrder = novel.chapterList.orderedChapters,
                                    chapter = Chapter(record.name, record.url, false),
                                    detail = detail,
                                    authorization = authorization
                                ) ?: error(if (PresentationAccess.downloads.migrating.value) writesPausedText else defaultUnlockFailedText)
                                val updated = if (shouldSaveCommon) {
                                    PresentationAccess.downloads.updateCommonPassword(novel, submittedPassword)
                                        ?: error(if (PresentationAccess.downloads.migrating.value) writesPausedText else defaultUnlockFailedText)
                                } else saved
                                withContext(Dispatchers.Main) {
                                    onDownloadedChange(updated)
                                    unlockingRecord = null
                                    Toast.makeText(context, R.string.novel_download_unlock_success, Toast.LENGTH_SHORT).show()
                                }
                            } catch (error: CancellationException) {
                                throw error
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    unlocking = false
                                    unlockError = if (e is StorageMigrationBusyException) writesPausedText
                                        else e.message ?: defaultUnlockFailedText
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.reader_password_submit))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !unlocking,
                    onClick = { unlockingRecord = null }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovelDownloadSheet(
    novel: DetailedNovel,
    manifest: DownloadedNovelManifest?,
    status: BackgroundDownloadStatus?,
    progress: DownloadProgress?,
    downloading: Boolean,
    preparing: Boolean,
    batchUnlocking: Boolean,
    removedRemotely: Boolean = false,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onSelectChapters: () -> Unit,
    onPauseDownload: () -> Unit,
    onDeleteDownload: () -> Unit,
    onExportTxt: () -> Unit,
    onExportEpub: () -> Unit,
    onUnlockChapter: (DownloadedChapterRecord) -> Unit = {},
    onSetCommonPassword: () -> Unit = {},
    onBatchUnlock: () -> Unit = {},
    onClearCommonPassword: () -> Unit = {}
) {
    val completed = manifest?.savedChapterCount ?: 0
    val pendingImages = manifest?.pendingImageChapterCount ?: 0
    val total = novel.chapterList.orderedChapters.size
    val actualTotal = manifest?.chapters?.size?.takeIf { it > 0 } ?: total
    val closeThen = rememberSheetClose(sheetState)
    val metrics = rememberAppAdaptiveMetrics()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = metrics.horizontalPadding, vertical = AppSpacing.sm)
                .widthIn(max = metrics.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Storage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = stringResource(R.string.novel_local_copy_title),
                    style = AppTypography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { closeThen(onDismiss) }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close)
                    )
                }
            }
            Text(
                text = novel.name,
                style = AppTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.prominent,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    when {
                        downloading -> {
                            val current = progress ?: DownloadProgress(completed, actualTotal, "")
                            Text(
                                text = stringResource(
                                    when {
                                        batchUnlocking && status?.waiting == true -> R.string.novel_download_unlock_waiting_count
                                        batchUnlocking -> R.string.novel_download_batch_unlocking
                                        status?.waiting == true -> R.string.novel_download_waiting_count
                                        else -> R.string.novel_downloading_count
                                    },
                                    current.completed,
                                    current.total),
                                style = AppTypography.titleMedium
                            )
                            if (current.total > 0) {
                                val fraction = current.animatedFraction()
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { fraction.value },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                current.chapterName.takeIf(String::isNotBlank)?.let {
                                    Text(
                                        text = it,
                                        style = AppTypography.labelMedium,
                                        color = appStateColors().contentMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        status?.finished == true && !status.succeeded && !status.cancelled -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.novel_download_failed),
                                    color = MaterialTheme.colorScheme.error,
                                    style = AppTypography.bodyMedium
                                )
                            }
                            if (completed > 0) {
                                Text(
                                    text = stringResource(R.string.novel_local_copy_partial, completed, actualTotal),
                                    style = AppTypography.bodyMedium,
                                    color = appStateColors().contentMuted
                                )
                            }
                        }
                        manifest?.chaptersSaved == true -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppLottieState(
                                    asset = AppLottieAsset.Completion,
                                    modifier = Modifier.size(36.dp),
                                    contentDescription = stringResource(R.string.novel_local_copy_complete, completed, actualTotal)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.novel_local_copy_complete, completed, actualTotal),
                                    style = AppTypography.titleMedium
                                )
                            }
                        }
                        manifest != null && completed > 0 -> {
                            Text(
                                text = stringResource(R.string.novel_local_copy_partial, completed, actualTotal),
                                style = AppTypography.titleMedium
                            )
                            val pendingPasswords = manifest.pendingPasswordChapters
                            if (pendingPasswords.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(AppSpacing.xs))
                                Text(
                                    text = stringResource(R.string.novel_download_pending_passwords_title, pendingPasswords.size),
                                    style = AppTypography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        total == 0 -> {
                            Text(
                                text = stringResource(R.string.novel_download_no_chapters),
                                style = AppTypography.bodyMedium,
                                color = appStateColors().contentMuted
                            )
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.novel_local_copy_none),
                                style = AppTypography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.novel_download_background_note),
                                style = AppTypography.bodyMedium,
                                color = appStateColors().contentMuted
                            )
                        }
                    }
                }
            }
            if (pendingImages > 0) {
                Text(stringResource(R.string.novel_download_pending_images_count, pendingImages),
                    style = AppTypography.bodyMedium)
            }
            val pendingPasswords = manifest?.pendingPasswordChapters.orEmpty()
            if (pendingPasswords.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.standard,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.novel_download_pending_passwords_title, pendingPasswords.size),
                                style = AppTypography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            if (batchUnlocking) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!batchUnlocking) {
                            val hasCommon = !manifest?.commonPassword.isNullOrBlank()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                            ) {
                                TextButton(
                                    onClick = onBatchUnlock,
                                    enabled = !removedRemotely && !batchUnlocking && !downloading
                                ) {
                                    Text(
                                        if (hasCommon) {
                                            stringResource(R.string.novel_download_batch_unlock_action, pendingPasswords.size)
                                        } else {
                                            stringResource(R.string.novel_download_set_common_password)
                                        }
                                    )
                                }
                                if (hasCommon) {
                                    TextButton(
                                        onClick = onClearCommonPassword,
                                        enabled = !batchUnlocking && !downloading
                                    ) {
                                        Text(stringResource(R.string.novel_download_clear_common_password))
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                        ) {
                            pendingPasswords.forEach { record ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = record.name,
                                        style = AppTypography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = { onUnlockChapter(record) },
                                        enabled = !removedRemotely && !batchUnlocking && !downloading
                                    ) {
                                        Text(stringResource(R.string.novel_download_unlock_chapter))
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (!manifest?.commonPassword.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.standard,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.novel_download_common_password_active),
                            style = AppTypography.bodySmall,
                            color = appStateColors().contentMuted
                        )
                        TextButton(onClick = onClearCommonPassword, enabled = !downloading) {
                            Text(stringResource(R.string.novel_download_clear_common_password))
                        }
                    }
                }
            }
            if (downloading) {
                FilledTonalButton(
                    onClick = onPauseDownload,
                    enabled = !preparing,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = AppShapes.standard
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.novel_download_pause),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(text = stringResource(R.string.novel_download_pause))
                }
            } else {
                OutlinedButton(
                    enabled = total > 0 && !removedRemotely,
                    onClick = onSelectChapters,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) { Text(stringResource(R.string.novel_download_select_chapters)) }
                FilledTonalButton(
                    enabled = total > 0 && !removedRemotely,
                    onClick = onDownload,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = AppShapes.standard
                ) {
                    Icon(
                        imageVector = if (manifest?.chaptersSaved == true) Icons.Filled.Refresh else Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(
                            when {
                                manifest?.chaptersSaved == true && pendingImages > 0 -> R.string.novel_download_retry_images
                                manifest?.chaptersSaved == true -> R.string.novel_download_update
                                completed > 0 -> R.string.novel_download_continue
                                else -> R.string.novel_download
                            }
                        )
                    )
                }
            }

            if (manifest != null && completed > 0 && !downloading) {
                OutlinedButton(
                    onClick = onDeleteDownload,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    shape = AppShapes.standard,
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.download_delete),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(stringResource(R.string.download_delete))
                }
            }

            if (completed > 0 && !downloading) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Text(
                    text = stringResource(R.string.novel_export_title),
                    style = AppTypography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { closeThen(onExportTxt) },
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        shape = AppShapes.standard
                    ) {
                        Icon(Icons.Filled.TextSnippet, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.novel_export_txt))
                    }
                    OutlinedButton(
                        onClick = { closeThen(onExportEpub) },
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        shape = AppShapes.standard
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.novel_export_epub))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DownloadProgress.animatedFraction() = key(total) {
    animateFloatAsState(
        targetValue = (completed.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = if (LocalReduceMotion.current || completed == 0) snap() else tween(AppMotion.short),
        label = "ChapterDownload"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberSheetClose(state: SheetState): (() -> Unit) -> Unit {
    val scope = rememberCoroutineScope()
    val reduced = LocalReduceMotion.current
    var closing by remember(state) { mutableStateOf(false) }
    return { action ->
        if (!closing) {
            closing = true
            if (reduced) {
                try {
                    action()
                } finally {
                    closing = false
                }
            } else scope.launch {
                try {
                    state.hide()
                    if (!state.isVisible) action()
                } finally {
                    closing = false
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovelMoreActionsSheet(
    detailed: DetailedNovel?,
    onDismiss: () -> Unit,
    onOpenSource: () -> Unit,
    onOpenForum: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val closeThen = rememberSheetClose(sheetState)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.novel_more_actions),
                style = AppTypography.titleMedium,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            TextButton(onClick = { closeThen(onOpenSource) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.novel_open_source), modifier = Modifier.weight(1f))
            }
            detailed?.forumUrl?.takeIf(String::isNotBlank)?.let { forumUrl ->
                TextButton(
                    onClick = { closeThen { onOpenForum(forumUrl) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.novel_open_forum), modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun openExternal(context: Context, rawUrl: String) {
    val url = rawUrl.trim()
    if (url.isBlank()) return
    runCatching {
        InAppBrowserActivity.open(context, url)
    }.onFailure { error ->
        AppLogger.w("NovelPage", "Unable to open external URL", error)
    }
}

private fun openSystemBrowser(context: Context, rawUrl: String) {
    val url = rawUrl.trim()
    if (url.isBlank()) return
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure { error ->
        AppLogger.w("NovelPage", "Unable to open URL in system browser", error)
    }
}
