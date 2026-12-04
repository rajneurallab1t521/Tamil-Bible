package com.tamilbible.domain.user

import kotlinx.coroutines.flow.Flow

data class Bookmark(
    val id: Long = 0,
    val versionId: Int,
    val bookId: Int,
    val bookNameTa: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val createdAt: Long,
)

data class Highlight(
    val id: Long = 0,
    val versionId: Int,
    val bookId: Int,
    val bookNameTa: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val colorHex: String,
    val createdAt: Long,
)

data class UserNote(
    val id: Long = 0,
    val versionId: Int,
    val bookId: Int,
    val bookNameTa: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val noteText: String,
    val updatedAt: Long,
)

data class ReadingHistoryEntry(
    val id: Long = 0,
    val bookId: Int,
    val bookNameTa: String,
    val chapterNumber: Int,
    val openedAt: Long,
)

data class ReadingPlanDay(
    val id: Long = 0,
    val planId: Int,
    val dayNumber: Int,
    val bookId: Int,
    val bookNameTa: String,
    val chapterNumber: Int,
    val isCompleted: Boolean,
)

data class ReadingPlan(
    val id: Int,
    val titleTa: String,
    val titleEn: String,
    val totalDays: Int,
    val completedDays: Int,
)

interface UserLibraryRepository {
    fun observeBookmarks(): Flow<List<Bookmark>>
    fun observeHighlightsForChapter(versionId: Int, bookId: Int, chapterNumber: Int): Flow<List<Highlight>>
    fun observeAllHighlights(): Flow<List<Highlight>>
    fun observeNotes(): Flow<List<UserNote>>
    fun observeHistory(): Flow<List<ReadingHistoryEntry>>
    fun observeReadingPlans(): Flow<List<ReadingPlan>>
    fun observePlanDays(planId: Int): Flow<List<ReadingPlanDay>>

    suspend fun toggleBookmark(versionId: Int, bookId: Int, bookNameTa: String, chapter: Int, verse: Int)
    suspend fun setHighlight(versionId: Int, bookId: Int, bookNameTa: String, chapter: Int, verse: Int, colorHex: String?)
    suspend fun saveNote(versionId: Int, bookId: Int, bookNameTa: String, chapter: Int, verse: Int, noteText: String)
    suspend fun deleteNote(noteId: Long)
    suspend fun recordHistory(bookId: Int, bookNameTa: String, chapter: Int)
    suspend fun setPlanDayCompleted(dayId: Long, completed: Boolean)
    suspend fun ensurePlansSeeded()
}
