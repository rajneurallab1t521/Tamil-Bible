package com.tamilbible.feature.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.tamilbible.data.preferences.SearchScaleSize
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.Testament
import com.tamilbible.domain.usecase.GetBooksUseCase
import com.tamilbible.domain.usecase.GetChapterVersesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SearchUiState(
    val books: List<BibleBook> = emptyList(),
    val selectedBook: BibleBook? = null,
    val selectedChapter: Int = 1,
    val selectedVerse: Int = 1,
    val verseCount: Int = 1,
    val searchScaleSize: SearchScaleSize = SearchScaleSize.XXL,
)

private enum class ActiveSelector {
    BOOK,
    CHAPTER,
    VERSE,
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    getBooks: GetBooksUseCase,
    private val getChapterVerses: GetChapterVersesUseCase,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val selectedBookId = MutableStateFlow(43)
    private val selectedChapter = MutableStateFlow(3)
    private val selectedVerse = MutableStateFlow(16)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val verseCountFlow = combine(selectedBookId, selectedChapter) { bookId, ch ->
        bookId to ch
    }.flatMapLatest { (bookId, ch) ->
        getChapterVerses(1, bookId, ch)
    }

    val uiState: StateFlow<SearchUiState> = combine(
        getBooks(),
        selectedBookId,
        selectedChapter,
        selectedVerse,
        combine(verseCountFlow, preferencesRepository.userPreferences) { verses, prefs ->
            verses.size.coerceAtLeast(1) to prefs.searchScaleSize
        },
    ) { books, bookId, ch, verse, (vCount, scaleSize) ->
        val book = books.find { it.id == bookId } ?: books.firstOrNull()
        val validCh = book?.let { ch.coerceIn(1, it.chapterCount) } ?: 1
        val validVerse = verse.coerceIn(1, vCount)
        SearchUiState(
            books = books,
            selectedBook = book,
            selectedChapter = validCh,
            selectedVerse = validVerse,
            verseCount = vCount,
            searchScaleSize = scaleSize,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun selectBook(book: BibleBook) {
        selectedBookId.value = book.id
        selectedChapter.value = 1
        selectedVerse.value = 1
    }

    fun selectChapter(chapter: Int) {
        selectedChapter.value = chapter
        selectedVerse.value = 1
    }

    fun selectVerse(verse: Int) {
        selectedVerse.value = verse
    }
}

@Composable
fun SearchScreen(
    onOpenReference: (bookId: Int, chapter: Int, verse: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeSelector by remember { mutableStateOf<ActiveSelector?>(null) }
    val scale = state.searchScaleSize.scale

    val gridColumns = when (state.searchScaleSize) {
        SearchScaleSize.XS, SearchScaleSize.S -> 4
        SearchScaleSize.M, SearchScaleSize.L, SearchScaleSize.XL -> 3
        SearchScaleSize.XXL, SearchScaleSize.XXXL -> 2
    }
    val gridCellHeight = (92f * scale).coerceIn(56f, 136f).dp
    val gridFontSize = (32f * scale).coerceIn(18f, 44f).sp
    val bookCardHeight = (84f * scale).coerceIn(58f, 128f).dp
    val bookTitleSize = (24f * scale).coerceIn(16f, 34f).sp
    val bookSubSize = (18f * scale).coerceIn(13f, 26f).sp

    if (activeSelector == null) {
        val bookLabel = state.selectedBook?.let { "${it.nameTa}\n${it.nameEn}" } ?: "Select Book"
        val goValue = "${state.selectedBook?.nameEn ?: ""} ${state.selectedChapter}:${state.selectedVerse}"

        val mainBtnHeight = when (state.searchScaleSize) {
            SearchScaleSize.XS -> 84.dp
            SearchScaleSize.S -> 104.dp
            SearchScaleSize.M -> 130.dp
            SearchScaleSize.L -> 165.dp
            SearchScaleSize.XL -> 116.dp
            SearchScaleSize.XXL -> 140.dp
            SearchScaleSize.XXXL -> 170.dp
        }
        val mainLabelSize = when (state.searchScaleSize) {
            SearchScaleSize.XS -> 11.sp
            SearchScaleSize.S -> 12.sp
            SearchScaleSize.M -> 15.sp
            SearchScaleSize.L -> 18.sp
            SearchScaleSize.XL -> 20.sp
            SearchScaleSize.XXL -> 23.sp
            SearchScaleSize.XXXL -> 26.sp
        }
        val mainValueSize = when (state.searchScaleSize) {
            SearchScaleSize.XS -> 12.sp
            SearchScaleSize.S -> 14.sp
            SearchScaleSize.M -> 18.sp
            SearchScaleSize.L -> 22.sp
            SearchScaleSize.XL -> 26.sp
            SearchScaleSize.XXL -> 30.sp
            SearchScaleSize.XXXL -> 36.sp
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state.searchScaleSize) {
                // XS, S -> 4 buttons in 1 row
                SearchScaleSize.XS, SearchScaleSize.S -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HugeSelectorButton(
                            stepLabel = "1. BOOK",
                            valueText = state.selectedBook?.nameEn ?: "Book",
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            onClick = { activeSelector = ActiveSelector.BOOK },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                        HugeSelectorButton(
                            stepLabel = "2. CH",
                            valueText = state.selectedChapter.toString(),
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = { activeSelector = ActiveSelector.CHAPTER },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                        HugeSelectorButton(
                            stepLabel = "3. VER",
                            valueText = state.selectedVerse.toString(),
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = { activeSelector = ActiveSelector.VERSE },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                        GoSelectorButton(
                            stepLabel = "4. GO",
                            valueText = "${state.selectedChapter}:${state.selectedVerse}",
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = {
                                val book = state.selectedBook ?: return@GoSelectorButton
                                onOpenReference(book.id, state.selectedChapter, state.selectedVerse)
                            },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                    }
                }

                // M, L -> 2 buttons each in 2 rows (2x2 grid)
                SearchScaleSize.M, SearchScaleSize.L -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HugeSelectorButton(
                            stepLabel = "1. BOOK",
                            valueText = bookLabel,
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            onClick = { activeSelector = ActiveSelector.BOOK },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                        HugeSelectorButton(
                            stepLabel = "2. CHAPTER",
                            valueText = state.selectedChapter.toString(),
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = { activeSelector = ActiveSelector.CHAPTER },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HugeSelectorButton(
                            stepLabel = "3. VERSE",
                            valueText = state.selectedVerse.toString(),
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = { activeSelector = ActiveSelector.VERSE },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                        GoSelectorButton(
                            stepLabel = "4. GO TO VERSE",
                            valueText = goValue,
                            stepLabelSize = mainLabelSize,
                            valueTextSize = mainValueSize,
                            enabled = state.selectedBook != null,
                            onClick = {
                                val book = state.selectedBook ?: return@GoSelectorButton
                                onOpenReference(book.id, state.selectedChapter, state.selectedVerse)
                            },
                            modifier = Modifier.weight(1f).height(mainBtnHeight),
                        )
                    }
                }

                // XL, XXL, XXXL -> 1 button per row (4 full-width rows)
                SearchScaleSize.XL, SearchScaleSize.XXL, SearchScaleSize.XXXL -> {
                    HugeSelectorButton(
                        stepLabel = "1. BOOK",
                        valueText = bookLabel,
                        stepLabelSize = mainLabelSize,
                        valueTextSize = mainValueSize,
                        onClick = { activeSelector = ActiveSelector.BOOK },
                        modifier = Modifier.fillMaxWidth().height(mainBtnHeight),
                    )
                    HugeSelectorButton(
                        stepLabel = "2. CHAPTER",
                        valueText = state.selectedChapter.toString(),
                        stepLabelSize = mainLabelSize,
                        valueTextSize = mainValueSize,
                        enabled = state.selectedBook != null,
                        onClick = { activeSelector = ActiveSelector.CHAPTER },
                        modifier = Modifier.fillMaxWidth().height(mainBtnHeight),
                    )
                    HugeSelectorButton(
                        stepLabel = "3. VERSE",
                        valueText = state.selectedVerse.toString(),
                        stepLabelSize = mainLabelSize,
                        valueTextSize = mainValueSize,
                        enabled = state.selectedBook != null,
                        onClick = { activeSelector = ActiveSelector.VERSE },
                        modifier = Modifier.fillMaxWidth().height(mainBtnHeight),
                    )
                    GoSelectorButton(
                        stepLabel = "4. GO TO VERSE",
                        valueText = goValue,
                        stepLabelSize = mainLabelSize,
                        valueTextSize = mainValueSize,
                        enabled = state.selectedBook != null,
                        onClick = {
                            val book = state.selectedBook ?: return@GoSelectorButton
                            onOpenReference(book.id, state.selectedChapter, state.selectedVerse)
                        },
                        modifier = Modifier.fillMaxWidth().height(mainBtnHeight),
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { activeSelector = null },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.height(60.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    Spacer(Modifier.padding(4.dp))
                    Text("BACK", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                val title = when (activeSelector) {
                    ActiveSelector.BOOK -> "SELECT BOOK"
                    ActiveSelector.CHAPTER -> "${state.selectedBook?.nameEn ?: ""} — CHAPTER"
                    ActiveSelector.VERSE -> "${state.selectedBook?.nameEn ?: ""} ${state.selectedChapter} — VERSE"
                    null -> ""
                }
                Text(
                    text = title,
                    fontSize = (20f * scale).coerceIn(16f, 28f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (activeSelector) {
                ActiveSelector.BOOK -> {
                    var tab by remember { mutableIntStateOf(1) }
                    TabRow(selectedTabIndex = tab) {
                        Tab(
                            selected = tab == 0,
                            onClick = { tab = 0 },
                            modifier = Modifier.height(56.dp),
                            text = { Text("OLD TESTAMENT", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                        )
                        Tab(
                            selected = tab == 1,
                            onClick = { tab = 1 },
                            modifier = Modifier.height(56.dp),
                            text = { Text("NEW TESTAMENT", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val filtered = state.books.filter {
                        if (tab == 0) it.testament == Testament.OT else it.testament == Testament.NT
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(filtered, key = { it.id }) { book ->
                            FilledTonalButton(
                                onClick = {
                                    viewModel.selectBook(book)
                                    activeSelector = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(bookCardHeight),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = book.nameTa,
                                        fontSize = bookTitleSize,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "${book.nameEn} (${book.chapterCount} ch)",
                                        fontSize = bookSubSize,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                ActiveSelector.CHAPTER -> {
                    val count = state.selectedBook?.chapterCount ?: 1
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items((1..count).toList()) { ch ->
                            FilledTonalButton(
                                onClick = {
                                    viewModel.selectChapter(ch)
                                    activeSelector = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.height(gridCellHeight),
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontSize = gridFontSize,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                ActiveSelector.VERSE -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items((1..state.verseCount).toList()) { v ->
                            FilledTonalButton(
                                onClick = {
                                    viewModel.selectVerse(v)
                                    activeSelector = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.height(gridCellHeight),
                            ) {
                                Text(
                                    text = v.toString(),
                                    fontSize = gridFontSize,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                null -> Unit
            }
        }
    }
}

@Composable
private fun HugeSelectorButton(
    stepLabel: String,
    valueText: String,
    stepLabelSize: androidx.compose.ui.unit.TextUnit,
    valueTextSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.filledTonalButtonColors(),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stepLabel,
                fontSize = stepLabelSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = valueText,
                fontSize = valueTextSize,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun GoSelectorButton(
    stepLabel: String,
    valueText: String,
    stepLabelSize: androidx.compose.ui.unit.TextUnit,
    valueTextSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stepLabel,
                fontSize = stepLabelSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = valueText,
                fontSize = valueTextSize,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
        }
    }
}
