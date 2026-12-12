package com.breakyuna.esjzone.ui.page

import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.data.settings.SettingsDefaults
import com.breakyuna.esjzone.database.GeneralDatabase
import com.breakyuna.esjzone.database.entity.Bookmark
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.ui.navigation.AppStateViewModel
import com.breakyuna.esjzone.domain.reader.ReaderUnderline
import com.breakyuna.esjzone.domain.reader.ReaderUnderlineRange
import com.breakyuna.esjzone.domain.reader.ReaderUnderlineInfo
import com.breakyuna.esjzone.domain.reader.ReaderUnderlines
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ReaderUnderlinesModel(
    private val database: GeneralDatabase = PresentationAccess.database
) : AppStateViewModel<Int>(0) {
    internal fun bookmarks(chapters: List<Chapter>, novelId: String = "") = flow<List<Bookmark>> {
        if (chapters.isEmpty() && novelId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val batches = readerBookmarkUrls(chapters).chunked(900)
        val dao = database.bookmarkDao()
        emitAll(database.invalidationTracker.createFlow("bookmarks").map {
            val rows = batches.flatMap(dao::forChapters)
            if (novelId.isBlank()) rows.sortedByDescending { it.createdAt }
            else (rows + dao.forNovel(novelId)).distinctBy { it.id }.sortedByDescending { it.createdAt }
        })
    }.flowOn(Dispatchers.IO)

    internal fun underlines(chapters: List<Chapter>, current: Chapter? = null) = flow<Map<String, List<ReaderUnderline>>> {
        if (chapters.isEmpty() && current == null) {
            emit(emptyMap())
            return@flow
        }
        val keys = chapters.mapTo(linkedSetOf()) { ReaderUnderlines.KEY_PREFIX + chapterIdentity(it) }
        if (current != null) keys.add(ReaderUnderlines.KEY_PREFIX + chapterIdentity(current))
        val batches = keys.chunked(900)
        val dao = database.cacheDao()
        emitAll(database.invalidationTracker.createFlow("Cache").map {
            batches.flatMap(dao::forKeys).associate { row ->
                val chapterKey = row.key.removePrefix(ReaderUnderlines.KEY_PREFIX)
                chapterKey to runCatching { ReaderUnderlines.decode(row.value) }.getOrElse { error ->
                    AppLogger.w("ReaderUnderlinesModel",
                        "Could not read saved underlines; chapter=${chapterKey.hashCode().toUInt().toString(16)}", error)
                    emptyList()
                }
            }
        })
    }.flowOn(Dispatchers.IO)

    /** Persists legacy rendered-offset marks re-anchored to original text; unchanged rows are not written. */
    fun migrate(chapterKey: String, migrate: (List<ReaderUnderline>) -> List<ReaderUnderline>) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.withTransaction {
                    val dao = database.cacheDao()
                    val key = ReaderUnderlines.KEY_PREFIX + chapterKey
                    val rows = ReaderUnderlines.decode(dao.findByKey(key)?.value)
                    val updated = migrate(rows)
                    if (updated.isNotEmpty() && updated != rows) dao.putAtomic(key, ReaderUnderlines.encode(updated))
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                AppLogger.w("ReaderUnderlinesModel",
                    "Could not migrate underlines; chapter=${chapterKey.hashCode().toUInt().toString(16)}", error)
            }
        }
    }

    fun update(chapterKey: String, selection: ReaderUnderline, remove: Boolean,
        quoteText: (ReaderUnderlineRange) -> String? = { null }, info: ReaderUnderlineInfo? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.withTransaction {
                    val dao = database.cacheDao()
                    val key = ReaderUnderlines.KEY_PREFIX + chapterKey
                    val updated = ReaderUnderlines.update(ReaderUnderlines.decode(dao.findByKey(key)?.value),
                        if (info == null) selection else selection.copy(info = info.withFallback(selection.info)), remove, quoteText)
                    if (updated.isEmpty()) dao.deleteByKey(key) else dao.putAtomic(key, ReaderUnderlines.encode(updated))
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                AppLogger.e("ReaderUnderlinesModel",
                    "Could not ${if (remove) "remove" else "save"} underline; " +
                        "chapter=${chapterKey.hashCode().toUInt().toString(16)}, " +
                        "block=${selection.blockIndex}, start=${selection.start}, end=${selection.end}, " +
                        "ranges=${selection.ranges().size}", error)
                mutableState.update { it + 1 }
            }
        }
    }

    /** Fill in display context for older marks when their chapter is opened. */
    fun rememberChapterInfo(chapterKey: String, info: ReaderUnderlineInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.withTransaction {
                    val dao = database.cacheDao()
                    val key = ReaderUnderlines.KEY_PREFIX + chapterKey
                    val rows = ReaderUnderlines.decode(dao.findByKey(key)?.value)
                    val updated = rows.map { it.copy(info = info.withFallback(it.info)) }
                    if (updated.isNotEmpty() && updated != rows) dao.putAtomic(key, ReaderUnderlines.encode(updated))
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                AppLogger.w("ReaderUnderlinesModel", "Could not save underline chapter information", error)
            }
        }
    }
}

// Older rows can store a mirror/HTTP URL or omit a fragment retained by the anchor.
internal fun readerBookmarkUrls(chapters: List<Chapter>): List<String> = buildSet<String> {
    val mirrors = SettingsDefaults.DOMAINS.flatMap { domain ->
        val https = EsjzoneUrls.baseForDomain(domain)
        val host = https.removePrefix("https://")
        val apex = host.removePrefix("www.")
        buildList {
            add(https)
            add("http://$host")
            if (apex != host) {
                add("https://$apex")
                add("http://$apex")
            }
        }
    }.distinct()
    chapters.forEach { chapter ->
        add(chapter.url)
        val key = chapterIdentity(chapter)
        val page = key.substringBefore('#')
        add(key)
        add(page)
        if (key.startsWith("/forum/")) {
            mirrors.forEach { base ->
                add(base + key)
                if (key != page) add(base + page)
            }
        } else if (key.startsWith("https://")) {
            add("http://" + key.removePrefix("https://"))
            if (key != page) add("http://" + page.removePrefix("https://"))
        }
    }
}.toList()
