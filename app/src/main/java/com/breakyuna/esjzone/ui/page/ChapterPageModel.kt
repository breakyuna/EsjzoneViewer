package com.breakyuna.esjzone.ui.page

import androidx.lifecycle.viewModelScope
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.database.NovelTitleRepository
import com.breakyuna.esjzone.novellibrary.novel.validNovelTitle

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.RemovedNovels
import com.breakyuna.esjzone.network.cancellablePageRequest
import com.breakyuna.esjzone.network.isNovelRemoved
import com.breakyuna.esjzone.network.loadFailureKind
import com.breakyuna.esjzone.network.features.CloudViewReports
import com.breakyuna.esjzone.network.features.getChapterDetail
import com.breakyuna.esjzone.network.features.unlockPasswordProtectedChapter
import com.breakyuna.esjzone.network.features.ChapterPasswordRejectedException
import com.breakyuna.esjzone.network.features.ChapterPasswordRequiredException
import com.breakyuna.esjzone.network.features.getCachedNovelDetail
import com.breakyuna.esjzone.network.features.getNovelDetail
import com.breakyuna.esjzone.network.external.CloudflareChallengeRequiredException
import com.breakyuna.esjzone.network.external.CloudflareWebViewUnavailableException
import com.breakyuna.esjzone.network.external.ExternalChapterParseException
import com.breakyuna.esjzone.network.external.WenkuCookieStoreUnavailableException
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.DetailedChapter
import com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel
import com.breakyuna.esjzone.offline.NovelDownloadStore
import com.breakyuna.esjzone.ui.reader.toReaderDocument
import com.breakyuna.esjzone.util.AppLogger

class ChapterPageModel(
    private val authorization: Authorization,
    private val requestedChapter: MutableState<Chapter>,
    private val novelId: String,
    chapterOrder: List<Chapter>,
    private val novelName: String = "",
    private val novelUrl: String = "",
    private val novelCoverUrl: String = "",
    chapterOrderComplete: Boolean = true
) : AppStateViewModel<ChapterPageModel.State>(State.Loading) {

    val novelNameState = mutableStateOf(validNovelTitle(novelName, novelId, novelUrl))

    private val downloadNovelUrl = novelUrl.takeIf(String::isNotBlank)
        ?: novelId.takeIf(String::isNotBlank)?.let { "/detail/$it.html" }

    // Navigation can retain this model while another page covers the reader.
    private val storageReaderLease = PresentationAccess.storage.also { it.retainReader() }

    override fun onCleared() {
        storageReaderLease.releaseReader()
        // The process-wide wenku transport may be used by another reader/download.
        // Its own idle timer releases the WebView after the last request.
        super.onCleared()
    }

    private companion object {
        /** Keep a small bidirectional reading window instead of the whole book in RAM. */
        const val MAX_LOADED_CHAPTERS = 9
        /** A consumed chapter must finish saving even after the reader entry is popped. */
        val persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val persistenceSemaphore = Semaphore(2)
    }

    sealed class State {
        data object Loading : State()
        data object SecurityCheck : State()
        data object Empty : State()
        data object NovelRemoved : State()
        data object UnsupportedExternalLink : State()
        data object VerificationRequired : State()
        data object WebViewUnavailable : State()
        data object ExternalParseError : State()
        data object ExternalStorageUnavailable : State()
        data class Error(val failure: LoadFailureKind) : State()
        data class Result(
            val chapters: List<ReaderChapter>,
            val previous: Chapter?,
            val next: Chapter?,
            val isLoadingNext: Boolean,
            val isLoadingPrevious: Boolean = false,
            val chapterOrder: List<Chapter> = emptyList(),
            val passwordStates: Map<String, ReaderChapterPasswordState> = emptyMap(),
            val isOffline: Boolean = false,
            val verificationChapter: Chapter? = null,
            val verificationWebViewUnavailable: Boolean = false,
            val verificationStorageUnavailable: Boolean = false,
            val verificationOffset: Int = 0,
            val nextFailed: Boolean = false,
            val previousFailed: Boolean = false,
            val nextRemoved: Boolean = false,
            val previousRemoved: Boolean = false
        ) : State()
    }

    private val lock = Any()
    private val loadedChapters = mutableListOf<ReaderChapter>()
    private val prefetchedDetails = mutableMapOf<String, DetailedChapter>()
    private val freshNetworkFetches = mutableMapOf<String, Int>()
    val networkFetchGeneration = mutableStateOf(0)
    private val offlineChapterKeys = mutableSetOf<String>()
    private val prefetchJobs = mutableMapOf<String, Job>()
    private val passwordJobs = mutableMapOf<String, Job>()
    private val passwordStates = mutableMapOf<String, ReaderChapterPasswordState>()
    private var catalog: ReaderChapterCatalog = ReaderChapterCatalog(emptyList())
        set(value) {
            field = value
            catalogState.value = value
        }
    private val orderedChapters: List<Chapter> get() = catalog.chapters
    internal val catalogState = mutableStateOf(catalog)
    // Normalize long TOCs off the UI thread, in parallel with history lookup and the first chapter read.
    private val prepareCatalog = if (chapterOrder.isEmpty()) null else viewModelScope.async(
        Dispatchers.Default
    ) {
        val started = System.nanoTime()
        val prepared = ReaderChapterCatalog(chapterOrder, complete = chapterOrderComplete)
        currentCoroutineContext().ensureActive()
        synchronized(lock) { catalog = prepared }
        AppLogger.i("ReaderTiming", "catalogMs=${(System.nanoTime() - started) / 1_000_000} chapters=${prepared.chapters.size}")
    }
    private var sessionId = 0L
    private var initialJob: Job? = null
    private var appendJob: Job? = null
    private var prependJob: Job? = null
    private var orderJob: Job? = null
    private var orderRequestId = 0L
    private var loadingNext = false
    private var loadingPrevious = false
    private var orderLoading = false
    private var orderFailed = false
    private var pendingNextRequest = false
    private var pendingPreviousRequest = false
    private var initialLoadStarted = false
    private var titleResolutionStarted = false
    private var failedAppendChapterKey: String? = null
    private var failedPrependChapterKey: String? = null
    private val verifications = ReaderBoundaryVerifications()
    /** Latest completed reader layout anchor; null means no safe trim point. */
    private var windowAnchor: ReaderWindowAnchor? = null

    /**
     * Called from the reader after layout has settled. It is intentionally
     * just an atomic snapshot: an in-flight request reads the newest anchor
     * when it completes, rather than protecting the item visible at request
     * start.
     */
    internal fun updateWindowAnchor(anchor: ReaderWindowAnchor) {
        synchronized(lock) {
            windowAnchor = anchor
        }
    }

    fun getDetail(initialChapter: Chapter = requestedChapter.value) {
        synchronized(lock) {
            if (initialLoadStarted) return
            initialLoadStarted = true
        }
        openChapter(initialChapter)
    }

    private fun resolveNovelTitle() {
        synchronized(lock) {
            if (titleResolutionStarted) return
            titleResolutionStarted = true
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val title = NovelTitleRepository.resolve(authorization, novelId, downloadNovelUrl.orEmpty(), novelNameState.value)
                if (title.isNotBlank()) {
                    novelNameState.value = title
                    NovelTitleRepository.repair(novelId, downloadNovelUrl.orEmpty(), title)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AppLogger.w("ChapterPageModel", "Unable to resolve novel title", error)
            }
        }
    }

    fun openChapter(chapter: Chapter) {
        requestedChapter.value = chapter
        var currentSession = 0L
        var jobsToCancel = emptyList<Job>()
        synchronized(lock) {
            sessionId += 1
            currentSession = sessionId
            jobsToCancel = buildList {
                initialJob?.let(::add)
                appendJob?.let(::add)
                prependJob?.let(::add)
                orderJob?.let(::add)
                addAll(prefetchJobs.values)
                addAll(passwordJobs.values)
            }.distinct()
            initialJob = null
            appendJob = null
            prependJob = null
            orderJob = null
            orderRequestId += 1
            loadedChapters.clear()
            passwordJobs.clear()
            passwordStates.clear()
            prefetchJobs.clear()
            prefetchedDetails.clear()
            loadingNext = false
            loadingPrevious = false
            orderLoading = false
            orderFailed = false
            pendingNextRequest = false
            pendingPreviousRequest = false
            offlineChapterKeys.clear()
            failedAppendChapterKey = null
            failedPrependChapterKey = null
            verifications.clear()
            windowAnchor = null
        }
        // Cancel outside the model lock: cancellation handlers may publish or
        // remove their own entries while unwinding.
        jobsToCancel.forEach(Job::cancel)

        if (chapter.isExternal) {
            mutableState.value = State.UnsupportedExternalLink
            return
        }

        mutableState.value = State.Loading

        initialJob = viewModelScope.launch(Dispatchers.IO) {
            val entry = try {
                loadReaderChapter(chapter, securitySession = currentSession)
            } catch (error: CancellationException) {
                throw error
            } catch (error: CloudflareChallengeRequiredException) {
                if (isCurrentSession(currentSession)) mutableState.value = State.VerificationRequired
                return@launch
            } catch (error: CloudflareWebViewUnavailableException) {
                if (isCurrentSession(currentSession)) mutableState.value = State.WebViewUnavailable
                return@launch
            } catch (error: ExternalChapterParseException) {
                if (isCurrentSession(currentSession)) mutableState.value = State.ExternalParseError
                return@launch
            } catch (error: WenkuCookieStoreUnavailableException) {
                if (isCurrentSession(currentSession)) mutableState.value = State.ExternalStorageUnavailable
                return@launch
            } catch (error: Exception) {
                if (error.isNovelRemoved()) {
                    if (isCurrentSession(currentSession)) {
                        mutableState.value = State.NovelRemoved
                    }
                    AppLogger.i("ChapterPageModel", "Chapter unavailable; novel removed on site: ${chapter.name}")
                    return@launch
                }
                if (isCurrentSession(currentSession)) {
                    mutableState.value = State.Error(error.loadFailureKind())
                }
                AppLogger.e(
                    "ChapterPageModel",
                    "Failed to load initial chapter ${chapter.name}",
                    error
                )
                return@launch
            }
            if (!isCurrentSession(currentSession)) return@launch
            if (entry == null) {
                mutableState.value = State.Error(LoadFailureKind.CLIENT)
                return@launch
            }
            if (!entry.requiresPassword && entry.document.blocks.isEmpty()) {
                mutableState.value = State.Empty
                return@launch
            }

            synchronized(lock) {
                if (isCurrentSessionLocked(currentSession)) loadedChapters += entry
            }
            publish(currentSession)

            // Metadata repair can scan download manifests; start only after the
            // requested body has been published, so it cannot win the storage lock.
            resolveNovelTitle()

            if (!synchronized(lock) { hasCanonicalOrderLocked() }) {
                val targetNovelUrl = novelUrl.takeIf { it.isNotBlank() }
                    ?: novelId.takeIf { it.isNotBlank() }
                        ?.let { "${EsjzoneUrls.Base}/detail/$it.html" }
                val manifest = targetNovelUrl?.let { url ->
                    runCatching { PresentationAccess.downloads.manifest(url) }.getOrNull()
                }
                if (manifest != null) {
                    val localCatalog = ReaderChapterCatalog(
                        manifest.chapters.filterNot { it.localOnly }.sortedBy { it.index }
                            .map { Chapter(it.name, it.url, false) },
                        complete = manifest.catalogComplete || manifest.complete
                    )
                    synchronized(lock) {
                        if (isCurrentSessionLocked(currentSession) &&
                            (localCatalog.isCompleteFor(chapter) || orderedChapters.isEmpty())) {
                            catalog = localCatalog
                        }
                    }
                }
            }
            if (!isCurrentSession(currentSession)) return@launch
            publish(currentSession)

            val hasCanonicalOrder = synchronized(lock) { hasCanonicalOrderLocked() }
            if (hasCanonicalOrder) {
                prefetchNext(chapter, currentSession)
            } else {
                requestChapterOrder(currentSession, chapter)
            }
        }
    }

    /** Submit for one inline gate without replacing the rest of the reading window. */
    fun submitChapterPassword(target: Chapter, password: String) {
        if (password.isBlank() || RemovedNovels.isRemoved(target.url)) return
        val key = chapterKey(target)
        val currentSession = synchronized(lock) {
            if (loadedChapters.none { sameChapter(it.chapter, target) && it.requiresPassword } ||
                passwordStates[key]?.submitting == true) return
            passwordStates[key] = ReaderChapterPasswordState(submitting = true)
            sessionId
        }
        publish(currentSession)
        val job = viewModelScope.launch(Dispatchers.IO, start = CoroutineStart.LAZY) {
            var failureState: ReaderChapterPasswordState? = null
            try {
                val detail = cancellablePageRequest {
                    PresentationAccess.client.unlockPasswordProtectedChapter(authorization, target, password)
                }
                if (detail.content.isEmpty()) throw java.io.IOException("Unlocked chapter content is empty")
                val document = detail.toReaderDocument(target)
                val replaced = synchronized(lock) {
                    if (!isCurrentSessionLocked(currentSession)) return@synchronized false
                    loadedChapters.replacePasswordChapter(target, detail, document)
                }
                if (replaced) {
                    recordNetworkFetch(target, detail)
                    queueChapterPersistence(target, detail)
                    publish(currentSession)
                    prefetchNext(target, currentSession)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                failureState = if (error is ChapterPasswordRejectedException) {
                    ReaderChapterPasswordState(message = error.message)
                } else ReaderChapterPasswordState(failure = error.loadFailureKind())
                if (error !is ChapterPasswordRejectedException) {
                    AppLogger.e("ChapterPageModel", "Failed to unlock password-protected chapter", error)
                }
            } finally {
                synchronized(lock) {
                    if (isCurrentSessionLocked(currentSession)) {
                        passwordJobs.remove(key)
                        passwordStates.finishPasswordSubmission(key,
                            loadedChapters.any { sameChapter(it.chapter, target) && it.requiresPassword },
                            failureState)
                        publish(currentSession)
                    }
                }
            }
        }
        synchronized(lock) {
            if (isCurrentSessionLocked(currentSession)) passwordJobs[key] = job else job.cancel()
        }
        job.start()
    }

    /** Loads the next canonical TOC chapter when the reader reaches the end buffer. */
    fun retryBoundary(forward: Boolean) {
        synchronized(lock) {
            orderFailed = false
            if (forward) failedAppendChapterKey = null else failedPrependChapterKey = null
        }
        if (forward) loadNextChapter() else loadPreviousChapter()
    }

    fun loadNextChapter() {
        val orderSession = synchronized(lock) {
            if (hasCanonicalOrderLocked()) null else {
                pendingNextRequest = true
                sessionId
            }
        }
        if (orderSession != null) {
            requestChapterOrder(orderSession)
            return
        }

        var currentSession: Long? = null
        var nextChapter: Chapter? = null
        synchronized(lock) {
            if (loadingNext || loadedChapters.isEmpty()) return
            val last = loadedChapters.last()
            val candidate = adjacentChapter(last.chapter, 1) ?: return
            if (verifications.blocks(1, candidate)) return
            if (chapterKey(candidate) == failedAppendChapterKey) return
            if (loadedChapters.any { sameChapter(it.chapter, candidate) }) return
            nextChapter = candidate
            loadingNext = true
            currentSession = sessionId
        }
        val chapterToLoad = nextChapter ?: return
        val session = currentSession ?: return
        publish(session)

        appendJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val entry = loadReaderChapter(chapterToLoad)
                if (entry != null && isCurrentSession(session)) {
                    synchronized(lock) {
                        if (isCurrentSessionLocked(session) &&
                            loadedChapters.none { sameChapter(it.chapter, chapterToLoad) }
                        ) {
                            loadedChapters += entry
                            failedAppendChapterKey = null
                            verifications.resolve(chapterToLoad)
                            trimLoadedChaptersFromStart()
                        }
                    }
                    publish(session)
                    prefetchNext(chapterToLoad, session)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: CloudflareChallengeRequiredException) {
                rememberVerification(session, chapterToLoad, 1)
            } catch (e: CloudflareWebViewUnavailableException) {
                rememberVerification(session, chapterToLoad, 1, unavailable = true)
            } catch (e: WenkuCookieStoreUnavailableException) {
                rememberVerification(session, chapterToLoad, 1, storageUnavailable = true)
            } catch (e: Exception) {
                synchronized(lock) {
                    if (isCurrentSessionLocked(session)) {
                        failedAppendChapterKey = chapterKey(chapterToLoad)
                    }
                }
                AppLogger.e(
                    "ChapterPageModel",
                    "Failed to append chapter ${chapterToLoad.name}",
                    e
                )
            } finally {
                synchronized(lock) {
                    if (isCurrentSessionLocked(session)) {
                        loadingNext = false
                    }
                }
                publish(session)
            }
        }
    }

    /** Loads the previous canonical TOC chapter when the reader reaches the top buffer. */
    fun loadPreviousChapter() {
        val orderSession = synchronized(lock) {
            if (hasCanonicalOrderLocked()) null else {
                pendingPreviousRequest = true
                sessionId
            }
        }
        if (orderSession != null) {
            requestChapterOrder(orderSession)
            return
        }

        var currentSession: Long? = null
        var previousChapter: Chapter? = null
        synchronized(lock) {
            if (loadingPrevious || loadedChapters.isEmpty()) return
            val first = loadedChapters.first()
            val candidate = adjacentChapter(first.chapter, -1) ?: return
            if (verifications.blocks(-1, candidate)) return
            if (chapterKey(candidate) == failedPrependChapterKey) return
            if (loadedChapters.any { sameChapter(it.chapter, candidate) }) return
            previousChapter = candidate
            loadingPrevious = true
            currentSession = sessionId
        }
        val chapterToLoad = previousChapter ?: return
        val session = currentSession ?: return
        publish(session)

        prependJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val entry = loadReaderChapter(chapterToLoad)
                if (entry != null && isCurrentSession(session)) {
                    synchronized(lock) {
                        if (isCurrentSessionLocked(session) &&
                            loadedChapters.none { sameChapter(it.chapter, chapterToLoad) }
                        ) {
                            failedPrependChapterKey = null
                            verifications.resolve(chapterToLoad)
                            loadedChapters.add(0, entry)
                            trimLoadedChaptersFromEnd()
                        }
                    }
                    publish(session)
                    prefetchPrevious(chapterToLoad, session)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: CloudflareChallengeRequiredException) {
                rememberVerification(session, chapterToLoad, -1)
            } catch (e: CloudflareWebViewUnavailableException) {
                rememberVerification(session, chapterToLoad, -1, unavailable = true)
            } catch (e: WenkuCookieStoreUnavailableException) {
                rememberVerification(session, chapterToLoad, -1, storageUnavailable = true)
            } catch (e: Exception) {
                synchronized(lock) {
                    if (isCurrentSessionLocked(session)) {
                        failedPrependChapterKey = chapterKey(chapterToLoad)
                    }
                }
                AppLogger.e(
                    "ChapterPageModel",
                    "Failed to prepend chapter ${chapterToLoad.name}",
                    e
                )
            } finally {
                synchronized(lock) {
                    if (isCurrentSessionLocked(session)) {
                        loadingPrevious = false
                    }
                }
                publish(session)
            }
        }
    }

    private fun requestChapterOrder(
        currentSession: Long,
        chapter: Chapter? = null
    ) {
        var requestId = 0L
        synchronized(lock) {
            if (!isCurrentSessionLocked(currentSession) || hasCanonicalOrderLocked() || orderLoading || orderFailed) return
            orderLoading = true
            orderRequestId += 1
            requestId = orderRequestId
            orderJob = viewModelScope.launch(Dispatchers.IO) {
                try {
                    val resolved = ensureChapterOrder(currentSession)
                    if (!isCurrentSession(currentSession)) return@launch
                    if (!resolved) {
                        synchronized(lock) {
                            if (isCurrentSessionLocked(currentSession)) {
                                orderFailed = true
                                pendingNextRequest = false
                                pendingPreviousRequest = false
                            }
                        }
                        return@launch
                    }
                    publish(currentSession)
                    queueChapterCatalogPersistence()
                    if (chapter != null) {
                        prefetchNext(chapter, currentSession)
                    }
                    val pendingLoads = synchronized(lock) {
                        val requested = pendingNextRequest
                        val requestedPrevious = pendingPreviousRequest
                        pendingNextRequest = false
                        pendingPreviousRequest = false
                        requestedPrevious to requested
                    }
                    if (pendingLoads.first) loadPreviousChapter()
                    if (pendingLoads.second) loadNextChapter()
                } finally {
                    synchronized(lock) {
                        if (orderRequestId == requestId) {
                            orderLoading = false
                            orderJob = null
                            publish(currentSession)
                        }
                    }
                }
            }
            publish(currentSession)
        }
    }

    private suspend fun loadReaderChapter(chapter: Chapter, securitySession: Long? = null): ReaderChapter? {
        val started = System.nanoTime()
        val detail = try {
            loadDetail(chapter, securitySession)
        } catch (_: ChapterPasswordRequiredException) {
            prepareCatalog?.await()
            return ReaderChapter.passwordRequired(chapter)
        } ?: return null
        val loaded = System.nanoTime()
        val offline = synchronized(lock) { offlineChapterKeys.remove(chapterKey(chapter)) }
        val entry = ReaderChapter(
            chapter, detail.toReaderDocument(chapter), detail.previous, detail.next, offline,
            servedFromDownload = detail.servedFromDownload,
            servedFromNetwork = detail.servedFromNetwork
        )
        val converted = System.nanoTime()
        // Persistence and window publication both need the same normalized order.
        prepareCatalog?.await()
        AppLogger.i("ReaderTiming", "detailMs=${(loaded - started) / 1_000_000} documentMs=${(converted - loaded) / 1_000_000} " +
            "catalogWaitMs=${(System.nanoTime() - converted) / 1_000_000}")
        queueChapterPersistence(chapter, detail)
        return entry
    }

    private suspend fun loadDetail(chapter: Chapter, securitySession: Long? = null): DetailedChapter? {
        val key = chapterKey(chapter)
        synchronized(lock) { prefetchedDetails.remove(key) }?.let { return it }

        val prefetchJob = synchronized(lock) { prefetchJobs[key] }
        if (prefetchJob != null) {
            PresentationAccess.downloads.readChapter(chapter.url, downloadNovelUrl)?.let { return it }
            try {
                prefetchJob.join()
            } catch (e: CancellationException) {
                throw e
            }
        }

        // The prefetch can finish between the first cache check and job lookup.
        // Check one more time before issuing a duplicate request.
        synchronized(lock) { prefetchedDetails.remove(key) }?.let { return it }

        val detail = try {
            cancellablePageRequest {
                PresentationAccess.client.getChapterDetail(authorization, chapter,
                    onSecurityCheck = securitySession?.let { session ->
                        {
                            synchronized(lock) {
                                if (isCurrentSessionLocked(session)) mutableState.value = State.SecurityCheck
                            }
                        }
                    }, novelUrl = downloadNovelUrl)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ChapterPasswordRequiredException) {
            throw e
        } catch (e: Exception) {
            if (e.loadFailureKind() == LoadFailureKind.NETWORK) {
                val downloaded = runCatching {
                    PresentationAccess.downloads.readChapter(chapter.url, downloadNovelUrl)
                }.getOrNull()
                if (downloaded != null) {
                    synchronized(lock) { offlineChapterKeys += key }
                    AppLogger.i(
                        "ChapterPageModel",
                        "Using downloaded chapter while offline: ${chapter.name}"
                    )
                    return downloaded
                }
            }
            AppLogger.e(
                "ChapterPageModel",
                "Failed to load chapter detail for ${chapter.name}",
                e
            )
            throw e
        }
        recordNetworkFetch(chapter, detail)
        return detail
    }

    /** Remembers a chapter page that was actually requested, separately from later activation. */
    private fun recordNetworkFetch(chapter: Chapter, detail: DetailedChapter) {
        if (!detail.servedFromNetwork) return
        val key = chapterKey(chapter)
        if (key.isBlank()) return
        val generation = CloudViewReports.observeNetworkFetch(
            authorization, novelId, novelUrl, chapter.url
        ) ?: return
        synchronized(lock) { freshNetworkFetches[key] = generation }
        viewModelScope.launch(Dispatchers.Main.immediate) {
            networkFetchGeneration.value += 1
        }
    }

    fun takeFreshNetworkFetch(chapter: Chapter): Int? {
        val key = chapterKey(chapter)
        if (key.isBlank()) return null
        return synchronized(lock) { freshNetworkFetches.remove(key) }
    }

    private fun queueChapterCatalogPersistence() {
        if (!PresentationAccess.settings.readerAutoSaveFlow.value) return
        val targetNovelUrl = downloadNovelUrl ?: return
        val orderSnapshot = synchronized(lock) { orderedChapters.toList() }
        val savedName = novelNameState.value
        persistenceScope.launch {
            persistenceSemaphore.withPermit {
                runCatching {
                    PresentationAccess.downloads.saveChapterCatalog(
                        savedName, targetNovelUrl, novelCoverUrl, orderSnapshot
                    )
                }.onFailure { AppLogger.w("ChapterPageModel", "Unable to save resolved chapter catalog", it) }
            }
        }
    }

    /** Disk manifest work must not hold up publication of the reader window. */
    private fun queueChapterPersistence(chapter: Chapter, detail: DetailedChapter) {
        if (!PresentationAccess.settings.readerAutoSaveFlow.value) return
        if (detail.content.isEmpty()) return
        // A validated local read is already durable. Do not re-read/rewrite its
        // assets just because a history route has no catalog or cover metadata.
        if (detail.downloadedSourceRevision != null) {
            if (synchronized(lock) { hasCanonicalOrderLocked() }) queueChapterCatalogPersistence()
            return
        }
        val (orderSnapshot, orderCompleteSnapshot) = synchronized(lock) {
            orderedChapters.toList() to hasCanonicalOrderLocked()
        }
        val novelIdSnapshot = novelId
        val novelNameStateSnapshot = novelNameState
        val novelUrlSnapshot = novelUrl
        val novelCoverUrlSnapshot = novelCoverUrl
        val authorizationSnapshot = authorization
        persistenceScope.launch {
            persistenceSemaphore.withPermit {
                val savedName = novelNameStateSnapshot.value
                persistLoadedChapter(
                    chapter, detail, orderSnapshot, orderCompleteSnapshot, novelIdSnapshot, savedName,
                    novelUrlSnapshot, novelCoverUrlSnapshot, authorizationSnapshot
                )
                // A title lookup can finish while chapter assets are being saved.
                if (novelNameStateSnapshot.value != savedName) {
                    runCatching {
                        PresentationAccess.downloads.repairNovelName(
                            novelUrlSnapshot.ifBlank { "/detail/$novelIdSnapshot.html" }, novelNameStateSnapshot.value
                        )
                    }.onFailure { AppLogger.w("ChapterPageModel", "Unable to repair saved chapter title", it) }
                }
            }
        }
    }

    private fun prefetchNext(chapter: Chapter, currentSession: Long) {
        adjacentChapter(chapter, 1)?.let { prefetch(it, currentSession) }
    }

    private fun prefetchPrevious(chapter: Chapter, currentSession: Long) {
        adjacentChapter(chapter, -1)?.let { prefetch(it, currentSession) }
    }

    private fun prefetch(chapter: Chapter, currentSession: Long) {
        if (chapter.isExternal) return
        val key = chapterKey(chapter)
        if (key.isBlank()) return
        val job = synchronized(lock) {
            if (!isCurrentSessionLocked(currentSession) ||
                loadedChapters.any { sameChapter(it.chapter, chapter) } ||
                prefetchedDetails.containsKey(key) || prefetchJobs.containsKey(key)
            ) return
            // Register before starting, including completion cleanup for cancellation before dispatch.
            val pending = viewModelScope.launch(Dispatchers.IO, start = CoroutineStart.LAZY) {
                val detail = try {
                    if (RemovedNovels.isRemoved(chapter.url)) {
                        PresentationAccess.downloads.readChapter(chapter.url, downloadNovelUrl)
                    } else {
                        cancellablePageRequest {
                            PresentationAccess.client.getChapterDetail(authorization, chapter, novelUrl = downloadNovelUrl)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (e.isNovelRemoved()) {
                        AppLogger.i("ChapterPageModel", "Skipped prefetch for removed novel chapter ${chapter.name}")
                    } else {
                        AppLogger.w("ChapterPageModel", "Prefetch failed for chapter ${chapter.name}", e)
                    }
                    null
                }
                currentCoroutineContext().ensureActive()
                synchronized(lock) {
                    if (isCurrentSessionLocked(currentSession) && detail != null) {
                        recordNetworkFetch(chapter, detail)
                        prefetchedDetails[key] = detail
                    }
                }
            }
            prefetchJobs[key] = pending
            pending.invokeOnCompletion {
                synchronized(lock) {
                    // An old completion must never remove a replacement job for the same chapter.
                    if (prefetchJobs[key] === pending) prefetchJobs.remove(key)
                }
            }
            pending
        }
        job.start()
    }

    private suspend fun ensureChapterOrder(currentSession: Long): Boolean {
        synchronized(lock) {
            if (!isCurrentSessionLocked(currentSession)) return false
            if (hasCanonicalOrderLocked()) return true
        }

        val source = FavoriteNovel(
            name = "",
            url = EsjzoneUrls.resolve(downloadNovelUrl ?: return false)
        )
        if (RemovedNovels.isRemoved(source.url)) return false
        val fetchedCatalog = try {
            val detail = cancellablePageRequest {
                PresentationAccess.client.getNovelDetail(authorization, source, forceRefresh = true)
            }
                .also {
                    com.breakyuna.esjzone.database.ReadingStatisticsRecorder.recordTags(it)
                    val title = validNovelTitle(it.name, novelId, it.url)
                    if (title.isNotBlank()) {
                        novelNameState.value = title
                        NovelTitleRepository.repair(novelId, it.url, title)
                    }
                }
            ReaderChapterCatalog(detail.chapterList.orderedChapters, complete = detail.chapterOrderComplete)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.isNovelRemoved()) {
                AppLogger.i("ChapterPageModel", "Skipped canonical chapter order for removed novel $novelId")
            } else {
                AppLogger.w(
                    "ChapterPageModel",
                    "Failed to load canonical chapter order for novel $novelId",
                    e
                )
            }
            null
        }

        return synchronized(lock) {
            if (!isCurrentSessionLocked(currentSession) || fetchedCatalog?.isComplete != true ||
                loadedChapters.any { !fetchedCatalog.isCompleteFor(it.chapter) }) return@synchronized false
            catalog = fetchedCatalog
            true
        }
    }

    private fun hasCanonicalOrderLocked(): Boolean =
        if (loadedChapters.isEmpty()) catalog.isCompleteFor(requestedChapter.value)
        else loadedChapters.all { catalog.isCompleteFor(it.chapter) }

    private fun adjacentChapter(
        chapter: Chapter,
        offset: Int
    ): Chapter? = synchronized(lock) { catalog.adjacent(chapter, offset) }

    private fun publish(currentSession: Long? = null) {
        synchronized(lock) {
            if (currentSession != null && !isCurrentSessionLocked(currentSession)) return
            val snapshot = loadedChapters.toList()
            if (snapshot.isEmpty()) return
            val first = snapshot.firstOrNull()
            val last = snapshot.lastOrNull()
            val previous = first?.let { adjacentChapter(it.chapter, -1) }
            val next = last?.let { adjacentChapter(it.chapter, 1) }
            if (hasCanonicalOrderLocked()) verifications.retainTargets(previous, next)
            val orderRemoved = orderFailed && downloadNovelUrl?.let(RemovedNovels::isRemoved) == true
            // Publish while holding the same lock used for the snapshot. This
            // prevents a slower completion from overwriting a newer window
            // after another append/prepend has already published it.
            mutableState.value = State.Result(
                chapters = snapshot,
                previous = previous,
                next = next,
                isLoadingNext = loadingNext || (orderLoading && pendingNextRequest),
                isLoadingPrevious = loadingPrevious || (orderLoading && pendingPreviousRequest),
                chapterOrder = orderedChapters,
                passwordStates = passwordStates.filterKeys { key -> snapshot.any { chapterKey(it.chapter) == key } },
                isOffline = snapshot.any(ReaderChapter::isOffline),
                verificationChapter = verifications.current?.chapter,
                verificationWebViewUnavailable = verifications.current?.unavailable == true,
                verificationStorageUnavailable = verifications.current?.storageUnavailable == true,
                verificationOffset = verifications.current?.offset ?: 0,
                nextFailed = orderFailed || failedAppendChapterKey != null,
                previousFailed = orderFailed || failedPrependChapterKey != null,
                nextRemoved = orderRemoved || (failedAppendChapterKey != null && next != null && RemovedNovels.isRemoved(next.url)),
                previousRemoved = orderRemoved || (failedPrependChapterKey != null && previous != null && RemovedNovels.isRemoved(previous.url))
            )
        }
    }

    private fun rememberVerification(
        session: Long, chapter: Chapter, offset: Int,
        unavailable: Boolean = false,
        storageUnavailable: Boolean = false
    ) {
        synchronized(lock) {
            if (!isCurrentSessionLocked(session)) return
            verifications.remember(ReaderBoundaryVerification(chapter, offset, unavailable, storageUnavailable))
        }
    }

    fun markPendingStorageUnavailable(chapter: Chapter) {
        synchronized(lock) { verifications.markStorageUnavailable(chapter) }
        publish()
    }

    fun retryPendingVerification(chapter: Chapter? = null) {
        val pending = synchronized(lock) {
            val entry = verifications.take(chapter) ?: return
            if (entry.offset > 0) failedAppendChapterKey = null else failedPrependChapterKey = null
            entry
        }
        if (pending.offset > 0) loadNextChapter() else loadPreviousChapter()
    }

    private fun isCurrentSession(currentSession: Long): Boolean =
        synchronized(lock) { isCurrentSessionLocked(currentSession) }

    private fun isCurrentSessionLocked(currentSession: Long): Boolean = sessionId == currentSession

    private fun sameChapter(first: Chapter, second: Chapter): Boolean =
        chapterKey(first) == chapterKey(second)

    private fun chapterKey(chapter: Chapter): String = chapterIdentity(chapter)

    /** Called only while [lock] is held after reading forward near the list end. */
    private fun trimLoadedChaptersFromStart() {
        val protectedKeys = windowAnchor?.protectedChapterKeys.orEmpty()
        val retainedKeys = trimReaderWindowKeys(
            keys = loadedChapters.map { chapterKey(it.chapter) },
            trimFromStart = true,
            maxSize = MAX_LOADED_CHAPTERS,
            protectedKeys = protectedKeys
        ).toSet()
        loadedChapters.retainAll { chapterKey(it.chapter) in retainedKeys }
    }

    /** Called only while [lock] is held after reading backward near the list start. */
    private fun trimLoadedChaptersFromEnd() {
        val protectedKeys = windowAnchor?.protectedChapterKeys.orEmpty()
        val retainedKeys = trimReaderWindowKeys(
            keys = loadedChapters.map { chapterKey(it.chapter) },
            trimFromStart = false,
            maxSize = MAX_LOADED_CHAPTERS,
            protectedKeys = protectedKeys
        ).toSet()
        loadedChapters.retainAll { chapterKey(it.chapter) in retainedKeys }
    }
}

/** Saves a value snapshot without retaining the reader ViewModel after navigation. */
private fun persistLoadedChapter(
    chapter: Chapter,
    detail: DetailedChapter,
    orderSnapshot: List<Chapter>,
    orderCompleteSnapshot: Boolean,
    novelId: String,
    novelName: String,
    novelUrl: String,
    novelCoverUrl: String,
    authorization: Authorization
) {
    val targetNovelUrl = novelUrl.trim().takeIf { it.isNotBlank() }
        ?.let { EsjzoneUrls.resolve(it) }
        ?: if (novelId.isBlank()) "" else "${EsjzoneUrls.Base}/detail/$novelId.html"
    if (targetNovelUrl.isBlank()) return
    runCatching {
        PresentationAccess.downloads.saveChapter(
            novelName = novelName,
            novelUrl = targetNovelUrl,
            coverUrl = novelCoverUrl,
            chapterOrder = orderSnapshot,
            chapterOrderComplete = orderCompleteSnapshot,
            chapter = chapter,
            detail = detail,
            authorization = authorization
        )
        PresentationAccess.client.getCachedNovelDetail(authorization,
            com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel(novelName, targetNovelUrl))?.let {
            PresentationAccess.downloads.retainNovelDetail(it)
        }
    }.onFailure { error ->
        AppLogger.w("ChapterPageModel", "Failed to auto-save chapter ${chapter.name}", error)
    }
}

internal fun chapterIdentity(chapter: Chapter): String =
    NovelDownloadStore.chapterKey(chapter.url).takeIf { it.isNotBlank() && it != "/" }
        ?: chapter.name.trim()
