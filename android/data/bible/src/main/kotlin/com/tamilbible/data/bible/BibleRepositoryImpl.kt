package com.tamilbible.data.bible

import android.content.Context
import com.tamilbible.core.database.BibleBookEntity
import com.tamilbible.core.database.BibleDao
import com.tamilbible.core.database.BibleVerseEntity
import com.tamilbible.core.database.BibleVersionEntity
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.BibleVersion
import com.tamilbible.domain.model.SearchResult
import com.tamilbible.domain.model.Testament
import com.tamilbible.domain.repository.BibleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BibleRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bibleDao: BibleDao,
    private val seeder: AssetBibleSeeder,
) : BibleRepository {

    private val seedMutex = Mutex()

    override fun observeDefaultVersion(): Flow<BibleVersion?> =
        bibleDao.observeDefaultVersion().map { it?.toDomain() }

    override fun observeBooks(): Flow<List<BibleBook>> =
        bibleDao.observeBooks().map { list -> list.map { it.toDomain() } }

    override fun observeChapterVerses(
        versionId: Int,
        bookId: Int,
        chapterNumber: Int,
    ): Flow<List<BibleVerse>> =
        bibleDao.observeChapterVerses(versionId, bookId, chapterNumber)
            .map { list -> list.map { it.toDomain() } }

    override suspend fun getBookById(bookId: Int): BibleBook? =
        bibleDao.getBookById(bookId)?.toDomain()

    override suspend fun getBookByOsisId(osisId: String): BibleBook? =
        bibleDao.getBookByOsisId(osisId)?.toDomain()

    override suspend fun searchVerses(versionId: Int, query: String): List<SearchResult> {
        val sanitized = query.replace("\"", "").trim()
        if (sanitized.isEmpty()) return emptyList()
        val ftsQuery = "$sanitized*"
        val verses = bibleDao.searchVersesFts(versionId, ftsQuery)
        val booksById = mutableMapOf<Int, BibleBook>()
        return verses.mapNotNull { entity ->
            val book = booksById.getOrPut(entity.bookId) {
                bibleDao.getBookById(entity.bookId)?.toDomain() ?: return@mapNotNull null
            }
            SearchResult(book = book, verse = entity.toDomain())
        }
    }

    override suspend fun ensureSeeded() {
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                seeder.seedIfEmpty(context)
            }
        }
    }
}

private fun BibleVersionEntity.toDomain() = BibleVersion(
    id = id,
    code = code,
    displayNameTa = displayNameTa,
    displayNameEn = displayNameEn,
    publisher = publisher,
    copyrightNotice = copyrightNotice,
    isDefault = isDefault,
    isTestFixture = isTestFixture,
)

private fun BibleBookEntity.toDomain() = BibleBook(
    id = id,
    canonicalOrder = canonicalOrder,
    osisId = osisId,
    nameTa = nameTa,
    nameEn = nameEn,
    testament = if (testament == "OT") Testament.OT else Testament.NT,
    chapterCount = chapterCount,
)

private fun BibleVerseEntity.toDomain() = BibleVerse(
    id = id,
    versionId = versionId,
    bookId = bookId,
    chapterNumber = chapterNumber,
    verseNumber = verseNumber,
    verseText = verseText,
)

@Module
@InstallIn(SingletonComponent::class)
abstract class BibleDataModule {
    @Binds
    @Singleton
    abstract fun bindBibleRepository(impl: BibleRepositoryImpl): BibleRepository
}
