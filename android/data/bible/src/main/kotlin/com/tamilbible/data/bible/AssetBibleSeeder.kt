package com.tamilbible.data.bible

import android.content.Context
import android.util.JsonReader
import com.tamilbible.core.database.BibleBookAliasEntity
import com.tamilbible.core.database.BibleBookEntity
import com.tamilbible.core.database.BibleChapterEntity
import com.tamilbible.core.database.BibleDao
import com.tamilbible.core.database.BibleVerseEntity
import com.tamilbible.core.database.BibleVersionEntity
import com.tamilbible.core.database.TestFixtureSeeder
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Streams the bundled offline `tamil_bible_1957.json` asset into Room on first launch.
 * Falls back to [TestFixtureSeeder] only if the asset is absent (e.g., isolated test environments).
 */
@Singleton
class AssetBibleSeeder @Inject constructor(
    private val dao: BibleDao,
) {
    suspend fun seedIfEmpty(context: Context) {
        if (dao.getBookCount() >= 66) return

        val assetStream = runCatching { context.assets.open(ASSET_NAME) }.getOrNull()
        if (assetStream == null) {
            TestFixtureSeeder.seedIfEmpty(dao)
            return
        }

        var version = BibleVersionEntity(
            id = 1,
            code = "TAMIL_OV_1957",
            displayNameTa = "தமிழ் வேதாகமம் (1957)",
            displayNameEn = "Tamil Bible Old Version (1957)",
            publisher = "Public Domain (1957 BSI Old Version)",
            copyrightNotice = "Public Domain (1957 Tamil Bible Old Version).",
            isDefault = true,
            isTestFixture = false,
        )

        val books = mutableListOf<BibleBookEntity>()
        val aliases = mutableListOf<BibleBookAliasEntity>()
        val chapters = mutableListOf<BibleChapterEntity>()
        val verses = mutableListOf<BibleVerseEntity>()

        assetStream.use { stream ->
            JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "version" -> version = readVersion(reader)
                        "books" -> readBooks(reader, books, aliases, chapters, verses)
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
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

    private fun readVersion(reader: JsonReader): BibleVersionEntity {
        var code = "TAMIL_OV_1957"
        var nameTa = "தமிழ் வேதாகமம் (1957)"
        var nameEn = "Tamil Bible Old Version (1957)"
        var publisher = "Public Domain"
        var copyright = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "code" -> code = reader.nextString()
                "nameTa" -> nameTa = reader.nextString()
                "nameEn" -> nameEn = reader.nextString()
                "publisher" -> publisher = reader.nextString()
                "copyright" -> copyright = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return BibleVersionEntity(
            id = 1,
            code = code,
            displayNameTa = nameTa,
            displayNameEn = nameEn,
            publisher = publisher,
            copyrightNotice = copyright,
            isDefault = true,
            isTestFixture = false,
        )
    }

    private fun readBooks(
        reader: JsonReader,
        books: MutableList<BibleBookEntity>,
        aliases: MutableList<BibleBookAliasEntity>,
        chapters: MutableList<BibleChapterEntity>,
        verses: MutableList<BibleVerseEntity>,
    ) {
        reader.beginArray()
        while (reader.hasNext()) {
            var id = 0
            var osis = ""
            var ta = ""
            var en = ""
            var testament = "OT"
            val bookChapters = mutableListOf<Pair<Int, List<Pair<Int, String>>>>()

            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "id" -> id = reader.nextInt()
                    "osis" -> osis = reader.nextString()
                    "ta" -> ta = reader.nextString()
                    "en" -> en = reader.nextString()
                    "testament" -> testament = reader.nextString()
                    "chapters" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            var chNum = 0
                            val chVerses = mutableListOf<Pair<Int, String>>()
                            reader.beginObject()
                            while (reader.hasNext()) {
                                when (reader.nextName()) {
                                    "c" -> chNum = reader.nextInt()
                                    "verses" -> {
                                        reader.beginArray()
                                        while (reader.hasNext()) {
                                            var vNum = 0
                                            var vText = ""
                                            reader.beginObject()
                                            while (reader.hasNext()) {
                                                when (reader.nextName()) {
                                                    "v" -> vNum = reader.nextInt()
                                                    "t" -> vText = reader.nextString()
                                                    else -> reader.skipValue()
                                                }
                                            }
                                            reader.endObject()
                                            chVerses += vNum to vText
                                        }
                                        reader.endArray()
                                    }
                                    else -> reader.skipValue()
                                }
                            }
                            reader.endObject()
                            bookChapters += chNum to chVerses
                        }
                        reader.endArray()
                    }
                    else -> reader.skipValue()
                }
            }
            reader.endObject()

            books += BibleBookEntity(
                id = id,
                canonicalOrder = id,
                osisId = osis,
                nameTa = ta,
                nameEn = en,
                testament = testament,
                chapterCount = bookChapters.size,
            )
            aliases += BibleBookAliasEntity(bookId = id, alias = ta, language = "ta", aliasType = "canonical")
            aliases += BibleBookAliasEntity(bookId = id, alias = en.lowercase(), language = "en", aliasType = "canonical")

            for ((chNum, chVerses) in bookChapters) {
                chapters += BibleChapterEntity(
                    versionId = 1,
                    bookId = id,
                    chapterNumber = chNum,
                    verseCount = chVerses.size,
                )
                for ((vNum, vText) in chVerses) {
                    verses += BibleVerseEntity(
                        versionId = 1,
                        bookId = id,
                        chapterNumber = chNum,
                        verseNumber = vNum,
                        verseText = vText,
                    )
                }
            }
        }
        reader.endArray()
    }

    companion object {
        const val ASSET_NAME = "tamil_bible_1957.json"
    }
}
