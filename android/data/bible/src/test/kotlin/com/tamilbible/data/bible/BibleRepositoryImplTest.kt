package com.tamilbible.data.bible

import android.content.Context
import com.tamilbible.core.database.BibleBookEntity
import com.tamilbible.core.database.BibleDao
import com.tamilbible.core.database.BibleVerseEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BibleRepositoryImplTest {

    private val context: Context = mockk(relaxed = true)
    private val dao: BibleDao = mockk(relaxed = true)
    private val seeder: AssetBibleSeeder = mockk(relaxed = true)
    private val repository = BibleRepositoryImpl(context, dao, seeder)

    @Test
    fun `searchVerses returns empty list for blank query without hitting dao`() = runTest {
        val result = repository.searchVerses(versionId = 1, query = "   ")
        assertTrue(result.isEmpty())
        coVerify(exactly = 0) { dao.searchVersesFts(any(), any()) }
    }

    @Test
    fun `searchVerses maps FTS results with their corresponding books`() = runTest {
        val bookEntity = BibleBookEntity(43, 43, "JHN", "யோவான்", "John", "NT", 21)
        val verseEntity = BibleVerseEntity(10L, 1, 43, 3, 16, "தேவன் தம்முடைய ஒரேபேறான குமாரனை...")

        coEvery { dao.searchVersesFts(1, "தேவன்*") } returns listOf(verseEntity)
        coEvery { dao.getBookById(43) } returns bookEntity

        val results = repository.searchVerses(versionId = 1, query = "தேவன்")
        assertEquals(1, results.size)
        assertEquals("JHN", results.first().book.osisId)
        assertEquals(16, results.first().verse.verseNumber)
    }
}
