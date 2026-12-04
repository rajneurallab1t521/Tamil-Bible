package com.tamilbible.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bible_versions",
    indices = [Index(value = ["code"], unique = true)],
)
data class BibleVersionEntity(
    @PrimaryKey val id: Int,
    val code: String,
    @ColumnInfo(name = "display_name_ta") val displayNameTa: String,
    @ColumnInfo(name = "display_name_en") val displayNameEn: String,
    val publisher: String,
    @ColumnInfo(name = "copyright_notice") val copyrightNotice: String,
    @ColumnInfo(name = "is_default") val isDefault: Boolean,
    @ColumnInfo(name = "is_test_fixture") val isTestFixture: Boolean = false,
)

@Entity(
    tableName = "bible_books",
    indices = [
        Index(value = ["canonical_order"], unique = true),
        Index(value = ["osis_id"], unique = true),
    ],
)
data class BibleBookEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "canonical_order") val canonicalOrder: Int,
    @ColumnInfo(name = "osis_id") val osisId: String,
    @ColumnInfo(name = "name_ta") val nameTa: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    val testament: String, // "OT" or "NT"
    @ColumnInfo(name = "chapter_count") val chapterCount: Int,
)

@Entity(
    tableName = "bible_book_aliases",
    foreignKeys = [
        ForeignKey(
            entity = BibleBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["book_id"]), Index(value = ["alias"])],
)
data class BibleBookAliasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    val alias: String,
    val language: String,
    @ColumnInfo(name = "alias_type") val aliasType: String,
)

@Entity(
    tableName = "bible_chapters",
    foreignKeys = [
        ForeignKey(
            entity = BibleVersionEntity::class,
            parentColumns = ["id"],
            childColumns = ["version_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = BibleBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["version_id", "book_id", "chapter_number"], unique = true),
        Index(value = ["book_id"]),
    ],
)
data class BibleChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "version_id") val versionId: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "verse_count") val verseCount: Int,
)

@Entity(
    tableName = "bible_verses",
    foreignKeys = [
        ForeignKey(
            entity = BibleVersionEntity::class,
            parentColumns = ["id"],
            childColumns = ["version_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = BibleBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["version_id", "book_id", "chapter_number", "verse_number"], unique = true),
        Index(value = ["book_id"]),
    ],
)
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "version_id") val versionId: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "verse_number") val verseNumber: Int,
    @ColumnInfo(name = "verse_text") val verseText: String,
)

@Fts4(contentEntity = BibleVerseEntity::class)
@Entity(tableName = "bible_verses_fts")
data class BibleVerseFtsEntity(
    @ColumnInfo(name = "verse_text") val verseText: String,
)
