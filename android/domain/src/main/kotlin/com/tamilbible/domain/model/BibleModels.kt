package com.tamilbible.domain.model

enum class Testament {
    OT,
    NT,
}

data class BibleVersion(
    val id: Int,
    val code: String,
    val displayNameTa: String,
    val displayNameEn: String,
    val publisher: String,
    val copyrightNotice: String,
    val isDefault: Boolean,
    val isTestFixture: Boolean = false,
)

data class BibleBook(
    val id: Int,
    val canonicalOrder: Int,
    val osisId: String,
    val nameTa: String,
    val nameEn: String,
    val testament: Testament,
    val chapterCount: Int,
)

data class BibleVerse(
    val id: Long,
    val versionId: Int,
    val bookId: Int,
    val chapterNumber: Int,
    val verseNumber: Int,
    val verseText: String,
)

data class ReadingPosition(
    val versionId: Int = 1,
    val bookId: Int = 43, // John
    val chapterNumber: Int = 3,
    val verseNumber: Int = 1,
)

data class SearchResult(
    val book: BibleBook,
    val verse: BibleVerse,
)
