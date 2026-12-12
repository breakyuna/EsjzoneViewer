package com.breakyuna.esjzone

import com.breakyuna.esjzone.database.BookshelfSyncRules
import com.breakyuna.esjzone.database.entity.BookshelfEntry
import com.breakyuna.esjzone.database.entity.BookshelfSyncState
import com.breakyuna.esjzone.novellibrary.novel.FavoriteNovel
import org.junit.Assert.*
import org.junit.Test

class BookshelfSyncRulesTest {
    @Test fun staleFavoriteCannotRecreateARemovedLocalRow() {
        assertTrue(BookshelfSyncRules.canSeedFavorite(remoteFavorite = true, hasLocalIntent = false))
        assertFalse(BookshelfSyncRules.canSeedFavorite(remoteFavorite = true, hasLocalIntent = true))
        assertFalse(BookshelfSyncRules.canSeedFavorite(remoteFavorite = false, hasLocalIntent = false))
    }

    @Test fun skipsUnchangedRowsAndPreservesLocalReadAndRemoveIntent() {
        val local = BookshelfEntry("scope", "book", "42", "/detail/42.html", "书")
        val remote = FavoriteNovel("书", local.url, latestTitle = "第一章", latestUrl = "/forum/42/1.html")
        val first = requireNotNull(BookshelfSyncRules.remoteStatusChange(local, remote))
        assertFalse(first.hasUpdate)
        assertNull(BookshelfSyncRules.remoteStatusChange(first, remote))
        val next = remote.copy(latestTitle = "第二章", latestUrl = "/forum/42/2.html")
        val changed = requireNotNull(BookshelfSyncRules.remoteStatusChange(first, next))
        assertTrue(changed.hasUpdate)
        assertNull(BookshelfSyncRules.remoteStatusChange(changed.copy(hasUpdate = false), next))
        assertTrue(requireNotNull(BookshelfSyncRules.remoteStatusChange(changed,
            next.copy(remoteLastViewedTitle = "第一章"))).hasUpdate)
        assertNull(BookshelfSyncRules.remoteStatusChange(first.copy(syncState = BookshelfSyncState.PENDING_REMOVE), next))
    }
}
