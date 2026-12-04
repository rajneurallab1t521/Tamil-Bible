package com.tamilbible.feature.bible

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tamilbible.data.preferences.ReaderFontFamily
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.BibleVersion
import com.tamilbible.domain.repository.BibleRepository
import com.tamilbible.domain.usecase.GetBooksUseCase
import com.tamilbible.domain.usecase.GetChapterVersesUseCase
import com.tamilbible.domain.usecase.GetDefaultVersionUseCase
import com.tamilbible.domain.user.Highlight
import com.tamilbible.domain.user.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BibleUiState(
    val version: BibleVersion? = null,
    val books: List<BibleBook> = emptyList(),
    val selectedBook: BibleBook? = null,
    val selectedChapter: Int = 1,
    val targetVerse: Int = 1,
    val verses: List<BibleVerse> = emptyList(),
    val highlightsByVerse: Map<Int, Highlight> = emptyMap(),
    val bookmarkedVerses: Set<Int> = emptySet(),
    val fontSizeSp: Float = 40f,
    val fontFamily: ReaderFontFamily = ReaderFontFamily.SANS_SERIF,
    val isBoldText: Boolean = true,
    val isLoading: Boolean = true,
) {
    val canGoPrevious: Boolean
        get() {
            val book = selectedBook ?: return false
            if (selectedChapter > 1) return true
            val idx = books.indexOfFirst { it.id == book.id }
            return idx > 0
        }

    val canGoNext: Boolean
        get() {
            val book = selectedBook ?: return false
            if (selectedChapter < book.chapterCount) return true
            val idx = books.indexOfFirst { it.id == book.id }
            return idx >= 0 && idx < books.lastIndex
        }
}

private data class ChapterDecorations(
    val verses: List<BibleVerse> = emptyList(),
    val highlights: Map<Int, Highlight> = emptyMap(),
    val bookmarks: Set<Int> = emptySet(),
)

@HiltViewModel
class BibleViewModel @Inject constructor(
    private val bibleRepository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val userLibraryRepository: UserLibraryRepository,
    getDefaultVersion: GetDefaultVersionUseCase,
    getBooks: GetBooksUseCase,
    private val getChapterVerses: GetChapterVersesUseCase,
) : ViewModel() {

    private val selectedBookId = MutableStateFlow<Int?>(null)
    private val selectedChapter = MutableStateFlow(1)
    private val targetVerse = MutableStateFlow(1)

    init {
        viewModelScope.launch {
            bibleRepository.ensureSeeded()
            userLibraryRepository.ensurePlansSeeded()
            val prefs = preferencesRepository.userPreferences.first()
            selectedBookId.value = prefs.lastBookId
            selectedChapter.value = prefs.lastChapterNumber
            targetVerse.value = prefs.lastVerseNumber
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val chapterContentFlow = combine(
        getDefaultVersion(),
        selectedBookId,
        selectedChapter,
    ) { version, bookId, chapter ->
        Triple(version?.id, bookId, chapter)
    }.flatMapLatest { (versionId, bookId, chapter) ->
        if (versionId == null || bookId == null) {
            flowOf(ChapterDecorations())
        } else {
            combine(
                getChapterVerses(versionId, bookId, chapter),
                userLibraryRepository.observeHighlightsForChapter(versionId, bookId, chapter),
                userLibraryRepository.observeBookmarks(),
            ) { verses, highlights, allBookmarks ->
                val chapterBookmarks = allBookmarks
                    .filter { it.versionId == versionId && it.bookId == bookId && it.chapterNumber == chapter }
                    .map { it.verseNumber }
                    .toSet()
                ChapterDecorations(
                    verses = verses,
                    highlights = highlights.associateBy { it.verseNumber },
                    bookmarks = chapterBookmarks,
                )
            }
        }
    }

    val uiState: StateFlow<BibleUiState> = combine(
        getDefaultVersion(),
        getBooks(),
        selectedBookId,
        selectedChapter,
        combine(chapterContentFlow, preferencesRepository.userPreferences, targetVerse) { content, prefs, verse ->
            Triple(content, prefs, verse)
        },
    ) { version, books, bookId, chapter, (content, prefs, verse) ->
        val resolvedBook = books.find { it.id == bookId } ?: books.firstOrNull()
        val validChapter = resolvedBook?.let { chapter.coerceIn(1, it.chapterCount) } ?: 1
        BibleUiState(
            version = version,
            books = books,
            selectedBook = resolvedBook,
            selectedChapter = validChapter,
            targetVerse = verse,
            verses = content.verses,
            highlightsByVerse = content.highlights,
            bookmarkedVerses = content.bookmarks,
            fontSizeSp = prefs.fontSizeSp,
            fontFamily = prefs.fontFamily,
            isBoldText = prefs.isBoldText,
            isLoading = books.isEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BibleUiState(),
    )

    fun selectBookAndChapter(bookId: Int, chapterNumber: Int, verseNumber: Int = 1) {
        val safeChapter = chapterNumber.coerceAtLeast(1)
        val safeVerse = verseNumber.coerceAtLeast(1)
        selectedBookId.value = bookId
        selectedChapter.value = safeChapter
        targetVerse.value = safeVerse
        viewModelScope.launch {
            preferencesRepository.saveLastReadPosition(bookId, safeChapter, safeVerse)
            val book = uiState.value.books.find { it.id == bookId }
            if (book != null) {
                userLibraryRepository.recordHistory(bookId, book.nameTa, safeChapter)
            }
        }
    }

    fun previousChapter() {
        val state = uiState.value
        val currentBook = state.selectedBook ?: return
        if (state.selectedChapter > 1) {
            selectBookAndChapter(currentBook.id, state.selectedChapter - 1)
        } else {
            val idx = state.books.indexOfFirst { it.id == currentBook.id }
            if (idx > 0) {
                val prevBook = state.books[idx - 1]
                selectBookAndChapter(prevBook.id, prevBook.chapterCount)
            }
        }
    }

    fun nextChapter() {
        val state = uiState.value
        val currentBook = state.selectedBook ?: return
        if (state.selectedChapter < currentBook.chapterCount) {
            selectBookAndChapter(currentBook.id, state.selectedChapter + 1)
        } else {
            val idx = state.books.indexOfFirst { it.id == currentBook.id }
            if (idx >= 0 && idx < state.books.lastIndex) {
                val nextBook = state.books[idx + 1]
                selectBookAndChapter(nextBook.id, 1)
            }
        }
    }

    fun toggleBookmark(verse: BibleVerse) {
        val book = uiState.value.selectedBook ?: return
        viewModelScope.launch {
            userLibraryRepository.toggleBookmark(
                versionId = verse.versionId,
                bookId = book.id,
                bookNameTa = book.nameTa,
                chapter = verse.chapterNumber,
                verse = verse.verseNumber,
            )
        }
    }

    fun setHighlight(verse: BibleVerse, colorHex: String?) {
        val book = uiState.value.selectedBook ?: return
        viewModelScope.launch {
            userLibraryRepository.setHighlight(
                versionId = verse.versionId,
                bookId = book.id,
                bookNameTa = book.nameTa,
                chapter = verse.chapterNumber,
                verse = verse.verseNumber,
                colorHex = colorHex,
            )
        }
    }

    fun saveNote(verse: BibleVerse, noteText: String) {
        val book = uiState.value.selectedBook ?: return
        viewModelScope.launch {
            userLibraryRepository.saveNote(
                versionId = verse.versionId,
                bookId = book.id,
                bookNameTa = book.nameTa,
                chapter = verse.chapterNumber,
                verse = verse.verseNumber,
                noteText = noteText,
            )
        }
    }
}
