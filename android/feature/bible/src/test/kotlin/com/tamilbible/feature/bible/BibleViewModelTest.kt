package com.tamilbible.feature.bible

import com.tamilbible.data.preferences.UserPreferences
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.BibleVersion
import com.tamilbible.domain.model.Testament
import com.tamilbible.domain.repository.BibleRepository
import com.tamilbible.domain.usecase.GetBooksUseCase
import com.tamilbible.domain.usecase.GetChapterVersesUseCase
import com.tamilbible.domain.usecase.GetDefaultVersionUseCase
import com.tamilbible.domain.user.UserLibraryRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BibleViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val bibleRepository: BibleRepository = mockk(relaxed = true)
    private val prefsRepository: UserPreferencesRepository = mockk(relaxed = true)
    private val userLibraryRepository: UserLibraryRepository = mockk(relaxed = true)

    private val books = listOf(
        BibleBook(1, 1, "GEN", "ஆதியாகமம்", "Genesis", Testament.OT, 2),
        BibleBook(43, 43, "JHN", "யோவான்", "John", Testament.NT, 3),
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { bibleRepository.observeDefaultVersion() } returns flowOf(
            BibleVersion(1, "TEST", "சோதனை", "Test", "Dev", "Notice", true, isTestFixture = true),
        )
        every { bibleRepository.observeBooks() } returns flowOf(books)
        every { bibleRepository.observeChapterVerses(any(), any(), any()) } returns flowOf(
            listOf(BibleVerse(1L, 1, 43, 1, 1, "[TEST DATA]")),
        )
        every { prefsRepository.userPreferences } returns MutableStateFlow(
            UserPreferences(lastBookId = 43, lastChapterNumber = 1),
        )
        every { userLibraryRepository.observeHighlightsForChapter(any(), any(), any()) } returns flowOf(emptyList())
        every { userLibraryRepository.observeBookmarks() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `nextChapter advances within book and saves last read position`() = runTest {
        val viewModel = BibleViewModel(
            bibleRepository = bibleRepository,
            preferencesRepository = prefsRepository,
            userLibraryRepository = userLibraryRepository,
            getDefaultVersion = GetDefaultVersionUseCase(bibleRepository),
            getBooks = GetBooksUseCase(bibleRepository),
            getChapterVerses = GetChapterVersesUseCase(bibleRepository),
        )
        val collectJob = launch(testDispatcher) { viewModel.uiState.collect() }

        assertEquals(1, viewModel.uiState.value.selectedChapter)
        viewModel.nextChapter()

        assertEquals(2, viewModel.uiState.value.selectedChapter)
        coVerify { prefsRepository.saveLastReadPosition(43, 2, 1) }
        collectJob.cancel()
    }

    @Test
    fun `previousChapter at chapter 1 crosses to last chapter of previous book`() = runTest {
        val viewModel = BibleViewModel(
            bibleRepository = bibleRepository,
            preferencesRepository = prefsRepository,
            userLibraryRepository = userLibraryRepository,
            getDefaultVersion = GetDefaultVersionUseCase(bibleRepository),
            getBooks = GetBooksUseCase(bibleRepository),
            getChapterVerses = GetChapterVersesUseCase(bibleRepository),
        )
        val collectJob = launch(testDispatcher) { viewModel.uiState.collect() }

        viewModel.previousChapter()

        assertEquals(1, viewModel.uiState.value.selectedBook?.id)
        assertEquals(2, viewModel.uiState.value.selectedChapter)
        coVerify { prefsRepository.saveLastReadPosition(1, 2, 1) }
        collectJob.cancel()
    }
}
