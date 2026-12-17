package com.breakyuna.esjzone

import com.breakyuna.esjzone.network.PageKind
import com.breakyuna.esjzone.network.PageResponsePolicy
import com.breakyuna.esjzone.network.RemovedNovels
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PageResponsePolicyTest {
    private val url = "https://www.esjzone.cc/"

    @Test
    fun rejectsNonSuccessAndEmptyResponses() {
        assertFalse(PageResponsePolicy.validate(403, validHome(), url, kind = PageKind.HOME).trusted)
        assertFalse(PageResponsePolicy.validate(200, "", url, kind = PageKind.HOME).trusted)
    }

    @Test
    fun rejectsTruncatedHomeResponseEvenWhenItsOpeningMarkersArePresent() {
        val complete = validHome()
        val truncated = complete.substringBefore("</body>")
        assertFalse(PageResponsePolicy.validate(200, truncated, url, kind = PageKind.HOME).trusted)
        assertEquals(complete, PageResponsePolicy.selectTrustedBody(
            PageResponsePolicy.validate(200, truncated, url, kind = PageKind.HOME),
            truncated, complete
        ))
    }

    @Test
    fun rejectsNonHtmlResponsesBeforeTheyCanReplaceAValidCacheEntry() {
        val json = "{\"status\":\"ok\",\"html\":\"<div>not a page</div>\"}"
        val validation = PageResponsePolicy.validate(
            statusCode = 200,
            body = json,
            requestedUrl = url,
            contentType = "application/json"
        )
        assertFalse(validation.trusted)
        assertEquals(
            validHome(),
            PageResponsePolicy.selectTrustedBody(validation, json, validHome())
        )
    }

    @Test
    fun rejectsWafChallengeAndLoginPagesBeforeCaching() {
        val challenge = """
            <!doctype html><html><head><title>Just a moment...</title>
            <script src="/cdn-cgi/challenge-platform/scripts/chl_page/v1"></script></head>
            <body><div id="challenge-stage"><h1>Verify you are human</h1></div></body></html>
        """.trimIndent()
        val denied = "<html><body><h1>Access denied</h1>Cloudflare</body></html>"
        val login = """
            <html><body><form class="login-box">
                <input name="pwd" type="password"><a href="/my/login">Login</a>
            </form></body></html>
        """.trimIndent()

        assertFalse(PageResponsePolicy.validate(200, challenge, url).trusted)
        assertFalse(PageResponsePolicy.validate(200, denied, url).trusted)
        assertFalse(PageResponsePolicy.validate(200, login, url).trusted)
        assertTrue(PageResponsePolicy.looksLikeBlockedOrLoginPage(challenge))
        assertTrue(PageResponsePolicy.looksLikeBlockedOrLoginPage(denied))
    }

    @Test
    fun acceptsEsjCloudflareAssetsAndUserAuthoredSecurityWords() {
        val home = """
            <!doctype html><html><head>
              <title>ESJZone</title>
              <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap/5.3.3/css/bootstrap.min.css">
            </head><body>
              <nav><a href="/forum/">Forum</a></nav>
              <section><a href="/detail/123.html">Novel</a>
                <p>This discussion explains captcha, forbidden words, and access denied errors.</p>
              </section>
              <script src="/cdn-cgi/challenge-platform/scripts/jsd/main.js"></script>
            </body></html>
        """.trimIndent()

        assertTrue(PageResponsePolicy.validate(200, home, url, kind = PageKind.HOME).trusted)
        assertFalse(PageResponsePolicy.looksLikeBlockedOrLoginPage(home))
    }

    @Test
    fun rejectsStructurallyUnrelatedHtmlButAcceptsLegitimateEmptyForum() {
        val unrelated = "<html><body><main>proxy response</main></body></html>"
        val emptyForum = """
            <html><body><nav><a href="/forum/">Forum</a></nav>
            <section><table><tbody></tbody></table></section></body></html>
        """.trimIndent()

        assertFalse(PageResponsePolicy.validate(200, unrelated, url).trusted)
        assertTrue(
            PageResponsePolicy.validate(
                200,
                emptyForum,
                "https://www.esjzone.cc/forum/",
                kind = PageKind.FORUM
            ).trusted
        )
    }

    @Test
    fun fallsBackToValidatedStaleBodyOnAnUntrustedResponse() {
        val stale = validHome()
        val blocked = "<html><body><h1>Request blocked</h1></body></html>"
        val validation = PageResponsePolicy.validate(200, blocked, url, kind = PageKind.HOME)

        assertTrue(validation.trusted.not())
        assertTrue(
            PageResponsePolicy.selectTrustedBody(validation, blocked, stale) == stale
        )
        assertTrue(
            PageResponsePolicy.selectTrustedBody(
                PageResponsePolicy.validate(200, stale, url, kind = PageKind.HOME),
                stale,
                null
            ) == stale
        )
        assertEquals(
            stale,
            PageResponsePolicy.selectTrustedBody(validation, blocked, stale)
        )
    }

    @Test
    fun rejectsWrongPageFamilyWithoutRequiringNovelRows() {
        val shell = """
            <html><body><nav><a href="/detail/1.html">A</a></nav>
            <section><div>empty</div></section></body></html>
        """.trimIndent()

        assertFalse(
            PageResponsePolicy.validate(
                200,
                shell,
                "https://www.esjzone.cc/forum/123/",
                kind = PageKind.FORUM
            ).trusted
        )
        assertTrue(
            PageResponsePolicy.validate(
                200,
                shell,
                "https://www.esjzone.cc/list-11",
                kind = PageKind.LIST
            ).trusted
        )
    }

    @Test
    fun detectsRemovedNovelScriptWithOrWithoutCloudflareSuffixAndIgnoresRealHtml() {
        val removed = """
            <meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
            <script language="javascript">
            alert('此小說可能已被下架或刪除!');
            window.location.href='/';
            </script>
        """.trimIndent()
        val withCloudflare = removed + "<script>(function(){window.__CF\$cv\$params={r:'abc'};})();</script>"
        val detailUrl = "https://www.esjzone.one/detail/1791393595.html"
        val chapterUrl = "https://www.esjzone.one/forum/1791393595/1.html"

        listOf(removed, withCloudflare).forEach { body ->
            val validation = PageResponsePolicy.validate(200, body, detailUrl, kind = PageKind.DETAIL)
            assertFalse(validation.trusted)
            assertTrue(validation.novelRemoved)
            assertFalse(PageResponsePolicy.looksLikeBlockedOrLoginPage(body))
        }
        assertTrue(PageResponsePolicy.validate(200, removed, chapterUrl, kind = PageKind.CHAPTER).novelRemoved)

        val realDetail = """
            <!doctype html><html><head><title>ESJZone</title></head><body>
            <div class="book-detail"><h2>测试</h2><p>作者提到此小說可能已被下架或刪除! window.location.href='/';</p></div>
            </body></html>
        """.trimIndent()
        val valid = PageResponsePolicy.validate(200, realDetail, detailUrl, kind = PageKind.DETAIL)
        assertTrue(valid.trusted)
        assertFalse(valid.novelRemoved)
    }

    @Test
    fun removedNovelNegativeCacheMatchesDetailAndChapterRoutesOnly() {
        RemovedNovels.clearAll()
        try {
            val detail = "https://www.esjzone.one/detail/1791393595.html"
            val chapter = "https://www.esjzone.cc/forum/1791393595/42.html#part-1"
            val external = "https://www.wenku8.net/novel/1/123/456.htm"

            assertFalse(RemovedNovels.isRemoved(detail))
            RemovedNovels.markRemoved(detail)
            assertTrue(RemovedNovels.isRemoved(detail))
            assertTrue(RemovedNovels.isRemoved(chapter))
            assertFalse(RemovedNovels.isRemoved(external))

            RemovedNovels.clearRemoved(chapter)
            assertFalse(RemovedNovels.isRemoved(detail))
        } finally {
            RemovedNovels.clearAll()
        }
    }

    @Test
    fun olderRemovalCannotOverwriteNewerRecoveryAcrossRoutes() {
        val detail = "https://www.esjzone.one/detail/123.html"
        val chapter = "https://www.esjzone.cc/forum/123/42.html"
        RemovedNovels.clearAll()
        try {
            val older = RemovedNovels.nextRequestOrder()
            val newer = RemovedNovels.nextRequestOrder()
            RemovedNovels.clearRemoved(detail, newer)
            RemovedNovels.markRemoved(chapter, older)
            assertFalse(RemovedNovels.isRemoved(detail))
        } finally {
            RemovedNovels.clearAll()
        }
    }

    @Test
    fun olderRecoveryCannotOverwriteNewerRemovalAcrossRoutes() {
        val detail = "https://www.esjzone.one/detail/123.html"
        val chapter = "https://www.esjzone.cc/forum/123/42.html"
        RemovedNovels.clearAll()
        try {
            val older = RemovedNovels.nextRequestOrder()
            val newer = RemovedNovels.nextRequestOrder()
            RemovedNovels.markRemoved(chapter, newer)
            RemovedNovels.clearRemoved(detail, older)
            assertTrue(RemovedNovels.isRemoved(detail))
        } finally {
            RemovedNovels.clearAll()
        }
    }

    private fun validHome(): String = """
        <html><head><title>ESJZone</title></head><body><section><a href="/detail/123.html">Novel</a></section>
        </body></html>
    """.trimIndent()
}
