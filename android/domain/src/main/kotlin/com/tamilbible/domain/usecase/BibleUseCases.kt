package com.tamilbible.domain.usecase

import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.BibleVersion
import com.tamilbible.domain.model.SearchResult
import com.tamilbible.domain.repository.BibleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBooksUseCase @Inject constructor(
    private val repository: BibleRepository,
) {
    operator fun invoke(): Flow<List<BibleBook>> = repository.observeBooks()
}

class GetDefaultVersionUseCase @Inject constructor(
    private val repository: BibleRepository,
) {
    operator fun invoke(): Flow<BibleVersion?> = repository.observeDefaultVersion()
}

class GetChapterVersesUseCase @Inject constructor(
    private val repository: BibleRepository,
) {
    operator fun invoke(
        versionId: Int,
        bookId: Int,
        chapterNumber: Int,
    ): Flow<List<BibleVerse>> = repository.observeChapterVerses(versionId, bookId, chapterNumber)
}

class SearchBibleUseCase @Inject constructor(
    private val repository: BibleRepository,
) {
    suspend operator fun invoke(versionId: Int, query: String): List<SearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return repository.searchVerses(versionId, trimmed)
    }
}
