package com.breakyuna.esjzone.network.features

import android.content.Context
import com.breakyuna.esjzone.EsjzoneApplication
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.EsjzoneClient
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.PageCache
import com.breakyuna.esjzone.network.CacheDiagnostics
import com.breakyuna.esjzone.network.CacheEventType
import com.breakyuna.esjzone.network.CacheAnalysis
import com.breakyuna.esjzone.network.CacheStorageEntry
import com.breakyuna.esjzone.network.CacheLayer
import com.breakyuna.esjzone.network.CacheEventReason
import com.breakyuna.esjzone.novellibrary.data.HomeData
import com.breakyuna.esjzone.novellibrary.data.WeeklyUpdateDay
import com.breakyuna.esjzone.novellibrary.data.WeeklyPopularNovel
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovelImpl
import com.breakyuna.esjzone.util.AppLogger
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalDate

/**
 * Persistent snapshot and in-memory cache for [HomeData].
 * Enables instant, zero-wait opening of the Home tab across process restarts
 * without displaying skeleton placeholders.
 */
object HomeDataCache {

    private const val FILE_NAME = "home_data_snapshot.json"
    private val gson = Gson()
    private val ioLock = Any()

    @Volatile
    private var memorySnapshot: Pair<String, HomeData>? = null

    @Volatile
    private var storageDir: File? = null
    @Volatile private var lastAccess = 0L
    internal var activeAccountScope: () -> String? = EsjzoneClient::activeAccountScopeOrNull

    fun initialize(context: Context) {
        initializeDirectory(context.applicationContext.filesDir)
    }

    internal fun initializeDirectory(dir: File) {
        synchronized(ioLock) {
            if (storageDir != dir) {
                memorySnapshot = null
                lastAccess = 0L
            }
            storageDir = dir
            if (memorySnapshot == null) memorySnapshot = loadFromDisk(dir)
        }
    }

    private fun normalizeLegacyDomain(domain: String): String {
        val effective = domain.ifBlank { EsjzoneUrls.BaseWithoutProtocol }
        return effective.trim().lowercase().removePrefix("www.")
    }

    fun readSnapshot(authorization: Authorization): HomeData? {
        val normalizedDomain = EsjzoneClient.accountScope(authorization)
        // initialize() loaded the disk snapshot in the background. UI reads never wait for a disk write.
        val cached = memorySnapshot?.takeIf { it.first == normalizedDomain }?.second
        CacheAnalysis.lookup(CacheLayer.HOME, fresh = cached != null)
        if (cached != null) {
            lastAccess = System.currentTimeMillis()
            CacheDiagnostics.record(CacheEventType.HIT, CacheLayer.HOME, CacheEventReason.MEMORY, "home|$normalizedDomain")
        }
        return cached
    }

    /** Keep progressive results available without rewriting the complete JSON for every cover. */
    fun updateMemorySnapshot(authorization: Authorization, data: HomeData, expectedEpoch: Long = PageCache.currentEpoch) {
        val normalizedDomain = EsjzoneClient.accountScope(authorization)
        synchronized(ioLock) {
            if (expectedEpoch != PageCache.currentEpoch) {
                CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.SUPERSEDED, "home|$normalizedDomain")
                return
            }
            if (normalizedDomain != activeAccountScope()) return
            memorySnapshot = normalizedDomain to data
            CacheDiagnostics.record(CacheEventType.UPDATE, CacheLayer.HOME, CacheEventReason.MEMORY, "home|$normalizedDomain")
        }
    }

    fun writeSnapshot(
        authorization: Authorization,
        data: HomeData,
        expectedEpoch: Long = PageCache.currentEpoch,
        requireCurrentMemorySnapshot: Boolean = false
    ) {
        val normalizedDomain = EsjzoneClient.accountScope(authorization)
        if (normalizedDomain != activeAccountScope()) return
        val dir = storageDir ?: runCatching {
            EsjzoneApplication.instance.filesDir
        }.getOrNull() ?: return
        synchronized(ioLock) {
            if (expectedEpoch != PageCache.currentEpoch) {
                CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.SUPERSEDED, "home|$normalizedDomain")
                return
            }
            if (normalizedDomain != activeAccountScope()) return
            // A delayed batch must never overwrite a newer refresh or a cleared snapshot.
            if (requireCurrentMemorySnapshot && memorySnapshot?.second !== data) return
        }
        val tempFile = try {
            File.createTempFile("$FILE_NAME.", ".tmp", dir)
        } catch (e: Exception) {
            CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.WRITE_FAILED, "home|$normalizedDomain")
            AppLogger.w("HomeDataCache", "Failed to write home data snapshot", e)
            return
        }
        try {
            val json = gson.toJson(data.toSnapshot(normalizedDomain))
            tempFile.writeText(json, StandardCharsets.UTF_8)
            synchronized(ioLock) {
                if (expectedEpoch != PageCache.currentEpoch) {
                    CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.SUPERSEDED, "home|$normalizedDomain")
                    return
                }
                if (normalizedDomain != activeAccountScope()) return
                if (storageDir != null && storageDir != dir) return
                if (requireCurrentMemorySnapshot && memorySnapshot?.second !== data) return
                val targetFile = File(dir, FILE_NAME)
                try {
                    Files.move(
                        tempFile.toPath(),
                        targetFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                    )
                } catch (_: Exception) {
                    Files.move(
                        tempFile.toPath(),
                        targetFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                    )
                }
                memorySnapshot = normalizedDomain to data
                CacheDiagnostics.record(CacheEventType.UPDATE, CacheLayer.HOME, CacheEventReason.STORED,
                    "home|$normalizedDomain", bytes = targetFile.length())
            }
        } catch (e: Exception) {
            CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.WRITE_FAILED, "home|$normalizedDomain")
            AppLogger.w("HomeDataCache", "Failed to write home data snapshot", e)
        } finally {
            tempFile.delete()
        }
    }

    internal fun storageEntries(): List<CacheStorageEntry> = synchronized(ioLock) {
        val file = storageDir?.let { File(it, FILE_NAME) } ?: return@synchronized emptyList()
        if (!file.isFile) return@synchronized emptyList()
        val length = file.length()
        val modified = file.lastModified()
        val accessed = maxOf(lastAccess, modified)
        val snapshot = memorySnapshot
        listOf(CacheStorageEntry(length, accessed) {
            synchronized(ioLock) {
                if (!file.isFile || file.length() != length || file.lastModified() != modified ||
                    lastAccess > accessed || memorySnapshot !== snapshot) false
                else if (file.delete()) {
                    memorySnapshot = null
                    CacheDiagnostics.record(CacheEventType.EVICT, CacheLayer.HOME, CacheEventReason.CAPACITY, bytes = length)
                    true
                } else {
                    CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.DELETE_FAILED)
                    false
                }
            }
        })
    }

    fun clearSnapshot() {
        synchronized(ioLock) {
            val cacheKey = memorySnapshot?.first?.let { "home|$it" }
            if (memorySnapshot != null) {
                CacheDiagnostics.record(CacheEventType.EVICT, CacheLayer.HOME, CacheEventReason.CLEARED, cacheKey)
            }
            memorySnapshot = null
            val dir = storageDir ?: EsjzoneApplication.instance.filesDir
            val targets = buildSet {
                add(FILE_NAME)
                add("$FILE_NAME.tmp")
                dir.listFiles().orEmpty().forEach { candidate ->
                    if (candidate.name.startsWith("$FILE_NAME.") && candidate.name.endsWith(".tmp")) {
                        add(candidate.name)
                    }
                }
            }
            targets.forEach { name ->
                val file = File(dir, name)
                val length = file.length()
                if (file.delete()) {
                    CacheDiagnostics.record(CacheEventType.EVICT, CacheLayer.HOME, CacheEventReason.CLEARED,
                        cacheKey, bytes = length)
                } else if (file.exists()) {
                    CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.DELETE_FAILED, cacheKey)
                    throw java.io.IOException("Unable to delete home snapshot")
                }
            }
        }
    }

    private fun loadFromDisk(dir: File): Pair<String, HomeData>? {
        val file = File(dir, FILE_NAME)
        if (!file.isFile) return null
        return try {
            val json = file.readText(StandardCharsets.UTF_8)
            val snapshot = gson.fromJson(json, HomeDataSnapshot::class.java)
            val data = snapshot?.toHomeData() ?: return null
            val domain = snapshot.domain?.takeIf(String::isNotBlank)?.let { stored ->
                if (stored.startsWith("account:shared:")) stored else normalizeLegacyDomain(stored)
            } ?: normalizeLegacyDomain("")
            domain to data
        } catch (e: Exception) {
            CacheDiagnostics.record(CacheEventType.FAILURE, CacheLayer.HOME, CacheEventReason.READ_FAILED)
            AppLogger.w("HomeDataCache", "Failed to read home data snapshot", e)
            if (runCatching { file.delete() }.getOrDefault(false)) {
                CacheDiagnostics.record(CacheEventType.EVICT, CacheLayer.HOME, CacheEventReason.INVALID_DATA)
            }
            null
        }
    }

    private fun HomeData.toSnapshot(domain: String): HomeDataSnapshot = HomeDataSnapshot(
        domain = domain,
        recentlyUpdateTranslated = recentlyUpdateTranslated.map(::toImpl),
        recentlyUpdateOriginal = recentlyUpdateOriginal.map(::toImpl),
        recentlyUpdateTranslatedR18 = recentlyUpdateTranslatedR18.map(::toImpl),
        recentlyUpdateOriginalR18 = recentlyUpdateOriginalR18.map(::toImpl),
        recommendation = recommendation.map(::toImpl),
        weeklyPopular = weeklyPopular,
        weeklyUpdates = weeklyUpdates.map { day ->
            WeeklyUpdateDaySnapshot(
                dateString = day.date.toString(),
                novels = day.novels.map(::toImpl)
            )
        }
    )

    private fun toImpl(novel: CoveredNovel): CoveredNovelImpl =
        (novel as? CoveredNovelImpl) ?: CoveredNovelImpl(
            coverUrl = novel.coverUrl,
            name = novel.name,
            url = novel.url,
            views = novel.views,
            likes = novel.likes,
            isAdult = novel.isAdult,
            latestTitle = novel.latestTitle,
            latestUrl = novel.latestUrl,
            author = novel.author,
            authorUrl = novel.authorUrl,
            words = novel.words,
            articleCount = novel.articleCount,
            discussionCount = novel.discussionCount
        )
}

internal data class HomeDataSnapshot(
    @SerializedName("domain")
    val domain: String? = null,
    @SerializedName("recentlyUpdateTranslated")
    val recentlyUpdateTranslated: List<CoveredNovelImpl>? = null,
    @SerializedName("recentlyUpdateOriginal")
    val recentlyUpdateOriginal: List<CoveredNovelImpl>? = null,
    @SerializedName("recentlyUpdateTranslatedR18")
    val recentlyUpdateTranslatedR18: List<CoveredNovelImpl>? = null,
    @SerializedName("recentlyUpdateOriginalR18")
    val recentlyUpdateOriginalR18: List<CoveredNovelImpl>? = null,
    @SerializedName("recommendation")
    val recommendation: List<CoveredNovelImpl>? = null,
    @SerializedName("weeklyUpdates")
    val weeklyUpdates: List<WeeklyUpdateDaySnapshot>? = null,
    // Nullable keeps Gson snapshots written before this field was introduced readable.
    @SerializedName("weeklyPopular")
    val weeklyPopular: List<WeeklyPopularNovel>? = null
) {
    fun toHomeData(): HomeData {
        val parsedWeekly = weeklyUpdates.orEmpty().mapNotNull { daySnapshot ->
            val dateStr = daySnapshot.dateString ?: return@mapNotNull null
            val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@mapNotNull null
            WeeklyUpdateDay(date, daySnapshot.novels.orEmpty())
        }
        return HomeData(
            recentlyUpdateTranslated = recentlyUpdateTranslated.orEmpty(),
            recentlyUpdateOriginal = recentlyUpdateOriginal.orEmpty(),
            recentlyUpdateTranslatedR18 = recentlyUpdateTranslatedR18.orEmpty(),
            recentlyUpdateOriginalR18 = recentlyUpdateOriginalR18.orEmpty(),
            recommendation = recommendation.orEmpty(),
            weeklyUpdates = parsedWeekly,
            weeklyPopular = weeklyPopular.orEmpty()
        )
    }
}

internal data class WeeklyUpdateDaySnapshot(
    @SerializedName("dateString")
    val dateString: String? = null,
    @SerializedName("novels")
    val novels: List<CoveredNovelImpl>? = null
)
