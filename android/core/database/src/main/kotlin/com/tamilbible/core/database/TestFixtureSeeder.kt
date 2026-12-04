package com.tamilbible.core.database

/**
 * Synthetic UI test fixture used ONLY until written licensing for the
 * contemporary Tamil Bible edition is confirmed.
 * Do NOT present this fixture as authentic Scripture.
 */
object TestFixtureSeeder {
    suspend fun seedIfEmpty(dao: BibleDao) {
        if (dao.getBookCount() > 0) return

        val version = BibleVersionEntity(
            id = 1,
            code = "TEST_FIXTURE_TA",
            displayNameTa = "சோதனைப் பதிப்பு (Test Fixture)",
            displayNameEn = "Test Fixture Edition (Non-Scripture)",
            publisher = "Internal Development Fixture",
            copyrightNotice = "TEST DATA ONLY — Replace with licensed Tamil Bible edition before release.",
            isDefault = true,
            isTestFixture = true,
        )

        val books = listOf(
            BibleBookEntity(1, 1, "GEN", "ஆதியாகமம்", "Genesis", "OT", 2),
            BibleBookEntity(19, 19, "PSA", "சங்கீதம்", "Psalms", "OT", 2),
            BibleBookEntity(43, 43, "JHN", "யோவான்", "John", "NT", 3),
            BibleBookEntity(45, 45, "ROM", "ரோமர்", "Romans", "NT", 2),
        )

        val aliases = listOf(
            BibleBookAliasEntity(bookId = 1, alias = "ஆதியாகமம்", language = "ta", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 1, alias = "genesis", language = "en", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 19, alias = "சங்கீதம்", language = "ta", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 19, alias = "psalms", language = "en", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 43, alias = "யோவான்", language = "ta", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 43, alias = "john", language = "en", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 45, alias = "ரோமர்", language = "ta", aliasType = "canonical"),
            BibleBookAliasEntity(bookId = 45, alias = "romans", language = "en", aliasType = "canonical"),
        )

        val chapters = mutableListOf<BibleChapterEntity>()
        val verses = mutableListOf<BibleVerseEntity>()

        books.forEach { book ->
            for (ch in 1..book.chapterCount) {
                val verseCount = 5
                chapters += BibleChapterEntity(
                    versionId = 1,
                    bookId = book.id,
                    chapterNumber = ch,
                    verseCount = verseCount,
                )
                for (v in 1..verseCount) {
                    verses += BibleVerseEntity(
                        versionId = 1,
                        bookId = book.id,
                        chapterNumber = ch,
                        verseNumber = v,
                        verseText = "[TEST DATA] ${book.nameTa} (${book.nameEn}) $ch:$v — உரிமம் பெற்ற தமிழ் வேதாகம உரை இங்கே சேர்க்கப்படும்.",
                    )
                }
            }
        }

        dao.seedAll(
            version = version,
            books = books,
            aliases = aliases,
            chapters = chapters,
            verses = verses,
        )
    }
}
