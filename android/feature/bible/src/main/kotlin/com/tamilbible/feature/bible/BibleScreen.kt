package com.tamilbible.feature.bible

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamilbible.data.preferences.ReaderFontFamily
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.BibleVerse
import com.tamilbible.domain.model.Testament

private val BookmarkRed = Color(0xFFD32F2F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    isAudioPlaying: Boolean = false,
    isAudioPaused: Boolean = false,
    onOpenAccessiblePicker: () -> Unit = {},
    onListenChapter: (versionCode: String, bookId: Int, osisId: String, bookNameTa: String, chapter: Int) -> Unit = { _, _, _, _, _ -> },
    onListenVerse: (bookNameTa: String, chapter: Int, verseNumber: Int, verseText: String) -> Unit = { _, _, _, _ -> },
    onTogglePlayPause: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: BibleViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showBookPicker by remember { mutableStateOf(false) }
    var activeVerseForActions by remember { mutableStateOf<BibleVerse?>(null) }
    var noteTargetVerse by remember { mutableStateOf<BibleVerse?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = viewModel::previousChapter,
                    enabled = state.canGoPrevious,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Chapter",
                    )
                }

                AssistChip(
                    onClick = { showBookPicker = true },
                    label = {
                        val bookName = state.selectedBook?.nameTa ?: "..."
                        Text(text = "$bookName ${state.selectedChapter}")
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select Book or Chapter",
                        )
                    },
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenAccessiblePicker) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Easy Visual Passage Picker",
                        )
                    }

                    if (isAudioPlaying || isAudioPaused) {
                        IconButton(onClick = onTogglePlayPause) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isAudioPlaying) "Pause Reading" else "Continue Reading",
                            )
                        }
                        IconButton(onClick = onStopAudio) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Reading",
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                val book = state.selectedBook ?: return@IconButton
                                onListenChapter(
                                    state.version?.code ?: "TAMIL_OV_1957",
                                    book.id,
                                    book.osisId,
                                    book.nameTa,
                                    state.selectedChapter,
                                )
                            },
                            enabled = state.selectedBook != null,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen to Chapter",
                            )
                        }
                    }

                    IconButton(
                        onClick = viewModel::nextChapter,
                        enabled = state.canGoNext,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Chapter",
                        )
                    }
                }
            }
        }

        if (state.version?.isTestFixture == true) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "TEST FIXTURE ONLY — Not authentic Scripture. Replace with licensed Tamil Bible edition.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(state.selectedBook?.id, state.selectedChapter, state.targetVerse, state.verses.size) {
                if (state.verses.isNotEmpty() && state.targetVerse > 1) {
                    val idx = state.verses.indexOfFirst { it.verseNumber == state.targetVerse }
                    if (idx >= 0) {
                        // +1 accounts for the chapter header item at index 0
                        listState.scrollToItem(idx + 1)
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    state.selectedBook?.let { book ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${book.nameTa} (${book.nameEn}) — ${state.selectedChapter}",
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.weight(1f),
                            )
                            if (isAudioPlaying || isAudioPaused) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilledTonalButton(onClick = onTogglePlayPause) {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isAudioPlaying) "Pause" else "Play",
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.size(4.dp))
                                        Text(if (isAudioPlaying) "Pause" else "Continue")
                                    }
                                    OutlinedButton(onClick = onStopAudio) {
                                        Icon(
                                            imageVector = Icons.Default.Stop,
                                            contentDescription = "Stop",
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = {
                                        onListenChapter(
                                            state.version?.code ?: "TAMIL_OV_1957",
                                            book.id,
                                            book.osisId,
                                            book.nameTa,
                                            state.selectedChapter,
                                        )
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Read Whole Chapter",
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text("Read Chapter")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                items(state.verses, key = { it.id }) { verse ->
                    val isBookmarked = verse.verseNumber in state.bookmarkedVerses
                    val highlight = state.highlightsByVerse[verse.verseNumber]
                    val bgColor = highlight?.let {
                        runCatching { Color(android.graphics.Color.parseColor(it.colorHex)) }.getOrNull()
                    } ?: Color.Transparent

                    val lineHeight = (state.fontSizeSp * 1.65f).sp
                    val verseNumberColor = if (isBookmarked) BookmarkRed else MaterialTheme.colorScheme.primary
                    val verseTextColor = if (isBookmarked) BookmarkRed else MaterialTheme.colorScheme.onBackground
                    val bookNameTa = state.selectedBook?.nameTa.orEmpty()
                    val composeFontFamily = when (state.fontFamily) {
                        ReaderFontFamily.SANS_SERIF -> FontFamily.SansSerif
                        ReaderFontFamily.SERIF -> FontFamily.Serif
                        ReaderFontFamily.MONOSPACE -> FontFamily.Monospace
                    }
                    val verseFontWeight = if (state.isBoldText) FontWeight.Bold else FontWeight.Normal

                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    color = verseNumberColor,
                                    fontSize = (state.fontSizeSp * 0.8f).sp,
                                ),
                            ) {
                                append("${verse.verseNumber}  ")
                            }
                            withStyle(SpanStyle(color = verseTextColor, fontWeight = verseFontWeight)) {
                                append(verse.verseText)
                            }
                        },
                        fontSize = state.fontSizeSp.sp,
                        fontFamily = composeFontFamily,
                        lineHeight = lineHeight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgColor.copy(alpha = if (bgColor == Color.Transparent) 0f else 0.35f))
                            .pointerInput(verse.id, bookNameTa) {
                                var totalDrag = 0f
                                var triggered = false
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        totalDrag = 0f
                                        triggered = false
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDrag += dragAmount
                                        if (!triggered && totalDrag > 60f) {
                                            triggered = true
                                            onListenVerse(
                                                bookNameTa,
                                                verse.chapterNumber,
                                                verse.verseNumber,
                                                verse.verseText,
                                            )
                                        } else if (!triggered && totalDrag < -60f) {
                                            triggered = true
                                            onStopAudio()
                                        }
                                    },
                                )
                            }
                            .clickable { activeVerseForActions = verse }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .semantics {
                                contentDescription = "Verse ${verse.verseNumber}: ${verse.verseText}"
                            },
                    )
                }
            }
        }
    }

    if (showBookPicker) {
        ModalBottomSheet(onDismissRequest = { showBookPicker = false }) {
            BookChapterPickerSheet(
                books = state.books,
                currentBookId = state.selectedBook?.id,
                onSelect = { bookId, chapter ->
                    viewModel.selectBookAndChapter(bookId, chapter)
                    showBookPicker = false
                },
            )
        }
    }

    activeVerseForActions?.let { verse ->
        val book = state.selectedBook
        val isBookmarked = verse.verseNumber in state.bookmarkedVerses
        val editionLabel = state.version?.displayNameTa ?: "Tamil Bible"
        val shareText = "${verse.verseText}\n— ${book?.nameTa ?: ""} ${verse.chapterNumber}:${verse.verseNumber} ($editionLabel)"

        ModalBottomSheet(onDismissRequest = { activeVerseForActions = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "${book?.nameTa ?: ""} ${verse.chapterNumber}:${verse.verseNumber}",
                    style = MaterialTheme.typography.titleMedium,
                )

                // Listen to this individual verse
                Button(
                    onClick = {
                        onListenVerse(
                            book?.nameTa ?: "",
                            verse.chapterNumber,
                            verse.verseNumber,
                            verse.verseText,
                        )
                        activeVerseForActions = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to Verse")
                    Spacer(Modifier.size(8.dp))
                    Text("வாசி / Read This Verse")
                }

                // Highlight colors
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Highlight:", style = MaterialTheme.typography.labelMedium)
                    listOf("#FFF59D", "#A5D6A7", "#90CAF9", "#F48FB1").forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .clickable {
                                    viewModel.setHighlight(verse, hex)
                                    activeVerseForActions = null
                                },
                        )
                    }
                    OutlinedButton(onClick = {
                        viewModel.setHighlight(verse, null)
                        activeVerseForActions = null
                    }) {
                        Text("Clear")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    IconButton(onClick = {
                        viewModel.toggleBookmark(verse)
                        activeVerseForActions = null
                    }) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) BookmarkRed else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = {
                        noteTargetVerse = verse
                        activeVerseForActions = null
                    }) {
                        Icon(Icons.Default.EditNote, contentDescription = "Add Note")
                    }
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(shareText))
                        activeVerseForActions = null
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Verse")
                    }
                    IconButton(onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Verse"))
                        activeVerseForActions = null
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Verse")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    noteTargetVerse?.let { verse ->
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noteTargetVerse = null },
            title = { Text("Note — ${state.selectedBook?.nameTa ?: ""} ${verse.chapterNumber}:${verse.verseNumber}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal note (saved offline)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveNote(verse, noteText)
                        noteTargetVerse = null
                    },
                    enabled = noteText.isNotBlank(),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { noteTargetVerse = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun BookChapterPickerSheet(
    books: List<BibleBook>,
    currentBookId: Int?,
    onSelect: (bookId: Int, chapter: Int) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pickingChapterFor by remember {
        mutableStateOf(books.find { it.id == currentBookId })
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        if (pickingChapterFor != null) {
            val book = pickingChapterFor!!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${book.nameTa} (${book.nameEn})",
                    style = MaterialTheme.typography.titleMedium,
                )
                FilledTonalButton(onClick = { pickingChapterFor = null }) {
                    Text("All Books")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 72.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(260.dp),
            ) {
                items((1..book.chapterCount).toList()) { chapter ->
                    FilledTonalButton(
                        onClick = { onSelect(book.id, chapter) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = chapter.toString(),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        } else {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("பழைய ஏற்பாடு (OT)") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("புதிய ஏற்பாடு (NT)") },
                )
            }
            val filtered = books.filter {
                if (selectedTab == 0) it.testament == Testament.OT else it.testament == Testament.NT
            }
            LazyColumn(modifier = Modifier.height(320.dp)) {
                items(filtered, key = { it.id }) { book ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pickingChapterFor = book }
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${book.nameTa} (${book.nameEn})",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "${book.chapterCount} ch",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
