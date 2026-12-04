package com.tamilbible.feature.bible

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamilbible.domain.model.BibleBook
import com.tamilbible.domain.model.Testament

private val RpBackground = Color(0xFF000000)
private val RpSurface = Color(0xFF141414)
private val RpAccentYellow = Color(0xFFFFD600)
private val RpTextWhite = Color(0xFFFFFFFF)

private enum class PickerStep {
    TESTAMENT,
    BOOK,
    CHAPTER,
    VERSE,
}

/**
 * High-contrast, large-target, tunnel-vision-friendly passage picker designed
 * specifically for users with Retinitis Pigmentosa (RP).
 */
@Composable
fun AccessiblePassagePickerScreen(
    onPassageSelected: (bookId: Int, chapter: Int, verseNumber: Int?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BibleViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var step by remember { mutableStateOf(PickerStep.TESTAMENT) }
    var chosenTestament by remember { mutableStateOf(Testament.NT) }
    var chosenBook by remember { mutableStateOf<BibleBook?>(null) }
    var chosenChapter by remember { mutableStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RpBackground)
            .padding(16.dp),
    ) {
        // Large, high-contrast Back + Step Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = {
                    when (step) {
                        PickerStep.TESTAMENT -> onBack()
                        PickerStep.BOOK -> step = PickerStep.TESTAMENT
                        PickerStep.CHAPTER -> step = PickerStep.BOOK
                        PickerStep.VERSE -> step = PickerStep.CHAPTER
                    }
                },
                border = BorderStroke(2.dp, RpAccentYellow),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = RpSurface,
                    contentColor = RpAccentYellow,
                ),
                modifier = Modifier.height(56.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                Spacer(Modifier.padding(4.dp))
                Text("BACK", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            val headerTitle = when (step) {
                PickerStep.TESTAMENT -> "1. SELECT TESTAMENT"
                PickerStep.BOOK -> "2. SELECT BOOK"
                PickerStep.CHAPTER -> "${chosenBook?.nameEn?.uppercase() ?: ""} — CHAPTER"
                PickerStep.VERSE -> "${chosenBook?.nameEn?.uppercase() ?: ""} $chosenChapter — VERSE"
            }
            Text(
                text = headerTitle,
                color = RpAccentYellow,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (step) {
            PickerStep.TESTAMENT -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                ) {
                    RpActionButton(
                        title = "NEW TESTAMENT",
                        subtitle = "புதிய ஏற்பாடு",
                        onClick = {
                            chosenTestament = Testament.NT
                            step = PickerStep.BOOK
                        },
                    )
                    RpActionButton(
                        title = "OLD TESTAMENT",
                        subtitle = "பழைய ஏற்பாடு",
                        onClick = {
                            chosenTestament = Testament.OT
                            step = PickerStep.BOOK
                        },
                    )
                }
            }

            PickerStep.BOOK -> {
                val filteredBooks = state.books.filter { it.testament == chosenTestament }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        RpActionButton(
                            title = book.nameEn,
                            subtitle = "${book.nameTa}  (${book.chapterCount} ch)",
                            onClick = {
                                chosenBook = book
                                step = PickerStep.CHAPTER
                            },
                        )
                    }
                }
            }

            PickerStep.CHAPTER -> {
                val book = chosenBook ?: return@Column
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items((1..book.chapterCount).toList()) { ch ->
                        Button(
                            onClick = {
                                chosenChapter = ch
                                viewModel.selectBookAndChapter(book.id, ch)
                                step = PickerStep.VERSE
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RpSurface,
                                contentColor = RpTextWhite,
                            ),
                            border = BorderStroke(2.dp, RpAccentYellow),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier
                                .height(72.dp)
                                .semantics { contentDescription = "Chapter $ch" },
                        ) {
                            Text(
                                text = ch.toString(),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            PickerStep.VERSE -> {
                val book = chosenBook ?: return@Column
                Button(
                    onClick = { onPassageSelected(book.id, chosenChapter, null) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RpAccentYellow,
                        contentColor = RpBackground,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.padding(6.dp))
                    Text(
                        text = "READ WHOLE CHAPTER",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val verseNumbers = state.verses.map { it.verseNumber }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(verseNumbers) { v ->
                        Button(
                            onClick = { onPassageSelected(book.id, chosenChapter, v) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RpSurface,
                                contentColor = RpTextWhite,
                            ),
                            border = BorderStroke(2.dp, RpAccentYellow),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier
                                .height(72.dp)
                                .semantics { contentDescription = "Verse $v" },
                        ) {
                            Text(
                                text = v.toString(),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RpActionButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = RpSurface,
            contentColor = RpTextWhite,
        ),
        border = BorderStroke(2.dp, RpAccentYellow),
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RpAccentYellow,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RpTextWhite,
                textAlign = TextAlign.Center,
            )
        }
    }
}
