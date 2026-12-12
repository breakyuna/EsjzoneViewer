package com.breakyuna.esjzone.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.breakyuna.esjzone.database.entity.BookshelfEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface BookshelfDao {

    @Query("SELECT * FROM bookshelf WHERE trim(title) = '' OR trim(title) = novel_id OR trim(title) = url OR title LIKE '%/detail/%' OR title LIKE '%/forum/%'")
    suspend fun titleRepairCandidates(): List<BookshelfEntry>

    @Query(
        "SELECT * FROM bookshelf WHERE scope = :scope AND visible = 1 " +
            "ORDER BY added_at DESC"
    )
    fun observeVisible(scope: String): Flow<List<BookshelfEntry>>

    @Query("SELECT * FROM bookshelf WHERE scope = :scope ORDER BY added_at DESC")
    suspend fun getAll(scope: String): List<BookshelfEntry>

    @Query("SELECT * FROM bookshelf")
    suspend fun getAllEntries(): List<BookshelfEntry>

    @Query("SELECT * FROM bookshelf WHERE (:novelId != '' AND novel_id = :novelId) OR book_key = :bookKey")
    suspend fun forNovel(novelId: String, bookKey: String): List<BookshelfEntry>

    @Query("UPDATE bookshelf SET title = :name WHERE scope = :scope AND book_key = :bookKey AND title = :previous")
    suspend fun repairNovelName(scope: String, bookKey: String, previous: String, name: String)

    @Query(
        "UPDATE bookshelf SET title = :title WHERE scope = :scope AND book_key = :bookKey " +
            "AND visible = 1 AND sync_state != 'PENDING_REMOVE' AND :title != '' AND title != :title"
    )
    suspend fun updateTitleIfChanged(scope: String, bookKey: String, title: String): Int

    /** Cover files are shared across accounts and mirrors. */
    @Query("SELECT * FROM bookshelf WHERE visible = 1 AND cover_url != ''")
    suspend fun getAllVisibleWithCovers(): List<BookshelfEntry>

    @Query("SELECT * FROM bookshelf WHERE scope = :scope AND book_key = :bookKey LIMIT 1")
    fun observe(scope: String, bookKey: String): Flow<BookshelfEntry?>

    @Query("SELECT * FROM bookshelf WHERE scope = :scope AND book_key = :bookKey LIMIT 1")
    suspend fun find(scope: String, bookKey: String): BookshelfEntry?

    @Query(
        "SELECT * FROM bookshelf WHERE book_key = :bookKey AND cover_url != '' " +
            "ORDER BY added_at DESC LIMIT 1"
    )
    suspend fun findAnyWithCover(bookKey: String): BookshelfEntry?

    @Query("SELECT * FROM bookshelf WHERE book_key IN (:keys) AND cover_url != '' ORDER BY added_at ASC")
    suspend fun withCoversForKeys(keys: List<String>): List<BookshelfEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: BookshelfEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<BookshelfEntry>)

    /** Persists a batch of removal intents atomically before one sync pass. */
    @Transaction
    suspend fun upsertRemovalIntents(entries: List<BookshelfEntry>) {
        upsertAll(entries)
    }

    /** Imports must never replace a concurrent local intent. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(entry: BookshelfEntry): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIfAbsent(entries: List<BookshelfEntry>): List<Long>

    @Query(
        "UPDATE bookshelf SET sync_state = :state, visible = :visible, " +
            "retry_count = :retryCount, last_error = :lastError " +
            "WHERE scope = :scope AND book_key = :bookKey AND operation_version = :version"
    )
    suspend fun updateStateIfVersion(
        scope: String,
        bookKey: String,
        version: Long,
        state: String,
        visible: Boolean,
        retryCount: Int = 0,
        lastError: String? = null
    ): Int

    @Query(
        "UPDATE bookshelf SET retry_count = retry_count + 1, last_error = :lastError " +
            "WHERE scope = :scope AND book_key = :bookKey AND operation_version = :version"
    )
    suspend fun markRetry(scope: String, bookKey: String, version: Long, lastError: String?): Int

    @Query(
        "UPDATE bookshelf SET sync_state = 'FAILED', retry_count = retry_count + 1, last_error = :lastError " +
            "WHERE scope = :scope AND book_key = :bookKey AND operation_version = :version"
    )
    suspend fun markFailed(scope: String, bookKey: String, version: Long, lastError: String?): Int

    @Query(
        "UPDATE bookshelf SET sync_state = CASE WHEN visible = 1 THEN 'PENDING_ADD' ELSE 'PENDING_REMOVE' END, " +
            "retry_count = 0, last_error = NULL " +
            "WHERE scope = :scope AND sync_state = 'FAILED'"
    )
    suspend fun resetFailedIntents(scope: String): Int

    @Query("SELECT COUNT(*) FROM bookshelf WHERE scope = :scope AND sync_state = 'FAILED'")
    suspend fun countFailed(scope: String): Int

    @Query("SELECT COUNT(*) FROM bookshelf WHERE scope = :scope")
    suspend fun count(scope: String): Int

    @Query("UPDATE OR IGNORE bookshelf SET scope = :newScope WHERE scope = :oldScope")
    suspend fun moveLegacyRows(oldScope: String, newScope: String): Int

    @Query("DELETE FROM bookshelf WHERE scope = :oldScope AND book_key IN " +
        "(SELECT book_key FROM bookshelf WHERE scope = :newScope)")
    suspend fun removeMigratedDuplicates(oldScope: String, newScope: String)

    @Transaction
    suspend fun migrateScope(oldScope: String, newScope: String): Int {
        if (oldScope == newScope) return 0
        val moved = moveLegacyRows(oldScope, newScope)
        // Existing entries in the active account retain their local intent.
        removeMigratedDuplicates(oldScope, newScope)
        return moved
    }

    @Query(
        "UPDATE bookshelf SET title = CASE WHEN :title != '' AND :title != novel_id AND :title != url AND :title != book_key AND (TRIM(title) = '' OR title = novel_id OR title = url OR title = book_key) THEN :title ELSE title END, " +
            "author = CASE WHEN author = '' THEN :author ELSE author END, " +
            "cover_url = CASE WHEN cover_url = '' THEN :coverUrl ELSE cover_url END, " +
            "is_adult = CASE WHEN :isAdult = 1 THEN 1 ELSE is_adult END " +
            "WHERE scope = :scope AND book_key = :bookKey AND sync_state != 'PENDING_REMOVE'"
    )
    suspend fun supplementMetadata(
        scope: String,
        bookKey: String,
        title: String,
        author: String,
        coverUrl: String,
        isAdult: Boolean
    )

    @Query(
        "UPDATE bookshelf SET cover_url = '' WHERE scope = :scope AND book_key = :bookKey " +
            "AND visible = 1 AND cover_url = :oldCover"
    )
    suspend fun clearCoverIfCurrent(scope: String, bookKey: String, oldCover: String): Int

    @Query(
        "UPDATE bookshelf SET cover_url = :coverUrl " +
            "WHERE scope = :scope AND book_key = :bookKey AND sync_state != 'PENDING_REMOVE' " +
            "AND :coverUrl != '' AND cover_url != :coverUrl"
    )
    suspend fun updateCoverIfChanged(scope: String, bookKey: String, coverUrl: String): Int

    @Query(
        "UPDATE bookshelf SET latest_chapter_title = :latestTitle, latest_chapter_url = :latestUrl, " +
            "remote_last_viewed_title = :lastViewed, remote_updated_at = :updatedAt, " +
            "latest_fingerprint = :fingerprint, has_update = :hasUpdate " +
            "WHERE scope = :scope AND book_key = :bookKey AND sync_state != 'PENDING_REMOVE'"
    )
    suspend fun updateRemoteStatus(
        scope: String,
        bookKey: String,
        latestTitle: String,
        latestUrl: String,
        lastViewed: String,
        updatedAt: String,
        fingerprint: String,
        hasUpdate: Boolean
    ): Int

    @Query("UPDATE bookshelf SET has_update = 0 WHERE scope = :scope AND latest_fingerprint = :fingerprint AND has_update = 1")
    suspend fun clearUpdateForFingerprint(scope: String, fingerprint: String): Int

    @Query("DELETE FROM bookshelf WHERE scope = :scope AND book_key = :bookKey AND operation_version = :version")
    suspend fun deleteIfVersion(scope: String, bookKey: String, version: Long): Int
}
