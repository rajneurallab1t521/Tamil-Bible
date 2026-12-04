package com.tamilbible.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Query("SELECT * FROM bible_versions WHERE is_default = 1 LIMIT 1")
    fun observeDefaultVersion(): Flow<BibleVersionEntity?>

    @Query("SELECT * FROM bible_books ORDER BY canonical_order ASC")
    fun observeBooks(): Flow<List<BibleBookEntity>>

    @Query("SELECT * FROM bible_books WHERE id = :bookId LIMIT 1")
    suspend fun getBookById(bookId: Int): BibleBookEntity?

    @Query("SELECT * FROM bible_books WHERE osis_id = :osisId LIMIT 1")
    suspend fun getBookByOsisId(osisId: String): BibleBookEntity?

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE version_id = :versionId
          AND book_id = :bookId
          AND chapter_number = :chapterNumber
        ORDER BY verse_number ASC
        """,
    )
    fun observeChapterVerses(
        versionId: Int,
        bookId: Int,
        chapterNumber: Int,
    ): Flow<List<BibleVerseEntity>>

    @Query(
        """
        SELECT v.* FROM bible_verses v
        JOIN bible_verses_fts fts ON v.id = fts.rowid
        WHERE v.version_id = :versionId AND fts.verse_text MATCH :ftsQuery
        ORDER BY v.book_id ASC, v.chapter_number ASC, v.verse_number ASC
        LIMIT 100
        """,
    )
    suspend fun searchVersesFts(versionId: Int, ftsQuery: String): List<BibleVerseEntity>

    @Query("SELECT COUNT(*) FROM bible_books")
    suspend fun getBookCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: BibleVersionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BibleBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAliases(aliases: List<BibleBookAliasEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<BibleChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<BibleVerseEntity>)

    @Transaction
    suspend fun seedAll(
        version: BibleVersionEntity,
        books: List<BibleBookEntity>,
        aliases: List<BibleBookAliasEntity>,
        chapters: List<BibleChapterEntity>,
        verses: List<BibleVerseEntity>,
    ) {
        insertVersion(version)
        insertBooks(books)
        insertAliases(aliases)
        insertChapters(chapters)
        insertVerses(verses)
    }
}
