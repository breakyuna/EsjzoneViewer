package com.breakyuna.esjzone

import com.breakyuna.esjzone.database.entity.Bookmark
import com.breakyuna.esjzone.database.entity.LocalReadingActivity
import com.breakyuna.esjzone.domain.reader.ReaderAnchor
import com.breakyuna.esjzone.domain.reader.ReaderBlock
import com.breakyuna.esjzone.domain.reader.ReaderChapterDocument
import com.breakyuna.esjzone.domain.reader.ReaderChapterRef
import com.breakyuna.esjzone.domain.reader.readerChapterProgress
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.offline.BookTextProgressIndex
import com.breakyuna.esjzone.ui.page.LocalReadingPosition
import com.breakyuna.esjzone.ui.page.bookmarkChapterIdentity
import com.breakyuna.esjzone.ui.page.chapterIdentity
import com.breakyuna.esjzone.ui.page.readerBookLocationFor
import com.breakyuna.esjzone.ui.page.readerBookmarkUrls
import com.breakyuna.esjzone.ui.page.resumeFor
import com.breakyuna.esjzone.ui.page.toLocalReadingActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM coverage for reader persistence identities (Room itself stays in androidTest). */
class ReaderPersistenceContractTest {

    @Test
    fun explicitResumeOnlyUsesMatchingHistoryWhileLatestResumeCanSwitchChapters() {
        val requested = Chapter("Part 1", "/forum/9001/1.html#part-1", false)
        val anchor = ReaderAnchor(chapterIdentity(requested), "a".repeat(64), 2, 3)
        val saved = LocalReadingActivity(
            activityId = "activity", novelId = "9001", novelName = "Novel", novelUrl = "/detail/9001.html",
            chapterUrl = "https://www.esjzone.one${requested.url}", chapterName = "Saved part",
            chapterIndex = 0, totalChapters = 2, chapterProgress = 0.4f,
            startedAt = 100L, lastReadAt = 200L, durationMs = 100L, anchor = ReaderAnchor.encode(anchor)
        )
        val matching = requireNotNull(saved.resumeFor(requested, restoreLatest = false))
        assertEquals(requested, matching.chapter)
        assertEquals(anchor, matching.anchor)
        assertEquals(0.4f, matching.progress, 0f)

        val other = Chapter("Part 2", "/forum/9001/1.html#part-2", false)
        assertNull(saved.resumeFor(other, restoreLatest = false))
        val latest = requireNotNull(saved.resumeFor(other, restoreLatest = true))
        assertEquals(saved.chapterUrl, latest.chapter.url)
        assertEquals(anchor, latest.anchor)
    }

    @Test
    fun underlineTargetProgressUsesItsAnchorAndFullCatalogAcrossMirrors() {
        val order = (1..3).map { Chapter("Chapter $it", "https://www.esjzone.cc/forum/9001/$it.html", false) }
        val target = Chapter("Chapter 2", "https://www.esjzone.one/forum/9001/2.html", false)
        val indices = order.mapIndexed { index, chapter -> chapterIdentity(chapter) to index }.toMap()
        val document = ReaderChapterDocument(ReaderChapterRef(target.name, target.url),
            listOf(ReaderBlock.Text("abcd"), ReaderBlock.Text("abcdefgh")))
        val anchor = ReaderAnchor(chapterIdentity(target), document.contentFingerprint, 1, 2)
        val chapterProgress = readerChapterProgress(document, anchor)

        val fallback = requireNotNull(readerBookLocationFor(target, chapterProgress, order, indices))
        assertEquals(order[1], fallback.chapter)
        assertEquals(1, fallback.chapterIndex)
        assertEquals(3, fallback.totalChapters)
        assertEquals(0.5f, fallback.chapterProgress, 0.0001f)
        assertEquals(0.5f, fallback.bookProgress, 0.0001f)

        val textIndex = BookTextProgressIndex(indices, longArrayOf(0L, 100L, 700L, 1000L))
        val weighted = requireNotNull(readerBookLocationFor(target, chapterProgress, order, indices, textIndex))
        assertEquals(0.4f, weighted.bookProgress, 0.0001f)
    }

    @Test
    fun readingHistoryPersistsTextContextFromTheMeasuredDocument() {
        val chapter = ReaderChapterRef("Chapter 1", "/forum/9001/1.html")
        val document = ReaderChapterDocument(
            chapter,
            listOf(ReaderBlock.Text("甲 乙"), ReaderBlock.Image("https://img.example/page.png"), ReaderBlock.Text(" 丙 丁")),
            contentFingerprint = "a".repeat(64)
        )
        val measured = ReaderAnchor(chapter.url, document.contentFingerprint, 0, offset = 1)
        val position = LocalReadingPosition(
            novelId = "9001",
            novelName = "Novel",
            novelUrl = "/detail/9001.html",
            novelCoverUrl = "",
            chapterUrl = chapter.url,
            chapterName = chapter.name,
            chapterIndex = 0,
            totalChapters = 1,
            chapterProgress = 0.25f,
            anchor = measured,
            anchorDocument = document
        )

        val saved = position.toLocalReadingActivity("activity", startedAt = 100L, now = 200L)
        val persisted = requireNotNull(ReaderAnchor.decode(saved.anchor))
        assertNull(measured.textQuote)
        assertEquals(measured.offset, persisted.offset)
        assertEquals("甲", persisted.textPrefix)
        assertEquals("乙丙丁", persisted.textQuote)
        assertEquals(0.25f, requireNotNull(persisted.normalizedOffset), 0.0001f)

        val changed = document.copy(contentFingerprint = "b".repeat(64))
        val stale = position.copy(anchorDocument = changed)
            .toLocalReadingActivity("activity", startedAt = 100L, now = 200L)
        assertEquals(measured, ReaderAnchor.decode(stale.anchor))
    }

    @Test
    fun bookmarkKeepsItsChapterFragmentAndEachRowHasItsOwnIdentity() {
        val chapter = Chapter("Part 2", "https://www.esjzone.cc/forum/9001/1.html#part-2", false)
        val oldRow = Bookmark("/forum/9001/1.html", "9001", "Novel", chapter.name,
            anchor = ReaderAnchor.encode(ReaderAnchor(chapterIdentity(chapter), "a".repeat(64), 2)))
        val newRow = Bookmark(chapterIdentity(chapter), "9001", "Novel", chapter.name,
            anchor = ReaderAnchor.encode(ReaderAnchor(chapterIdentity(chapter), "a".repeat(64), 5)))
        assertEquals(chapterIdentity(chapter), bookmarkChapterIdentity(oldRow))
        assertEquals(chapterIdentity(chapter), bookmarkChapterIdentity(newRow))
        assertTrue(oldRow.id != newRow.id)
    }

    @Test
    fun readerBookmarkUrlsCoverLegacyHttpApexAndExternalVariants() {
        val esj = Chapter("Part 2", "https://www.esjzone.cc/forum/9001/1.html#part-2", false)
        val wenku = Chapter("Wenku", "https://www.wenku8.net/novel/1/123/456.htm", false)
        val urls = readerBookmarkUrls(listOf(esj, wenku)).toSet()
        assertTrue("/forum/9001/1.html#part-2" in urls)
        assertTrue("/forum/9001/1.html" in urls)
        assertTrue("http://www.esjzone.cc/forum/9001/1.html" in urls)
        assertTrue("https://esjzone.one/forum/9001/1.html#part-2" in urls)
        assertTrue("http://esjzone.cc/forum/9001/1.html" in urls)
        assertTrue("https://www.wenku8.net/novel/1/123/456.htm" in urls)
        assertTrue("http://www.wenku8.net/novel/1/123/456.htm" in urls)
    }
}
