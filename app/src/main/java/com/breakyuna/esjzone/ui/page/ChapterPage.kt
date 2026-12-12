@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.breakyuna.esjzone.ui.page
import com.breakyuna.esjzone.ui.designsystem.contentArrival
import com.breakyuna.esjzone.ui.reader.readerFadeAlpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.translate
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.animation.core.snap
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.animateDpAsState
import com.breakyuna.esjzone.ui.reader.ReaderChromeMotion
import com.breakyuna.esjzone.ui.designsystem.AppLayout
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import com.breakyuna.esjzone.app.PresentationAccess

import android.app.Activity
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import androidx.activity.compose.BackHandler
import androidx.room.withTransaction
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import com.breakyuna.esjzone.ui.reader.effectiveBackground
import com.breakyuna.esjzone.ui.reader.toggleDarkBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.IconButtonDefaults
import com.breakyuna.esjzone.ui.reader.ReaderPageTurnQueue
import com.breakyuna.esjzone.ui.reader.animateReaderPageTurn
import com.breakyuna.esjzone.ui.reader.ReaderTool
import com.breakyuna.esjzone.ui.reader.ReaderSidePanel
import com.breakyuna.esjzone.ui.reader.ReaderSidePanels
import com.breakyuna.esjzone.ui.reader.readerSidePanelCanStartAt
import com.breakyuna.esjzone.ui.reader.readerSidePanelGesturesEnabled
import com.breakyuna.esjzone.ui.reader.rememberReaderSidePanelsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.breakyuna.esjzone.ui.reader.ReaderBackground
import com.breakyuna.esjzone.ui.reader.rememberReaderImageBackdrop
import com.breakyuna.esjzone.ui.reader.readerBackdrop
import com.breakyuna.esjzone.ui.reader.ReaderScrollGlowSurface
import com.breakyuna.esjzone.ui.reader.ReaderBrightness
import com.breakyuna.esjzone.ui.reader.ReaderKeepScreenOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.onSizeChanged
import androidx.core.view.WindowCompat
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.ReaderRoute
import com.breakyuna.esjzone.ui.navigation.readerToken
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.navigation.AppDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.AppThemeMode
import com.breakyuna.esjzone.database.LocalReadingHistoryRecorder
import com.breakyuna.esjzone.database.ReadingStatisticsSession
import com.breakyuna.esjzone.database.readingStatisticsBookKey
import com.breakyuna.esjzone.database.entity.LocalReadingActivity
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel
import com.breakyuna.esjzone.domain.reader.ReaderBlock
import com.breakyuna.esjzone.domain.reader.ReaderUnderline
import com.breakyuna.esjzone.domain.reader.ReaderUnderlineInfo
import com.breakyuna.esjzone.domain.reader.ReaderUnderlines
import com.breakyuna.esjzone.ui.reader.readerUnderlinePosition
import com.breakyuna.esjzone.ui.reader.readerUnderlineAnchors
import com.breakyuna.esjzone.ui.reader.readerDisplayOffsets
import com.breakyuna.esjzone.ui.reader.readerUnindentedOffsets
import com.breakyuna.esjzone.ui.reader.readerLegacyUnderlineRenderings
import com.breakyuna.esjzone.ui.reader.readerUnderlineQuote
import com.breakyuna.esjzone.ui.reader.ReaderPageAnimation
import com.breakyuna.esjzone.ui.navigation.ChapterStateHolder
import com.breakyuna.esjzone.ui.reader.ReaderScript
import com.breakyuna.esjzone.ui.reader.ReaderScriptConverter
import com.breakyuna.esjzone.ui.reader.ReaderScriptSnapshot
import com.breakyuna.esjzone.ui.reader.ReaderSettings
import com.breakyuna.esjzone.ui.reader.readerBodyTextStyle
import com.breakyuna.esjzone.ui.reader.ReaderNameReplace
import com.breakyuna.esjzone.ui.reader.ReaderNameReplaceSettings
import com.breakyuna.esjzone.ui.reader.ReaderChapterHeading
import com.breakyuna.esjzone.ui.reader.ReaderUnderlineSelection
import com.breakyuna.esjzone.ui.reader.ReaderBlocks
import com.breakyuna.esjzone.ui.reader.isBlankLine
import com.breakyuna.esjzone.ui.reader.ReaderBoundaryTurn
import com.breakyuna.esjzone.ui.reader.resolveReaderBoundaryPage
import com.breakyuna.esjzone.ui.reader.ReaderPageContent
import com.breakyuna.esjzone.ui.reader.ReaderShell
import com.breakyuna.esjzone.ui.reader.ReaderScrollAnchor
import com.breakyuna.esjzone.ui.reader.readerRebasedScrollAnchor
import com.breakyuna.esjzone.ui.reader.readerTapPageDirection
import com.breakyuna.esjzone.ui.reader.ReaderVolumeKeyDispatcher
import com.breakyuna.esjzone.ui.designsystem.AppFeedback
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.domain.reader.ReaderAnchor
import com.breakyuna.esjzone.domain.reader.ReaderBookmarkPosition
import com.breakyuna.esjzone.domain.reader.ReaderChapterDocument
import com.breakyuna.esjzone.domain.reader.readerChapterProgress
import com.breakyuna.esjzone.domain.reader.readerContentPosition
import com.breakyuna.esjzone.domain.reader.sourceText
import com.breakyuna.esjzone.offline.BookTextProgressIndex
import com.breakyuna.esjzone.offline.textProgressIndex
import com.breakyuna.esjzone.util.AppLogger

private data class ReaderTextSnapshot(
    val script: ReaderScript,
    val chapters: List<ReaderChapter>?,
    val values: Map<String, String>,
    val blockMappings: Map<ReaderBlock, com.breakyuna.esjzone.domain.reader.ReaderTextOffsets>,
    val nameReplace: com.breakyuna.esjzone.ui.reader.ReaderNameReplaceSettings
)

class ChapterPage(
    private val novelId: String,
    private val chapter: Chapter,
    private val history: ChapterStateHolder,
    private val chapterOrder: List<Chapter> = emptyList(),
    private val novelName: String = "",
    private val novelUrl: String = "",
    private val novelCoverUrl: String = "",
    private val resumeChapterProgress: Float? = null,
    internal val restoreFromLocalHistory: Boolean = false,
    private val searchHit: com.breakyuna.esjzone.domain.reader.ReaderSearchHit? = null,
    private val chapterOrderComplete: Boolean = true,
    private val keepRequestedChapterOnRestore: Boolean = false,
    /** Saved bookmark paragraph; opens like a resume, without consulting local history. */
    private val bookmarkAnchor: ReaderAnchor? = null,
    /** Open a saved underline after its chapter body is available. */
    private val initialUnderline: ReaderUnderline? = null
) : AppDestination {

    override val navKey = AppNavKey.Reader(
        ReaderRoute(novelId.trim().ifBlank { chapter.novelId() }, chapterIdentity(chapter), keepRequestedChapterOnRestore)
    )

    override val key: String get() = readerToken(navKey.route)

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val openReaderLink = rememberCommunityLinkOpener(navigator)
        val navigationSettled = com.breakyuna.esjzone.ui.navigation.LocalReaderNavigationSettled.current
        var entryAnimationFinished by remember { mutableStateOf(false) }
        LaunchedEffect(navigationSettled) {
            if (!entryAnimationFinished && navigationSettled) {
                withFrameNanos { }
                entryAnimationFinished = true
            }
        }

        val underlineModel = rememberAppViewModel { ReaderUnderlinesModel() }
        val underlineSelection = remember { ReaderUnderlineSelection() }
        val underlineFailureCount by underlineModel.state.collectAsStateWithLifecycle()
        val underlineContext = LocalContext.current
        val underlineFailureMessage = stringResource(R.string.reader_underline_failed)
        LaunchedEffect(underlineFailureCount) {
            if (underlineFailureCount > 0) android.widget.Toast.makeText(underlineContext,
                underlineFailureMessage, android.widget.Toast.LENGTH_SHORT).show()
        }
        val textMeasurer = rememberTextMeasurer()
        val stableTopInset = WindowInsets.statusBarsIgnoringVisibility.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val wide = appUsesWideLayout()
        val scope = rememberCoroutineScope()
        val sidePanels = rememberReaderSidePanelsState()
        var sideCommentChapter by remember { mutableStateOf<Chapter?>(null) }
        val context = LocalContext.current
        val historyState = history.state()

        val readerSettingsStore = PresentationAccess.readerSettings
        val storedReaderSettings by readerSettingsStore.settings.collectAsStateWithLifecycle()
        var globalReaderSettings by remember(storedReaderSettings) {
            mutableStateOf(storedReaderSettings)
        }
        val readerSettings by rememberUpdatedState(globalReaderSettings)
        val storedNameReplaceSettings by readerSettingsStore.nameReplaceSettings.collectAsStateWithLifecycle()
        val nameReplaceBookKey = com.breakyuna.esjzone.database.readingStatisticsBookKey(
            novelId, novelUrl, chapter.url
        )
        var nameReplaceSettings by remember(storedNameReplaceSettings, nameReplaceBookKey) {
            mutableStateOf(storedNameReplaceSettings.copy(activeBookKey = nameReplaceBookKey))
        }

        val view = LocalView.current
        val window = remember(view) {
            var ctx: android.content.Context? = view.context
            while (ctx is ContextWrapper) {
                if (ctx is Activity) return@remember ctx.window
                ctx = ctx.baseContext
            }
            null
        }
        ReaderBrightness(window, readerSettings.brightness)
        ReaderKeepScreenOn(window, readerSettings.keepScreenOn)
        var showReaderSettings by rememberSaveable {
            mutableStateOf(false)
        }
        val imageBackground by PresentationAccess.readerSettings.imageBackground.collectAsStateWithLifecycle()
        val appThemeMode by PresentationAccess.settings.themeMode
        val systemDark = isSystemInDarkTheme()
        val appIsLight = when (appThemeMode) {
            AppThemeMode.SYSTEM -> !systemDark
            AppThemeMode.LIGHT -> true
            AppThemeMode.DARK -> false
        }
        val effectiveReaderBackground = readerSettings.effectiveBackground(isDark = !appIsLight)
        val customBackground = effectiveReaderBackground == ReaderBackground.CUSTOM_IMAGE
        val readerContentColor = if (customBackground) remember(imageBackground) { Color(com.breakyuna.esjzone.ui.reader.readerGlowColors(imageBackground).text) }
            else effectiveReaderBackground.contentColor()
        val imageBackdrop = rememberReaderImageBackdrop(imageBackground, customBackground || showReaderSettings)
        val backgroundPainter = imageBackdrop.painter.takeIf { customBackground }
        val readerBackgroundColor = when {
            backgroundPainter != null -> Color.Black
            customBackground -> if (readerContentColor.luminance() < 0.5f) Color.White else Color(0xFF121212)
            else -> effectiveReaderBackground.containerColor()
        }
        val isLightBackground = if (backgroundPainter != null) {
            // Use the selected text color as the image-brightness proxy for system-bar icons.
            readerContentColor.luminance() < 0.5f
        } else readerBackgroundColor.luminance() > 0.5f
        val currentAppIsLight by rememberUpdatedState(appIsLight)

        DisposableEffect(window, view) {
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            onDispose {
                controller?.let {
                    it.isAppearanceLightStatusBars = currentAppIsLight
                    it.isAppearanceLightNavigationBars = currentAppIsLight
                }
            }
        }

        var showReaderContents by rememberSaveable {
            mutableStateOf(false)
        }
        var showBrightness by rememberSaveable { mutableStateOf(false) }
        var updatingBookmark by remember { mutableStateOf(false) }

        val readerTextStyle = readerBodyTextStyle(readerSettings)

        fun updateReaderSettings(settings: ReaderSettings) {
            if (settings != globalReaderSettings) {
                globalReaderSettings = settings
                readerSettingsStore.saveDebounced(settings)
            }
        }

        val requestedChapter = rememberSaveable {
            mutableStateOf(chapter)
        }

        val chapterPageModel =
            rememberAppViewModel {
                ChapterPageModel(
                    authorization = authorization,
                    requestedChapter = requestedChapter,
                    novelId = novelId,
                    chapterOrder = chapterOrder,
                    chapterOrderComplete = chapterOrderComplete,
                    novelName = novelName,
                    novelUrl = novelUrl,
                    novelCoverUrl = novelCoverUrl
                )
            }
        val scrollState = rememberLazyListState()
        val incomingState by chapterPageModel.state.collectAsStateWithLifecycle()
        // A head change requires requestScrollToItem, which cancels an active scroll.
        // Keep the visible window stable until the gesture/fling ends; ordinary appends stay live.
        var presentedState by remember(chapterPageModel, requestedChapter.value.url) {
            mutableStateOf<ChapterPageModel.State>(incomingState)
        }
        val presentedChapters = (presentedState as? ChapterPageModel.State.Result)?.chapters.orEmpty()
        val incomingChapters = (incomingState as? ChapterPageModel.State.Result)?.chapters.orEmpty()
        val deferWindowUpdate = readerSettings.pageAnimation == ReaderPageAnimation.VERTICAL_SCROLL &&
            com.breakyuna.esjzone.domain.reader.shouldDeferReaderWindowUpdate(
                presentedChapters.map { chapterIdentity(it.chapter) },
                incomingChapters.map { chapterIdentity(it.chapter) },
                scrollState.isScrollInProgress
            )
        val state by rememberUpdatedState(if (deferWindowUpdate) presentedState else incomingState)
        SideEffect { if (!deferWindowUpdate) presentedState = incomingState }
        val resolvedNovelName by chapterPageModel.novelNameState
        var wenkuVerificationChapter by remember { mutableStateOf<Chapter?>(null) }
        var dismissedWenkuPrompt by remember { mutableStateOf<String?>(null) }
        val pendingWenkuVerification = (state as? ChapterPageModel.State.Result)?.verificationChapter
        val pendingWenkuResult = state as? ChapterPageModel.State.Result
        if (entryAnimationFinished && pendingWenkuVerification != null &&
            pendingWenkuVerification.url != dismissedWenkuPrompt && wenkuVerificationChapter == null) {
            AlertDialog(
                modifier = Modifier.contentArrival(),
                onDismissRequest = { dismissedWenkuPrompt = pendingWenkuVerification.url },
                title = { Text(stringResource(R.string.wenku_verification_title)) },
                text = { Text(stringResource(
                    if (pendingWenkuResult?.verificationWebViewUnavailable == true)
                        R.string.wenku_webview_unavailable_desc
                    else if (pendingWenkuResult?.verificationStorageUnavailable == true)
                        R.string.wenku_cookie_store_unavailable_desc
                    else R.string.wenku_verification_message
                )) },
                confirmButton = {
                    TextButton(onClick = {
                        dismissedWenkuPrompt = pendingWenkuVerification.url
                        if (pendingWenkuResult?.verificationWebViewUnavailable == true ||
                            pendingWenkuResult?.verificationStorageUnavailable == true) {
                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse(EsjzoneUrls.resolve(pendingWenkuVerification.url)))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } else {
                            wenkuVerificationChapter = pendingWenkuVerification
                        }
                    }) { Text(stringResource(
                        if (pendingWenkuResult?.verificationWebViewUnavailable == true ||
                            pendingWenkuResult?.verificationStorageUnavailable == true)
                            R.string.wenku_open_browser else R.string.wenku_verification_open)) }
                },
                dismissButton = {
                    TextButton(onClick = { dismissedWenkuPrompt = pendingWenkuVerification.url }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
        if (wenkuVerificationChapter != null) {
            WenkuVerificationDialog(
                url = EsjzoneUrls.resolve(wenkuVerificationChapter!!.url),
                acceptChapterContent = true,
                onVerified = { html ->
                    val verified = wenkuVerificationChapter
                    val retryPending = verified != null && pendingWenkuVerification?.url == verified.url
                    wenkuVerificationChapter = null
                    dismissedWenkuPrompt = null
                    scope.launch {
                        if (verified != null && html != null) {
                            val cached = withContext(Dispatchers.IO) {
                                com.breakyuna.esjzone.network.EsjzoneClient.importWenkuBrowserChapter(
                                    verified, EsjzoneUrls.resolve(verified.url), html)
                            }
                            if (!cached) com.breakyuna.esjzone.util.AppLogger.w(
                                "ChapterPageModel",
                                "Browser-loaded chapter could not be validated or cached; retrying network"
                            )
                        }
                        if (retryPending) {
                            chapterPageModel.retryPendingVerification(verified)
                        } else {
                            chapterPageModel.openChapter(requestedChapter.value)
                        }
                    }
                },
                onUnavailable = {
                    val target = wenkuVerificationChapter ?: pendingWenkuVerification
                    wenkuVerificationChapter = null
                    if (pendingWenkuVerification != null && target != null) chapterPageModel.markPendingStorageUnavailable(target)
                    else chapterPageModel.openChapter(requestedChapter.value)
                },
                onDismiss = { wenkuVerificationChapter = null }
            )
        }

        var showToolbar by rememberSaveable {
            mutableStateOf(false)
        }
        LaunchedEffect(showReaderSettings) {
            if (showReaderSettings) showToolbar = true
        }
        val systemBarBackgroundIsLight = if (showToolbar) {
            MaterialTheme.colorScheme.surface.luminance() > 0.5f
        } else isLightBackground
        LaunchedEffect(systemBarBackgroundIsLight, appThemeMode, systemDark, window, view) {
            window?.let {
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = systemBarBackgroundIsLight
                controller.isAppearanceLightNavigationBars = systemBarBackgroundIsLight
            }
        }
        var readerToolbarHeightPx by remember { mutableIntStateOf(0) }
        var readerTopToolbarHeightPx by remember { mutableIntStateOf(0) }

        val lifecycleOwner = LocalLifecycleOwner.current
        var readerResumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
        var commentReturnKey by rememberSaveable { mutableStateOf<String?>(null) }
        var commentReturnOffset by rememberSaveable { mutableStateOf(0) }
        var commentReturnChapterUrl by rememberSaveable { mutableStateOf<String?>(null) }
        var commentReturnChapterName by rememberSaveable { mutableStateOf("") }
        var commentRecoveryStarted by remember { mutableStateOf(false) }
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> readerResumed = true
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> readerResumed = false
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        LaunchedEffect(navigationSettled, lifecycleOwner) {
            if (navigationSettled && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                readerResumed = true
            }
        }
        var pendingBoundaryTurn by remember { mutableStateOf<ReaderBoundaryTurn?>(null) }
        var progressPreview by remember { mutableStateOf<ReaderBookLocation?>(null) }
        var progressReturnLocation by remember { mutableStateOf<ReaderBookLocation?>(null) }
        var pendingSeekLocation by remember { mutableStateOf<ReaderBookLocation?>(null) }
        var pendingUnderline by remember(chapter.url) {
            mutableStateOf<Pair<Chapter, ReaderUnderline>?>(initialUnderline?.let { chapter to it })
        }
        var pendingBookmark by remember { mutableStateOf<Pair<Chapter, ReaderAnchor>?>(null) }
        // Bind the saved anchor to the opened chapter's current identity.
        val initialBookmarkAnchor = remember(chapter.url) { bookmarkAnchor?.copy(chapterKey = chapterIdentity(chapter)) }
        val fixedResume = searchHit != null || initialBookmarkAnchor != null || initialUnderline != null
        var resolvedResumeProgress by remember(chapter.url) { mutableStateOf(resumeChapterProgress ?: if (fixedResume) 0f else null) }
        var resolvedResumeAnchor by remember(chapter.url) { mutableStateOf(initialBookmarkAnchor ?: searchHit?.anchor) }
        var restoreLookupPending by remember(chapter.url) { mutableStateOf(!fixedResume && (restoreFromLocalHistory || resumeChapterProgress != null)) }
        // Do not save the initial zero position before the stored location is restored.
        var resumePending by remember(chapter.url, resumeChapterProgress, restoreFromLocalHistory) {
            mutableStateOf(fixedResume || resumeChapterProgress != null || restoreFromLocalHistory)
        }
        LaunchedEffect(chapterPageModel, restoreFromLocalHistory, novelId, chapter.url, resumeChapterProgress) {
            if (fixedResume || (!restoreFromLocalHistory && resumeChapterProgress == null)) {
                chapterPageModel.getDetail(requestedChapter.value)
                return@LaunchedEffect
            }
            val started = System.nanoTime()
            // Only a latest-history restore can redirect the request to another chapter.
            // An explicit route can load while Room looks up its matching anchor.
            requestedChapter.value = chapter
            if (!restoreFromLocalHistory) chapterPageModel.getDetail(chapter)
            try {
                lookupChapterResume(novelId, novelUrl, chapter, restoreFromLocalHistory)?.let { saved ->
                    if (restoreFromLocalHistory) requestedChapter.value = saved.chapter
                    resolvedResumeProgress = saved.progress
                    resolvedResumeAnchor = saved.anchor
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AppLogger.w("ChapterPage", "Unable to restore local reading position", error)
            } finally {
                restoreLookupPending = false
                AppLogger.i("ReaderTiming", "historyMs=${(System.nanoTime() - started) / 1_000_000}")
            }
            if (restoreFromLocalHistory) chapterPageModel.getDetail(requestedChapter.value)
        }
        var isBookProgressDragging by remember { mutableStateOf(false) }
        var draggingBookProgress by remember { mutableStateOf<Float?>(null) }
        var isProgrammaticScroll by remember { mutableStateOf(false) }

        fun dismissProgressPreview() {
            progressPreview = null
            progressReturnLocation = null
            draggingBookProgress = null
            isBookProgressDragging = false
        }

        LaunchedEffect(scrollState.isScrollInProgress) {
            if (scrollState.isScrollInProgress && !isProgrammaticScroll) {
                pendingBoundaryTurn = null
                if (showToolbar && !showReaderSettings && !showBrightness) {
                    showToolbar = false
                }
                if (progressPreview != null) {
                    dismissProgressPreview()
                }
            }
        }

        // Let NavDisplay own page back gestures, including predictive-back cancellation.
        // Only consume back here when there is reader UI to dismiss first.
        BackHandler(enabled = sidePanels.isVisible || showBrightness ||
            showReaderSettings || showReaderContents || progressPreview != null) {
            when {
                sidePanels.isVisible -> sidePanels.close()
                showBrightness -> showBrightness = false
                showReaderSettings -> showReaderSettings = false
                showReaderContents -> showReaderContents = false
                progressPreview != null -> dismissProgressPreview()
                else -> Unit
            }
        }

        val continuousLoadThreshold = with(LocalDensity.current) { 720.dp.toPx().toInt() }
        val previousLoadThreshold = with(LocalDensity.current) { 240.dp.toPx().toInt() }
        val chapterActivationOffset = with(density) { 56.dp.toPx().roundToInt() }
        val result = state as? ChapterPageModel.State.Result
        val showNextLoading = rememberReaderBoundaryLoading(result?.isLoadingNext == true, result?.next?.url)
        val showPreviousLoading = rememberReaderBoundaryLoading(result?.isLoadingPrevious == true, result?.previous?.url)
        val windowChapters = remember(result?.chapters) { result?.chapters.orEmpty().map { it.chapter } }
        val underlines by remember(windowChapters) {
            underlineModel.underlines(windowChapters)
        }.collectAsStateWithLifecycle(initialValue = emptyMap())
        val windowBookmarks by remember(windowChapters) {
            if (windowChapters.isEmpty()) flowOf(null)
            else underlineModel.bookmarks(windowChapters).map { windowChapters to it }
        }.collectAsStateWithLifecycle(initialValue = null)
        val bookmarksLoaded = windowChapters.isNotEmpty() && windowBookmarks?.first == windowChapters
        val readerBookmarks = windowBookmarks?.second.orEmpty()
        // Bookmark rows are observed, so adding or removing one redraws its marker at once.
        val bookmarkedParagraphs by produceState<Map<String, Set<Int>>>(emptyMap(), readerBookmarks, result?.chapters) {
            val chapters = result?.chapters.orEmpty()
            value = withContext(Dispatchers.Default) {
                val anchors = readerBookmarks.groupBy(::bookmarkChapterIdentity)
                chapters.filter { !it.requiresPassword }.mapNotNull { entry ->
                    val key = chapterIdentity(entry.chapter)
                    val paragraphs = anchors[key].orEmpty().mapNotNull { row ->
                        com.breakyuna.esjzone.ui.reader.ReaderBookmarkMarker.paragraph(entry.document, key,
                            ReaderAnchor.decode(row.anchor))
                    }.toSet()
                    paragraphs.takeIf { it.isNotEmpty() }?.let { key to it }
                }.toMap()
            }
        }
        var initialScrollPrimed by remember { mutableStateOf(false) }
        var entryContentRevealed by remember { mutableStateOf(false) }
        var positionRestoreFailed by remember { mutableStateOf(false) }
        var positionRestoreAttempt by remember { mutableIntStateOf(0) }
        val requestedChapterLocked = result?.chapters?.any {
            sameReaderChapter(it.chapter, requestedChapter.value) && it.requiresPassword
        } == true
        val resumePositioning = resumePending && !requestedChapterLocked
        val hasPendingMark = pendingBookmark != null || pendingUnderline != null
        val markPositioning = hasPendingMark && !requestedChapterLocked
        val windowLoadingAllowed = canLoadReaderWindow(entryContentRevealed, resumePending, requestedChapterLocked) &&
            pendingSeekLocation == null && !markPositioning &&
            readerResumed && !deferWindowUpdate
        var convertedText by remember { mutableStateOf<ReaderTextSnapshot?>(null) }
        val transformedValues = convertedText?.values?.takeIf { it.isNotEmpty() }
        val readerTextTransform: (String) -> String = remember(transformedValues) {
            // Keep the last rendered text until its replacement snapshot is ready.
            // Falling back to source text here would reflow the visible paragraph twice.
            // Composition/layout only looks up immutable, background-prepared results.
            val transform: (String) -> String = { text -> transformedValues?.get(text) ?: text }
            transform
        }
        LaunchedEffect(readerSettings.script, result?.chapters, nameReplaceSettings) {
            val script = readerSettings.script
            val names = nameReplaceSettings
            val chapters = result?.chapters.orEmpty()
            if (chapters.isEmpty()) {
                convertedText = null
                return@LaunchedEffect
            }
            val previous = convertedText?.takeIf { it.script == script && it.nameReplace == names }?.let {
                ReaderScriptSnapshot(it.script, it.values, it.blockMappings, names)
            }
            val started = System.nanoTime()
            val snapshot = withContext(Dispatchers.Default) {
                val workerContext = currentCoroutineContext()
                val prepared = ReaderScriptConverter.snapshot(chapters.map { it.document }, script, previous, names,
                    checkCancelled = { workerContext.ensureActive() })
                val values = if (script == ReaderScript.ORIGINAL && !ReaderNameReplace.isActive(names)) {
                    prepared.values
                } else prepared.values.toMutableMap().apply {
                    chapters.forEach { entry ->
                        workerContext.ensureActive()
                        val name = entry.chapter.name
                        if (name.isNotBlank() && name !in this) {
                            this[name] = ReaderNameReplace.apply(ReaderScriptConverter.convert(name, script), names)
                        }
                    }
                }.toMap()
                ReaderTextSnapshot(script, chapters, values, prepared.blockMappings, names)
            }
            convertedText = snapshot
            AppLogger.i("ReaderTiming", "scriptMs=${(System.nanoTime() - started) / 1_000_000} chapters=${chapters.size}")
        }
        val pagedMode = readerSettings.pageAnimation != ReaderPageAnimation.VERTICAL_SCROLL
        // Includes the status row and the navigation/cutout padding inside it.
        var readerStatusHeightPx by remember { mutableStateOf(0) }
        val readerStatusInset = with(density) { readerStatusHeightPx.toDp() }
        val (scrollStatusInset, scrollContentBottomPadding) = readerScrollBottomSpace(
            ReaderLayout.contentBottomPadding,
            readerStatusInset
        )
        // Reserve bars according to reader settings, not temporary toolbar visibility.
        // Showing chrome must not change page boundaries or restore a different page.
        val pageTopPadding = if (pagedMode) {
            ReaderLayout.pagedContentPadding + if (readerSettings.showSystemStatusBar) stableTopInset
                else WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
        } else ReaderLayout.contentTopPadding + stableTopInset
        val pageBottomPadding = if (pagedMode) {
            ReaderLayout.pagedContentPadding + readerStatusInset
        } else scrollContentBottomPadding
        var readerViewport by remember { mutableStateOf(IntSize.Zero) }
        val pagination = chapterPagination(
            result?.chapters, readerViewport, pageTopPadding, pageBottomPadding,
            readerSettings, readerTextStyle, nameReplaceSettings
        )
        val textLayouts = remember(pagination.layoutKey, convertedText?.script, convertedText?.nameReplace) {
            androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.text.TextLayoutResult>()
        }
        var paginationSnapshot by remember { mutableStateOf<ReaderPaginationSnapshot?>(null) }
        val textConfigurationReady = convertedText?.script == readerSettings.script &&
            convertedText?.nameReplace == nameReplaceSettings
        val scriptReady = result?.chapters.isNullOrEmpty() ||
            (textConfigurationReady && convertedText?.chapters == result?.chapters)
        val paginationReady = !pagedMode || (scriptReady && paginationSnapshot?.key == pagination.key)
        val pagedDisplayItems = remember(paginationSnapshot, result?.chapters) {
            paginationSnapshot?.itemsFor(result?.chapters.orEmpty()).orEmpty()
        }
        val displayItems = if (pagedMode) pagedDisplayItems else {
            remember(result?.chapters) { scrollChapterItems(result?.chapters.orEmpty()) }
        }
        val pageTurnInProgressForBoundary = remember { mutableStateOf(false) }
        val pagedTurns = remember { ReaderPageTurnQueue() }
        // A departing Pager may still request keys during a mode switch. Keep its
        // count and provider on the same paginated snapshot, never scroll chunks.
        val currentPagedDisplayItems by rememberUpdatedState(pagedDisplayItems)
        val horizontalPagerState = rememberPagerState(pageCount = { currentPagedDisplayItems.size })
        LaunchedEffect(horizontalPagerState.isScrollInProgress, pagedMode) {
            if (pagedMode && horizontalPagerState.isScrollInProgress) {
                if (!pageTurnInProgressForBoundary.value && !isProgrammaticScroll) pendingBoundaryTurn = null
                if (showToolbar && !showReaderSettings && !showBrightness) showToolbar = false
                if (progressPreview != null) dismissProgressPreview()
            }
        }
        val displayIndexByKey = remember(displayItems) {
            displayItems.mapIndexed { index, item -> item.key to index }.toMap()
        }
        val displayByKey = remember(displayItems) { displayItems.associateBy { it.key } }
        val hasPreviousVerification = result?.verificationChapter != null && result.verificationOffset < 0
        val hasPreviousRetry = result?.previousFailed == true
        val readerBodyStartOffset = com.breakyuna.esjzone.ui.reader.readerBodyListIndex(
            0, hasPreviousVerification, hasPreviousRetry
        )
        fun readerListIndex(bodyIndex: Int): Int = bodyIndex + readerBodyStartOffset

        // Keep the body out of composition until its first measure has a target.
        // requestScrollToItem does not need an existing LazyColumn layout.
        LaunchedEffect(result?.chapters, restoreLookupPending, scriptReady, pagedMode) {
            if (initialScrollPrimed || result == null || restoreLookupPending || !scriptReady) return@LaunchedEffect
            val current = result.chapters.firstOrNull { sameReaderChapter(it.chapter, requestedChapter.value) }
                ?: return@LaunchedEffect
            if (!pagedMode && resumePending && resolvedResumeProgress != null) {
                val chapterKey = chapterIdentity(current.chapter)
                val start = displayItems.indexOfFirst { it.chapterKey == chapterKey }
                if (start < 0) return@LaunchedEffect
                val bodyIndex = com.breakyuna.esjzone.ui.reader.readerInitialBodyIndex(
                    current.document, chapterKey, resolvedResumeProgress, resolvedResumeAnchor)
                scrollState.requestScrollToItem(readerListIndex(start + bodyIndex))
            }
            initialScrollPrimed = true
        }

        // Both prepending and trimming old chapters can move a paragraph beyond
        // LazyColumn's nearby key map. Rebase its key before the next measure.
        val previousScrollHead = remember(scrollState, pagedMode, requestedChapter.value.url) {
            arrayOfNulls<String>(1)
        }
        var pendingScrollAnchor by remember(scrollState, pagedMode, requestedChapter.value.url) {
            mutableStateOf<ReaderScrollAnchor?>(null)
        }
        val scrollHead = displayItems.firstOrNull()?.key
        val scrollWindowAnchor = if (!pagedMode && previousScrollHead[0] != scrollHead) {
            val visible = scrollState.layoutInfo.visibleItemsInfo.firstOrNull {
                it.index == scrollState.firstVisibleItemIndex
            }?.let { item ->
                ReaderScrollAnchor(item.key.toString(), item.index, scrollState.firstVisibleItemScrollOffset)
            }
            readerRebasedScrollAnchor(previousScrollHead[0], scrollHead, visible,
                displayIndexByKey, readerBodyStartOffset)
        } else null
        SideEffect {
            previousScrollHead[0] = scrollHead
            if (scrollWindowAnchor != null && !resumePositioning && pendingSeekLocation == null &&
                !isProgrammaticScroll && pendingBoundaryTurn == null) {
                pendingScrollAnchor = scrollWindowAnchor
                scrollState.requestScrollToItem(scrollWindowAnchor.index, scrollWindowAnchor.offset)
            }
        }
        LaunchedEffect(pendingScrollAnchor, displayIndexByKey, readerBodyStartOffset) {
            val anchor = pendingScrollAnchor ?: return@LaunchedEffect
            val bodyIndex = displayIndexByKey[anchor.key]
            if (bodyIndex == null) {
                pendingScrollAnchor = null
                return@LaunchedEffect
            }
            kotlinx.coroutines.withTimeoutOrNull(2000L) {
                snapshotFlow {
                    scrollState.isScrollInProgress || scrollState.layoutInfo.visibleItemsInfo.any {
                        it.key == anchor.key && it.index == readerListIndex(bodyIndex)
                    }
                }.first { it }
            }
            if (pendingScrollAnchor == anchor) pendingScrollAnchor = null
        }
        val loadedReaderChapterKeys = result?.chapters
            .orEmpty()
            .map { chapterIdentity(it.chapter) }
        fun scrollSnapshot(): ReaderScrollSnapshot {
            val currentResult = state as? ChapterPageModel.State.Result
            val layout = scrollState.layoutInfo
            val visibleChapterItems = layout.visibleItemsInfo
                .filter { it.key.toString() in displayByKey }
            val layoutMatchesLoadedWindow =
                (state as? ChapterPageModel.State.Result)?.chapters == result?.chapters &&
                visibleChapterItems.isNotEmpty() && visibleChapterItems.all { item ->
                    displayItems.getOrNull(item.index - readerListIndex(0))?.key == item.key
                }
            return ReaderScrollSnapshot(
                firstVisibleIndex = scrollState.firstVisibleItemIndex,
                firstVisibleOffset = scrollState.firstVisibleItemScrollOffset,
                firstVisibleChapterKey = visibleChapterItems.firstOrNull()
                    ?.takeIf { it.index == readerListIndex(0) }
                    ?.let { displayByKey[it.key.toString()]?.chapterKey },
                lastVisibleChapterKey = visibleChapterItems.lastOrNull()
                    ?.let { displayByKey[it.key.toString()]?.chapterKey },
                distanceToLoadedTail = visibleChapterItems.lastOrNull()
                    ?.takeIf { it.index == readerListIndex(displayItems.lastIndex) }?.let { item ->
                    (
                        item.offset + item.size - layout.viewportEndOffset
                    ).coerceAtLeast(0)
                } ?: Int.MAX_VALUE,
                loadedChapterKeys = loadedReaderChapterKeys,
                layoutMatchesLoadedWindow = layoutMatchesLoadedWindow,
                isScrollInProgress = scrollState.isScrollInProgress,
                isProgrammaticScroll = isProgrammaticScroll || pendingScrollAnchor != null,
                canScrollForward = scrollState.canScrollForward,
                canScrollBackward = scrollState.canScrollBackward,
                hasNextChapter = currentResult?.next != null,
                isLoadingNext = currentResult?.isLoadingNext == true,
                hasPreviousChapter = currentResult?.previous != null,
                isLoadingPrevious = currentResult?.isLoadingPrevious == true
            )
        }
        val onBoundaryScroll by rememberUpdatedState { deltaY: Float ->
            if (!pagedMode && windowLoadingAllowed &&
                ((deltaY < 0f && !scrollState.canScrollForward) ||
                    (deltaY > 0f && !scrollState.canScrollBackward))) {
                when (com.breakyuna.esjzone.domain.reader.readerBoundaryLoadDirection(scrollSnapshot(), deltaY)) {
                    true -> chapterPageModel.loadNextChapter()
                    false -> chapterPageModel.loadPreviousChapter()
                    null -> Unit
                }
            }
        }
        val boundaryScrollConnection = remember {
            object : NestedScrollConnection {
                private fun observeDrag(delta: Offset, source: NestedScrollSource) {
                    if (source == NestedScrollSource.UserInput && abs(delta.y) > abs(delta.x)) {
                        onBoundaryScroll(delta.y)
                    }
                }

                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    observeDrag(available, source)
                    // Observe the drag without taking movement from LazyColumn or its overscroll.
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    // Also catch the final input that reaches the edge before a baseline exists.
                    observeDrag(consumed + available, source)
                    return Offset.Zero
                }
            }
        }
        val pagerVisibleItem by remember(displayByKey, horizontalPagerState) {
            derivedStateOf {
                horizontalPagerState.layoutInfo.visiblePagesInfo
                    .firstOrNull { it.index == horizontalPagerState.currentPage }
                    ?.let { displayByKey[it.key.toString()] }
            }
        }
        val pagerLayoutReady by remember(displayItems, horizontalPagerState) {
            derivedStateOf {
                horizontalPagerState.layoutInfo.visiblePagesInfo.any {
                    it.index == horizontalPagerState.currentPage &&
                        it.key == displayItems.getOrNull(it.index)?.key
                }
            }
        }
        val firstItemByChapter = remember(displayItems) {
            displayItems.mapIndexedNotNull { index, item ->
                if (item.ordinal == 0) item.chapterKey to index else null
            }.toMap()
        }
        LaunchedEffect(readerResumed, commentReturnKey, displayItems, readerBodyStartOffset) {
            val key = commentReturnKey ?: return@LaunchedEffect
            if (!readerResumed) return@LaunchedEffect
            val index = displayIndexByKey[key] ?: run {
                if (result != null && !commentRecoveryStarted) {
                    val url = commentReturnChapterUrl
                    if (!url.isNullOrBlank()) {
                        commentRecoveryStarted = true
                        chapterPageModel.openChapter(Chapter(commentReturnChapterName, url, false))
                    }
                }
                return@LaunchedEffect
            }
            isProgrammaticScroll = true
            try {
                if (pagedMode) horizontalPagerState.scrollToPage(index)
                else scrollState.scrollToItem(readerListIndex(index), commentReturnOffset)
                commentReturnKey = null
                commentReturnChapterUrl = null
                commentRecoveryStarted = false
            } finally {
                isProgrammaticScroll = false
            }
        }
        var retainedActiveChapterKey by rememberSaveable {
            mutableStateOf(chapterIdentity(chapter))
        }
        val visibleActiveChapterKey by remember(displayByKey, scrollState, chapterActivationOffset,
            pagedMode, horizontalPagerState, pagerVisibleItem) {
            derivedStateOf(structuralEqualityPolicy()) {
                if (pagedMode) {
                    pagerVisibleItem?.chapterKey
                } else {
                    val visibleChapters = scrollState.layoutInfo.visibleItemsInfo
                        .mapNotNull { item ->
                            displayByKey[item.key.toString()]?.let { it.chapterKey to item.offset }
                        }
                    visibleChapters
                        .lastOrNull { it.second <= chapterActivationOffset }
                        ?.first
                        ?: visibleChapters.firstOrNull()?.first
                }
            }
        }
        LaunchedEffect(requestedChapter.value.url) {
            retainedActiveChapterKey = chapterIdentity(requestedChapter.value)
        }
        LaunchedEffect(visibleActiveChapterKey, result?.chapters) {
            val key = visibleActiveChapterKey ?: return@LaunchedEffect
            if (result?.chapters?.any { chapterIdentity(it.chapter) == key } == true) {
                retainedActiveChapterKey = key
            }
        }
        val activeChapter = remember(result?.chapters, retainedActiveChapterKey) {
            result?.chapters?.firstOrNull {
                chapterIdentity(it.chapter) == retainedActiveChapterKey
            }
        }
        val activeChapterKey = remember(activeChapter?.chapter) {
            activeChapter?.chapter?.let(::chapterIdentity)
        }
        // A growing reading window does not invalidate an unchanged visible chapter.
        // Full-window readiness still gates seeks and cross-chapter restoration below.
        val visiblePageEntry = pagerVisibleItem?.entry
            ?: pagedDisplayItems.getOrNull(horizontalPagerState.currentPage)?.entry
        val visibleScriptReady = textConfigurationReady && visiblePageEntry != null &&
            convertedText?.chapters?.contains(visiblePageEntry) == true
        val visiblePaginationReady = !pagedMode || (visibleScriptReady &&
            paginationSnapshot?.hasReadablePage(pagination.layoutKey, visiblePageEntry, result?.chapters.orEmpty()) == true)
        val firstContentStarted = remember(chapterPageModel, requestedChapter.value.url) { System.nanoTime() }
        // Read layout state only in the one-shot observer, using the latest content.
        val isContentLaidOut by rememberUpdatedState {
            result != null && if (pagedMode) {
                visiblePaginationReady && pagerLayoutReady
            } else scrollState.layoutInfo.visibleItemsInfo.any { it.key.toString() in displayByKey }
        }
        val firstContentPagedMode by rememberUpdatedState(pagedMode)
        LaunchedEffect(firstContentStarted, scrollState) {
            snapshotFlow { isContentLaidOut() }.first { it }
            androidx.compose.runtime.withFrameNanos { }
            AppLogger.i("ReaderTiming", "firstContentFrameMs=${(System.nanoTime() - firstContentStarted) / 1_000_000} paged=$firstContentPagedMode")
        }
        val activeChapterItem by remember(displayByKey, activeChapter, scrollState) {
            derivedStateOf {
                scrollState.layoutInfo.visibleItemsInfo.firstOrNull {
                    displayByKey[it.key.toString()]?.chapterKey == activeChapterKey
                }
            }
        }
        val isAtEndOfChapter = remember(displayByKey, activeChapter, scrollState, pagedMode,
            horizontalPagerState, pagerVisibleItem) {
            derivedStateOf(structuralEqualityPolicy()) {
                if (pagedMode) {
                    val item = pagerVisibleItem
                    item != null && item.chapterKey == activeChapterKey &&
                        item.ordinal == item.itemCount - 1
                } else {
                    val layoutInfo = scrollState.layoutInfo
                    val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull() ?: return@derivedStateOf false
                    val item = displayByKey[lastVisible.key.toString()]
                    item != null && item.chapterKey == activeChapterKey &&
                        item.ordinal == item.itemCount - 1 &&
                        (lastVisible.offset + lastVisible.size <= layoutInfo.viewportEndOffset)
                }
            }
        }
        fun searchHighlights(item: ReaderDisplayItem): List<com.breakyuna.esjzone.domain.reader.ReaderHighlight> =
            searchHit?.takeIf { it.anchor.matches(item.chapterKey, item.entry.document) }?.highlights.orEmpty()

        val displayedMappings = if (pagedMode) paginationSnapshot?.blockMappings else convertedText?.blockMappings
        fun displayMapping(block: ReaderBlock) = displayedMappings?.get(block)
        val identityOffsets = remember(result?.chapters, scriptReady) {
            java.util.IdentityHashMap<ReaderBlock, com.breakyuna.esjzone.domain.reader.ReaderTextOffsets>()
        }
        fun textOffsets(block: ReaderBlock): com.breakyuna.esjzone.domain.reader.ReaderTextOffsets =
            displayMapping(block) ?: identityOffsets.getOrPut(block) {
                val source = block.sourceText()
                val pendingMapping = if (scriptReady) null else readerUnindentedOffsets(source)
                pendingMapping ?: com.breakyuna.esjzone.domain.reader.ReaderTextOffsets.identity(source)
            }

        // Quotes are read on the database thread, so rebuild mappings instead of sharing the UI cache.
        fun underlineQuote(document: ReaderChapterDocument):
            (com.breakyuna.esjzone.domain.reader.ReaderUnderlineRange) -> String? {
            val script = readerSettings.script
            val names = nameReplaceSettings
            return { range ->
                readerUnderlineQuote(document.blocks.getOrNull(range.blockIndex), range) {
                    readerDisplayOffsets(it, script, names)
                }
            }
        }

        fun underlineInfo(target: Chapter): ReaderUnderlineInfo {
            val id = novelId.ifBlank { target.novelId() }
            val title = com.breakyuna.esjzone.novellibrary.novel.validNovelTitle(
                resolvedNovelName, id, novelUrl, target.name)
            return ReaderUnderlineInfo(
                novelId = id.takeIf(String::isNotBlank),
                novelName = title.takeIf(String::isNotBlank),
                novelUrl = novelUrl.takeIf(String::isNotBlank),
                chapterName = target.name.takeIf(String::isNotBlank),
                coverUrl = novelCoverUrl.takeIf { it.isNotBlank() && !it.startsWith("file:", ignoreCase = true) }
            )
        }

        LaunchedEffect(underlines, result?.chapters, resolvedNovelName, novelId, novelUrl, novelCoverUrl) {
            result?.chapters.orEmpty().filter { !it.requiresPassword }.forEach { entry ->
                val key = chapterIdentity(entry.chapter)
                if (!underlines[key].isNullOrEmpty()) underlineModel.rememberChapterInfo(key, underlineInfo(entry.chapter))
            }
        }

        // Marks saved before original-text offsets carry rendered offsets; re-anchor them once recognised.
        LaunchedEffect(underlines, result?.chapters, scriptReady, nameReplaceSettings) {
            if (!scriptReady) return@LaunchedEffect
            val names = nameReplaceSettings
            val saved = underlines
            val chapters = result?.chapters.orEmpty()
            val pending = withContext(Dispatchers.Default) {
                chapters.filter { !it.requiresPassword }.mapNotNull { entry ->
                    val key = chapterIdentity(entry.chapter)
                    val rows = saved[key] ?: return@mapNotNull null
                    val blocks = entry.document.blocks
                    if (!ReaderUnderlines.hasLegacyRanges(rows, blocks)) return@mapNotNull null
                    val anchors = readerUnderlineAnchors(entry.document, names)
                    val migrate: (List<ReaderUnderline>) -> List<ReaderUnderline> = { current ->
                        ReaderUnderlines.migrateToSource(current, blocks, anchors::resolve) {
                            readerLegacyUnderlineRenderings(it, names)
                        }
                    }
                    if (migrate(rows) == rows) null else key to migrate
                }
            }
            pending.forEach { (key, migrate) -> underlineModel.migrate(key, migrate) }
        }

        fun anchorFor(item: ReaderDisplayItem, pixelOffset: Int = 0, itemSize: Int = 1): ReaderAnchor? {
            val document = item.entry.document
            if (document.contentFingerprint.isBlank() || !scriptReady) return null
            val page = item.page
            if (item.ordinal == 0 && (page == null || page.contentPosition < 0f)) {
                return ReaderAnchor(item.chapterKey, document.contentFingerprint, -1, kind = "heading")
            }
            val blockIndex = page?.contentPosition?.toInt() ?: (item.ordinal - 1)
            val block = document.blocks.getOrNull(blockIndex) ?: return null
            if (block is ReaderBlock.Image || block == ReaderBlock.LineBreak) {
                return ReaderAnchor(item.chapterKey, document.contentFingerprint, blockIndex, kind = "image",
                    fraction = chapterProgressFor(pixelOffset, itemSize) ?: 0f)
            }
            if (block.isBlankLine()) return ReaderAnchor(item.chapterKey, document.contentFingerprint, blockIndex)
            val displayOffset = if (page != null) {
                when (val first = page.segments.firstOrNull()) {
                    is com.breakyuna.esjzone.ui.reader.ReaderPageSegment.TextLine -> first.startOffset
                    is com.breakyuna.esjzone.ui.reader.ReaderPageSegment.Divider -> first.startOffset
                    else -> 0
                }
            } else {
                val layout = textLayouts[item.key] ?: return null
                layout.getLineStart(layout.getLineForVerticalPosition((-pixelOffset).coerceAtLeast(0).toFloat()))
            }
            val sourceOffset = displayMapping(block)?.toSource(displayOffset) ?: displayOffset
            return ReaderAnchor(item.chapterKey, document.contentFingerprint, blockIndex, sourceOffset)
        }
        val measuredAnchorState = remember(displayByKey, activeChapter, scrollState, pagedMode,
            horizontalPagerState, textLayouts, scriptReady, readerSettings.script, convertedText, nameReplaceSettings) {
            derivedStateOf(structuralEqualityPolicy()) {
                if (pagedMode) pagerVisibleItem?.let { anchorFor(it) } else activeChapterItem?.let { visible ->
                    displayByKey[visible.key.toString()]?.let { anchorFor(it, visible.offset, visible.size) }
                }
            }
        }
        val measuredAnchor by measuredAnchorState
        // Prefer a paragraph that starts on screen, with visible continuation text as a fallback.
        val bookmarkTarget by remember(displayByKey, scrollState, pagedMode, horizontalPagerState,
            scriptReady) {
            derivedStateOf(structuralEqualityPolicy()) {
                if (!scriptReady) null
                else if (pagedMode) pagerVisibleItem?.let(::pageBookmarkTarget)
                else with(scrollState.layoutInfo) {
                    scrollBookmarkTarget(visibleItemsInfo, maxOf(0, viewportStartOffset), viewportEndOffset, displayByKey)
                }
            }
        }
        val canBookmark = !hasPendingMark && pendingScrollAnchor == null &&
            bookmarksLoaded && bookmarkTarget?.item?.entry?.chapter?.url?.isNotBlank() == true &&
            !resumePending && pendingSeekLocation == null && !isProgrammaticScroll
        val isBookmarked = bookmarkTarget?.let { it.blockIndex in bookmarkedParagraphs[it.item.chapterKey].orEmpty() } == true
        // Observe the resulting progress, rather than every pixel of item geometry.
        val measuredChapterProgress by remember(measuredAnchorState, isAtEndOfChapter,
            activeChapter, pagedMode, pagerVisibleItem, displayByKey, scrollState) {
            derivedStateOf(structuralEqualityPolicy()) {
                val preciseChapterProgress = measuredAnchor?.let { anchor ->
                    activeChapter?.document?.let { readerChapterProgress(it, if (isAtEndOfChapter.value) anchor.copy(kind = "end") else anchor) }
                }
                if (activeChapter?.requiresPassword == true) {
                    0f
                } else if (isAtEndOfChapter.value) {
                    1.0f
                } else if (preciseChapterProgress != null) {
                    preciseChapterProgress
                } else if (pagedMode) {
                    pagerVisibleItem
                        ?.takeIf { it.chapterKey == activeChapterKey }
                        ?.let { it.ordinal.toFloat() / it.itemCount.coerceAtLeast(1) }
                } else {
                    activeChapterItem?.let { visible ->
                        displayByKey[visible.key.toString()]?.let { item ->
                            (item.ordinal + (chapterProgressFor(visible.offset, visible.size) ?: 0f)) /
                                item.itemCount.toFloat()
                        }
                    }
                }
            }
        }
        var retainedChapterOrder by remember { mutableStateOf<List<Chapter>>(emptyList()) }
        val catalog = chapterPageModel.catalogState.value
        val currentLoadedOrder = catalog.chapters
            .ifEmpty { result?.chapterOrder.orEmpty() }
            .ifEmpty {
                if (novelId.isBlank()) {
                    result?.chapters?.map { it.chapter }.orEmpty()
                } else {
                    emptyList()
                }
            }
        if (currentLoadedOrder.isNotEmpty()) {
            retainedChapterOrder = currentLoadedOrder
        }
        val bookChapterOrder = currentLoadedOrder.ifEmpty { retainedChapterOrder }
        fun belongsToCurrentNovel(target: Chapter): Boolean =
            (novelId.isNotBlank() && novelId == target.novelId()) ||
                (target.source == com.breakyuna.esjzone.novellibrary.novel.ChapterSource.WENKU8 &&
                    bookChapterOrder.any { sameReaderChapter(it, target) })
        val bookChapterIndices = if (bookChapterOrder === catalog.chapters) {
            catalog.indices
        } else remember(bookChapterOrder) {
            bookChapterOrder.mapIndexed { index, item -> chapterIdentity(item) to index }.toMap()
        }
        val measuredContentPosition by remember(measuredAnchorState, activeChapter,
            pagedMode, pagerVisibleItem, displayByKey, scrollState) {
            derivedStateOf(structuralEqualityPolicy()) {
                val anchor = measuredAnchor
                if (pagedMode) {
                    pagerVisibleItem?.page?.contentPosition
                } else if (anchor != null && activeChapter != null) {
                    readerContentPosition(activeChapter.document, anchor)
                } else {
                    activeChapterItem?.let { visible ->
                        displayByKey[visible.key.toString()]?.let { item ->
                            item.ordinal - 1f + (chapterProgressFor(visible.offset, visible.size) ?: 0f)
                        }
                    }
                }
            }
        }
        val progressNovelUrl = novelUrl.ifBlank {
            novelId.takeIf(String::isNotBlank)?.let { EsjzoneUrls.resolve("/detail/$it.html") }.orEmpty()
        }
        val downloadChanges by remember(progressNovelUrl) {
            PresentationAccess.downloads.observeNovelChanges(progressNovelUrl)
        }.collectAsStateWithLifecycle(initialValue = 0L)
        var progressTextIndex by remember(novelUrl, novelId, bookChapterOrder) {
            mutableStateOf<BookTextProgressIndex?>(null)
        }
        LaunchedEffect(downloadChanges, novelUrl, novelId, bookChapterOrder, entryContentRevealed) {
            if (!entryContentRevealed || bookChapterOrder.isEmpty()) return@LaunchedEffect
            progressTextIndex = withContext(Dispatchers.IO) {
                val url = novelUrl.ifBlank { novelId.takeIf(String::isNotBlank)?.let { EsjzoneUrls.resolve("/detail/$it.html") }.orEmpty() }
                PresentationAccess.downloads.manifest(url)?.textProgressIndex(bookChapterOrder.map { it.url })
            }
        }
        val measuredBookLocation = activeChapter
            ?.takeIf { paginationReady && scriptReady &&
                !resumePending && pendingSeekLocation == null && !isProgrammaticScroll }
            ?.measuredBookLocation(
                chapterProgress = measuredChapterProgress,
                anchor = measuredAnchor?.let { anchor -> if (isAtEndOfChapter.value) anchor.copy(kind = "end") else anchor },
                chapterOrder = bookChapterOrder,
                chapterIndices = bookChapterIndices,
                textIndex = progressTextIndex,
                contentPosition = measuredContentPosition
            )
        var retainedBookLocation by remember(requestedChapter.value.url) {
            mutableStateOf<ReaderBookLocation?>(null)
        }
        LaunchedEffect(measuredBookLocation) {
            measuredBookLocation?.let { retainedBookLocation = it }
        }
        val currentBookLocation = measuredBookLocation ?: retainedBookLocation
        val latestBookLocation by rememberUpdatedState(currentBookLocation)
        fun updateNameReplaceSettings(settings: ReaderNameReplaceSettings) {
            if (settings == nameReplaceSettings) return
            // Capture source coordinates before changing text length or clearing text layouts.
            pendingSeekLocation = pendingSeekLocation ?: currentBookLocation
            nameReplaceSettings = settings
            scope.launch { PresentationAccess.readerSettings.saveNameReplaceSettings(settings) }
        }
        LaunchedEffect(pagedMode, pagination.key, scriptReady) {
            if (!pagedMode || !scriptReady || !pagination.canMeasure) return@LaunchedEffect
            val snapshot = pagination.measure(paginationSnapshot, readerTextTransform, convertedText?.blockMappings.orEmpty())
            if (paginationSnapshot?.layoutKey != pagination.layoutKey &&
                !resumePending && pendingSeekLocation == null && pendingBookmark == null && pendingUnderline == null) {
                pendingSeekLocation = latestBookLocation?.takeIf { location ->
                    result?.chapters?.any { sameReaderChapter(it.chapter, location.chapter) } == true
                }
            }
            paginationSnapshot = snapshot
        }
        // Keep the last measured chapter as the UI/history anchor while a
        // list update briefly leaves no matching visible item.
        val currentReadingChapter = currentBookLocation?.chapter
            ?: activeChapter?.chapter
            ?: requestedChapter.value
        LaunchedEffect(currentReadingChapter, activeChapter?.chapter, resumePending, hasPendingMark, pendingSeekLocation, isProgrammaticScroll) {
            if (activeChapter != null && sameReaderChapter(activeChapter.chapter, currentReadingChapter) &&
                !resumePending && !hasPendingMark && pendingSeekLocation == null && !isProgrammaticScroll) {
                navigator.updateReaderRoute(novelId.ifBlank { currentReadingChapter.novelId() },
                    chapterIdentity(currentReadingChapter))
            }
        }
        var previousPasswordChapterKeys by remember { mutableStateOf(emptySet<String>()) }
        LaunchedEffect(result?.chapters) {
            val lockedKeys = result?.chapters.orEmpty().filter { it.requiresPassword }
                .map { chapterIdentity(it.chapter) }.toSet()
            val unlockedKeys = previousPasswordChapterKeys - lockedKeys
            previousPasswordChapterKeys = lockedKeys
            val entry = activeChapter ?: return@LaunchedEffect
            if (chapterIdentity(entry.chapter) in unlockedKeys && !entry.requiresPassword &&
                !resumePending && !hasPendingMark && pendingSeekLocation == null) {
                pendingSeekLocation = readerBookLocationFor(entry.chapter, 0f, bookChapterOrder,
                    bookChapterIndices, progressTextIndex)
                    ?: ReaderBookLocation(entry.chapter, -1, 0f, bookChapterOrder.size)
            }
        }
        val visibleReaderChapterKeys by remember(result, scrollState, pagedMode, horizontalPagerState, pagerVisibleItem) {
            val loadedKeys = result?.chapters.orEmpty().map { chapterIdentity(it.chapter) }.toSet()
            derivedStateOf(structuralEqualityPolicy()) {
                if (pagedMode) {
                    listOfNotNull(pagerVisibleItem?.chapterKey)
                        .filter { it in loadedKeys }.toSet()
                } else {
                    scrollState.layoutInfo.visibleItemsInfo
                        .mapNotNull { displayByKey[it.key.toString()]?.chapterKey }
                        .filter { it in loadedKeys }
                        .toSet()
                }
            }
        }
        LaunchedEffect(
            visibleReaderChapterKeys,
            activeChapter?.chapter?.url,
            result?.chapters
        ) {
            chapterPageModel.updateWindowAnchor(
                ReaderWindowAnchor(
                    visibleChapterKeys = visibleReaderChapterKeys,
                    activeChapterKey = activeChapter?.chapter?.let(::chapterIdentity),
                    layoutReady = result != null && visibleReaderChapterKeys.isNotEmpty()
                )
            )
        }
        LaunchedEffect(pagedMode, horizontalPagerState, displayItems, result, paginationReady, windowLoadingAllowed) {
            if (!windowLoadingAllowed || !pagedMode || !paginationReady || result == null || displayItems.isEmpty()) return@LaunchedEffect
            snapshotFlow {
                horizontalPagerState.currentPage.takeIf { page ->
                    horizontalPagerState.layoutInfo.visiblePagesInfo.any {
                        it.index == page && it.key == displayItems.getOrNull(page)?.key
                    }
                }
            }.distinctUntilChanged()
                .collect { page ->
                    if (page == null) return@collect
                    if (page <= 1 && result.previous != null && !result.isLoadingPrevious) {
                        chapterPageModel.loadPreviousChapter()
                    }
                    if (page >= displayItems.lastIndex - 1 && result.next != null && !result.isLoadingNext) {
                        chapterPageModel.loadNextChapter()
                    }
                }
        }
        val localHistoryActivityId = remember(novelId, novelUrl, chapter.url) {
            localReadingHistoryKey(
                novelId = novelId.ifBlank { chapter.novelId() },
                novelUrl = novelUrl,
                chapterUrl = chapter.url
            )
        }
        val localHistoryStartedAt = remember { System.currentTimeMillis() }
        val localHistoryPosition = rememberUpdatedState(
            LocalReadingPosition(
                novelId = novelId.ifBlank {
                    currentReadingChapter.novelId()
                },
                novelName = resolvedNovelName,
                novelUrl = novelUrl.ifBlank {
                    novelId.ifBlank {
                        currentReadingChapter.novelId()
                    }.takeIf { it.isNotBlank() }?.let { id ->
                        EsjzoneUrls.resolve("/detail/$id.html")
                    }.orEmpty()
                },
                novelCoverUrl = EsjzoneUrls.coverOrEmpty(novelCoverUrl),
                chapterUrl = currentReadingChapter.url,
                chapterName = currentReadingChapter.name,
                chapterIndex = currentBookLocation?.chapterIndex ?: -1,
                totalChapters = currentBookLocation?.totalChapters ?: bookChapterOrder.size,
                chapterProgress = currentBookLocation?.chapterProgress ?: measuredChapterProgress ?: 0f,
                anchor = currentBookLocation?.anchor,
                anchorDocument = activeChapter?.document,
                bookProgress = currentBookLocation?.bookProgress
            )
        )
        val lastReadablePosition = remember { mutableStateOf<LocalReadingPosition?>(null) }
        if (activeChapter != null && sameReaderChapter(activeChapter.chapter, currentReadingChapter) &&
            !resumePending && !hasPendingMark && pendingSeekLocation == null && !isProgrammaticScroll) {
            lastReadablePosition.value = localHistoryPosition.value
        }

        val statisticsBookKey = readingStatisticsBookKey(
            localHistoryPosition.value.novelId,
            localHistoryPosition.value.novelUrl,
            chapter.url
        )
        val statisticsBookName = localHistoryPosition.value.novelName
        val statisticsIncognito by PresentationAccess.settings.readingStatisticsIncognitoFlow.collectAsStateWithLifecycle()
        val statisticsReady = !statisticsIncognito && sidePanels.panel != ReaderSidePanel.COMMENTS && ((state as? ChapterPageModel.State.Result)
            ?.chapters?.any { it.document.blocks.isNotEmpty() } == true)
        val statisticsSession = remember(statisticsBookKey, statisticsBookName) {
            ReadingStatisticsSession(statisticsBookKey, statisticsBookName)
        }
        DisposableEffect(lifecycleOwner, statisticsReady, readerResumed, statisticsSession) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> if (statisticsReady && readerResumed) statisticsSession.start()
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> statisticsSession.stop()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            if (statisticsReady && readerResumed && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                statisticsSession.start()
            }
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                statisticsSession.stop()
            }
        }
        LaunchedEffect(statisticsReady, statisticsSession) {
            if (!statisticsReady) return@LaunchedEffect
            while (true) {
                delay(30_000L)
                statisticsSession.checkpoint()
            }
        }

        ChapterViewReportEffect(activeChapterKey, activeChapter, authorization, novelId, chapterPageModel) {
            novelUrl.ifBlank { localHistoryPosition.value.novelUrl }
        }

        // A history-origin reader suppresses position writes until restoration
        // completes. Still update its timestamp immediately so the bookshelf's
        // recent-reading showcase and default order react on a quick exit.
        LaunchedEffect(localHistoryActivityId, resumeChapterProgress, restoreFromLocalHistory) {
            if (resumeChapterProgress != null || restoreFromLocalHistory) {
                LocalReadingHistoryRecorder.touch(
                    novelId = localHistoryPosition.value.novelId,
                    novelUrl = localHistoryPosition.value.novelUrl
                )
            }
        }

        val bookmarkCoverMutex = remember { Mutex() }
        fun toggleBookmark() {
            if (updatingBookmark || !canBookmark) return
            val bookmark = bookmarkTarget ?: return
            val item = bookmark.item
            val target = item.entry.chapter
            val targetKey = item.chapterKey
            val document = item.entry.document
            val paragraph = bookmark.blockIndex
            val displayOffset = bookmark.displayOffset
            val textMappings = convertedText?.blockMappings
            val offset = when {
                bookmark.startsInViewport -> 0
                displayOffset != null -> textMappings?.get(document.blocks[paragraph])?.toSource(displayOffset) ?: displayOffset
                else -> scrollState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == item.key }?.let { visible ->
                    anchorFor(item, visible.offset, visible.size)?.offset
                } ?: 0
            }
            val coverSource = novelCoverUrl.ifBlank { localHistoryPosition.value.novelCoverUrl }
            val currentNovelUrl = novelUrl.ifBlank { localHistoryPosition.value.novelUrl }
            val positionAnchor = ReaderAnchor(targetKey, document.contentFingerprint, paragraph, offset)
            // Acquire on the UI thread before launching, including callers from gestures.
            updatingBookmark = true
            val finalNovelId = novelId.ifBlank { target.novelId() }
            scope.launch {
                try {
                    val added = withContext(Dispatchers.IO) {
                        val database = PresentationAccess.database
                        val added = database.withTransaction {
                            val dao = database.bookmarkDao()
                            val matches = dao.forChapters(readerBookmarkUrls(listOf(target))).filter { row ->
                                bookmarkChapterIdentity(row) == targetKey &&
                                    com.breakyuna.esjzone.ui.reader.ReaderBookmarkMarker.paragraph(document,
                                        targetKey, ReaderAnchor.decode(row.anchor)) == paragraph
                            }
                            if (matches.isNotEmpty()) {
                                dao.deleteAll(matches)
                                false
                            } else {
                                val positionExcerpt = ReaderBookmarkPosition.excerpt(document, positionAnchor,
                                    { textMappings?.get(it) })
                                dao.insert(
                                    com.breakyuna.esjzone.database.entity.Bookmark(
                                        chapterUrl = targetKey,
                                        novelId = finalNovelId,
                                        novelName = resolvedNovelName,
                                        chapterName = target.name,
                                        anchor = ReaderAnchor.encode(positionAnchor.withTextContext(document)),
                                        excerpt = positionExcerpt
                                    )
                                )
                                true
                            }
                        }
                        added
                    }
                    // Cover work is ordered, but does not delay the saved-state feedback.
                    scope.launch(Dispatchers.IO) {
                        bookmarkCoverMutex.withLock {
                            try {
                                // Re-read committed state: several rapid toggles may already be saved.
                                val hasBookmarks = com.breakyuna.esjzone.database.BookmarkCoverStore
                                    .hasBookmarks(finalNovelId, targetKey)
                                if (hasBookmarks) {
                                    com.breakyuna.esjzone.database.BookmarkCoverStore.saveCoverFromCacheOrDownload(
                                        novelId = finalNovelId, coverUrl = coverSource,
                                        novelUrl = currentNovelUrl, chapterUrl = targetKey)
                                } else {
                                    com.breakyuna.esjzone.database.BookmarkCoverStore.cleanupIfUnused(finalNovelId, targetKey)
                                }
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                AppLogger.w("ChapterPage", "Failed to update local bookmark cover", error)
                            }
                        }
                    }
                    android.widget.Toast.makeText(context,
                        if (added) R.string.reader_bookmark_added else R.string.reader_bookmark_removed,
                        android.widget.Toast.LENGTH_SHORT).show()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    android.widget.Toast.makeText(context, R.string.reader_bookmark_failed,
                        android.widget.Toast.LENGTH_SHORT).show()
                    AppLogger.e("ChapterPage", "Failed to update local bookmark", error)
                } finally {
                    updatingBookmark = false
                }
            }
        }

        // Capture the reading account before asynchronous writes can outlive this screen.
        val readingBookshelfScope = remember(authorization) {
            com.breakyuna.esjzone.database.BookshelfRepository.scopeFor(authorization)
        }
        fun persistLocalReadingPosition(position: LocalReadingPosition) {
            val now = System.currentTimeMillis()
            LocalReadingHistoryRecorder.upsert(readingBookshelfScope) {
                position.toLocalReadingActivity(localHistoryActivityId, localHistoryStartedAt, now)
            }
        }
        LaunchedEffect(localHistoryActivityId, readingBookshelfScope) {
            snapshotFlow { if (resumePending) null else lastReadablePosition.value }
                .filterNotNull()
                .distinctUntilChanged()
                .debounce(750)
                .collect { persistLocalReadingPosition(it) }
        }
        DisposableEffect(lifecycleOwner, localHistoryActivityId, readingBookshelfScope) {
            val observer = LifecycleEventObserver { _, event ->
                if ((event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) && !resumePending) {
                    lastReadablePosition.value?.let(::persistLocalReadingPosition)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                if (!resumePending) {
                    lastReadablePosition.value?.let(::persistLocalReadingPosition)
                }
            }
        }
        val displayedBookProgress = rememberUpdatedState(if (isBookProgressDragging) {
            draggingBookProgress ?: progressPreview?.bookProgress ?: currentBookLocation?.bookProgress ?: 0f
        } else {
            pendingSeekLocation?.bookProgress ?: currentBookLocation?.bookProgress ?: 0f
        })
        val currentChapterName = currentReadingChapter.name
        var previousBootstrapFor by remember { mutableStateOf<String?>(null) }
        var suppressPreviousBootstrapFor by remember {
            mutableStateOf<String?>(chapterIdentity(chapter))
        }

        fun seekTo(location: ReaderBookLocation) {
            positionRestoreFailed = false
            resumePending = false
            pendingUnderline = null
            pendingBookmark = null
            pendingBoundaryTurn = null
            pendingSeekLocation = location
            if (!sameReaderChapter(currentReadingChapter, location.chapter) ||
                result?.chapters?.any { sameReaderChapter(it.chapter, location.chapter) } != true) {
                // A progress/contents jump is already an intentional target
                // selection. Do not immediately bootstrap another previous
                // chapter and surprise the window policy with a second load.
                suppressPreviousBootstrapFor = chapterIdentity(location.chapter)
                chapterPageModel.openChapter(location.chapter)
            }
        }

        // Progress gestures are shared by the compact reading rail and the
        // expanded controls. Keeping the callbacks here guarantees that both
        // surfaces capture the same active chapter/fraction snapshot.
        fun beginBookProgressPreview(progress: Float) {
            progressReturnLocation = currentBookLocation
            isBookProgressDragging = true
            draggingBookProgress = progress
            progressPreview = readerBookLocationFor(
                bookProgress = progress,
                chapterOrder = bookChapterOrder,
                textIndex = progressTextIndex
            )
        }

        fun updateBookProgressPreview(progress: Float) {
            draggingBookProgress = progress
            progressPreview = readerBookLocationFor(
                bookProgress = progress,
                chapterOrder = bookChapterOrder,
                textIndex = progressTextIndex
            )
        }

        fun finishBookProgressPreview() {
            isBookProgressDragging = false
            draggingBookProgress = null
            progressPreview?.copy(chapterProgress = 0f)?.let(::seekTo)
        }

        fun cancelBookProgressPreview() {
            isBookProgressDragging = false
            draggingBookProgress = null
            dismissProgressPreview()
        }

        // Prime one previous chapter per requested chapter.  LazyColumn's
        // stable chapter keys preserve the current item's anchor when this
        // item is prepended, so this no longer needs manual height correction.
        LaunchedEffect(state is ChapterPageModel.State.Result, requestedChapter.value.url, windowLoadingAllowed) {
            if (
                windowLoadingAllowed &&
                state is ChapterPageModel.State.Result &&
                previousBootstrapFor != requestedChapter.value.url
            ) {
                previousBootstrapFor = requestedChapter.value.url
                if (suppressPreviousBootstrapFor == chapterIdentity(requestedChapter.value)) {
                    suppressPreviousBootstrapFor = null
                    return@LaunchedEffect
                }
                chapterPageModel.loadPreviousChapter()
            }
        }

        var deferredResumeChapterKey by remember(requestedChapter.value.url) { mutableStateOf<String?>(null) }
        LaunchedEffect(resolvedResumeProgress, restoreLookupPending, result?.chapters, pendingUnderline) {
            if (!resumePending || pendingSeekLocation != null) return@LaunchedEffect
            if (restoreLookupPending) return@LaunchedEffect
            val current = result?.chapters?.firstOrNull {
                sameReaderChapter(it.chapter, requestedChapter.value)
            } ?: return@LaunchedEffect
            if (initialUnderline != null && pendingUnderline != null) {
                deferredResumeChapterKey = if (current.requiresPassword) chapterIdentity(current.chapter) else null
                return@LaunchedEffect
            }
            val restored = resolvedResumeProgress ?: run {
                resumePending = false
                return@LaunchedEffect
            }
            // A password gate must not consume the saved anchor or enable history writes.
            val currentKey = chapterIdentity(current.chapter)
            val resolvedAnchor = resolvedResumeAnchor?.copy(chapterKey = currentKey)
                ?.resolveIn(currentKey, current.document) ?: resolvedResumeAnchor
            pendingSeekLocation = current.resumeLocation(restored, resolvedAnchor)?.let { location ->
                // A changed body keeps the bookmarked paragraph index instead of the chapter start.
                if (initialBookmarkAnchor == null) location else location.copy(contentPosition =
                    ReaderBookmarkPosition.fallbackContentPosition(current.document, currentKey, resolvedAnchor))
            }
            deferredResumeChapterKey = if (current.requiresPassword) chapterIdentity(current.chapter) else null
        }

        val deferredMarkChapterKey = if (requestedChapterLocked && hasPendingMark) {
            chapterIdentity(requestedChapter.value)
        } else null
        LaunchedEffect(deferredResumeChapterKey, deferredMarkChapterKey, resumePending, pagedMode, visibleActiveChapterKey) {
            val key = deferredMarkChapterKey ?: deferredResumeChapterKey?.takeIf { resumePending }
                ?: return@LaunchedEffect
            snapshotFlow {
                val scrolling = if (pagedMode) horizontalPagerState.isScrollInProgress
                    else scrollState.isScrollInProgress
                shouldCancelDeferredResume(
                    key,
                    visibleActiveChapterKey,
                    !isProgrammaticScroll && pendingSeekLocation == null && scrolling
                )
            }.first { it }
            // The reader has chosen another chapter; allow its progress and paging controls.
            resumePending = false
            pendingUnderline = null
            pendingBookmark = null
            deferredResumeChapterKey = null
        }

        LaunchedEffect(pendingUnderline, result?.chapters, scriptReady, readerSettings.script, nameReplaceSettings,
            bookChapterOrder, progressTextIndex) {
            val (target, mark) = pendingUnderline ?: return@LaunchedEffect
            val entry = result?.chapters?.firstOrNull { sameReaderChapter(it.chapter, target) } ?: run {
                val loaded = chapterPageModel.state.value as? ChapterPageModel.State.Result
                if (loaded != null && loaded.chapters.none { sameReaderChapter(it.chapter, target) }) {
                    AppLogger.w("ChapterPage", "Underline target is outside the loaded window; releasing seek")
                    pendingUnderline = null
                    resumePending = false
                    deferredResumeChapterKey = null
                }
                return@LaunchedEffect
            }
            if (!scriptReady || entry.requiresPassword) return@LaunchedEffect
            val names = nameReplaceSettings
            val script = readerSettings.script
            val position = withContext(Dispatchers.Default) {
                readerUnderlinePosition(entry.document, chapterIdentity(target), mark, readerTextTransform,
                    { block -> ReaderScriptConverter.untrimmedBlockMapping(block, script, names) }, names)
            }
            val chapterProgress = position.anchor?.let { readerChapterProgress(entry.document, it) } ?: 0f
            val location = readerBookLocationFor(target, chapterProgress, bookChapterOrder,
                bookChapterIndices, progressTextIndex)
                ?: ReaderBookLocation(target, -1, chapterProgress, bookChapterOrder.size)
            pendingSeekLocation = location.copy(anchor = position.anchor, contentPosition = position.contentPosition)
            pendingUnderline = null
        }

        LaunchedEffect(pendingBookmark, result?.chapters, scriptReady, bookChapterOrder, progressTextIndex) {
            val (target, saved) = pendingBookmark ?: return@LaunchedEffect
            val entry = result?.chapters?.firstOrNull { sameReaderChapter(it.chapter, target) } ?: run {
                val loaded = chapterPageModel.state.value as? ChapterPageModel.State.Result
                if (loaded != null && loaded.chapters.none { sameReaderChapter(it.chapter, target) }) {
                    AppLogger.w("ChapterPage", "Bookmark target is outside the loaded window; releasing seek")
                    pendingBookmark = null
                    resumePending = false
                    deferredResumeChapterKey = null
                }
                return@LaunchedEffect
            }
            if (!scriptReady || entry.requiresPassword) return@LaunchedEffect
            pendingBookmark = null
            val targetKey = chapterIdentity(entry.chapter)
            val exact = saved.copy(chapterKey = targetKey).resolveIn(targetKey, entry.document)
            val chapterProgress = readerChapterProgress(entry.document, exact ?: saved)
            val location = readerBookLocationFor(entry.chapter, chapterProgress, bookChapterOrder,
                bookChapterIndices, progressTextIndex)
                ?: ReaderBookLocation(entry.chapter, -1, chapterProgress, bookChapterOrder.size)
            pendingSeekLocation = location.copy(anchor = exact,
                contentPosition = if (exact != null) null
                else ReaderBookmarkPosition.fallbackContentPosition(entry.document, targetKey, saved.copy(chapterKey = targetKey)))
        }

        LaunchedEffect(state) {
            if (state !is ChapterPageModel.State.Result && state !is ChapterPageModel.State.Loading &&
                state !is ChapterPageModel.State.SecurityCheck) pendingSeekLocation = null
        }
        LaunchedEffect(pendingSeekLocation, result?.chapters, displayItems, paginationReady, scriptReady, pagedMode,
            readerBodyStartOffset, initialScrollPrimed, positionRestoreAttempt) {
            if (!initialScrollPrimed || !paginationReady || !scriptReady) return@LaunchedEffect
            val target = pendingSeekLocation ?: return@LaunchedEffect
            val startIndex = firstItemByChapter[chapterIdentity(target.chapter)] ?: run {
                val loaded = chapterPageModel.state.value as? ChapterPageModel.State.Result
                if (loaded != null && loaded.chapters.none { sameReaderChapter(it.chapter, target.chapter) }) {
                    AppLogger.w("ChapterPage", "Position target is outside the loaded window; releasing seek")
                    pendingSeekLocation = null
                    resumePending = false
                }
                return@LaunchedEffect
            }
            positionRestoreFailed = false
            isProgrammaticScroll = true
            val restoreStarted = System.nanoTime()
            var restoreStatus = "cancelled"
            val restored = try {
                restoreChapterPosition(
                    target, startIndex, displayItems, pagedMode, scrollState, horizontalPagerState,
                    readerBodyStartOffset, textLayouts, ::displayMapping
                ).also {
                    restoreStatus = if (it) "restored" else "failed"
                    // Keep the intermediate offset hidden through the final measure.
                    if (it && resumePending) withFrameNanos { }
                }
            } finally {
                isProgrammaticScroll = false
                AppLogger.i("ReaderTiming", "positionMs=${(System.nanoTime() - restoreStarted) / 1_000_000} status=$restoreStatus")
            }
            if (!restored) {
                AppLogger.w("ChapterPage", "Position restoration failed; retaining saved position for retry")
                positionRestoreFailed = true
                return@LaunchedEffect
            }
            pendingSeekLocation = null
            resumePending = false
        }

        fun openTargetChapter(target: Chapter, bookmark: ReaderAnchor? = null, underline: ReaderUnderline? = null) {
            positionRestoreFailed = false
            pendingUnderline = underline?.let { target to it }
            pendingBookmark = bookmark?.let { target to it.copy(chapterKey = chapterIdentity(target)) }
            pendingBoundaryTurn = null
            pendingSeekLocation = if (bookmark == null && underline == null) {
                readerBookLocationFor(target, 0f, bookChapterOrder, bookChapterIndices, progressTextIndex)
                    ?: ReaderBookLocation(target, -1, 0f, bookChapterOrder.size)
            } else null
            resumePending = false
            deferredResumeChapterKey = null
            suppressPreviousBootstrapFor = chapterIdentity(target)
            chapterPageModel.openChapter(target)
        }

        fun openUnderline(target: Chapter, mark: ReaderUnderline) {
            dismissProgressPreview()
            openTargetChapter(target, underline = mark)
        }

        fun openBookmark(target: Chapter, bookmark: com.breakyuna.esjzone.database.entity.Bookmark) {
            dismissProgressPreview()
            // Chapter-only bookmarks keep opening at the chapter start.
            openTargetChapter(target, bookmark = ReaderAnchor.decode(bookmark.anchor))
        }

        var pageTurnInProgress by pageTurnInProgressForBoundary

        fun openReaderContents() {
            showBrightness = false
            dismissProgressPreview()
            showReaderSettings = false
            if (pagedMode) showReaderContents = true
            else sidePanels.open(ReaderSidePanel.CONTENTS)
        }
        fun openReaderSettings() {
            showBrightness = false
            dismissProgressPreview()
            showReaderContents = false
            showReaderSettings = true
        }
        val commentChapter = currentReadingChapter
        val commentsAvailable = state is ChapterPageModel.State.Result &&
            commentChapter.source == com.breakyuna.esjzone.novellibrary.novel.ChapterSource.ESJ_ZONE
        fun openReaderComments(target: Chapter = commentChapter) {
            if (state !is ChapterPageModel.State.Result ||
                target.source != com.breakyuna.esjzone.novellibrary.novel.ChapterSource.ESJ_ZONE) return
            dismissProgressPreview()
            if (!pagedMode) {
                sideCommentChapter = target
                sidePanels.open(ReaderSidePanel.COMMENTS)
                return
            }
            val visible = if (pagedMode) null else scrollState.layoutInfo.visibleItemsInfo
                .firstOrNull { item -> item.key.toString() in displayByKey }
            val visibleKey = if (pagedMode) {
                displayItems.getOrNull(horizontalPagerState.currentPage)?.key
            } else visible?.key?.toString()
            commentReturnKey = visibleKey
            commentReturnChapterUrl = visibleKey
                ?.let { displayByKey[it]?.entry?.chapter?.url }
            commentReturnChapterName = visibleKey
                ?.let { displayByKey[it]?.entry?.chapter?.name }.orEmpty()
            commentReturnOffset = visible?.let {
                if (it.index == scrollState.firstVisibleItemIndex)
                    scrollState.firstVisibleItemScrollOffset else 0
            } ?: 0
            val pushed = navigator.pushIfNotCurrent(
                ChapterCommentsPage(
                    chapterName = target.name,
                    chapterUrl = target.url
                )
            )
            if (pushed == true) readerResumed = false
            else {
                commentReturnKey = null
                commentReturnChapterUrl = null
            }
        }
        val detailUrl = novelUrl.takeIf { it.isNotBlank() }
            ?.let { EsjzoneUrls.resolve(it) }
            ?: novelId.ifBlank { commentChapter.novelId() }.takeIf { it.isNotBlank() }
                ?.let { id -> EsjzoneUrls.resolve("/detail/$id.html") }.orEmpty()
        val reducedMotion = com.breakyuna.esjzone.ui.designsystem.rememberReaderReducedMotion()
        val readerDialogVisible = showBrightness || wenkuVerificationChapter != null ||
            (pendingWenkuVerification != null && pendingWenkuVerification.url != dismissedWenkuPrompt)
        val waitingForEntryPosition = restoreLookupPending ||
            state is ChapterPageModel.State.Loading || state is ChapterPageModel.State.SecurityCheck ||
            (result != null && (!initialScrollPrimed || !scriptReady || !paginationReady ||
                (resumePending && !requestedChapterLocked) || pendingSeekLocation != null))
        LaunchedEffect(waitingForEntryPosition, result, displayItems, pagedMode) {
            if (entryContentRevealed || waitingForEntryPosition) return@LaunchedEffect
            if (result != null) {
                val laidOut = kotlinx.coroutines.withTimeoutOrNull(2000L) {
                    snapshotFlow {
                        if (pagedMode) pagerLayoutReady else scrollState.layoutInfo.visibleItemsInfo.any {
                            it.key.toString() in displayByKey
                        }
                    }.first { it }
                }
                if (laidOut != true) AppLogger.w("ChapterPage", "Initial layout confirmation timed out; revealing restored fallback")
            }
            // Include the final offset's measure/draw before removing the cover.
            withFrameNanos { }
            entryContentRevealed = true
        }
        // A password form must be usable without consuming the saved anchor. Hide
        // the body again when unlocking starts its deferred exact restoration.
        val entryCoverVisible = !entryContentRevealed || positionRestoreFailed || (result != null && resumePositioning)
        val onEntryReady = com.breakyuna.esjzone.ui.navigation.LocalReaderEntryReady.current
        var entryReadyLogged by remember(firstContentStarted) { mutableStateOf(false) }
        LaunchedEffect(entryCoverVisible, positionRestoreFailed) {
            if (!entryReadyLogged && (!entryCoverVisible || positionRestoreFailed)) {
                entryReadyLogged = true
                withFrameNanos { }
                AppLogger.i("ReaderTiming", "entryReadyMs=${(System.nanoTime() - firstContentStarted) / 1_000_000} " +
                    "positionFailed=$positionRestoreFailed")
            }
        }
        // Defer background maintenance scans until the navigation slide settles.
        LaunchedEffect(entryCoverVisible, positionRestoreFailed, entryAnimationFinished) {
            if (entryAnimationFinished && (!entryCoverVisible || positionRestoreFailed)) {
                onEntryReady()
            }
        }
        val positioningContent = resumePositioning || pendingSeekLocation != null ||
            markPositioning
        // An appended chapter may still be converting while the visible chapter is ready.
        // Only a changed text configuration blocks input; window growth must not stop a fling.
        val readerInteractionEnabled = !positioningContent && textConfigurationReady && !entryCoverVisible &&
            readerResumed && visiblePaginationReady && (!pagedMode || pagerLayoutReady) &&
            state is ChapterPageModel.State.Result &&
            !showReaderSettings && !showReaderContents && !readerDialogVisible
        // Once a window rebase is requested, its layout confirmation can run alongside a new drag.
        val directScrollEnabled = readerInteractionEnabled && !sidePanels.isVisible && !isProgrammaticScroll
        val pagingEnabled = readerInteractionEnabled && !sidePanels.isVisible && pendingScrollAnchor == null
        val userPagingEnabled = pagingEnabled && !isProgrammaticScroll
        com.breakyuna.esjzone.ui.reader.ReaderGlowFrameMonitor(
            active = customBackground && imageBackground.glowEnabled && imageBackground.glowStrength > 0f &&
                readerSettings.fontSizeSp >= 13f && readerResumed &&
                (scrollState.isScrollInProgress || horizontalPagerState.isScrollInProgress || pagedTurns.hasTurns)
        )
        com.breakyuna.esjzone.ui.reader.ReaderSystemBars(
            showChrome = (showToolbar || showReaderSettings || showReaderContents || sidePanels.isVisible || readerDialogVisible),
            showSystemStatusBar = readerSettings.showSystemStatusBar,
            showSystemNavigationBar = readerSettings.showSystemNavigationBar
        )

        // A boundary turn briefly scrolls back to its stable page key. That internal
        // scroll must not cancel this queue; only user input is blocked by it.
        val pagedInputEnabled = !entryCoverVisible && pagedMode && readerResumed && result != null &&
            !showReaderSettings && !showReaderContents && !readerDialogVisible &&
            !positioningContent
        val latestPagingEnabled by rememberUpdatedState(pagingEnabled)
        val latestPagedResult by rememberUpdatedState(result)
        val latestPageIndices by rememberUpdatedState(displayIndexByKey)
        val latestReducedMotion by rememberUpdatedState(reducedMotion)

        fun turnReaderPage(forward: Boolean) {
            if (isProgrammaticScroll || positioningContent) return
            if (pagedMode) {
                if (pagedInputEnabled && (pagingEnabled || pagedTurns.hasTurns)) {
                    // Dismiss chrome with the request, before scrolling starts.
                    showToolbar = false
                    pagedTurns.enqueue(forward, android.os.SystemClock.uptimeMillis())
                }
                return
            }
            if (pageTurnInProgress || !pagingEnabled) return
            pendingBoundaryTurn = null
            val viewportHeight = scrollState.layoutInfo.viewportSize.height.toFloat()
            if (viewportHeight <= 0f) return
            if ((forward && !scrollState.canScrollForward) || (!forward && !scrollState.canScrollBackward)) {
                if ((forward && result?.next != null) || (!forward && result?.previous != null)) {
                    pendingBoundaryTurn = ReaderBoundaryTurn(
                        forward = forward,
                        anchorKey = (if (forward) displayItems.lastOrNull() else displayItems.firstOrNull())?.key ?: return,
                        targetChapterKey = chapterIdentity((if (forward) result.next else result.previous) ?: return)
                    )
                    showToolbar = false
                    if (forward) chapterPageModel.loadNextChapter() else chapterPageModel.loadPreviousChapter()
                }
                return
            }
            // Keep a small overlap so the reader never loses the line at the page boundary.
            val distance = viewportHeight * 0.88f * if (forward) 1f else -1f
            showToolbar = false
            pageTurnInProgress = true
            scope.launch {
                try {
                    if (reducedMotion) {
                        scrollState.scrollBy(distance)
                    } else {
                        scrollState.animateScrollBy(distance)
                    }
                } finally {
                    pageTurnInProgress = false
                }
            }
        }

        LaunchedEffect(pagedInputEnabled, requestedChapter.value.url, readerSettings.pageAnimation,
            readerViewport, pagination.settings) {
            if (!pagedInputEnabled) {
                pagedTurns.clear()
                return@LaunchedEffect
            }
            try {
                while (true) {
                    val forward = snapshotFlow {
                        pagedTurns.next.takeIf { latestPagingEnabled && !horizontalPagerState.isScrollInProgress }
                    }.filterNotNull().first()
                    pageTurnInProgress = true
                    var targetIndex = horizontalPagerState.currentPage + if (forward) 1 else -1
                    if (targetIndex !in currentPagedDisplayItems.indices) {
                        val neighbor = if (forward) latestPagedResult?.next else latestPagedResult?.previous
                        val anchor = currentPagedDisplayItems.getOrNull(horizontalPagerState.currentPage)?.key
                        if (neighbor == null || anchor == null) {
                            pagedTurns.complete()
                            pageTurnInProgress = false
                            continue
                        }
                        val pending = ReaderBoundaryTurn(forward, anchor, chapterIdentity(neighbor))
                        pendingBoundaryTurn = pending
                        if (forward) chapterPageModel.loadNextChapter() else chapterPageModel.loadPreviousChapter()
                        // The boundary effect validates loading, pagination and anchor alignment.
                        // Keep this turn at the head of the FIFO while new taps append behind it.
                        snapshotFlow { pendingBoundaryTurn != pending }.first { it }
                        snapshotFlow { latestPagingEnabled }.first { it }
                        targetIndex = resolveReaderBoundaryPage(pending,
                            currentPagedDisplayItems.map { it.key }, currentPagedDisplayItems.map { it.chapterKey }) ?: -1
                    }
                    val targetKey = currentPagedDisplayItems.getOrNull(targetIndex)?.key
                    if (targetKey != null) {
                        while (true) {
                            // Wait for pagination/layout without holding the Pager's scroll lock.
                            snapshotFlow { latestPagingEnabled }.first { it }
                            val target = latestPageIndices[targetKey]
                            if (target == null || target !in currentPagedDisplayItems.indices) {
                                horizontalPagerState.scrollToPage(horizontalPagerState.currentPage)
                                break
                            }
                            if (horizontalPagerState.animateReaderPageTurn(
                                    targetPage = { if (latestPagingEnabled) latestPageIndices[targetKey] else null },
                                    durationMillis = { pagedTurns.durationMillis },
                                    reducedMotion = latestReducedMotion
                                )) break
                        }
                    }
                    pagedTurns.complete()
                    pageTurnInProgress = false
                }
            } finally {
                pagedTurns.clear()
                pendingBoundaryTurn = null
                pageTurnInProgress = false
            }
        }

        LaunchedEffect(result, displayItems, pendingBoundaryTurn, pagingEnabled, paginationReady, readerBodyStartOffset) {
            val pending = pendingBoundaryTurn ?: return@LaunchedEffect
            if (!pagingEnabled || result == null) return@LaunchedEffect
            val loading = if (pending.forward) result.isLoadingNext else result.isLoadingPrevious
            val targetLoaded = result.chapters.any { chapterIdentity(it.chapter) == pending.targetChapterKey }
            if (!targetLoaded) {
                if (!loading) pendingBoundaryTurn = null
                return@LaunchedEffect
            }
            if (!paginationReady) return@LaunchedEffect
            val targetIndex = resolveReaderBoundaryPage(
                pending, displayItems.map { it.key }, displayItems.map { it.chapterKey }
            ) ?: run { pendingBoundaryTurn = null; return@LaunchedEffect }
            if (pagedMode) {
                val anchorIndex = displayIndexByKey[pending.anchorKey] ?: run {
                    pendingBoundaryTurn = null
                    return@LaunchedEffect
                }
                isProgrammaticScroll = true
                try {
                    horizontalPagerState.scrollToPage(anchorIndex)
                } finally {
                    isProgrammaticScroll = false
                }
                pendingBoundaryTurn = null
            } else if (!pending.forward) {
                // The prepend may leave the list at index zero (the previous
                // chapter heading), so do not wait for the old anchor to be visible.
                val anchorIndex = displayIndexByKey[pending.anchorKey] ?: run {
                    pendingBoundaryTurn = null
                    return@LaunchedEffect
                }
                isProgrammaticScroll = true
                try {
                    scrollToPreviousBoundaryPage(scrollState, readerListIndex(anchorIndex))
                } finally {
                    isProgrammaticScroll = false
                }
                pendingBoundaryTurn = null
            } else {
                isProgrammaticScroll = true
                try {
                    scrollState.scrollToItem(readerListIndex(targetIndex))
                } finally {
                    isProgrammaticScroll = false
                }
                pendingBoundaryTurn = null
            }
        }

        val currentTurnPage by rememberUpdatedState<(Boolean) -> Unit>(::turnReaderPage)
        DisposableEffect(readerSettings.volumeKeyPaging, userPagingEnabled) {
            val registration = if (readerSettings.volumeKeyPaging && userPagingEnabled) {
                ReaderVolumeKeyDispatcher.register { key ->
                    currentTurnPage(key == android.view.KeyEvent.KEYCODE_VOLUME_DOWN)
                    true
                }
            } else null
            onDispose { registration?.let(ReaderVolumeKeyDispatcher::unregister) }
        }

        val readerLoadingDescription = stringResource(R.string.reader_loading)
        val readerChapters = catalog.chapters
            .ifEmpty { result?.chapterOrder.orEmpty() }
            .ifEmpty { result?.chapters?.map { it.chapter }.orEmpty() }
        com.breakyuna.esjzone.ui.reader.ReaderEntryPresentation(
            contentVisible = !entryCoverVisible,
            animateReveal = entryAnimationFinished,
            background = readerBackgroundColor,
            backgroundPainter = backgroundPainter,
            transparency = imageBackground.transparency,
            cropX = imageBackground.cropX,
            cropY = imageBackground.cropY,
            loadingDescription = readerLoadingDescription,
            onRetryPosition = if (positionRestoreFailed) ({
                positionRestoreFailed = false
                positionRestoreAttempt++
            }) else null
        ) {
        ReaderSidePanels(
            state = sidePanels,
            gesturesEnabled = readerSidePanelGesturesEnabled(
                pagedMode = pagedMode,
                entryCoverVisible = entryCoverVisible,
                readerResumed = readerResumed,
                showReaderSettings = showReaderSettings,
                showReaderContents = showReaderContents,
                readerDialogVisible = readerDialogVisible,
                scrollSideGesturesEnabled = readerSettings.scrollSideGesturesEnabled
            ),
            commentsEnabled = commentsAvailable,
            onOpening = { panel ->
                showToolbar = false
                dismissProgressPreview()
                if (panel == ReaderSidePanel.COMMENTS) sideCommentChapter = commentChapter
            },
            canStartDrag = { start, size ->
                !showToolbar || (
                    readerTopToolbarHeightPx > 0 &&
                        readerToolbarHeightPx > 0 &&
                        readerSidePanelCanStartAt(
                            startY = start.y,
                            containerHeight = size.height,
                            topExclusionPx = readerTopToolbarHeightPx,
                            bottomExclusionPx = readerToolbarHeightPx
                        )
                    )
            },
            contents = {
                ReaderContentsContent(
                    novelUrl = novelUrl,
                    chapters = readerChapters,
                    currentChapter = currentReadingChapter,
                    novelId = novelId.ifBlank { currentReadingChapter.novelId() },
                    marks = underlineModel,
                    onUnderlineSelected = { target, mark ->
                        sidePanels.close()
                        openUnderline(target, mark)
                    },
                    onBookmarkSelected = { target, bookmark ->
                        sidePanels.close()
                        openBookmark(target, bookmark)
                    },
                    onChapterSelected = { selected ->
                        sidePanels.close()
                        dismissProgressPreview()
                        openTargetChapter(selected)
                    },
                    onDismiss = sidePanels::close
                )
            },
            comments = {
                sideCommentChapter?.let { target ->
                    val commentModel = viewModel<CommentPageModel>(key = "reader-comments:${chapterIdentity(target)}") {
                        CommentPageModel(authorization, target.url)
                    }
                    CommentListPage(navigator, title = target.name, model = commentModel, onBack = sidePanels::close)
                }
            }
        ) {
            // Opaque full-width pager pages already carry the photo. Fade needs the photo
            // beneath its translucent page; cutout gutters and the initial loading canvas do too.
            val pagePaintsImage = customBackground && pagedMode && result != null && pagerVisibleItem != null &&
                readerSettings.pageAnimation != ReaderPageAnimation.FADE &&
                WindowInsets.displayCutout.getLeft(density, layoutDirection) == 0 &&
                WindowInsets.displayCutout.getRight(density, layoutDirection) == 0
            ReaderShell(
                background = readerBackgroundColor,
                backgroundPainter = backgroundPainter.takeUnless { pagePaintsImage },
                imageSettings = imageBackground,
                pagedGesturesEnabled = pagedMode && !positioningContent && !isProgrammaticScroll && (pagingEnabled || pagedTurns.hasTurns),
                verticalContentScrollable = pagerVisibleItem?.page?.isOversized == true,
                bookmarkPullEnabled = !updatingBookmark && canBookmark && pagedMode && userPagingEnabled && readerSettings.pagedBookmarkGesturesEnabled &&
                    pagerVisibleItem?.page?.isOversized == false,
                onBookmarkPull = { toggleBookmark() },
                onReadingAreaTap = { xFraction, _ ->
                    if (entryCoverVisible) return@ReaderShell
                    if (progressPreview != null) {
                        dismissProgressPreview()
                    } else {
                        val forward = readerTapPageDirection(
                            xFraction, readerSettings.tapPagingEnabled, readerSettings.leftTapForward
                        )
                        if (showBrightness) showBrightness = false
                        else if (showReaderSettings) showReaderSettings = false
                        else if (forward == null) showToolbar = !showToolbar
                        else turnReaderPage(forward)
                    }
                }
            ) {
                Box(modifier = Modifier.fillMaxSize().onSizeChanged { size ->
                    if (pagedMode && readerViewport == IntSize.Zero) readerViewport = size
                }) {
                    if (entryContentRevealed || result == null ||
                            (initialScrollPrimed && !restoreLookupPending && scriptReady)) {
                    if (!pagedMode || state !is ChapterPageModel.State.Result) {
                    ReaderScrollGlowSurface(
                        background = imageBackdrop.bitmap.takeIf { customBackground && !pagedMode },
                        settings = imageBackground,
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .padding(bottom = if (pagedMode) 0.dp else scrollStatusInset)
                    ) {
                    LazyColumn(
                        state = scrollState,
                        userScrollEnabled = !pagedMode && directScrollEnabled,
                        modifier = Modifier.fillMaxSize()
                            .nestedScroll(boundaryScrollConnection)
                            .padding(horizontal = readerSettings.horizontalPaddingDp.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                top = pageTopPadding,
                                bottom = pageBottomPadding
                            )
                    ) {
                    when (state) {
                        is ChapterPageModel.State.Loading, is ChapterPageModel.State.SecurityCheck -> item(key = "reader-loading") {
                            val loadingDescription = stringResource(
                                if (state is ChapterPageModel.State.SecurityCheck) R.string.wenku_security_check
                                else R.string.reader_loading)
                            Column {
                                ReaderChapterHeading(
                                    currentChapterName,
                                    readerSettings,
                                    readerContentColor,
                                    readerTextTransform
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(300.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.semantics {
                                                contentDescription = loadingDescription
                                            },
                                            strokeWidth = 2.5.dp
                                        )
                                        Text(
                                            text = loadingDescription,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = readerContentColor.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(top = AppSpacing.md)
                                        )
                                    }
                                }
                            }
                        }

                        is ChapterPageModel.State.NovelRemoved -> item(key = "reader-novel-removed") {
                            Column {
                                ReaderChapterHeading(
                                    currentChapterName,
                                    readerSettings,
                                    readerContentColor,
                                    readerTextTransform
                                )
                                ReaderFeedbackState(
                                    title = stringResource(R.string.novel_removed_title),
                                    message = stringResource(R.string.novel_removed_chapter_desc),
                                    isError = false
                                )
                            }
                        }

                        is ChapterPageModel.State.UnsupportedExternalLink -> item(key = "reader-unsupported-link") {
                            Column {
                                ReaderChapterHeading(
                                    currentChapterName,
                                    readerSettings,
                                    readerContentColor,
                                    readerTextTransform
                                )
                                ReaderFeedbackState(
                                    title = stringResource(R.string.external_link_not_supported),
                                    message = stringResource(R.string.external_link_not_supported_desc),
                                    isError = false,
                                    actionLabel = stringResource(R.string.open_in_app_browser),
                                    onAction = {
                                        InAppBrowserActivity.open(
                                            context, EsjzoneUrls.resolve(requestedChapter.value.url)
                                        )
                                    }
                                )
                            }
                        }

                        is ChapterPageModel.State.VerificationRequired -> item(key = "reader-verification") {
                            Column {
                                ReaderChapterHeading(currentChapterName, readerSettings, readerContentColor, readerTextTransform)
                                ReaderFeedbackState(
                                    title = stringResource(R.string.wenku_verification_title),
                                    message = stringResource(R.string.wenku_verification_message),
                                    isError = false,
                                    actionLabel = stringResource(R.string.wenku_verification_open),
                                    onAction = { wenkuVerificationChapter = requestedChapter.value }
                                )
                                TextButton(onClick = { chapterPageModel.openChapter(requestedChapter.value) }) {
                                    Text(stringResource(R.string.retry))
                                }
                                TextButton(onClick = {
                                    val url = EsjzoneUrls.resolve(requestedChapter.value.url)
                                    if (url.startsWith("https://www.wenku8.net/")) {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }) { Text(stringResource(R.string.wenku_open_browser)) }
                            }
                        }

                        is ChapterPageModel.State.WebViewUnavailable -> item(key = "reader-webview-unavailable") {
                            ReaderFeedbackState(
                                title = stringResource(R.string.wenku_webview_unavailable),
                                message = stringResource(R.string.wenku_webview_unavailable_desc),
                                isError = true,
                                actionLabel = stringResource(R.string.wenku_open_browser),
                                onAction = {
                                    val url = EsjzoneUrls.resolve(requestedChapter.value.url)
                                    if (url.startsWith("https://www.wenku8.net/")) {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
                            )
                        }

                        is ChapterPageModel.State.ExternalParseError -> item(key = "reader-external-parse-error") {
                            ReaderFeedbackState(
                                title = stringResource(R.string.wenku_parse_failed),
                                message = stringResource(R.string.wenku_parse_failed_desc),
                                isError = true,
                                onAction = { chapterPageModel.openChapter(requestedChapter.value) }
                            )
                        }

                        is ChapterPageModel.State.ExternalStorageUnavailable -> item(key = "reader-external-storage-unavailable") {
                            ReaderFeedbackState(
                                title = stringResource(R.string.wenku_cookie_store_unavailable),
                                message = stringResource(R.string.wenku_cookie_store_unavailable_desc),
                                isError = true,
                                onAction = { chapterPageModel.openChapter(requestedChapter.value) }
                            )
                        }

                        is ChapterPageModel.State.Error -> item(key = "reader-error") {
                            Column {
                                ReaderChapterHeading(
                                    currentChapterName,
                                    readerSettings,
                                    readerContentColor,
                                    readerTextTransform
                                )
                                val failure = (state as ChapterPageModel.State.Error).failure
                                ReaderFeedbackState(
                                    title = stringResource(
                                        if (failure == com.breakyuna.esjzone.network.LoadFailureKind.NETWORK) {
                                            R.string.reader_offline_title
                                        } else {
                                            R.string.load_client_error
                                        }
                                    ),
                                    message = stringResource(
                                        if (failure == com.breakyuna.esjzone.network.LoadFailureKind.NETWORK) {
                                            R.string.reader_offline_message
                                        } else {
                                            R.string.load_client_error
                                        }
                                    ),
                                    isError = true,
                                    onAction = { chapterPageModel.openChapter(requestedChapter.value) }
                                )
                            }
                        }

                        is ChapterPageModel.State.Empty -> item(key = "reader-empty") {
                            Column {
                                ReaderChapterHeading(
                                    currentChapterName,
                                    readerSettings,
                                    readerContentColor,
                                    readerTextTransform
                                )
                                ReaderFeedbackState(
                                    title = stringResource(R.string.reader_empty_title),
                                    message = stringResource(R.string.reader_empty_message),
                                    isError = false,
                                    onAction = { chapterPageModel.openChapter(requestedChapter.value) }
                                )
                            }
                        }

                        is ChapterPageModel.State.Result -> {
                            val readerResult = state as ChapterPageModel.State.Result
                            if (hasPreviousVerification) {
                                item(key = "reader-verification-previous") {
                                    ReaderWenkuVerificationState(
                                        unavailable = readerResult.verificationWebViewUnavailable,
                                        storageUnavailable = readerResult.verificationStorageUnavailable,
                                        onVerify = { wenkuVerificationChapter = readerResult.verificationChapter },
                                        onBrowser = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                                Uri.parse(EsjzoneUrls.resolve(readerResult.verificationChapter!!.url)))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        },
                                        onRetry = {
                                            dismissedWenkuPrompt = null
                                            chapterPageModel.retryPendingVerification(readerResult.verificationChapter)
                                        }
                                    )
                                }
                            }
                            if (hasPreviousRetry) item(key = "reader-previous-retry") {
                                ReaderBoundaryFeedback(readerResult.previousRemoved) { chapterPageModel.retryBoundary(false) }
                            }
                            items(items = displayItems, key = ReaderDisplayItem::key) { item ->
                                if (item.ordinal == 0) {
                                    Column {
                                        if (displayIndexByKey[item.key] != 0) {
                                            Spacer(Modifier.height(readerSettings.pageSpacingDp.dp))
                                        }
                                        ReaderChapterHeading(item.entry.chapter.name, readerSettings,
                                            readerContentColor, readerTextTransform)
                                        repeat(item.entry.document.formatting.dividersAt.count { it == 0 }) {
                                            com.breakyuna.esjzone.ui.reader.ReaderHorizontalRule(readerContentColor)
                                        }
                                        if (item.entry.requiresPassword) {
                                            ReaderChapterPasswordContent(
                                                chapter = item.entry.chapter,
                                                state = readerResult.passwordStates[item.chapterKey] ?: ReaderChapterPasswordState(),
                                                contentColor = readerContentColor,
                                                onSubmit = { chapterPageModel.submitChapterPassword(item.entry.chapter, it) },
                                                onComments = { openReaderComments(item.entry.chapter) }
                                            )
                                        }
                                    }
                                } else {
                                    ReaderBlocks(item.blocks, readerSettings, textMeasurer, density,
                                        readerContentColor, readerTextTransform,
                                        blockStartIndex = item.ordinal - 1,
                                        underlineSelection = underlineSelection,
                                        chapterKey = item.chapterKey,
                                        bookmarkedBlocks = bookmarkedParagraphs[item.chapterKey].orEmpty(),
                                        underlines = underlines[item.chapterKey].orEmpty(),
                                        onUnderline = { mark, remove ->
                                            underlineModel.update(item.chapterKey, mark, remove,
                                                underlineQuote(item.entry.document), underlineInfo(item.entry.chapter))
                                        },
                                        onTextLayout = { _, layout ->
                                            if (layout == null) textLayouts.remove(item.key)
                                            else if (textLayouts[item.key] != layout) textLayouts[item.key] = layout
                                        },
                                        highlights = searchHighlights(item),
                                        textOffsets = ::textOffsets,
                                        links = item.entry.document.links,
                                        onLinkClick = openReaderLink,
                                        formatting = item.entry.document.formatting,
                                        renderLeadingDividers = false,
                                        nextBlock = item.entry.document.blocks.getOrNull(item.ordinal))
                                }
                            }

                            if (readerResult.verificationChapter != null && readerResult.verificationOffset > 0) {
                                item(key = "reader-verification-next") {
                                    ReaderWenkuVerificationState(
                                        unavailable = readerResult.verificationWebViewUnavailable,
                                        storageUnavailable = readerResult.verificationStorageUnavailable,
                                        onVerify = { wenkuVerificationChapter = readerResult.verificationChapter },
                                        onBrowser = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                                Uri.parse(EsjzoneUrls.resolve(readerResult.verificationChapter!!.url)))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        },
                                        onRetry = {
                                            dismissedWenkuPrompt = null
                                            chapterPageModel.retryPendingVerification(readerResult.verificationChapter)
                                        }
                                    )
                                }
                            }

                            if (readerResult.nextFailed) item(key = "reader-next-retry") {
                                ReaderBoundaryFeedback(readerResult.nextRemoved) { chapterPageModel.retryBoundary(true) }
                            }
                            if (showNextLoading) {
                                item(key = "reader-loading-next") {
                                    val loadingDescription = stringResource(R.string.reader_loading)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .semantics {
                                                contentDescription = loadingDescription
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(strokeWidth = 2.5.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                    }
                    } else {
                        val coverAnimation = readerSettings.pageAnimation == ReaderPageAnimation.COVER
                        val fadeAnimation = readerSettings.pageAnimation == ReaderPageAnimation.FADE
                        val fullPageBackground = coverAnimation || customBackground
                        HorizontalPager(
                            state = horizontalPagerState,
                            // Cover pages carry their margins inside the animated background.
                            // Other modes keep glyph overhang in the pager's outer margins.
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = if (fullPageBackground) 0.dp else readerSettings.horizontalPaddingDp.dp
                            ),
                            pageSpacing = if (fullPageBackground) 0.dp else readerSettings.horizontalPaddingDp.dp * 2,
                            key = { index -> currentPagedDisplayItems.getOrNull(index)?.key ?: index },
                            userScrollEnabled = userPagingEnabled && !pagedTurns.hasTurns,
                            beyondViewportPageCount = if (customBackground && imageBackground.glowEnabled) 1
                                else if (readerSettings.pageAnimation == ReaderPageAnimation.HORIZONTAL_SLIDE) 0 else 1,
                            flingBehavior = PagerDefaults.flingBehavior(
                                state = horizontalPagerState,
                                pagerSnapDistance = PagerSnapDistance.atMost(1),
                                snapPositionalThreshold = 0.5f
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                                .onSizeChanged { size ->
                                    if (readerViewport != size) {
                                        if (!resumePending && pendingSeekLocation == null &&
                                            pendingBookmark == null && pendingUnderline == null) {
                                            pendingSeekLocation = currentBookLocation?.takeIf { location ->
                                                result?.chapters?.any { sameReaderChapter(it.chapter, location.chapter) } == true
                                            }
                                        }
                                        readerViewport = size
                                    }
                                }
                        ) { pageIndex ->
                            currentPagedDisplayItems.getOrNull(pageIndex)?.page?.let { page ->
                                com.breakyuna.esjzone.ui.reader.ReaderGlowSurface(
                                    background = imageBackdrop.bitmap.takeIf { customBackground },
                                    settings = imageBackground,
                                    modifier = Modifier.fillMaxSize()
                                        .zIndex(if (coverAnimation || fadeAnimation) pageIndex.toFloat() else 0f)
                                        .graphicsLayer {
                                            val offset = horizontalPagerState.currentPage - pageIndex + horizontalPagerState.currentPageOffsetFraction
                                            val span = horizontalPagerState.layoutInfo.let { it.pageSize + it.pageSpacing }.toFloat()
                                            translationX = 0f
                                            alpha = 1f
                                            when (readerSettings.pageAnimation) {
                                                ReaderPageAnimation.FADE -> {
                                                    translationX = if (offset > -1f && offset < 1f) offset * span else 0f
                                                    alpha = readerFadeAlpha(offset)
                                                }
                                                ReaderPageAnimation.COVER -> translationX = offset.coerceAtLeast(0f) * span
                                                else -> Unit
                                            }
                                        }
                                        .readerBackdrop(readerBackgroundColor, backgroundPainter, imageBackground)
                                        .then(if (coverAnimation && !reducedMotion) Modifier.drawWithCache {
                                            val edge = 26.dp.toPx()
                                            val shadow = Brush.horizontalGradient(
                                                0f to Color.Transparent, .7f to Color.Black.copy(alpha = .09f),
                                                1f to Color.Black.copy(alpha = .32f), endX = edge
                                            )
                                            onDrawWithContent {
                                                drawContent()
                                                val offset = horizontalPagerState.currentPage - pageIndex +
                                                    horizontalPagerState.currentPageOffsetFraction
                                                if (offset > 0f && offset < 1f) {
                                                    val strength = 4f * offset * (1f - offset)
                                                    drawRect(Color.Black, alpha = .06f * strength)
                                                    translate(left = size.width * (1f - offset) - edge) {
                                                        drawRect(shadow, size = androidx.compose.ui.geometry.Size(edge, size.height),
                                                            alpha = strength)
                                                    }
                                                }
                                            }
                                        } else Modifier)
                                ) {
                                    Box(Modifier.fillMaxSize().padding(
                                            start = if (fullPageBackground) readerSettings.horizontalPaddingDp.dp else 0.dp,
                                            end = if (fullPageBackground) readerSettings.horizontalPaddingDp.dp else 0.dp,
                                            top = pageTopPadding,
                                            bottom = pageBottomPadding
                                        )) {
                                    val item = currentPagedDisplayItems[pageIndex]
                                    if (item.entry.requiresPassword) {
                                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                            ReaderChapterHeading(item.entry.chapter.name, readerSettings,
                                                readerContentColor, readerTextTransform)
                                            ReaderChapterPasswordContent(
                                                chapter = item.entry.chapter,
                                                state = result?.passwordStates?.get(item.chapterKey) ?: ReaderChapterPasswordState(),
                                                contentColor = readerContentColor,
                                                onSubmit = { chapterPageModel.submitChapterPassword(item.entry.chapter, it) },
                                                onComments = { openReaderComments(item.entry.chapter) }
                                            )
                                        }
                                    } else ReaderPageContent(
                                        page, readerSettings, readerTextStyle,
                                        readerContentColor, readerTextTransform,
                                        with(density) { pagination.heightPx.toDp() },
                                        bookmarkedBlocks = bookmarkedParagraphs[item.chapterKey].orEmpty(),
                                        underlines = underlines[currentPagedDisplayItems.getOrNull(pageIndex)?.chapterKey].orEmpty(),
                                        onUnderline = { mark, remove ->
                                            currentPagedDisplayItems.getOrNull(pageIndex)?.let { item ->
                                                underlineModel.update(item.chapterKey, mark, remove,
                                                    underlineQuote(item.entry.document), underlineInfo(item.entry.chapter))
                                            }
                                        },
                                        highlights = currentPagedDisplayItems.getOrNull(pageIndex)?.let(::searchHighlights).orEmpty(),
                                        textOffsets = { blockIndex ->
                                            currentPagedDisplayItems.getOrNull(pageIndex)?.entry?.document?.blocks?.getOrNull(blockIndex)
                                                ?.let(::textOffsets)
                                        },
                                        links = item.entry.document.links,
                                        onLinkClick = openReaderLink
                                    )
                                    }
                                }
                            }
                        }
                    }
                    }
                    if (pagedMode && result != null) {
                        val atPreviousBoundary = horizontalPagerState.currentPage == 0
                        val atNextBoundary = horizontalPagerState.currentPage == displayItems.lastIndex
                        val verificationAtBoundary = result.verificationChapter != null &&
                            ((result.verificationOffset < 0 && atPreviousBoundary) ||
                                (result.verificationOffset > 0 && atNextBoundary))
                        if (verificationAtBoundary) {
                            Surface(
                                modifier = Modifier.align(Alignment.Center).padding(24.dp).widthIn(max = 560.dp),
                                shape = MaterialTheme.shapes.large
                            ) {
                                ReaderWenkuVerificationState(
                                    unavailable = result.verificationWebViewUnavailable,
                                    storageUnavailable = result.verificationStorageUnavailable,
                                    onVerify = { wenkuVerificationChapter = result.verificationChapter },
                                    onBrowser = {
                                        context.startActivity(Intent(Intent.ACTION_VIEW,
                                            Uri.parse(EsjzoneUrls.resolve(result.verificationChapter!!.url)))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    },
                                    onRetry = {
                                        dismissedWenkuPrompt = null
                                        chapterPageModel.retryPendingVerification(result.verificationChapter)
                                    }
                                )
                            }
                        } else if ((atNextBoundary && result.nextFailed) || (atPreviousBoundary && result.previousFailed)) {
                            Surface(modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp), shape = MaterialTheme.shapes.medium) {
                                val forward = atNextBoundary && result.nextFailed
                                ReaderBoundaryFeedback(if (forward) result.nextRemoved else result.previousRemoved) {
                                    chapterPageModel.retryBoundary(forward)
                                }
                            }
                        } else if (!visiblePaginationReady ||
                            (atPreviousBoundary && showPreviousLoading) ||
                            (atNextBoundary && showNextLoading)) {
                            CircularProgressIndicator(
                                Modifier.align(Alignment.Center).semantics {
                                    contentDescription = readerLoadingDescription
                                }, strokeWidth = 2.5.dp
                            )
                        }
                    }
                    if (pagedMode && isBookmarked) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = stringResource(R.string.reader_bookmark_added),
                            tint = Color(0xFFE53935),
                            modifier = Modifier.align(Alignment.TopEnd)
                                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                                .padding(top = pageTopPadding, end = 8.dp)
                                .size(48.dp)
                        )
                    }
                }
            }

            if (readerSettings.eyeProtectionEnabled && !customBackground) {
                Box(Modifier.fillMaxSize().background(Color(0x22FFC878)))
            }

            ReaderStatusBar(
                novelName = resolvedNovelName,
                chapterName = currentChapterName,
                chapterIndex = currentBookLocation?.chapterIndex ?: -1,
                totalChapters = currentBookLocation?.totalChapters ?: bookChapterOrder.size,
                contentColor = readerContentColor,
                showChapterName = readerSettings.showChapterName,
                showTimeBattery = readerSettings.showTimeBattery,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .onSizeChanged { readerStatusHeightPx = it.height }
                    .windowInsetsPadding(
                        (if (readerSettings.showSystemNavigationBar) WindowInsets.navigationBarsIgnoringVisibility
                        else WindowInsets(0, 0, 0, 0))
                            .union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom)
                    )
            )

            if ((state as? ChapterPageModel.State.Result)?.isOffline == true) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top))
                        .padding(top = 32.dp, end = AppSpacing.lg),
                    shape = AppShapes.pill,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.reader_offline_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs)
                    )
                }
            }

            if (showPreviousLoading) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top))
                        .padding(top = ReaderLayout.previousLoadingTopPadding),
                    shape = AppShapes.prominent,
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.md,
                            vertical = AppSpacing.sm
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(id = R.string.reader_loading_previous),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = progressPreview != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(bottom = ReaderLayout.progressPreviewBottomPadding)
                    .zIndex(3f)
            ) {
                progressPreview?.let { preview ->
                    ReaderProgressLens(
                        location = preview,
                        canReturn = progressReturnLocation != null,
                        onReturn = {
                            progressReturnLocation?.let { location ->
                                seekTo(location)
                                progressPreview = location
                                // Keep the preview until a later screen tap.
                                progressReturnLocation = null
                            }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showToolbar,
                enter = ReaderChromeMotion.bottomEnter,
                exit = ReaderChromeMotion.bottomExit,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { readerToolbarHeightPx = it.height }
                    .zIndex(2f)
            ) {
                val toolbarCorner by animateDpAsState(
                    if (showReaderSettings || showBrightness) 0.dp else 32.dp,
                    animationSpec = if (LocalReduceMotion.current) snap() else AppMotion.effectsDefault(), label = "ReaderToolbarCorner"
                )
                Surface(
                    modifier = Modifier
                        .then(if (wide) Modifier.widthIn(max = AppLayout.wideReaderMaxWidth) else Modifier)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(topStart = toolbarCorner, topEnd = toolbarCorner),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            // Keep measured toolbar height stable while system bars animate out.
                            .windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility
                                .union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = AppSpacing.lg,
                                    top = AppSpacing.sm,
                                    end = AppSpacing.lg
                                )
                        ) {
                            val readerResult = state as? ChapterPageModel.State.Result
                            val navigationChapter = pendingSeekLocation?.chapter ?: currentReadingChapter
                            // Position changes within a chapter do not change its neighbors.
                            val navigationIndex = remember(bookChapterIndices, navigationChapter) {
                                bookChapterIndices[chapterIdentity(navigationChapter)] ?: -1
                            }
                            val activePrevious = if (navigationIndex > 0) {
                                bookChapterOrder.getOrNull(navigationIndex - 1)
                            } else {
                                readerResult?.previous
                            }
                            val activeNext = if (navigationIndex >= 0) {
                                bookChapterOrder.getOrNull(navigationIndex + 1)
                            } else {
                                null
                            } ?: readerResult?.next

                            if (bookChapterOrder.isNotEmpty()) {
                                ReaderProgressRail(
                                    progress = displayedBookProgress,
                                    enabled = true,
                                    previousEnabled = activePrevious != null,
                                    nextEnabled = activeNext != null,
                                    onPrevious = {
                                        activePrevious?.let { previous ->
                                            if (belongsToCurrentNovel(previous)) {
                                                historyState.value = previous
                                            }
                                            dismissProgressPreview()
                                            openTargetChapter(previous)
                                        }
                                    },
                                    onNext = {
                                        activeNext?.let { next ->
                                            if (belongsToCurrentNovel(next)) {
                                                historyState.value = next
                                            }
                                            dismissProgressPreview()
                                            openTargetChapter(next)
                                        }
                                    },
                                    onDragStart = ::beginBookProgressPreview,
                                    onDrag = ::updateBookProgressPreview,
                                    onDragFinished = ::finishBookProgressPreview,
                                    onDragCancelled = ::cancelBookProgressPreview
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.reader_progress_unavailable),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }

                            val visibleTools = readerSettings.toolbarTools.distinct().take(ReaderTool.MAX_VISIBLE)
                            if (visibleTools.isNotEmpty()) Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = AppSpacing.sm)
                                    .background(MaterialTheme.colorScheme.onBackground, AppShapes.pill)
                                    .padding(vertical = AppSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                visibleTools.forEach { tool ->
                                    val active = when (tool) {
                                        ReaderTool.BOOKMARK -> isBookmarked
                                        ReaderTool.EYE_PROTECTION -> readerSettings.eyeProtectionEnabled && !customBackground
                                        ReaderTool.DARK_MODE -> !appIsLight
                                        ReaderTool.BRIGHTNESS -> readerSettings.brightness >= 0f
                                        else -> false
                                    }
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        ReaderToolButton(
                                            contentDescription = stringResource(if (tool == ReaderTool.BOOKMARK && isBookmarked)
                                                R.string.reader_remove_bookmark else tool.label()),
                                            icon = tool.icon(isBookmarked),
                                            selected = active,
                                            enabled = when (tool) {
                                                ReaderTool.BOOKMARK -> !updatingBookmark && canBookmark
                                                ReaderTool.EYE_PROTECTION -> !customBackground
                                                ReaderTool.COMMENTS -> commentsAvailable
                                                ReaderTool.NOVEL_DETAIL -> detailUrl.isNotBlank()
                                                else -> true
                                            },
                                            onClick = {
                                                dismissProgressPreview()
                                                when (tool) {
                                                    ReaderTool.CONTENTS -> openReaderContents()
                                                    ReaderTool.SETTINGS -> openReaderSettings()
                                                    ReaderTool.BOOKMARK -> toggleBookmark()
                                                    ReaderTool.COMMENTS -> openReaderComments()
                                                    ReaderTool.NOVEL_DETAIL -> navigator.pushIfNotCurrent(
                                                        NovelPage(FavoriteNovel(resolvedNovelName, detailUrl), history)
                                                    )
                                                    ReaderTool.EYE_PROTECTION -> updateReaderSettings(readerSettings.copy(eyeProtectionEnabled = !readerSettings.eyeProtectionEnabled))
                                                    ReaderTool.BRIGHTNESS -> {
                                                        dismissProgressPreview()
                                                        showReaderSettings = false
                                                        showReaderContents = false
                                                        showBrightness = true
                                                    }
                                                    ReaderTool.DARK_MODE -> {
                                                        PresentationAccess.settings.setThemeMode(
                                                            if (appIsLight) AppThemeMode.DARK else AppThemeMode.LIGHT
                                                        )
                                                        updateReaderSettings(readerSettings.toggleDarkBackground(enteringDark = appIsLight))
                                                    }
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

            AnimatedVisibility(
                visible = showToolbar,
                enter = ReaderChromeMotion.topEnter,
                exit = ReaderChromeMotion.topExit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { readerTopToolbarHeightPx = it.height }
                    .zIndex(2f)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top))
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { navigator.pop() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.reader_back)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = resolvedNovelName.ifBlank { stringResource(R.string.reader_contents) },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentChapterName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = ::openReaderSettings) {
                            Icon(Icons.Filled.Settings, stringResource(R.string.reader_settings))
                        }
                        IconButton(onClick = ::toggleBookmark, enabled = !updatingBookmark && canBookmark) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = stringResource(if (isBookmarked) R.string.reader_remove_bookmark
                                    else R.string.reader_add_bookmark),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            ReaderContentsSheet(
                novelUrl = novelUrl,
                visible = showReaderContents,
                chapters = readerChapters,
                currentChapter = currentReadingChapter,
                novelId = novelId.ifBlank { currentReadingChapter.novelId() },
                marks = underlineModel,
                onUnderlineSelected = { target, mark ->
                    showReaderContents = false
                    openUnderline(target, mark)
                },
                onBookmarkSelected = { target, bookmark ->
                    showReaderContents = false
                    openBookmark(target, bookmark)
                },
                onChapterSelected = { selectedChapter ->
                    showReaderContents = false
                    dismissProgressPreview()
                    openTargetChapter(selectedChapter)
                },
                onDismiss = { showReaderContents = false }
            )
            ChapterSettingsPanels(
                showBrightness = showBrightness,
                showSettings = showReaderSettings,
                settings = readerSettings,
                customImageAvailable = imageBackdrop.available,
                systemThemeSelected = appThemeMode == AppThemeMode.SYSTEM,
                onFollowSystemTheme = { PresentationAccess.settings.setThemeMode(AppThemeMode.SYSTEM) },
                onConfigureImage = {
                    showReaderSettings = false
                    navigator.pushIfNotCurrent(ReaderBackgroundPage)
                },
                onReflow = { pendingSeekLocation = pendingSeekLocation ?: currentBookLocation },
                onSettingsChange = ::updateReaderSettings,
                onDismissSettings = { showReaderSettings = false },
                onDismissBrightness = { showBrightness = false },
                nameReplaceSettings = nameReplaceSettings,
                onNameReplaceChange = ::updateNameReplaceSettings,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = with(density) { readerToolbarHeightPx.toDp() })
                    .zIndex(1.5f)
            )

        }

        }

        LaunchedEffect(
            scrollState,
            chapterPageModel,
            continuousLoadThreshold,
            previousLoadThreshold,
            loadedReaderChapterKeys,
            displayItems,
            pagedMode,
            readerBodyStartOffset,
            windowLoadingAllowed
        ) {
            if (pagedMode || !windowLoadingAllowed) return@LaunchedEffect
            var previousSnapshot: ReaderScrollSnapshot? = null
            snapshotFlow { scrollSnapshot() }.collect { snapshot ->
                if (shouldLoadPreviousChapter(
                        previous = previousSnapshot,
                        current = snapshot,
                        threshold = previousLoadThreshold
                    ) || com.breakyuna.esjzone.domain.reader.shouldPrepareReaderBoundary(
                        snapshot, forward = false, threshold = previousLoadThreshold)
                ) {
                    chapterPageModel.loadPreviousChapter()
                }
                val userScrolledToNext = shouldLoadNextChapter(
                    previous = previousSnapshot,
                    current = snapshot,
                    threshold = continuousLoadThreshold
                )
                val viewportNeedsContent = com.breakyuna.esjzone.domain.reader.shouldFillReaderViewport(snapshot)

                val settledNearTail = com.breakyuna.esjzone.domain.reader.shouldPrepareReaderBoundary(
                    snapshot, forward = true, threshold = continuousLoadThreshold)
                if (userScrolledToNext || viewportNeedsContent || settledNearTail) {
                    chapterPageModel.loadNextChapter()
                }
                previousSnapshot = snapshot.takeIf { it.layoutMatchesLoadedWindow && !it.isProgrammaticScroll }
            }
        }

        LaunchedEffect(activeChapter?.chapter?.url) {
            activeChapter?.chapter?.let { current ->
                if (belongsToCurrentNovel(current)) {
                    historyState.value = current
                }
            }
        }
    }

}

internal data class ReaderBookLocation(
    val chapter: Chapter,
    val chapterIndex: Int,
    val chapterProgress: Float,
    val totalChapters: Int,
    val contentPosition: Float? = null,
    val anchor: ReaderAnchor? = null,
    val textBookProgress: Float? = null
) {
    val bookProgress: Float
        get() = textBookProgress ?: com.breakyuna.esjzone.domain.reader.readerBookProgress(chapterIndex, totalChapters, chapterProgress)
}

internal data class LocalReadingPosition(
    val novelId: String,
    val novelName: String,
    val novelUrl: String,
    val novelCoverUrl: String,
    val chapterUrl: String,
    val chapterName: String,
    val chapterIndex: Int,
    val totalChapters: Int,
    val chapterProgress: Float,
    val anchor: ReaderAnchor? = null,
    val anchorDocument: ReaderChapterDocument? = null,
    val bookProgress: Float? = null
)

internal fun LocalReadingPosition.toLocalReadingActivity(
    activityId: String,
    startedAt: Long,
    now: Long
): LocalReadingActivity = LocalReadingActivity(
    activityId = activityId,
    novelId = novelId,
    novelName = novelName,
    novelUrl = novelUrl,
    novelCoverUrl = novelCoverUrl,
    chapterUrl = chapterUrl,
    chapterName = chapterName,
    chapterIndex = chapterIndex,
    totalChapters = totalChapters,
    chapterProgress = chapterProgress.coerceIn(0f, 1f),
    startedAt = startedAt,
    lastReadAt = now,
    durationMs = (now - startedAt).coerceAtLeast(0L),
    anchor = ReaderAnchor.encode(anchor?.let { anchor ->
        anchorDocument?.let(anchor::withTextContext) ?: anchor
    }),
    bookProgress = bookProgress
)

internal fun readerBookLocationFor(
    activeChapter: Chapter,
    chapterProgress: Float,
    chapterOrder: List<Chapter>,
    chapterIndices: Map<String, Int>,
    textIndex: BookTextProgressIndex? = null
): ReaderBookLocation? {
    val index = chapterIndices[chapterIdentity(activeChapter)] ?: -1
    if (index < 0) return null
    return ReaderBookLocation(
        chapter = chapterOrder[index],
        chapterIndex = index,
        chapterProgress = chapterProgress.coerceIn(0f, 1f),
        totalChapters = chapterOrder.size,
        textBookProgress = textIndex?.progress(chapterIdentity(activeChapter), chapterProgress)
    )
}

private fun readerBookLocationFor(
    bookProgress: Float,
    chapterOrder: List<Chapter>,
    textIndex: BookTextProgressIndex?
): ReaderBookLocation? {
    if (chapterOrder.isEmpty()) return null
    val clampedProgress = bookProgress.coerceIn(0f, 1f)
    val scaledProgress = clampedProgress * chapterOrder.size
    val index = textIndex?.chapterIndex(clampedProgress) ?: if (clampedProgress >= 1f) {
        chapterOrder.lastIndex
    } else {
        scaledProgress.toInt().coerceIn(0, chapterOrder.lastIndex)
    }
    return ReaderBookLocation(
        chapter = chapterOrder[index],
        chapterIndex = index,
        // The slider selects a chapter, rather than a position inside its
        // body.  Keeping a fractional offset here previously caused a release
        // in the middle of a chapter to scroll to that same middle fraction.
        chapterProgress = 0f,
        totalChapters = chapterOrder.size,
        textBookProgress = textIndex?.progress(index, 0f)
    )
}

@Composable
private fun ReaderStatusBar(
    novelName: String,
    chapterName: String,
    chapterIndex: Int,
    totalChapters: Int,
    contentColor: Color,
    showChapterName: Boolean,
    showTimeBattery: Boolean,
    modifier: Modifier = Modifier
) {
    val title = listOf(novelName.trim(), chapterName.trim())
        .filter(String::isNotBlank)
        .joinToString(" · ")
    val statusColor = contentColor.copy(alpha = 0.56f)
    val context = LocalContext.current
    var clockAndBattery by remember { mutableStateOf("") }
    LaunchedEffect(showTimeBattery) {
        if (!showTimeBattery) return@LaunchedEffect
        while (true) {
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val battery = context.getSystemService(BatteryManager::class.java)
                ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                ?.takeIf { it in 0..100 }
            clockAndBattery = if (battery != null) "$time  $battery%" else time
            delay(30_000L)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xs)
            .zIndex(1f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showChapterName) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = statusColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else Spacer(Modifier.weight(1f))
        if (chapterIndex >= 0 && totalChapters > 0) {
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = stringResource(
                    id = R.string.reader_progress_chapter_count,
                    chapterIndex + 1,
                    totalChapters
                ),
                color = statusColor,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
        if (showTimeBattery && clockAndBattery.isNotBlank()) {
            Spacer(modifier = Modifier.size(12.dp))
            Text(clockAndBattery, color = statusColor, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun ReaderProgressLens(
    location: ReaderBookLocation,
    canReturn: Boolean,
    onReturn: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(280.dp)
            .height(56.dp),
        shape = AppShapes.pill,
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 14.dp, end = 12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = location.chapter.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val progressText = if (location.totalChapters > 0) {
                    "${location.chapterIndex + 1} / ${location.totalChapters}"
                } else {
                    "${location.chapterIndex + 1}"
                }
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.18f))
            )
            IconButton(
                onClick = onReturn,
                enabled = canReturn,
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(R.string.reader_preview_return),
                    tint = if (canReturn) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.38f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private fun localReadingHistoryKey(
    novelId: String,
    novelUrl: String,
    chapterUrl: String
): String {
    val stableNovel = novelId.trim().ifBlank {
        EsjzoneUrls.canonicalPageKey(novelUrl).ifBlank {
            val chapterNovelId = Chapter("", chapterUrl, false).novelId()
            chapterNovelId.ifBlank { EsjzoneUrls.canonicalPageKey(chapterUrl) }
        }
    }
    return "novel:$stableNovel"
}

@Composable
internal fun ReaderProgressRail(
    progress: State<Float>,
    enabled: Boolean,
    previousEnabled: Boolean,
    nextEnabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDragStart: (Float) -> Unit,
    onDrag: (Float) -> Unit,
    onDragFinished: () -> Unit,
    onDragCancelled: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val thumbCenter = MaterialTheme.colorScheme.surface
    val disabledColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragFinished by rememberUpdatedState(onDragFinished)
    val currentOnDragCancelled by rememberUpdatedState(onDragCancelled)
    val trackInset = with(LocalDensity.current) { 10.dp.toPx() }
    val previousDescription = stringResource(id = R.string.previous_chapter)
    val nextDescription = stringResource(id = R.string.next_chapter)
    val progressPercent by remember(progress) {
        derivedStateOf(structuralEqualityPolicy()) {
            (progress.value.coerceIn(0f, 1f) * 100f).roundToInt()
        }
    }
    val progressDescription = stringResource(R.string.reader_book_progress_percent, progressPercent)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            modifier = Modifier.semantics { contentDescription = previousDescription },
            enabled = previousEnabled,
            onClick = onPrevious
        ) {
            Icon(
                imageVector = Icons.Filled.ChevronLeft,
                contentDescription = null
            )
        }

        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .pointerInput(enabled, trackInset) {
                    if (!enabled) return@pointerInput

                    fun progressAt(x: Float): Float {
                        val usableWidth = max(size.width.toFloat() - trackInset * 2f, 1f)
                        return ((x - trackInset) / usableWidth).coerceIn(0f, 1f)
                    }

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        down.consume()
                        var dragFinished = false
                        currentOnDragStart(progressAt(down.position.x))

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.isConsumed) {
                                    break
                                }
                                if (change.changedToUp()) {
                                    change.consume()
                                    currentOnDrag(progressAt(change.position.x))
                                    dragFinished = true
                                    break
                                }
                                if (!change.pressed) {
                                    break
                                }
                                change.consume()
                                currentOnDrag(progressAt(change.position.x))
                            }
                        } finally {
                            if (dragFinished) {
                                currentOnDragFinished()
                            } else {
                                currentOnDragCancelled()
                            }
                        }
                    }
                }
                .semantics {
                    contentDescription = progressDescription
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        progress.value.coerceIn(0f, 1f),
                        0f..1f
                    )
                }
        ) {
            val centerY = size.height / 2f
            val startX = trackInset
            val endX = max(size.width - trackInset, startX)
            val thumbX = startX + (endX - startX) * progress.value.coerceIn(0f, 1f)
            val trackColor = if (enabled) inactiveColor else disabledColor
            val progressColor = if (enabled) activeColor else disabledColor

            drawLine(
                color = trackColor,
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = progressColor,
                start = Offset(startX, centerY),
                end = Offset(thumbX, centerY),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = progressColor,
                radius = 10.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = thumbCenter,
                radius = 5.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
        }

        IconButton(
            modifier = Modifier.semantics { contentDescription = nextDescription },
            enabled = nextEnabled,
            onClick = onNext
        ) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun ReaderWenkuVerificationState(
    unavailable: Boolean,
    storageUnavailable: Boolean,
    onVerify: () -> Unit,
    onBrowser: () -> Unit,
    onRetry: () -> Unit
) {
    Column {
        ReaderFeedbackState(
            title = stringResource(R.string.wenku_verification_title),
            message = stringResource(
                if (storageUnavailable) R.string.wenku_cookie_store_unavailable_desc
                else if (unavailable) R.string.wenku_webview_unavailable_desc
                else R.string.wenku_verification_message
            ),
            isError = false,
            actionLabel = stringResource(
                if (unavailable || storageUnavailable) R.string.wenku_open_browser
                else R.string.wenku_verification_open
            ),
            onAction = if (unavailable || storageUnavailable) onBrowser else onVerify
        )
        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
private fun ReaderFeedbackState(
    title: String,
    message: String,
    isError: Boolean,
    actionLabel: String? = stringResource(R.string.retry),
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.xl),
        shape = AppShapes.prominent,
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
        )
    ) {
        AppFeedback(
            title = title,
            message = message,
            actionLabel = actionLabel,
            onAction = onAction,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ReaderToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        if (selected) colors.primaryContainer else Color.Transparent,
        animationSpec = if (LocalReduceMotion.current) snap() else AppMotion.effectsDefault(),
        label = "ReaderToolFill"
    )
    FilledTonalIconButton(
        modifier = Modifier.semantics { this.selected = selected },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = fill,
            contentColor = if (selected) colors.onPrimaryContainer else colors.background,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = colors.background.copy(alpha = .38f)
        ),
        enabled = enabled,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}

private fun sameReaderChapter(first: Chapter, second: Chapter): Boolean =
    chapterIdentity(first) == chapterIdentity(second)

@Composable
private fun ReaderBoundaryFeedback(removed: Boolean, onRetry: () -> Unit) {
    if (removed) {
        Text(stringResource(R.string.novel_removed_chapter_desc), Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
        return
    }
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.reader_boundary_failed), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

/** Keep fast local/cache reads from flashing a spinner, without hiding in-flight state from navigation. */
@Composable
private fun rememberReaderBoundaryLoading(loading: Boolean, target: String?): Boolean {
    var visible by remember(loading, target) { mutableStateOf(false) }
    LaunchedEffect(loading, target) {
        if (loading) {
            kotlinx.coroutines.delay(150L)
            visible = true
        }
    }
    return visible
}
