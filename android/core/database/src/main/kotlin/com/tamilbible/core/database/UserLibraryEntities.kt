package com.tamilbible.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_bookmarks",
    indices = [Index(value = ["version_id", "book_id", "chapter_number", "verse_number"], unique = true)],
)
data class UserBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "version_id") val versionId: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "book_name_ta") val bookNameTa: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "verse_number") val verseNumber: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "user_highlights",
    indices = [Index(value = ["version_id", "book_id", "chapter_number", "verse_number"], unique = true)],
)
data class UserHighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "version_id") val versionId: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "book_name_ta") val bookNameTa: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "verse_number") val verseNumber: Int,
    @ColumnInfo(name = "color_hex") val colorHex: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(tableName = "user_notes")
data class UserNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "version_id") val versionId: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "book_name_ta") val bookNameTa: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "verse_number") val verseNumber: Int,
    @ColumnInfo(name = "note_text") val noteText: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(tableName = "user_reading_history")
data class UserReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "book_name_ta") val bookNameTa: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "opened_at") val openedAt: Long,
)

@Entity(tableName = "reading_plans")
data class ReadingPlanEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "title_ta") val titleTa: String,
    @ColumnInfo(name = "title_en") val titleEn: String,
    @ColumnInfo(name = "total_days") val totalDays: Int,
)

@Entity(tableName = "reading_plan_days")
data class ReadingPlanDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "plan_id") val planId: Int,
    @ColumnInfo(name = "day_number") val dayNumber: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "book_name_ta") val bookNameTa: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,
)
