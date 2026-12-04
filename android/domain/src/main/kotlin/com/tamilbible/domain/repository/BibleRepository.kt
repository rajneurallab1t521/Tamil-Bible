package com.tamilbible.domain.repository

import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.BibleVersion
import com.tamilbible.domain.model.SearchResult
import kotlinx.coroutines.flow.Flow

interface BibleRepository {
    fun observeDefaultVersion(): Flow<BibleVersion?>
    fun observeBooks(): Flow<List<BibleBook>>
    fun observeChapterVerses(versionId: Int, bookId: Int, chapterNumber: Int): Flow<List<BibleVerse>>
    suspend fun getBookById(bookId: Int): BibleBook?
    suspend fun getBookByOsisId(osisId: String): BibleBook?
    suspend fun searchVerses(versionId: Int, query: String): List<SearchResult>
    suspend fun ensureSeeded()
}
