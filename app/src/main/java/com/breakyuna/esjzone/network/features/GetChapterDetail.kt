package com.breakyuna.esjzone.network.features

import com.breakyuna.esjzone.data.reader.withStructuredBody
import com.breakyuna.esjzone.data.reader.ChapterBody
import com.breakyuna.esjzone.data.reader.analyseChapterContent
import com.breakyuna.esjzone.network.StructuredChapterCache
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.EsjzoneClient
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.HtmlSelector
import com.breakyuna.esjzone.network.JsoupHtmlSelector
import com.breakyuna.esjzone.network.PageCacheTtl
import com.breakyuna.esjzone.network.PageKind
import com.breakyuna.esjzone.network.NovelRemovedException
import com.breakyuna.esjzone.network.RemovedNovels
import com.breakyuna.esjzone.network.isNovelRemoved
import com.breakyuna.esjzone.network.readTextBounded
import com.breakyuna.esjzone.offline.NovelDownloadStore
import com.breakyuna.esjzone.novellibrary.component.resolveImageUrl
import com.breakyuna.esjzone.novellibrary.novel.Chapter
import com.breakyuna.esjzone.novellibrary.novel.DetailedChapter
import com.breakyuna.esjzone.novellibrary.novel.ChapterSource
import com.breakyuna.esjzone.novellibrary.novel.resolveChapterSource
import com.breakyuna.esjzone.network.external.UnsupportedExternalChapterException
import com.breakyuna.esjzone.util.AppLogger
import com.google.gson.JsonParser
import okhttp3.FormBody
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.IOException

private val chapterSelector: HtmlSelector = JsoupHtmlSelector

/** A server-side ESJ chapter gate; this is not client-side encryption. */
class ChapterPasswordRequiredException : IOException("This chapter requires an ESJ password")

/** The password is accepted only as an argument to one request and is never persisted. */
class ChapterPasswordRejectedException(message: String? = null) : IOException(
    message?.takeIf { it.isNotBlank() } ?: "Incorrect chapter password"
)

fun EsjzoneClient.getChapterDetail(
    authorization: Authorization,
    chapter: Chapter,
    preferDownloaded: Boolean = true,
    forceRefresh: Boolean = false,
    baseUrl: String? = null,
    allowAutoSolve: Boolean = true,
    onSecurityCheck: (() -> Unit)? = null,
    novelUrl: String? = null
): DetailedChapter {
    val targetUrl = baseUrl?.let { EsjzoneUrls.resolve(chapter.url, it) }
        ?: EsjzoneUrls.resolve(chapter.url)
    val source = resolveChapterSource(targetUrl)
    if (source == ChapterSource.UNSUPPORTED_EXTERNAL) throw UnsupportedExternalChapterException()

    if (preferDownloaded) {
        NovelDownloadStore.readChapter(targetUrl, novelUrl)
            ?.let { downloaded ->
            AppLogger.i("GetChapterDetail", "Using downloaded ${source.name} chapter")
            return downloaded
        }
    }

    if (source == ChapterSource.WENKU8) {
        AppLogger.i("GetChapterDetail", "Fetching WENKU8 chapter")
        return try {
            getWenkuChapter(chapter, targetUrl, forceRefresh, allowAutoSolve, onSecurityCheck)
        } catch (error: Exception) {
            NovelDownloadStore.readChapter(targetUrl, novelUrl)?.let { return it }
            throw error
        }
    }

    val cacheKey = novelDetailCacheKey(authorization, targetUrl)
    if (!forceRefresh) StructuredChapterCache.read(cacheKey, targetUrl)?.let { return it }
    val previous = StructuredChapterCache.read(cacheKey, targetUrl, Long.MAX_VALUE)
    if (preferDownloaded && !forceRefresh && previous != null && RemovedNovels.isRemoved(targetUrl)) {
        return previous
    }
    AppLogger.i("GetChapterDetail", "Fetching ESJ chapter: ${chapter.name} at $targetUrl")
    var parsedHtml: String? = null
    var parsedDetail: DetailedChapter? = null
    fun validatedDetail(html: String): DetailedChapter {
        parsedDetail?.takeIf { parsedHtml == html }?.let { return it }
        return parseChapterResponse(html, chapter, targetUrl).also {
            parsedHtml = html
            parsedDetail = it
        }
    }
    var fetchedFromNetwork = false
    val responseBody = try {
        getPage(
            authorization,
            targetUrl,
            PageCacheTtl.CHAPTER,
            forceRefresh,
            PageKind.CHAPTER,
            awaitFresh = true,
            validateBody = { html -> validatedDetail(html) },
            onNetworkResult = { fetchedFromNetwork = it }
        )
    } catch (error: Exception) {
        if (error.isNovelRemoved()) {
            if (forceRefresh || !preferDownloaded) throw error
            // getPage validates stale HTML with validatedDetail before starting the request.
            return NovelDownloadStore.readChapter(targetUrl, novelUrl)
                ?: previous ?: parsedDetail ?: throw error
        }
        NovelDownloadStore.readChapter(targetUrl, novelUrl)?.let { downloaded ->
            AppLogger.w("GetChapterDetail", "Using downloaded chapter: $targetUrl", error)
            return downloaded
        }
        throw error
    }

    val parsed = validatedDetail(responseBody)
    val detail = parsed.copy(body = parsed.body?.inheritLegacyPositions(previous?.body))
    val reference = StructuredChapterCache.write(cacheKey, responseBody, detail)
    return detail.copy(sourceCacheReference = reference, servedFromNetwork = fetchedFromNetwork)
}

private fun parseChapterResponse(html: String, chapter: Chapter, url: String): DetailedChapter {
    val document = Jsoup.parse(html, url)
    if (document.isPasswordProtectedChapter()) throw ChapterPasswordRequiredException()
    return document.toDetailedChapter(chapter, url).also {
        if (it.content.isEmpty()) throw IOException("Chapter content is empty")
    }
}

/**
 * Exchanges a user-entered password for the chapter HTML in the current ESJ cookie session.
 * Neither this function nor its callers retain the password after the request completes.
 */
fun EsjzoneClient.unlockPasswordProtectedChapter(
    authorization: Authorization,
    chapter: Chapter,
    password: String,
    baseUrl: String? = null
): DetailedChapter {
    val targetUrl = baseUrl?.let { EsjzoneUrls.resolve(chapter.url, it) }
        ?: EsjzoneUrls.resolve(chapter.url)
    if (RemovedNovels.isRemoved(targetUrl)) throw NovelRemovedException(targetUrl)
    var fetchedFromNetwork = false
    val page = getPage(
        authorization, targetUrl, PageCacheTtl.CHAPTER, forceRefresh = true, pageKind = PageKind.CHAPTER,
        allowStaleOnError = false,
        onNetworkResult = { fetchedFromNetwork = it }
    )
    val document = Jsoup.parse(page, targetUrl)
    if (!document.isPasswordProtectedChapter()) {
        return document.toDetailedChapter(chapter, targetUrl).copy(servedFromNetwork = fetchedFromNetwork)
    }

    val token = requestAuthToken(authorization, targetUrl)
        .takeIf { it.isNotBlank() }
        ?: throw IOException("Unable to request chapter authorization")
    val response = authenticatedClient(authorization).newCall(
        Request.Builder()
            .url(EsjzoneUrls.resolve("/inc/forum_pw.php", targetUrl))
            .post(FormBody.Builder().add("pw", password).build())
            .headers(headers.newBuilder()
                .add("Authorization", token)
                .add("X-Requested-With", "XMLHttpRequest")
                .build())
            .build()
    ).execute().use { reply ->
        if (!reply.isSuccessful) throw IOException("Chapter password request failed: HTTP ${reply.code}")
        reply.body?.readTextBounded().orEmpty()
    }
    val payload = runCatching { JsonParser.parseString(response).asJsonObject }.getOrNull()
        ?: throw IOException("Invalid chapter password response")
    when (payload.get("status")?.asInt) {
        206 -> throw ChapterPasswordRejectedException(payload.get("msg")?.asString)
        200 -> Unit
        else -> throw IOException("Chapter password request was rejected")
    }
    val unlockedHtml = payload.get("html")?.asString?.takeIf { it.isNotBlank() }
        ?: throw IOException("Unlocked chapter response was empty")
    val content = selectChapterContentElement(document)
        ?: throw IOException("Chapter content container was missing")
    content.html(unlockedHtml)
    if (document.isPasswordProtectedChapter()) {
        throw IOException("Chapter remained password protected")
    }
    // A previously cached password gate must not keep masking the new ESJ cookie grant.
    invalidatePage(authorization, targetUrl)
    return document.toDetailedChapter(chapter, targetUrl).copy(servedFromNetwork = true)
}

internal fun isPasswordProtectedChapterHtml(html: String, baseUrl: String = ""): Boolean =
    Jsoup.parse(html, baseUrl).isPasswordProtectedChapter()

internal fun Document.isPasswordProtectedChapter(): Boolean {
    val content = selectChapterContentElement(this) ?: return false
    return content.isPasswordGateElement()
}

private fun Element.isPasswordGateElement(): Boolean =
    selectFirst("#oops") != null &&
        selectFirst("input#pw[name=pw]") != null &&
        selectFirst(".btn-send-pw") != null

/**
 * Selects the chapter body container robustly when multiple `.forum-content`
 * blocks exist (for example, an announcement or nested banner before the body),
 * while excluding comment areas and preserving password-gate detection.
 */
internal fun selectChapterContentElement(document: Document): Element? {
    val candidates = document.select(".forum-content").filter { element ->
        !element.hasClass("comments-section") && !element.hasClass("comment") &&
            element.parents().none { it.hasClass("comments-section") || it.hasClass("comment") }
    }
    val preferred = candidates.filter { it.hasClass("mt-3") }.ifEmpty { candidates }
    val topLevel = preferred.filter { candidate ->
        candidate.parents().none { it in preferred }
    }
    if (topLevel.size == 1) return topLevel.first()
    topLevel.firstOrNull { it.isPasswordGateElement() }?.let { return it }
    return topLevel.maxByOrNull { candidate ->
        val chars = candidate.text().count { !it.isWhitespace() }
        val images = candidate.select("img").count { resolveImageUrl(it).isNotBlank() }
        chars + images * 200
    }
}

private fun Document.toDetailedChapter(chapter: Chapter, targetUrl: String): DetailedChapter {
    val contentElement = selectChapterContentElement(this)
    val parsed = if (contentElement != null) {
        analyseChapterContent(contentElement)
    } else {
        AppLogger.w("GetChapterDetail", "No content element found in chapter page: $targetUrl")
        null
    }
    val components = parsed?.components.orEmpty()

    val previousChapter = chapterSelector.first(
        this,
        "a.btn-prev, a[rel='prev'], a[data-direction='previous']"
    )
    val nextChapter = chapterSelector.first(
        this,
        "a.btn-next, a[rel='next'], a[data-direction='next']"
    )

    val previous = parseChapterNav(previousChapter, targetUrl)
    val next = parseChapterNav(nextChapter, targetUrl)

    outputSettings().prettyPrint(false)
    return DetailedChapter(
        chapter.name,
        components,
        previous,
        next,
        contentElement?.html(),
        targetUrl,
        body = parsed?.let { ChapterBody.fromBlocks(it.blocks).copy(formatting = it.formatting) }
    ).withStructuredBody()
}

private fun parseChapterNav(element: Element?, targetUrl: String): Chapter? {
    if (element == null || element.hasClass("disabled")) return null
    val rawHref = element.attr("href").trim()
    if (rawHref.isBlank() || rawHref == "#" || rawHref.startsWith("javascript:", ignoreCase = true)) {
        return null
    }
    val resolvedUrl = EsjzoneUrls.resolve(rawHref, targetUrl).takeIf { it.isNotBlank() } ?: return null
    val title = element.attr("data-title").ifBlank { element.text() }.trim()
    return Chapter(title, resolvedUrl, false)
}
