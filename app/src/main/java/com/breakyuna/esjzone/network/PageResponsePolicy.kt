package com.breakyuna.esjzone.network

import org.jsoup.Jsoup
import com.breakyuna.esjzone.novellibrary.novel.ChapterSource
import com.breakyuna.esjzone.novellibrary.novel.resolveChapterSource

/** The broad shape expected from each server-rendered ESJ page family. */
/**
 * Page family used by the public [EsjzoneClient.getPage] API to validate responses.
 *
 * This type must be public because it appears in that public function's signature;
 * keeping it internal makes Kotlin reject the API as exposing an internal type.
 */
enum class PageKind {
    GENERIC,
    HOME,
    FORUM,
    ACCOUNT,
    DETAIL,
    CHAPTER,
    EXTERNAL_CHAPTER,
    LIST,
    WEEKLY_UPDATE,
    SEARCH,
    COMMUNITY
}

internal data class PageValidation(
    val trusted: Boolean,
    val reason: String = "",
    val novelRemoved: Boolean = false
)

/**
 * Classifies HTML before it reaches a parser or the disk cache.
 *
 * This deliberately uses a small set of site-wide signals instead of one brittle positional selector:
 * ESJ has several templates and deployments.  Page-family checks are only used to reject
 * obvious HTML shells which contain no ESJ structure at all.
 */
internal object PageResponsePolicy {
    /**
     * These are messages a WAF puts in the document title or its error heading.
     * Vendor names and implementation URLs are intentionally absent: ESJ's normal
     * templates load cdnjs.cloudflare.com and may include Cloudflare's jsd script.
     */
    private val blockMessage = Regex(
        """\b(?:access denied|request blocked|forbidden|ip has been blocked|your ip has been|temporarily blocked|you have been blocked|sorry, you have been blocked|rate limited|you are being rate limited|error\s+(?:1015|1020)|just a moment|verify\s+(?:that\s+)?you\s+are\s+human|checking your browser|enable javascript and cookies|attention required|performing security verification|human verification|security check|captcha)\b""",
        RegexOption.IGNORE_CASE
    )
    private val challengeMessage = Regex(
        """\b(?:challenge|human verification|security check|captcha)\b""",
        RegexOption.IGNORE_CASE
    )

    private val loginPath = Regex("(?:^|/)my/login(?:[/?#.]|$)", RegexOption.IGNORE_CASE)
    private val scriptLoginRedirect = Regex(
        """window\s*\.\s*location\s*\.\s*href\s*=\s*['\"]/?my/login(?:[/?'\"]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val scriptHomeRedirect = Regex(
        """window\s*\.\s*location\s*\.\s*href\s*=\s*['\"]/(?:['\"])""",
        RegexOption.IGNORE_CASE
    )
    private val novelRemovedAlert = Regex(
        """alert\s*\(\s*['\"][^'\"]*此[小書书][說说]可能已被下架或[刪删]除[^'\"]*['\"]\s*\)"""
    )

    fun hasScriptLoginRedirect(body: String): Boolean =
        !body.contains("<html", ignoreCase = true) && scriptLoginRedirect.containsMatchIn(body)

    fun hasScriptNovelRemovedRedirect(body: String): Boolean =
        !body.contains("<html", ignoreCase = true) &&
            novelRemovedAlert.containsMatchIn(body) &&
            scriptHomeRedirect.containsMatchIn(body)

    fun validate(
        statusCode: Int,
        body: String,
        requestedUrl: String,
        finalUrl: String = requestedUrl,
        contentType: String? = null,
        kind: PageKind = PageKind.GENERIC
    ): PageValidation {
        if (statusCode !in 200..299) return PageValidation(false, "HTTP $statusCode")
        if (body.isBlank()) return PageValidation(false, "empty response body")

        if (kind == PageKind.EXTERNAL_CHAPTER) {
            if (resolveChapterSource(finalUrl) != ChapterSource.WENKU8) {
                return PageValidation(false, "external chapter redirect outside allowed host")
            }
            if (com.breakyuna.esjzone.network.external.CloudflareChallenge.hasChallengeDocumentMarkers(body)) {
                return PageValidation(false, "access challenge or block page")
            }
            val content = Jsoup.parse(body, finalUrl).selectFirst("#content")
            return if (content != null &&
                (content.text().trim().length >= 20 || content.select("img").isNotEmpty())) PageValidation(true)
            else PageValidation(false, "missing external chapter content")
        }

        val lower = body.lowercase()
        val lowerFinalUrl = finalUrl.lowercase()
        val lowerRequestedUrl = requestedUrl.lowercase()
        if (loginPath.containsMatchIn(lowerFinalUrl) || looksLikeLoginPage(lower) ||
            hasScriptLoginRedirect(body)) {
            return PageValidation(false, "login page")
        }
        if (hasScriptNovelRemovedRedirect(body)) {
            return PageValidation(false, "novel removed or deleted", novelRemoved = true)
        }
        if (looksLikeBlockPage(lower)) {
            return PageValidation(false, "access challenge or block page")
        }
        if (contentType?.lowercase()?.let {
                !it.contains("text/html") && !it.contains("application/xhtml+xml")
            } == true) {
            return PageValidation(false, "unexpected content type")
        }
        if (!lower.contains("<html") || !lower.contains("<body") ||
            !lower.contains("</body>") || !lower.contains("</html>")) {
            return PageValidation(false, "not a complete HTML document")
        }

        val hasEsjMarker = hasEsjPageMarker(lower)
        if (!hasEsjMarker) return PageValidation(false, "missing ESJ page markers")

        val familyValid = when (kind) {
            PageKind.GENERIC -> true
            PageKind.EXTERNAL_CHAPTER -> false
            // Route markers are more stable than a particular section/table nesting.
            // Some current ESJ pages are intentionally empty or use a different
            // template while retaining the same URL family.
            PageKind.HOME -> lowerRequestedUrl.isHomeRoute() &&
                (lower.contains("<section") || lower.contains("<main") || lower.contains("<div"))
            PageKind.FORUM -> (lowerRequestedUrl.contains("/forum") || lower.contains("/forum/")) &&
                (lower.contains("<table") || lower.contains("<article") ||
                    lower.contains("thread") || lower.contains("topic"))
            PageKind.COMMUNITY ->
                (lowerRequestedUrl.contains("/guestbook") || lower.contains("/forum/") ||
                    lower.contains("/detail/") || lower.contains("comment")) &&
                (lower.contains("<table") || lower.contains("<section") ||
                    lower.contains("<article") || lower.contains("comment") || lower.contains("forum"))
            PageKind.ACCOUNT -> (lowerRequestedUrl.contains("/my/") || lower.contains("/my/") ||
                lower.contains("<aside") ||
                lower.contains("profile")) &&
                (lower.contains("<table") || lower.contains("<section") || lower.contains("<div") ||
                    lower.contains("<aside") ||
                    lower.contains("收藏") || lower.contains("history") ||
                    lower.contains("view"))
            PageKind.DETAIL -> lowerRequestedUrl.contains("/detail/") &&
                (lower.contains("/detail/") || lower.contains("id=\"integration\"") ||
                    lower.contains("book-detail"))
            PageKind.CHAPTER -> (lowerRequestedUrl.contains("/forum/") || lower.contains("/forum/")) &&
                (lower.contains("<article") || lower.contains("<section") || lower.contains("<div") ||
                    lower.contains("comment") || lower.contains("chapter"))
            PageKind.LIST, PageKind.WEEKLY_UPDATE, PageKind.SEARCH ->
                lower.contains("/detail/") || lower.contains("<table") ||
                    lower.contains("<section") || lower.contains("<main") || lower.contains("<div")
        }
        return if (familyValid) PageValidation(true) else {
            PageValidation(false, "missing ${kind.name.lowercase()} page markers")
        }
    }

    /** Returns only a validated network body, otherwise the previously validated stale page. */
    fun selectTrustedBody(
        validation: PageValidation,
        networkBody: String,
        staleBody: String?
    ): String? = if (validation.trusted) networkBody else staleBody

    /** Exposed for authorization probes and unit tests without requiring an HTTP call. */
    fun looksLikeBlockedOrLoginPage(body: String, finalUrl: String = ""): Boolean {
        val lower = body.lowercase()
        return loginPath.containsMatchIn(finalUrl.lowercase()) ||
            looksLikeLoginPage(lower) || hasScriptLoginRedirect(body) || looksLikeBlockPage(lower)
    }

    private fun looksLikeLoginPage(lowerBody: String): Boolean {
        val hasPassword = Regex("name\\s*=\\s*['\"]pwd['\"]").containsMatchIn(lowerBody) ||
            lowerBody.contains("type=\"password\"")
        return hasPassword && (lowerBody.contains("login") || lowerBody.contains("登录"))
    }

    private fun looksLikeBlockPage(lowerBody: String): Boolean {
        val hasSuspiciousMarker = lowerBody.contains("challenge-stage") ||
            lowerBody.contains("challenge-form") ||
            lowerBody.contains("cf-turnstile") ||
            lowerBody.contains("challenge-error") ||
            lowerBody.contains("cf-error-") ||
            lowerBody.contains("just a moment") ||
            lowerBody.contains("attention required") ||
            lowerBody.contains("access denied") ||
            lowerBody.contains("403 forbidden") ||
            lowerBody.contains("cf-chl-") ||
            lowerBody.contains("turnstile") ||
            lowerBody.contains("captcha") ||
            lowerBody.contains("security check") ||
            lowerBody.contains("rate limited") ||
            lowerBody.contains("temporarily blocked")
        if (!hasSuspiciousMarker && hasEsjStructureMarker(lowerBody)) {
            return false
        }

        val document = Jsoup.parse(lowerBody)
        // Active challenge elements rendered by Cloudflare Turnstile/Managed Challenges.
        val hasChallengeElement = document.select(
            "#challenge-stage, #challenge-form, .cf-turnstile, #challenge-error-text, .cf-error-title, .cf-error-details, [data-testid=challenge-error]"
        ).isNotEmpty()
        if (hasChallengeElement) {
            return true
        }

        // Do not treat a reflected site hostname or URL path in a WAF error page as proof of
        // an ESJ document. The WAF classifier needs actual page structure.
        val hasEsjMarker = hasEsjStructureMarker(lowerBody)

        val title = document.title().trim()
        val isWafExclusiveTitle = title.startsWith("Just a moment", ignoreCase = true) ||
            title.startsWith("Attention Required", ignoreCase = true) ||
            title.equals("403 Forbidden", ignoreCase = true) ||
            title.equals("Access Denied", ignoreCase = true)
        if (isWafExclusiveTitle && (!hasEsjMarker || hasChallengeElement)) {
            return true
        }

        val titleAndWafDetails = document.select(
            "title, #challenge-error-text, .cf-error-title, .cf-error-details, [data-testid=challenge-error]"
        ).text()
        val headings = document.select("h1, h2, [role=heading]").text()
        val bodyText = document.body()?.text().orEmpty()

        if (blockMessage.containsMatchIn(titleAndWafDetails) &&
            (!hasEsjMarker || hasChallengeElement)
        ) {
            return true
        }
        if (!hasEsjMarker && blockMessage.containsMatchIn(headings + " " + bodyText)) {
            return true
        }

        // Challenge implementation markers are meaningful only together with a
        // challenge message and an otherwise non-ESJ document. In particular,
        // /cdn-cgi/challenge-platform/scripts/jsd/main.js is a normal ESJ footer.
        val hasChallengeStructure = lowerBody.contains("cf-chl-") ||
            lowerBody.contains("/cdn-cgi/challenge-platform/") ||
            lowerBody.contains("challenge-form") ||
            lowerBody.contains("challenge-stage")
        val securityText = headings + " " + bodyText + " " + titleAndWafDetails
        return !hasEsjMarker && hasChallengeStructure &&
            (challengeMessage.containsMatchIn(securityText) ||
                (lowerBody.contains("cloudflare") &&
                    blockMessage.containsMatchIn(titleAndWafDetails)))
    }

    private fun hasEsjPageMarker(lowerBody: String): Boolean =
        lowerBody.contains("esjzone") ||
            hasEsjStructureMarker(lowerBody)

    private fun hasEsjStructureMarker(lowerBody: String): Boolean =
        lowerBody.contains("id=\"integration\"") ||
            lowerBody.contains("class=\"comments-section") ||
            lowerBody.contains("class=\"book-detail") ||
            lowerBody.contains("class=\"product-item") ||
            (lowerBody.contains("<nav") && lowerBody.contains("<section"))

    private fun String.isHomeRoute(): Boolean =
        substringAfter("//", "").substringAfter('/', "").substringBefore('?').substringBefore('#')
            .trim('/')
            .isEmpty()
}

internal class UntrustedPageException(
    val url: String,
    val validation: PageValidation,
    responseDiagnostic: String? = null
) : java.io.IOException(
    "Untrusted ESJ response for $url: ${validation.reason}" +
        (responseDiagnostic?.let { " ($it)" } ?: "")
)

/** Raised when ESJ returns its short alert/home-redirect script for a removed or deleted novel. */
class NovelRemovedException(val url: String) : java.io.IOException(
    "Novel has been removed or deleted: $url"
)

internal fun Throwable.isNovelRemoved(): Boolean {
    val seen = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Throwable, Boolean>())
    var current: Throwable? = this
    while (current != null && seen.add(current)) {
        if (current is NovelRemovedException) return true
        if (current is UntrustedPageException && current.validation.novelRemoved) return true
        current = current.cause
    }
    return false
}

/**
 * Process-scoped negative cache for novels confirmed as removed by ESJ.
 * Background enrichment skips repeated requests for these IDs; an explicit user
 * refresh still probes the site and clears the entry if the novel returns.
 */
internal object RemovedNovels {
    private data class Observation(val order: Long, val removed: Boolean)

    private val observations = mutableMapOf<String, Observation>()
    private val requestOrder = java.util.concurrent.atomic.AtomicLong()
    internal fun nextRequestOrder(): Long = requestOrder.incrementAndGet()
    private val novelIdPattern = Regex("""/(?:detail|forum)/([0-9]+)(?:/|\.html|$)""")

    internal fun novelId(rawUrl: String): String? =
        novelIdPattern.find(rawUrl)?.groupValues?.getOrNull(1)?.takeIf(String::isNotBlank)

    internal fun markRemoved(url: String, order: Long = nextRequestOrder()) {
        observe(url, order, removed = true)
    }

    internal fun clearRemoved(url: String, order: Long = nextRequestOrder()) {
        observe(url, order, removed = false)
    }

    @Synchronized
    private fun observe(url: String, order: Long, removed: Boolean) {
        val id = novelId(url) ?: return
        val previous = observations[id]
        // Keep the order of a recovery too: a delayed removal must not undo it.
        if (previous == null || order > previous.order) {
            observations[id] = Observation(order, removed)
        }
    }

    @Synchronized
    fun isRemoved(url: String): Boolean = novelId(url)?.let { observations[it]?.removed } == true

    @Synchronized
    internal fun clearAll() {
        observations.clear()
    }
}
