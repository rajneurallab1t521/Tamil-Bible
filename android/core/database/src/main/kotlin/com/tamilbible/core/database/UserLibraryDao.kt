package com.tamilbible.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLibraryDao {
    @Query("SELECT * FROM user_bookmarks ORDER BY created_at DESC")
    fun observeBookmarks(): Flow<List<UserBookmarkEntity>>

    @Query(
        """
        SELECT * FROM user_bookmarks
        WHERE version_id = :versionId AND book_id = :bookId
          AND chapter_number = :chapter AND verse_number = :verse
        LIMIT 1
        """,
    )
    suspend fun findBookmark(versionId: Int, bookId: Int, chapter: Int, verse: Int): UserBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: UserBookmarkEntity)

    @Query("DELETE FROM user_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query(
        """
        SELECT * FROM user_highlights
        WHERE version_id = :versionId AND book_id = :bookId AND chapter_number = :chapter
        """,
    )
    fun observeHighlightsForChapter(versionId: Int, bookId: Int, chapter: Int): Flow<List<UserHighlightEntity>>

    @Query("SELECT * FROM user_highlights ORDER BY created_at DESC")
    fun observeAllHighlights(): Flow<List<UserHighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(entity: UserHighlightEntity)

    @Query(
        """
        DELETE FROM user_highlights
        WHERE version_id = :versionId AND book_id = :bookId
          AND chapter_number = :chapter AND verse_number = :verse
        """,
    )
    suspend fun deleteHighlight(versionId: Int, bookId: Int, chapter: Int, verse: Int)

    @Query("SELECT * FROM user_notes ORDER BY updated_at DESC")
    fun observeNotes(): Flow<List<UserNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(entity: UserNoteEntity)

    @Query("DELETE FROM user_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("SELECT * FROM user_reading_history ORDER BY opened_at DESC LIMIT 30")
    fun observeHistory(): Flow<List<UserReadingHistoryEntity>>

    @Insert
    suspend fun insertHistory(entity: UserReadingHistoryEntity)

    @Query("SELECT * FROM reading_plans")
    fun observeReadingPlans(): Flow<List<ReadingPlanEntity>>

    @Query("SELECT * FROM reading_plan_days WHERE plan_id = :planId ORDER BY day_number ASC")
    fun observePlanDays(planId: Int): Flow<List<ReadingPlanDayEntity>>

    @Query("SELECT COUNT(*) FROM reading_plan_days WHERE plan_id = :planId AND is_completed = 1")
    fun observeCompletedCount(planId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM reading_plans")
    suspend fun getPlanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<ReadingPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanDays(days: List<ReadingPlanDayEntity>)

    @Query("UPDATE reading_plan_days SET is_completed = :completed WHERE id = :dayId")
    suspend fun setPlanDayCompleted(dayId: Long, completed: Boolean)
}
