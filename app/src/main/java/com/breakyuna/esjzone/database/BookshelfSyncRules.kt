package com.breakyuna.esjzone.database

import com.breakyuna.esjzone.database.entity.BookshelfEntry
import com.breakyuna.esjzone.database.entity.BookshelfSyncState
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel

/** Pure merge rules kept separate from Room/network code for regression tests. */
object BookshelfSyncRules {
    internal fun canSeedFavorite(remoteFavorite: Boolean, hasLocalIntent: Boolean): Boolean =
        remoteFavorite && !hasLocalIntent


    /** Local rows are retained; tombstones are the only rows excluded from import. */
    fun mergedVisibleKeys(
        localKeys: Set<String>,
        remoteKeys: Set<String>,
        tombstoneKeys: Set<String>
    ): Set<String> = (localKeys + remoteKeys) - tombstoneKeys

    fun shouldImport(remoteKey: String, localKeys: Set<String>, tombstoneKeys: Set<String>): Boolean =
        remoteKey !in localKeys && remoteKey !in tombstoneKeys

    /**
     * A removal processed during a sync must stay excluded for that same
     * remote snapshot, even after its tombstone is physically deleted.
     */
    fun excludedImportKeys(
        initialTombstoneKeys: Set<String>,
        processedRemovalKeys: Set<String>
    ): Set<String> = initialTombstoneKeys + processedRemovalKeys

    /** A network response may mutate a row only if it belongs to the current intent. */
    fun shouldApplyResponse(currentVersion: Long, responseVersion: Long): Boolean =
        currentVersion == responseVersion

    internal fun remoteStatusChange(current: BookshelfEntry, remote: FavoriteNovel): BookshelfEntry? {
        if (current.syncState == BookshelfSyncState.PENDING_REMOVE) return null
        val url = remote.latestUrl.orEmpty()
        val title = remote.latestTitle.orEmpty()
        val viewed = remote.remoteLastViewedTitle.orEmpty()
        val updatedAt = remote.remoteUpdatedAt.orEmpty()
        val fingerprint = EsjzoneUrls.canonicalPageKey(url).ifBlank {
            "$title|$updatedAt".takeUnless { it == "|" }.orEmpty()
        }.ifBlank { current.latestFingerprint }
        if (current.latestChapterUrl == url && current.latestChapterTitle == title &&
            current.remoteLastViewedTitle == viewed && current.remoteUpdatedAt == updatedAt &&
            current.latestFingerprint == fingerprint) return null
        return current.copy(
            latestChapterUrl = url, latestChapterTitle = title, remoteLastViewedTitle = viewed,
            remoteUpdatedAt = updatedAt, latestFingerprint = fingerprint,
            hasUpdate = current.hasUpdate || (current.latestFingerprint.isNotBlank() && current.latestFingerprint != fingerprint)
        )
    }

    fun deduplicateRemoteKeys(keys: Iterable<String>): List<String> =
        keys.map { it.trim() }.filter { it.isNotBlank() }.distinct()
}
