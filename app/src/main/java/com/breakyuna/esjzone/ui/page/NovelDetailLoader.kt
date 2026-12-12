package com.breakyuna.esjzone.ui.page

import androidx.lifecycle.viewModelScope
import com.breakyuna.esjzone.app.PresentationAccess

import androidx.compose.runtime.mutableStateMapOf
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.RemovedNovels
import com.breakyuna.esjzone.network.isNovelRemoved
import com.breakyuna.esjzone.network.features.getNovelDetail
import com.breakyuna.esjzone.novellibrary.novel.Novel
import com.breakyuna.esjzone.novellibrary.novel.DetailedNovel

/** Shared, cancellable detail completion for lists that start with covered novels. */
class NovelDetailLoader(
    private val authorization: Authorization,
    private val readDownloaded: (String) -> DetailedNovel? = { PresentationAccess.downloads.readDetailedNovel(it) },
    private val fetchDetail: (Novel) -> DetailedNovel = { PresentationAccess.client.getNovelDetail(authorization, it) }
) : AppStateViewModel<Unit>(Unit) {
    val details = mutableStateMapOf<String, DetailedNovel>()
    private val jobs = mutableMapOf<String, Job>()
    private val detailPermits = Semaphore(3)

    fun key(novel: Novel): String = novel.url.trim().ifBlank { novel.name.trim() }

    fun load(novel: Novel) {
        val key = key(novel)
        if (key.isBlank() || details[key] != null || jobs[key]?.isActive == true) return
        jobs[key] = viewModelScope.launch {
            val thisJob = coroutineContext[Job]
            try {
                val cached = withContext(Dispatchers.IO) {
                    try {
                        readDownloaded(novel.url)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        null
                    }
                }
                if (cached != null) {
                    details[key] = cached
                    return@launch
                }
                val detail = detailPermits.withPermit {
                    if (RemovedNovels.isRemoved(novel.url)) {
                        return@launch
                    }
                    withContext(Dispatchers.IO) {
                        fetchDetail(novel)
                    }
                }
                details[key] = detail
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.isNovelRemoved()) return@launch
                com.breakyuna.esjzone.util.AppLogger.e("NovelDetailLoader", "Failed to load novel detail: $key", e)
            } finally {
                if (jobs[key] === thisJob) jobs.remove(key)
            }
        }
    }
}
