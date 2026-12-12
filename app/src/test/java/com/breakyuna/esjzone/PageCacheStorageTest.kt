package com.breakyuna.esjzone

import com.breakyuna.esjzone.network.PageCache
import com.breakyuna.esjzone.network.PageCacheTtl
import com.breakyuna.esjzone.network.StructuredChapterCache
import com.breakyuna.esjzone.novellibrary.component.TextComponent
import com.breakyuna.esjzone.novellibrary.novel.DetailedChapter
import java.nio.file.Files
import java.util.zip.GZIPInputStream
import org.junit.Assert.*
import org.junit.Test

class PageCacheStorageTest {
    @Test fun readingSourceAfterColdStructuredHitKeepsReferenceUntilReplacement() {
        val directory = Files.createTempDirectory("cold-structured-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            assertTrue(PageCache.write("source", "body"))
            assertNotNull(PageCache.writeDerived("source", "body", "parsed"))
            PageCache.initializeDirectory(directory)
            val entry = requireNotNull(PageCache.readEntry(PageCache.structuredKey("source"), sourceKey = "source"))
            assertEquals(entry.reference, PageCache.readEntry("source")?.reference)
            assertTrue(PageCache.isCurrentReference(entry.reference))
            assertTrue(PageCache.write("source", "new"))
            assertFalse(PageCache.isCurrentReference(entry.reference))
        } finally { directory.deleteRecursively() }
    }

    @Test fun derivedWriteInheritsSourceAgeAndRejectsOldOrMissingBodies() {
        val directory = Files.createTempDirectory("derived-age-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            val fetchedAt = System.currentTimeMillis() - 2_000L
            assertTrue(PageCache.write("source", "body", fetchedAt))
            assertNotNull(PageCache.writeDerived("source", "body", "parsed"))
            val derived = PageCache.structuredKey("source")
            assertEquals(fetchedAt, requireNotNull(PageCache.readEntry(derived, sourceKey = "source")).fetchedAt)
            assertTrue(PageCache.write("source", "replacement"))
            assertNull(PageCache.writeDerived("source", "body", "outdated"))
            assertNull(PageCache.readStale(derived))
            PageCache.remove("source")
            assertNull(PageCache.writeDerived("source", "replacement", "deleted"))
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun slowCompressionDoesNotBlockOtherEntriesAndCannotPublishAfterClear() {
        val directory = Files.createTempDirectory("page-cache-concurrency-").toFile()
        val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
        val entered = java.util.concurrent.CountDownLatch(1)
        val release = java.util.concurrent.CountDownLatch(1)
        PageCache.initializeDirectory(directory)
        try {
            assertTrue(PageCache.write("existing", "readable"))
            val slow = pool.submit<Boolean> {
                PageCache.write("slow", writeBody = { writer ->
                    entered.countDown()
                    check(release.await(5, java.util.concurrent.TimeUnit.SECONDS))
                    writer.write("delayed body")
                })
            }
            assertTrue(entered.await(5, java.util.concurrent.TimeUnit.SECONDS))
            val independent = pool.submit<Boolean> {
                assertEquals("readable", PageCache.readStale("existing"))
                PageCache.write("other", "ready")
            }
            assertTrue(independent.get(2, java.util.concurrent.TimeUnit.SECONDS))
            PageCache.clear()
            release.countDown()
            assertFalse(slow.get(5, java.util.concurrent.TimeUnit.SECONDS))
            assertNull(PageCache.readStale("slow"))
        } finally {
            release.countDown()
            pool.shutdownNow()
            pool.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)
            directory.deleteRecursively()
        }
    }

    @Test
    fun preparedDerivedBodyCannotReplaceAChangedSource() {
        val directory = Files.createTempDirectory("page-cache-derived-race-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            assertTrue(PageCache.write("source", "old"))
            val reference = requireNotNull(PageCache.readEntry("source")).reference
            requireNotNull(PageCache.prepareWrite(PageCache.structuredKey("source"), sourceReference = reference) {
                it.write("parsed old")
            }).use { prepared ->
                assertTrue(PageCache.write("source", "new"))
                assertFalse(prepared.commit())
            }
            assertNull(PageCache.readStale(PageCache.structuredKey("source")))
            assertEquals("new", PageCache.readStale("source"))
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun loweringLimitImmediatelyReclaimsOversizedCache() {
        val directory = Files.createTempDirectory("page-cache-limit-").toFile()
        val previousLimit = PageCache.limitMiB.value
        PageCache.initializeDirectory(directory)
        try {
            PageCache.setLimitMiB(100)
            assertTrue(PageCache.write("fixture", "cached content"))
            val file = directory.listFiles()!!.single()
            java.io.RandomAccessFile(file, "rw").use { it.setLength(2L * 1024L * 1024L) }
            PageCache.initializeDirectory(directory)
            assertTrue(file.exists())
            PageCache.setLimitMiB(1)
            assertFalse(file.exists())
            assertEquals(1024L * 1024L, PageCache.stats().maxSizeBytes)
            assertEquals(0L, PageCache.stats().sizeBytes)
        } finally {
            PageCache.setLimitMiB(previousLimit)
            directory.deleteRecursively()
        }
    }

    @Test
    fun compressedCachePreservesTextAndCountsPhysicalBytes() {
        val directory = Files.createTempDirectory("page-storage-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            val html = "<p>正文与注音 ruby</p>\n".repeat(2000)
            val timestamp = System.currentTimeMillis()
            PageCache.write("fixture", html, timestamp)
            val file = directory.listFiles()!!.single()
            val decoded = GZIPInputStream(file.inputStream()).bufferedReader().use { it.readText() }
            assertEquals("$timestamp\n$html", decoded)
            assertEquals(html, PageCache.read("fixture", PageCacheTtl.CHAPTER, timestamp))
            assertTrue(file.length() < html.toByteArray(Charsets.UTF_8).size / 5)
            assertEquals(file.length(), PageCache.stats().sizeBytes)
            assertEquals(1, PageCache.stats().entryCount)
            PageCache.remove("fixture")
            assertEquals(0L, PageCache.stats().sizeBytes)
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun legacyTextKeepsExpiryAndSupportsDerivedSnapshots() {
        val directory = Files.createTempDirectory("legacy-page-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            val key = "fixture"
            val url = "https://www.esjzone.cc/forum/9001/1.html"
            val timestamp = System.currentTimeMillis() - 1000
            val html = "<html><p>旧缓存正文</p></html>"
            PageCache.write(key, html, timestamp)
            directory.listFiles()!!.single().writeText("$timestamp\n$html")
            PageCache.initializeDirectory(directory)
            assertEquals(html, PageCache.read(key, PageCacheTtl.CHAPTER))
            assertNull(PageCache.read(key, PageCacheTtl.CHAPTER, timestamp + PageCacheTtl.CHAPTER + 1))
            assertEquals(html, PageCache.readStale(key))
            StructuredChapterCache.write(key, html, DetailedChapter("标题", listOf(TextComponent("旧缓存正文")),
                null, null, "<p>旧缓存正文</p>", url))
            assertNotNull(StructuredChapterCache.read(key, url))
            assertEquals(directory.listFiles()!!.sumOf { it.length() }, PageCache.stats().sizeBytes)
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun failedReplacementPreservesResponseAndDerivedCache() {
        val directory = Files.createTempDirectory("failed-page-commit-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            PageCache.write("page", "old")
            PageCache.writeDerived("page", "old", "parsed-old")
            val source = directory.listFiles()!!.first { file ->
                GZIPInputStream(file.inputStream()).bufferedReader().use { it.readText().endsWith("\nold") }
            }
            val savedFile = java.io.File(directory, "${source.name}.backup")
            assertTrue(source.renameTo(savedFile))
            assertTrue(source.mkdir())
            java.io.File(source, "blocker").writeText("fixture")
            assertFalse(PageCache.write("page", "new"))
            assertTrue(source.deleteRecursively())
            assertTrue(savedFile.renameTo(source))
            assertEquals("old", PageCache.readStale("page"))
            assertEquals("parsed-old", PageCache.readStale(PageCache.structuredKey("page")))
            assertEquals(2, PageCache.stats().entryCount)
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun staleTokensNeverOverwriteNewerClearedOrRecreatedEntries() {
        val directory = Files.createTempDirectory("page-generations-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            val old = PageCache.beginWrite("page")
            val current = PageCache.beginWrite("page")
            assertTrue(PageCache.write("page", "new", expected = current))
            assertFalse(PageCache.write("page", "late-old", expected = old))
            assertEquals("new", PageCache.readStale("page"))

            val reference = requireNotNull(PageCache.readEntry("page")).reference
            PageCache.remove("page")
            val recreated = PageCache.currentToken("page")
            assertNotEquals(current, recreated)
            assertFalse(PageCache.write("page", "late-removed", expected = current))
            assertTrue(PageCache.write("page", "fresh", expected = recreated))
            PageCache.removeReference(reference)
            assertEquals("fresh", PageCache.readStale("page"))

            PageCache.clear()
            assertFalse(PageCache.write("page", "late-cleared", expected = recreated))
            assertEquals(0, PageCache.stats().entryCount)
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun downloadReclamationPreservesNewerResponseAndRejectsOldInFlightWrites() {
        val directory = Files.createTempDirectory("download-cache-reference-").toFile()
        PageCache.initializeDirectory(directory)
        try {
            PageCache.write("chapter", "old")
            val old = requireNotNull(PageCache.readEntry("chapter")).reference
            PageCache.write("chapter", "new")
            PageCache.removeReference(old)
            assertEquals("new", PageCache.readStale("chapter"))
            PageCache.writeDerived("chapter", "new", "parsed-new")
            val current = requireNotNull(PageCache.readEntry("chapter")).reference
            val pending = PageCache.beginWrite("chapter")
            PageCache.removeReference(current)
            assertNull(PageCache.readStale("chapter"))
            assertNull(PageCache.readStale(PageCache.structuredKey("chapter")))
            assertFalse(PageCache.write("chapter", "late", expected = pending))
            assertEquals(0L, PageCache.stats().sizeBytes)
        } finally { directory.deleteRecursively() }
    }
}
