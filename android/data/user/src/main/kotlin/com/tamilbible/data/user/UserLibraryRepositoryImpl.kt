package com.tamilbible.data.user

import com.tamilbible.core.database.ReadingPlanDayEntity
import com.tamilbible.core.database.ReadingPlanEntity
import com.tamilbible.core.database.UserBookmarkEntity
import com.tamilbible.core.database.UserHighlightEntity
import com.tamilbible.core.database.UserLibraryDao
import com.tamilbible.core.database.UserNoteEntity
import com.tamilbible.core.database.UserReadingHistoryEntity
import com.tamilbible.domain.user.Bookmark
import com.tamilbible.domain.user.Highlight
import com.tamilbible.domain.user.ReadingHistoryEntry
import com.tamilbible.domain.user.ReadingPlan
import com.tamilbible.domain.user.ReadingPlanDay
import com.tamilbible.domain.user.UserLibraryRepository
import com.tamilbible.domain.user.UserNote
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLibraryRepositoryImpl @Inject constructor(
    private val dao: UserLibraryDao,
) : UserLibraryRepository {

    override fun observeBookmarks(): Flow<List<Bookmark>> =
        dao.observeBookmarks().map { list ->
            list.map {
                Bookmark(
                    id = it.id,
                    versionId = it.versionId,
                    bookId = it.bookId,
                    bookNameTa = it.bookNameTa,
                    chapterNumber = it.chapterNumber,
                    verseNumber = it.verseNumber,
                    createdAt = it.createdAt,
                )
            }
        }

    override fun observeHighlightsForChapter(
        versionId: Int,
        bookId: Int,
        chapterNumber: Int,
    ): Flow<List<Highlight>> =
        dao.observeHighlightsForChapter(versionId, bookId, chapterNumber).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllHighlights(): Flow<List<Highlight>> =
        dao.observeAllHighlights().map { list -> list.map { it.toDomain() } }

    override fun observeNotes(): Flow<List<UserNote>> =
        dao.observeNotes().map { list ->
            list.map {
                UserNote(
                    id = it.id,
                    versionId = it.versionId,
                    bookId = it.bookId,
                    bookNameTa = it.bookNameTa,
                    chapterNumber = it.chapterNumber,
                    verseNumber = it.verseNumber,
                    noteText = it.noteText,
                    updatedAt = it.updatedAt,
                )
            }
        }

    override fun observeHistory(): Flow<List<ReadingHistoryEntry>> =
        dao.observeHistory().map { list ->
            list.map {
                ReadingHistoryEntry(
                    id = it.id,
                    bookId = it.bookId,
                    bookNameTa = it.bookNameTa,
                    chapterNumber = it.chapterNumber,
                    openedAt = it.openedAt,
                )
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeReadingPlans(): Flow<List<ReadingPlan>> =
        dao.observeReadingPlans().flatMapLatest { plans ->
            if (plans.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(plans.map { plan ->
                    dao.observeCompletedCount(plan.id).map { completed ->
                        ReadingPlan(
                            id = plan.id,
                            titleTa = plan.titleTa,
                            titleEn = plan.titleEn,
                            totalDays = plan.totalDays,
                            completedDays = completed,
                        )
                    }
                }) { it.toList() }
            }
        }

    override fun observePlanDays(planId: Int): Flow<List<ReadingPlanDay>> =
        dao.observePlanDays(planId).map { list ->
            list.map {
                ReadingPlanDay(
                    id = it.id,
                    planId = it.planId,
                    dayNumber = it.dayNumber,
                    bookId = it.bookId,
                    bookNameTa = it.bookNameTa,
                    chapterNumber = it.chapterNumber,
                    isCompleted = it.isCompleted,
                )
            }
        }

    override suspend fun toggleBookmark(
        versionId: Int,
        bookId: Int,
        bookNameTa: String,
        chapter: Int,
        verse: Int,
    ) {
        val existing = dao.findBookmark(versionId, bookId, chapter, verse)
        if (existing != null) {
            dao.deleteBookmarkById(existing.id)
        } else {
            dao.insertBookmark(
                UserBookmarkEntity(
                    versionId = versionId,
                    bookId = bookId,
                    bookNameTa = bookNameTa,
                    chapterNumber = chapter,
                    verseNumber = verse,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun setHighlight(
        versionId: Int,
        bookId: Int,
        bookNameTa: String,
        chapter: Int,
        verse: Int,
        colorHex: String?,
    ) {
        if (colorHex == null) {
            dao.deleteHighlight(versionId, bookId, chapter, verse)
        } else {
            dao.upsertHighlight(
                UserHighlightEntity(
                    versionId = versionId,
                    bookId = bookId,
                    bookNameTa = bookNameTa,
                    chapterNumber = chapter,
                    verseNumber = verse,
                    colorHex = colorHex,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun saveNote(
        versionId: Int,
        bookId: Int,
        bookNameTa: String,
        chapter: Int,
        verse: Int,
        noteText: String,
    ) {
        val trimmed = noteText.trim()
        if (trimmed.isEmpty()) return
        dao.insertNote(
            UserNoteEntity(
                versionId = versionId,
                bookId = bookId,
                bookNameTa = bookNameTa,
                chapterNumber = chapter,
                verseNumber = verse,
                noteText = trimmed,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteNote(noteId: Long) {
        dao.deleteNoteById(noteId)
    }

    override suspend fun recordHistory(bookId: Int, bookNameTa: String, chapter: Int) {
        dao.insertHistory(
            UserReadingHistoryEntity(
                bookId = bookId,
                bookNameTa = bookNameTa,
                chapterNumber = chapter,
                openedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun setPlanDayCompleted(dayId: Long, completed: Boolean) {
        dao.setPlanDayCompleted(dayId, completed)
    }

    override suspend fun ensurePlansSeeded() {
        if (dao.getPlanCount() > 0) return
        val plan = ReadingPlanEntity(
            id = 1,
            titleTa = "நற்செய்தி 3-நாள் வாசிப்புத் திட்டம்",
            titleEn = "3-Day Gospel Starter Plan",
            totalDays = 3,
        )
        val days = listOf(
            ReadingPlanDayEntity(planId = 1, dayNumber = 1, bookId = 43, bookNameTa = "யோவான்", chapterNumber = 1),
            ReadingPlanDayEntity(planId = 1, dayNumber = 2, bookId = 43, bookNameTa = "யோவான்", chapterNumber = 2),
            ReadingPlanDayEntity(planId = 1, dayNumber = 3, bookId = 43, bookNameTa = "யோவான்", chapterNumber = 3),
        )
        dao.insertPlans(listOf(plan))
        dao.insertPlanDays(days)
    }
}

private fun UserHighlightEntity.toDomain() = Highlight(
    id = id,
    versionId = versionId,
    bookId = bookId,
    bookNameTa = bookNameTa,
    chapterNumber = chapterNumber,
    verseNumber = verseNumber,
    colorHex = colorHex,
    createdAt = createdAt,
)

@Module
@InstallIn(SingletonComponent::class)
abstract class UserDataModule {
    @Binds
    @Singleton
    abstract fun bindUserLibraryRepository(impl: UserLibraryRepositoryImpl): UserLibraryRepository
}
