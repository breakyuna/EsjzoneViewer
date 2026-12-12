@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawWithContent
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import com.breakyuna.esjzone.ui.designsystem.AppPagedContent
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.lifecycle.viewModelScope
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.app.cacheUserProfile

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.util.CommentRequestTiming
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.cancellablePageRequest
import com.breakyuna.esjzone.network.features.getCachedCommentPageSnapshot
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.RemovedNovels
import com.breakyuna.esjzone.network.isNovelRemoved
import com.breakyuna.esjzone.network.loadFailureKind
import com.breakyuna.esjzone.network.features.CommentSubmissionNotVerifiedException
import com.breakyuna.esjzone.network.features.CommentSubmissionTimeoutException
import com.breakyuna.esjzone.network.features.CommentSubmission
import com.breakyuna.esjzone.network.features.ForumReplyBusinessException
import com.breakyuna.esjzone.network.features.ForumCommentPreparation
import com.breakyuna.esjzone.network.features.commentParentId
import com.breakyuna.esjzone.network.features.findCreatedComment
import com.breakyuna.esjzone.network.features.getCommentPageSnapshot
import com.breakyuna.esjzone.network.features.getPageComments
import com.breakyuna.esjzone.network.features.localCommentSubmission
import com.breakyuna.esjzone.network.features.getUserProfile
import com.breakyuna.esjzone.network.features.submitForumComment
import com.breakyuna.esjzone.novellibrary.novel.COMMENT_PAGE_SIZE
import com.breakyuna.esjzone.novellibrary.novel.Comment
import com.breakyuna.esjzone.novellibrary.user.UserProfile
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.component.SelectableProse
import com.breakyuna.esjzone.ui.designsystem.AppAvatarImage
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppElevation
import com.breakyuna.esjzone.ui.designsystem.AppLayout
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppSyncStatusDot
import com.breakyuna.esjzone.ui.designsystem.AppTouchTarget
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.appStateColors
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.product.ErrorState
import com.breakyuna.esjzone.ui.product.LoadingSkeleton
import com.breakyuna.esjzone.ui.product.OfflineState
import com.breakyuna.esjzone.ui.product.ProductComponentContentTypes
import com.breakyuna.esjzone.ui.product.stableProductKey
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CommunityTopBar(
    title: String,
    onBack: () -> Unit,
    titleIndicator: (@Composable () -> Unit)? = null
) {
    Column {
        CenterAlignedTopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                ) {
                    Text(
                        title,
                        style = AppTypography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    titleIndicator?.invoke()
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
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
internal fun CommunitySyncStatusIndicator(
    syncing: Boolean,
    isSyncSuccess: Boolean,
    isSyncFailed: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    @StringRes runningRes: Int,
    @StringRes successRes: Int,
    @StringRes failedRes: Int,
    @StringRes detailRes: Int,
    @StringRes idleRes: Int = R.string.community_sync_idle
) {
    val statusLabelRes = when {
        syncing -> runningRes
        isSyncFailed -> failedRes
        isSyncSuccess -> successRes
        else -> idleRes
    }
    val statusDetailRes = when {
        syncing -> runningRes
        isSyncFailed -> failedRes
        isSyncSuccess -> detailRes
        else -> idleRes
    }
    Box {
        Box(
            modifier = Modifier
                .size(AppSpacing.xl)
                .clip(CircleShape)
                .clickable(
                    onClickLabel = stringResource(statusLabelRes)
                ) { onExpandedChange(true) },
            contentAlignment = Alignment.Center
        ) {
            AppSyncStatusDot(syncing = syncing, isSuccess = isSyncSuccess)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    AppSyncStatusDot(syncing = syncing, isSuccess = isSyncSuccess)
                    Text(
                        text = stringResource(statusLabelRes),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(statusDetailRes),
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun CommunitySyncStatusIndicator(
    state: CommunityState<*>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    @StringRes runningRes: Int,
    @StringRes successRes: Int,
    @StringRes failedRes: Int,
    @StringRes detailRes: Int,
    @StringRes idleRes: Int = R.string.community_sync_idle
) {
    val result = state as? CommunityState.Result
    val empty = state as? CommunityState.Empty
    val syncing = state is CommunityState.Loading || result?.isSyncing == true
    val failed = state is CommunityState.Error || result?.syncFailure != null
    val isSuccess = !syncing && !failed && (result?.isSyncSuccess == true || empty?.isSyncSuccess == true)
    CommunitySyncStatusIndicator(
        syncing = syncing,
        isSyncSuccess = isSuccess,
        isSyncFailed = failed,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        runningRes = runningRes,
        successRes = successRes,
        failedRes = failedRes,
        detailRes = detailRes,
        idleRes = idleRes
    )
}

@Composable
private fun CommentSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = AppTypography.titleMedium,
        modifier = modifier.fillMaxWidth().padding(horizontal = AppSpacing.lg)
    )
}

internal sealed class CommunityState<out T> {
    data object Loading : CommunityState<Nothing>()
    data object Removed : CommunityState<Nothing>()
    data class Empty(val isSyncSuccess: Boolean = false) : CommunityState<Nothing>()
    data class Error(val failure: LoadFailureKind) : CommunityState<Nothing>()
    data class Result<T>(
        val data: T,
        val isSyncSuccess: Boolean = false,
        val isSyncing: Boolean = false,
        val syncFailure: LoadFailureKind? = null,
        val removedRemotely: Boolean = false
    ) : CommunityState<T>()
}

@Composable
internal fun <T> CommunityStateContent(
    state: CommunityState<T>,
    emptyText: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    AppStateContent(state, modifier = modifier.fillMaxWidth()) { snapshot ->
        when (snapshot) {
            is CommunityState.Loading ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingSkeleton(modifier = Modifier.fillMaxWidth())
                }

            is CommunityState.Error ->
                if (snapshot.failure == LoadFailureKind.NETWORK) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        OfflineState(
                            modifier = Modifier.fillMaxWidth(),
                            onRetry = onRetry,
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ErrorState(
                            title = stringResource(R.string.community_load_failed),
                            message = stringResource(R.string.community_empty_guidance),
                            modifier = Modifier.fillMaxWidth(),
                            onRetry = onRetry,
                        )
                    }
                }

            is CommunityState.Removed ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(R.string.novel_removed_comments_title),
                        message = stringResource(R.string.novel_removed_comments_desc),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

            is CommunityState.Empty ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = emptyText,
                        message = stringResource(R.string.community_empty_guidance),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

            is CommunityState.Result ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    content(snapshot.data)
                }
        }
    }
}

/** Hosts the same comments UI for chapter pages, the guestbook, and novel details. */
@Composable
internal fun CommentListPage(
    navigator: AppNavigator,
    title: String,
    model: CommentPageModel,
    titleIndicator: (@Composable () -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false,
    onBack: (() -> Unit)? = null,
    contentReady: Boolean = true
) {
    val state by model.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommunityTopBar(
            title = title,
            onBack = { if (onBack != null) onBack() else navigator.pop() },
            titleIndicator = titleIndicator
        )
        PullToRefreshBox(
            isRefreshing = refreshing || state is CommunityState.Loading,
            onRefresh = { (onRefresh ?: { model.load(forceRefresh = true) })() },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
        if (contentReady) CommentSectionHost(
            model = model,
            onLinkClick = rememberCommunityLinkOpener(navigator),
            showHeader = false,
            modifier = Modifier
                .fillMaxSize()
        )
        else LoadingSkeleton(modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.lg))
        }
    }
}

@Composable
internal fun CommentSectionHost(
    model: CommentPageModel,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .widthIn(max = AppLayout.contentMaxWidth)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.lg)
                .verticalScroll(scrollState)
        ) {
            CommentSectionContent(
                model = model,
                showHeader = showHeader,
                modifier = Modifier.fillMaxWidth(),
                scrollState = scrollState,
                onLinkClick = onLinkClick
            )
        }
        CommentComposerHost(model = model)
    }
}

/**
 * Renders only the scrollable comments area.  Pages with a larger scroll
 * container (novel and forum posts) use this together with [CommentComposerHost]
 * so the composer remains outside that container.
 */
@Composable
internal fun CommentSectionContent(
    model: CommentPageModel,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    scrollState: androidx.compose.foundation.ScrollState? = null,
    onPageChanged: (() -> Unit)? = null,
    onLinkClick: (String) -> Unit
) {
    val state by model.state.collectAsStateWithLifecycle()
    val lastCreatedCommentId by model.lastCreatedCommentId
    val anonymousName = stringResource(R.string.anonymous_user)

    fun selectReply(comment: Comment) {
        model.replyToken.value = comment.replyToken?.trim()?.takeIf { it.isNotBlank() }
        model.replyAuthor.value = comment.authorName?.trim()?.takeIf { it.isNotBlank() }
            ?: anonymousName
        model.clearSubmitError()
    }

    when (val snapshot = state) {
        is CommunityState.Loading -> LoadingSkeleton(modifier = modifier)

        is CommunityState.Error -> if (snapshot.failure == LoadFailureKind.NETWORK) {
            OfflineState(
                modifier = modifier,
                onRetry = {
                    model.clearSubmitError()
                    model.load(forceRefresh = true)
                }
            )
        } else {
            ErrorState(
                title = stringResource(R.string.community_load_failed),
                message = stringResource(R.string.community_empty_guidance),
                modifier = modifier,
                onRetry = {
                    model.clearSubmitError()
                    model.load(forceRefresh = true)
                }
            )
        }

        is CommunityState.Removed -> EmptyState(
            title = stringResource(R.string.novel_removed_comments_title),
            message = stringResource(R.string.novel_removed_comments_desc),
            modifier = modifier
        )

        is CommunityState.Empty -> key("comment-list", model.pageUrl) {
            CommentSection(
                pageUrl = model.pageUrl,
                comments = emptyList(),
                lastCreatedCommentId = lastCreatedCommentId,
                showHeader = showHeader,
                modifier = modifier,
                onReply = ::selectReply,
                scrollState = scrollState,
                onPageChanged = onPageChanged,
                onLinkClick = onLinkClick,
            )
        }

        is CommunityState.Result -> key("comment-list", model.pageUrl) {
            CommentSection(
                pageUrl = model.pageUrl,
                comments = snapshot.data,
                lastCreatedCommentId = lastCreatedCommentId,
                showHeader = showHeader,
                modifier = modifier,
                onReply = if (snapshot.removedRemotely) null else ::selectReply,
                scrollState = scrollState,
                onPageChanged = onPageChanged,
                onLinkClick = onLinkClick,
            )
        }
    }

    LaunchedEffect(model) { model.load() }
}

/** The persistent composer is deliberately a sibling of the comments scroller. */
@Composable
internal fun CommentComposerHost(
    model: CommentPageModel,
    modifier: Modifier = Modifier,
    onHeightChanged: ((Int) -> Unit)? = null
) {
    var savedDraft by rememberSaveable(model.pageUrl) { mutableStateOf("") }
    var savedReplyToken by rememberSaveable(model.pageUrl) { mutableStateOf<String?>(null) }
    var savedReplyAuthor by rememberSaveable(model.pageUrl) { mutableStateOf<String?>(null) }
    val anonymousLabel = stringResource(id = R.string.anonymous_user)
    LaunchedEffect(model) {
        model.prepareOnOpen()
        // Restore the composer after an activity/process recreation, then keep
        // the saveable mirror current while the screen model remains the
        // single source shared by the comments list and this host.
        if (model.draft.value.isBlank() && savedDraft.isNotBlank()) {
            model.draft.value = savedDraft
        }
        if (model.replyToken.value == null && savedReplyToken != null) {
            model.replyToken.value = savedReplyToken
            model.replyAuthor.value = savedReplyAuthor
        }
        snapshotFlow {
            Triple(model.draft.value, model.replyToken.value, model.replyAuthor.value)
        }.collect { (draft, token, author) ->
            savedDraft = draft
            savedReplyToken = token
            savedReplyAuthor = author
        }
    }
    val commentState by model.state.collectAsStateWithLifecycle()
    if (commentState is CommunityState.Removed ||
        (commentState as? CommunityState.Result)?.removedRemotely == true) return
    val draft by model.draft
    val replyToken by model.replyToken
    val rawReplyAuthor by model.replyAuthor
    // A reply token is authoritative context even when the source comment
    // has no author field. Keep the context row and cancel affordance visible
    // instead of silently turning an anonymous reply into a new comment.
    val replyAuthor = if (replyToken != null) {
        rawReplyAuthor?.trim()?.takeIf { it.isNotEmpty() } ?: anonymousLabel
    } else {
        null
    }
    val isSubmitting by model.isSubmitting
    val submitError by model.submitError
    val canRetryAfterRefresh by model.canRetryAfterRefresh
    CommentComposer(
        draft = draft,
        replyAuthor = replyAuthor,
        isSubmitting = isSubmitting,
        canRetryAfterRefresh = canRetryAfterRefresh,
        error = submitError,
        onDraftChange = {
            model.draft.value = it
            model.clearSubmitError()
        },
        onCancelReply = {
            model.replyToken.value = null
            model.replyAuthor.value = null
        },
        onRefresh = {
            val currentError = model.submitError.value
            val uncertainSubmission = currentError == CommentSubmitError.TIMEOUT ||
                currentError == CommentSubmitError.NOT_VERIFIED
            if (!uncertainSubmission) {
                model.clearSubmitError()
            }
            model.load(forceRefresh = true, allowRetryAfterRefresh = uncertainSubmission)
        },
        onSubmit = { model.submit(draft, model.replyToken.value) },
        // Keep the keyboard outside the surface. This consumes its inset so
        // the navigation bar padding inside the surface only adds any remainder.
        modifier = modifier
            .windowInsetsPadding(WindowInsets.ime)
            .onSizeChanged { onHeightChanged?.invoke(it.height) }
    )
}

@Composable
private fun CommentSection(
    pageUrl: String,
    comments: List<Comment>,
    lastCreatedCommentId: String?,
    showHeader: Boolean,
    modifier: Modifier,
    onReply: ((Comment) -> Unit)?,
    scrollState: androidx.compose.foundation.ScrollState? = null,
    onPageChanged: (() -> Unit)? = null,
    onLinkClick: (String) -> Unit
) {
    val pages = remember(comments) { comments.chunked(COMMENT_PAGE_SIZE) }
    // LoadingSkeleton owns animated Float state. Keep pagination in an explicit
    // keyed group and registry entry so a Loading -> Result recomposition can
    // never restore that animation state as MutableIntState.
    var selectedPageIndex by rememberSaveable("comment-page-index:$pageUrl") {
        mutableIntStateOf(0)
    }
    val safePageIndex = selectedPageIndex.coerceIn(
        0,
        (pages.size - 1).coerceAtLeast(0)
    )

    var handledCreatedCommentId by rememberSaveable(pageUrl) { mutableStateOf<String?>(null) }
    var highlightCommentId by rememberSaveable(pageUrl) { mutableStateOf<String?>(null) }
    val highlight = remember(pageUrl) { Animatable(0f) }
    val reducedMotion = LocalReduceMotion.current
    val highlightColor = MaterialTheme.colorScheme.primaryContainer
    LaunchedEffect(highlightCommentId, reducedMotion) {
        highlight.snapTo(if (highlightCommentId != null && !reducedMotion) 1f else 0f)
        if (!reducedMotion) highlight.animateTo(0f, tween(AppMotion.commentHighlight))
    }
    LaunchedEffect(comments, lastCreatedCommentId) {
        val createdIndex = comments.indexOfFirst { it.id == lastCreatedCommentId }
        selectedPageIndex = restoredCommentPageIndex(
            selectedPageIndex, pages.size, createdIndex,
            lastCreatedCommentId != null && lastCreatedCommentId != handledCreatedCommentId
        )
        // Keep waiting until the delivered reply is actually in the list.
        if (createdCommentHandled(lastCreatedCommentId, createdIndex)) {
            if (handledCreatedCommentId != lastCreatedCommentId) highlightCommentId = lastCreatedCommentId
            handledCreatedCommentId = lastCreatedCommentId
        }
    }

    // Retain the last displayed page with this entry; re-entry is not a page turn.
    var lastDisplayedPage by rememberSaveable(pageUrl) { mutableIntStateOf(safePageIndex) }
    LaunchedEffect(safePageIndex) {
        val pageChanged = lastDisplayedPage != safePageIndex
        lastDisplayedPage = safePageIndex
        if (pageChanged) onPageChanged?.invoke()
        if (pageChanged && scrollState != null && scrollState.value != 0) {
            scrollState.animateScrollTo(0)
        }
    }

    Column(modifier = modifier) {
        if (showHeader) {
            CommentSectionHeader(
                title = stringResource(id = R.string.comments),
                modifier = Modifier.padding(top = AppSpacing.sm)
            )
        }

        if (pages.isEmpty()) {
            EmptyState(
                title = stringResource(id = R.string.comments_empty),
                message = stringResource(id = R.string.community_empty_guidance),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            val pager = @Composable {
                CommentPager(
                    page = safePageIndex + 1,
                    totalPages = pages.size,
                    onFirst = { selectedPageIndex = 0 },
                    onPrevious = {
                        selectedPageIndex = (safePageIndex - 1).coerceAtLeast(0)
                    },
                    onNext = {
                        selectedPageIndex =
                            (safePageIndex + 1).coerceAtMost(pages.lastIndex)
                    },
                    onLast = { selectedPageIndex = pages.lastIndex }
                )
            }
            pager()
            AppPagedContent(safePageIndex) { displayedPage ->
                Column {
                    pages.getOrNull(displayedPage).orEmpty().forEachIndexed { index, comment ->
                        // A malformed or legacy page can contain blank/repeated DOM
                        // ids. Include the page-local position so every rendered item
                        // still has a non-blank, deterministic Compose identity.
                        key(commentRenderKey(comment, index)) {
                            CommentCard(
                                comment = comment,
                                modifier =
                                    Modifier.drawWithContent {
                                        drawContent()
                                        if (comment.id == highlightCommentId)
                                            drawRect(highlightColor.copy(alpha = highlight.value * 0.25f))
                                    },
                                pageUrl = pageUrl,
                                onLinkClick = onLinkClick,
                                onReply =
                                    if (onReply != null && !comment.replyToken.isNullOrBlank()) {
                                        { onReply(comment) }
                                    } else {
                                        null
                                    },
                            )
                        }
                    }
                }
            }
            pager()
        }

        Spacer(modifier = Modifier.height(AppSpacing.md))
    }
}

/**
 * Produces a page-local key for comment rendering. The server id is preferred,
 * while parent id and index protect against blank or duplicated ids observed in
 * legacy/community markup.
 */
internal fun commentRenderKey(comment: Comment, index: Int): String {
    val parent = comment.parentPostId.trim().ifBlank { "unknown-parent" }
    val id = comment.id.trim().ifBlank { "unknown-comment" }
    return stableProductKey("$parent:$id:$index", ProductComponentContentTypes.Comment)
}

@Composable
private fun CommentComposer(
    draft: String,
    replyAuthor: String?,
    isSubmitting: Boolean,
    canRetryAfterRefresh: Boolean,
    error: CommentSubmitError?,
    onDraftChange: (String) -> Unit,
    onCancelReply: () -> Unit,
    onRefresh: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        color = appStateColors().containerRaised,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                // Paint behind the navigation area while keeping controls clear.
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm)
        ) {
            val reducedMotion = LocalReduceMotion.current
            AnimatedContent(replyAuthor, contentKey = { it != null }, label = "ReplyTarget",
                transitionSpec = {
                    if (reducedMotion) EnterTransition.None togetherWith ExitTransition.None
                    else fadeIn(tween(AppMotion.quick)) togetherWith fadeOut(tween(AppMotion.quick))
                }
            ) { displayedAuthor ->
                Column {
                    if (displayedAuthor != null) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.compact,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .padding(start = AppSpacing.sm, end = AppSpacing.xxs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.sm))
                        Text(
                            text = stringResource(id = R.string.comment_replying_to, displayedAuthor),
                            style = AppTypography.labelMedium,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onCancelReply,
                            enabled = !isSubmitting,
                            modifier = Modifier.size(AppTouchTarget.minimum)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(id = R.string.comment_cancel_reply),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                                }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppTouchTarget.minimum),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(
                            min = AppTouchTarget.minimum,
                            max = AppTouchTarget.minimum
                        ),
                    enabled = !isSubmitting,
                    singleLine = true,
                    minLines = 1,
                    maxLines = 1,
                    textStyle = AppTypography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(
                                    min = AppTouchTarget.minimum,
                                    max = AppTouchTarget.minimum
                                )
                                .clip(AppShapes.standard)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = AppSpacing.md),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (draft.isBlank()) {
                                Text(
                                    text = stringResource(id = R.string.comment_hint),
                                    style = AppTypography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                Button(
                    onClick = onSubmit,
                    enabled = !isSubmitting && draft.isNotBlank() &&
                        (error == null || error == CommentSubmitError.EMPTY || canRetryAfterRefresh),
                    modifier = Modifier.size(AppTouchTarget.minimum),
                    shape = AppShapes.pill,
                    contentPadding = PaddingValues(AppSpacing.zero),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = stringResource(id = R.string.comment_send),
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }
            error?.let { err ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.sm)
                ) {
                    Text(
                        text = err.message(context = LocalContext.current),
                        style = AppTypography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != CommentSubmitError.EMPTY) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(id = R.string.comment_check_before_retry_hint),
                                style = AppTypography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = AppSpacing.sm)
                            )
                            TextButton(
                                onClick = onRefresh,
                                enabled = !isSubmitting,
                                contentPadding = PaddingValues(horizontal = AppSpacing.md, vertical = AppSpacing.xs)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.comment_action_refresh),
                                    style = AppTypography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentPager(
    page: Int,
    totalPages: Int,
    onFirst: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onLast: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.sm),
        shape = AppShapes.standard,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = AppElevation.raised
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
                FilledTonalIconButton(onClick = onFirst, enabled = page > 1) {
                    Icon(Icons.Filled.FirstPage, contentDescription = stringResource(R.string.comment_first_page))
                }
                FilledTonalIconButton(onClick = onPrevious, enabled = page > 1) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.comment_previous_page)
                    )
                }
            }
            Surface(
                shape = AppShapes.pill,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Text(
                    text = stringResource(id = R.string.page_indicator, page, totalPages),
                    style = AppTypography.labelLarge,
                    modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
                FilledTonalIconButton(onClick = onNext, enabled = page < totalPages) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.comment_next_page)
                    )
                }
                FilledTonalIconButton(onClick = onLast, enabled = page < totalPages) {
                    Icon(Icons.Filled.LastPage, contentDescription = stringResource(R.string.comment_last_page))
                }
            }
        }
    }
}

@Composable
private fun CommentCard(
    comment: Comment,
    pageUrl: String,
    onLinkClick: (String) -> Unit,
    onReply: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val linkedText = rememberCommunityLinkedText(
        comment.contentText, comment.contentHtml, pageUrl, onLinkClick
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.xs),
        shape = AppShapes.standard,
        color = appStateColors().containerRaised,
        shadowElevation = AppElevation.raised
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                CommentAvatar(comment)
                Spacer(modifier = Modifier.width(AppSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = comment.authorName
                            ?.trim()
                            ?.takeIf { it.isNotBlank() }
                            ?: stringResource(id = R.string.anonymous_user),
                        style = AppTypography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = comment.createdAt
                            ?.trim()
                            ?.takeIf { it.isNotBlank() }
                            ?: stringResource(id = R.string.comment_time_unknown),
                        style = AppTypography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = AppSpacing.xxs),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                comment.floor
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?.let { floor ->
                        Surface(
                            shape = AppShapes.compact,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Text(
                                text = floor,
                                style = AppTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs)
                            )
                        }
                    }
            }

            comment.quotedContentText
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { quotedText ->
                    val linkedQuote = rememberCommunityLinkedText(quotedText, onLinkClick = onLinkClick)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = AppSpacing.lg),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = AppShapes.standard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .heightIn(min = 54.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .clip(AppShapes.compact)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f))
                            )
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.md,
                                    vertical = AppSpacing.sm
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatQuote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                SelectableProse {
                                    Text(
                                        text = linkedQuote,
                                        style = AppTypography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = AppSpacing.xxs)
                                    )
                                }
                            }
                        }
                    }
                }

            // Only the body is selectable; the card has no row gesture and the reply button stays outside.
            SelectableProse(modifier = Modifier.padding(top = AppSpacing.lg)) {
                Text(
                    text = linkedText,
                    style = AppTypography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (onReply != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = AppSpacing.md),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                TextButton(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = AppSpacing.xs)
                        .heightIn(min = AppTouchTarget.minimum),
                    onClick = onReply
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Reply,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(AppSpacing.xs))
                    Text(
                        text = stringResource(id = R.string.comment_reply),
                        style = AppTypography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentAvatar(comment: Comment) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(AppLayout.hairline, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        val avatarUrl = comment.authorAvatarUrl
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let(EsjzoneUrls::resolve)
            ?.takeUnless { it.startsWith("data:", ignoreCase = true) }
        if (avatarUrl.isNullOrBlank()) {
            Text(
                text = comment.authorName
                    ?.trim()
                    ?.firstOrNull()
                    ?.uppercaseChar()
                    ?.toString()
                    ?: "?",
                style = AppTypography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            AppAvatarImage(
                model = avatarUrl,
                contentDescription = comment.authorName,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal class CommentPageModel(
    private val authorization: Authorization,
    internal val pageUrl: String
) : AppStateViewModel<CommunityState<List<Comment>>>(CommunityState.Loading) {
    private var loadJob: Job? = null
    private var loadStarted = false
    @Volatile private var loadGeneration = 0L
    @Volatile private var forumPreparation: ForumCommentPreparation? = null
    private data class ExperienceBaseline(val experience: Int, val fetchedAtNanos: Long)
    @Volatile private var experiencePrefetch: Deferred<ExperienceBaseline?>? = null

    val isSubmitting = mutableStateOf(false)
    val submitError = mutableStateOf<CommentSubmitError?>(null)
    val canRetryAfterRefresh = mutableStateOf(false)
    val lastCreatedCommentId = mutableStateOf<String?>(null)
    // Keep composer state in the screen model so it survives lazy item
    // disposal while the user scrolls through a novel or forum post.
    val draft = mutableStateOf("")
    val replyToken = mutableStateOf<String?>(null)
    val replyAuthor = mutableStateOf<String?>(null)

    fun prepareOnOpen() {
        val current = mutableState.value
        val wasRemoved = current is CommunityState.Removed ||
            (current is CommunityState.Result && current.removedRemotely)
        if (!loadStarted && (current is CommunityState.Loading || (wasRemoved && !RemovedNovels.isRemoved(pageUrl)))) {
            load()
        }
    }

    fun markNovelRemoved() {
        loadGeneration++
        loadJob?.cancel()
        loadStarted = false
        val existing = mutableState.value as? CommunityState.Result
        mutableState.value = existing?.copy(
            isSyncing = false,
            isSyncSuccess = false,
            syncFailure = null,
            removedRemotely = true
        ) ?: CommunityState.Removed
    }

    fun load(forceRefresh: Boolean = false, allowRetryAfterRefresh: Boolean = false) {
        if (!forceRefresh && loadStarted) return
        val timing = CommentRequestTiming("load")
        if (experiencePrefetch == null && (forceRefresh || !RemovedNovels.isRemoved(pageUrl))) {
            experiencePrefetch = viewModelScope.async(Dispatchers.IO) {
                timing.stage("experience_prefetch") {
                    fetchFreshProfile()?.exp?.let { ExperienceBaseline(it, System.nanoTime()) }
                }
            }
        }
        loadStarted = true
        val generation = ++loadGeneration
        val loadAttemptId = submitAttemptId
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            val currentResult = mutableState.value as? CommunityState.Result
            val cachedComments = if (!forceRefresh && currentResult == null) {
                runCatching {
                    timing.stage("initial_comments_read") {
                        PresentationAccess.client.getCachedCommentPageSnapshot(authorization, pageUrl)?.comments
                    }
                }.getOrNull()
            } else null

            if (!forceRefresh && RemovedNovels.isRemoved(pageUrl)) {
                val existing = currentResult ?: cachedComments?.takeIf { it.isNotEmpty() }?.let {
                    CommunityState.Result(data = it, isSyncSuccess = false, isSyncing = false)
                }
                mutableState.value = existing?.copy(
                    isSyncing = false,
                    isSyncSuccess = false,
                    syncFailure = null,
                    removedRemotely = true
                ) ?: CommunityState.Removed
                timing.finish("removed")
                return@launch
            }

            if (cachedComments != null && cachedComments.isNotEmpty()) {
                mutableState.value = CommunityState.Result(
                    data = cachedComments,
                    isSyncSuccess = false,
                    isSyncing = true
                )
            } else if (currentResult != null) {
                mutableState.value = currentResult.copy(isSyncing = true, isSyncSuccess = false, syncFailure = null)
            } else {
                mutableState.value = CommunityState.Loading
            }

            try {
                val snapshot = timing.suspendingStage("comments_refresh_parse") {
                    cancellablePageRequest {
                        PresentationAccess.client.getCommentPageSnapshot(
                            authorization,
                            pageUrl,
                            forceRefresh = true
                        )
                    }
                }
                val comments = snapshot.comments
                ensureActive()
                var recovered = false
                timing.suspendingStage("comments_publish") {
                    withContext(Dispatchers.Main) {
                        if (generation != loadGeneration) return@withContext
                        if (loadAttemptId == submitAttemptId && !isSubmitting.value) {
                            forumPreparation = snapshot.forumPreparation
                        }
                        val pending = pendingSubmission?.takeIf { it.attemptId == submitAttemptId }
                        val found = pending?.takeIf { !isSubmitting.value }
                            ?.let { findCreatedComment(comments, it.previousIds, it.content) }
                        if (found != null) {
                            completeSubmission(found)
                            timing.point("new_comment_verified_after_refresh")
                            recovered = true
                        } else if (allowRetryAfterRefresh && pending != null && !isSubmitting.value) {
                            // The user checked the current server list. Keep the warning,
                            // but allow an intentional retry without editing the draft.
                            canRetryAfterRefresh.value = true
                        }
                        mutableState.value = if (comments.isEmpty()) {
                            CommunityState.Empty(isSyncSuccess = true)
                        } else {
                            CommunityState.Result(
                                data = comments,
                                isSyncSuccess = true,
                                isSyncing = false
                            )
                        }
                    }
                }
                timing.finish("loaded")
                if (recovered) viewModelScope.launch(Dispatchers.IO) { refreshProfileSnapshot(timing) }
            } catch (error: CancellationException) {
                timing.finish("cancelled")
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
                timing.finish(if (error.isNovelRemoved()) "removed" else "failed")
                if (generation != loadGeneration) return@launch
                val existing = mutableState.value as? CommunityState.Result
                if (error.isNovelRemoved()) {
                    AppLogger.i("CommentPageModel", "Comments unavailable; novel removed on site")
                    mutableState.value = existing?.copy(
                        isSyncing = false,
                        isSyncSuccess = false,
                        syncFailure = null,
                        removedRemotely = true
                    ) ?: CommunityState.Removed
                } else {
                    AppLogger.e("CommentPageModel", "Failed to load comments", error)
                    if (existing != null) {
                        mutableState.value = existing.copy(
                            isSyncing = false,
                            isSyncSuccess = false,
                            syncFailure = error.loadFailureKind()
                        )
                    } else {
                        mutableState.value = CommunityState.Error(error.loadFailureKind())
                    }
                }
            } finally {
                if (generation == loadGeneration) loadStarted = false
            }
        }
    }

    private var lastSubmittedContent: String? = null
    private var lastSubmitAttemptTime: Long = 0L
    @Volatile private var submitAttemptId = 0L
    @Volatile private var completedSubmitAttemptId = 0L
    private data class PendingSubmission(
        val content: String,
        val previousIds: Set<String>,
        val comments: List<Comment>,
        val replyToken: String?,
        val attemptId: Long,
        val requestSentAt: String
    )
    @Volatile private var pendingSubmission: PendingSubmission? = null

    fun clearSubmitError() {
        submitError.value = null
        pendingSubmission = null
        canRetryAfterRefresh.value = false
    }

    fun submit(content: String, replyToken: String?) {
        val submitted = content.trim()
        if (submitted.isBlank()) {
            submitError.value = CommentSubmitError.EMPTY
            return
        }
        if (isSubmitting.value) return

        // Deduplication protection: If the exact same content is resubmitted within 10s after an error,
        // prevent redundant network calls to avoid accidental duplicate comments.
        if (submitted == lastSubmittedContent &&
            System.currentTimeMillis() - lastSubmitAttemptTime < 10_000L &&
            submitError.value != null && submitError.value != CommentSubmitError.EMPTY &&
            !canRetryAfterRefresh.value
        ) {
            return
        }

        lastSubmittedContent = submitted
        lastSubmitAttemptTime = System.currentTimeMillis()
        val attemptId = ++submitAttemptId

        val timing = CommentRequestTiming("submit")
        isSubmitting.value = true
        submitError.value = null
        pendingSubmission = null
        canRetryAfterRefresh.value = false
        // A load started before this attempt must not overwrite either success path.
        ++loadGeneration
        loadJob?.cancel()
        loadStarted = false
        viewModelScope.launch {
            var experienceJob: Job? = null
            var baselineExperience: Int? = null
            var outcome = "failed"
            try {
                timing.point("before_send_experience_started")
                baselineExperience = withContext(Dispatchers.IO) {
                    timing.suspendingStage("experience_baseline") { freshExperienceBaseline(timing) }
                }
                timing.point("before_send_experience_ready", if (baselineExperience != null) "available" else "unavailable")
                val preparedForAttempt = forumPreparation
                forumPreparation = null
                val submission = withContext(Dispatchers.IO) {
                    PresentationAccess.client.submitForumComment(
                        authorization = authorization,
                        pageUrl = pageUrl,
                        content = submitted,
                        replyToken = replyToken,
                        preparedForum = preparedForAttempt,
                        timing = timing,
                        onPostStarted = { comments, requestSentAt ->
                            val previousIds = comments.mapTo(mutableSetOf()) { it.id }
                            pendingSubmission = PendingSubmission(
                                submitted, previousIds, comments, replyToken, attemptId, requestSentAt
                            )
                            experienceJob = viewModelScope.launch(Dispatchers.IO) {
                                timing.suspendingStage("experience_confirmation_including_delays") {
                                    checkExperienceIncrease(baselineExperience, attemptId, timing, checkCount = 3)
                                }
                            }
                        }
                    )
                }
                ensureActive()
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                experienceJob?.cancel()
                ++loadGeneration
                loadJob?.cancel()
                loadStarted = false
                timing.stage("ui_state_update") {
                    mutableState.value = CommunityState.Result(submission.comments, isSyncSuccess = true)
                    completeSubmission(submission.createdComment)
                }
                timing.point("new_comment_added_to_list")
                outcome = "accepted"
                viewModelScope.launch(Dispatchers.IO) {
                    timing.suspendingStage("profile_refresh_after_success") { refreshProfileSnapshot(timing) }
                }
            } catch (error: CancellationException) {
                outcome = "cancelled"
                experienceJob?.cancel()
                throw error
            } catch (error: CommentSubmissionTimeoutException) {
                outcome = "uncertain_timeout"
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                AppLogger.w("CommentPageModel", "Comment response unavailable; waiting for confirmation")
                val pending = pendingSubmission ?: return@launch
                // Keep the sending state while both independent checks are still running.
                val commentRecovery = viewModelScope.launch(Dispatchers.IO) {
                    timing.suspendingStage("comment_recovery_including_delay") {
                        silentVerifySubmission(submitted, pending.previousIds, attemptId, timing)
                    }
                }
                experienceJob?.join()
                if (isCurrentUnconfirmedAttempt(attemptId)) {
                    // The concurrent checks may all have preceded the server write.
                    withContext(Dispatchers.IO) {
                        checkExperienceIncrease(baselineExperience, attemptId, timing, checkCount = 1)
                    }
                }
                commentRecovery.join()
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                mutableState.value = CommunityState.Result(error.comments, isSyncSuccess = false)
                submitError.value = CommentSubmitError.TIMEOUT
            } catch (error: CommentSubmissionNotVerifiedException) {
                outcome = "uncertain_not_verified"
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                experienceJob?.join()
                if (isCurrentUnconfirmedAttempt(attemptId)) {
                    withContext(Dispatchers.IO) {
                        checkExperienceIncrease(baselineExperience, attemptId, timing, checkCount = 1)
                    }
                }
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                mutableState.value = CommunityState.Result(error.comments, isSyncSuccess = false)
                submitError.value = CommentSubmitError.NOT_VERIFIED
            } catch (error: ForumReplyBusinessException) {
                outcome = "business_rejected"
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                pendingSubmission = null
                experienceJob?.cancel()
                submitError.value = CommentSubmitError.Server(error.serverMessage)
            } catch (error: Exception) {
                if (!isCurrentUnconfirmedAttempt(attemptId)) return@launch
                pendingSubmission = null
                experienceJob?.cancel()
                submitError.value = CommentSubmitError.FAILED
                AppLogger.e("CommentPageModel", "Failed to submit comment", error)
            } finally {
                if (attemptId == submitAttemptId) isSubmitting.value = false
                if (completedSubmitAttemptId == attemptId && outcome != "accepted") outcome = "confirmed"
                timing.finish(outcome)
            }
        }
    }

    private fun isCurrentUnconfirmedAttempt(attemptId: Long): Boolean =
        attemptId == submitAttemptId && completedSubmitAttemptId != attemptId

    private suspend fun silentVerifySubmission(
        submittedContent: String,
        previousIds: Set<String>,
        attemptId: Long,
        timing: CommentRequestTiming
    ) {
        try {
            timing.suspendingStage("comment_recovery_delay") { delay(3000L) }
            if (pendingSubmission?.attemptId != attemptId) return
            val comments = timing.stage("comment_recovery_fetch") {
                PresentationAccess.client.getPageComments(
                    authorization,
                    pageUrl,
                    forceRefresh = true
                )
            }
            val found = findCreatedComment(comments, previousIds, submittedContent)
            if (found != null) {
                val recovered = withContext(Dispatchers.Main) {
                    if (pendingSubmission?.attemptId != attemptId || !isCurrentUnconfirmedAttempt(attemptId)) {
                        return@withContext false
                    }
                    ++loadGeneration
                    loadJob?.cancel()
                    loadStarted = false
                    mutableState.value = if (comments.isEmpty()) {
                        CommunityState.Empty(isSyncSuccess = true)
                    } else {
                        CommunityState.Result(comments, isSyncSuccess = true)
                    }
                    completeSubmission(found)
                    timing.point("new_comment_added_to_list_after_recovery")
                    true
                }
                if (recovered) refreshProfileSnapshot(timing)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLogger.d("CommentPageModel", "Silent recovery check completed without finding comment")
        }
    }

    private fun completeSubmission(comment: Comment) {
        completedSubmitAttemptId = submitAttemptId
        isSubmitting.value = false
        lastCreatedCommentId.value = comment.id
        draft.value = ""
        lastSubmittedContent = null
        pendingSubmission = null
        canRetryAfterRefresh.value = false
        replyToken.value = null
        replyAuthor.value = null
        submitError.value = null
    }

    private fun fetchFreshProfile(coalesceRequests: Boolean = true): UserProfile? = try {
        PresentationAccess.client.getUserProfile(
            authorization, forceRefresh = true, coalesceRequests = coalesceRequests
        )
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        AppLogger.w("CommentPageModel", "Fresh profile unavailable during comment submission (${error::class.java.simpleName})")
        null
    }

    private suspend fun freshExperienceBaseline(timing: CommentRequestTiming): Int? {
        val prefetched = timing.suspendingStage("experience_prefetch_wait") { experiencePrefetch?.await() }
        experiencePrefetch = null
        if (prefetched != null &&
            System.nanoTime() - prefetched.fetchedAtNanos in 0..TimeUnit.SECONDS.toNanos(10)
        ) return timing.stage("experience_prefetch_reuse") { prefetched.experience }
        return timing.stage("experience_fresh_fetch") { fetchFreshProfile()?.exp }
    }

    private suspend fun checkExperienceIncrease(
        baseline: Int?,
        attemptId: Long,
        timing: CommentRequestTiming,
        checkCount: Int
    ) {
        if (baseline == null) return
        var profile: UserProfile? = null
        for (check in 0 until checkCount) {
            if (pendingSubmission?.attemptId != attemptId || !isCurrentUnconfirmedAttempt(attemptId)) return
            if (check > 0) {
                timing.suspendingStage("experience_confirmation_delay") { delay(6000L) }
                if (pendingSubmission?.attemptId != attemptId || !isCurrentUnconfirmedAttempt(attemptId)) return
            }
            timing.point("after_send_experience_started")
            profile = timing.stage("experience_confirmation_fetch") {
                // Do not reuse a profile request which started before the comment POST.
                fetchFreshProfile(coalesceRequests = false)
            }
            currentCoroutineContext().ensureActive()
            timing.point("after_send_experience_ready", if (profile?.exp != null) "available" else "unavailable")
            if (experienceSupportsSubmission(baseline, profile?.exp)) break
        }
        if (!experienceSupportsSubmission(baseline, profile?.exp)) return
        val updatedProfile = profile ?: return
        val confirmed = withContext(Dispatchers.Main) {
            val pending = pendingSubmission?.takeIf { it.attemptId == attemptId }
                ?: return@withContext false
            if (!isCurrentUnconfirmedAttempt(attemptId)) return@withContext false
            val comments = (mutableState.value as? CommunityState.Result)?.data ?: pending.comments
            val found = findCreatedComment(comments, pending.previousIds, pending.content)
            val submission = if (found != null) CommentSubmission(comments, found) else localCommentSubmission(
                parentId = commentParentId(pageUrl),
                content = pending.content,
                replyToken = pending.replyToken,
                previousComments = comments,
                authorName = updatedProfile.name,
                authorAvatarUrl = updatedProfile.avatarUrl,
                requestSentAt = pending.requestSentAt
            )
            // A refresh started before confirmation must not replace this result with old HTML.
            ++loadGeneration
            loadJob?.cancel()
            loadStarted = false
            forumPreparation = null
            timing.point("comment_experience_confirmed")
            timing.stage("ui_state_update") {
                mutableState.value = CommunityState.Result(submission.comments, isSyncSuccess = true)
                completeSubmission(submission.createdComment)
            }
            timing.point("new_comment_added_to_list_after_experience")
            true
        }
        if (!confirmed) return
        val domain = authorization.domain.ifBlank { PresentationAccess.settings.domain.value }
        try {
            timing.stage("cache_invalidate") {
                PresentationAccess.client.invalidatePage(authorization, EsjzoneUrls.resolve(pageUrl).substringBefore('#'))
            }
            cacheUserProfile(authorization, domain, updatedProfile)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLogger.w("CommentPageModel", "Failed to update cache after experience-confirmed comment")
        }
    }

    /** A successful post changes the server-side experience and can change the user's level. */
    private suspend fun refreshProfileSnapshot(timing: CommentRequestTiming? = null) {
        var profileFetched = false
        timing?.point("after_send_experience_started")
        try {
            val profile = PresentationAccess.client.getUserProfile(authorization, forceRefresh = true)
            profileFetched = true
            timing?.point("after_send_experience_ready", if (profile.exp != null) "available" else "unavailable")
            val domain = authorization.domain.ifBlank { PresentationAccess.settings.domain.value }
            cacheUserProfile(authorization, domain, profile)
        } catch (error: CancellationException) {
            if (!profileFetched) timing?.point("after_send_experience_ready", "cancelled")
            throw error
        } catch (error: Exception) {
            if (!profileFetched) timing?.point("after_send_experience_ready", "failed")
            // The comment was already verified. Keep that success state even if the
            // non-critical profile refresh is temporarily unavailable.
            AppLogger.w("CommentPageModel", "Failed to refresh profile after comment submission", error)
        }
    }
}

internal sealed class CommentSubmitError {
    data object EMPTY : CommentSubmitError()
    data object FAILED : CommentSubmitError()
    data object NOT_VERIFIED : CommentSubmitError()
    data object TIMEOUT : CommentSubmitError()
    data class Server(val serverMessage: String) : CommentSubmitError()

    fun message(context: android.content.Context): String = when (this) {
        EMPTY -> context.getString(R.string.comment_empty_error)
        FAILED -> context.getString(R.string.comment_submit_failed)
        NOT_VERIFIED -> context.getString(R.string.comment_submit_unverified)
        TIMEOUT -> context.getString(R.string.comment_submit_timeout)
        is Server -> serverMessage.ifBlank { context.getString(R.string.comment_submit_failed) }
    }
}

internal fun experienceSupportsSubmission(baseline: Int?, current: Int?): Boolean =
    baseline != null && current != null && current > baseline

private fun <T> List<T>.toCommunityState(isSyncSuccess: Boolean = false): CommunityState<List<T>> =
    if (isEmpty()) CommunityState.Empty(isSyncSuccess = isSyncSuccess) else CommunityState.Result(this, isSyncSuccess = isSyncSuccess)

/** Re-entry keeps the selected page; only a newly delivered reply selects its page. */
internal fun restoredCommentPageIndex(
    selectedPage: Int,
    pageCount: Int,
    createdIndex: Int,
    newlyCreated: Boolean
): Int = if (newlyCreated && createdIndex >= 0) {
    createdIndex / COMMENT_PAGE_SIZE
} else {
    selectedPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
}

/** A delivered reply counts as located only once it is present in the loaded list. */
internal fun createdCommentHandled(createdCommentId: String?, createdIndex: Int): Boolean =
    createdCommentId == null || createdIndex >= 0
