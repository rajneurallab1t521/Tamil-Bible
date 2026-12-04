package com.tamilbible.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.domain.repository.BibleRepository
import com.tamilbible.domain.user.ReadingPlan
import com.tamilbible.domain.user.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val lastBookId: Int = 43,
    val lastChapter: Int = 1,
    val dailyVerseText: String = "",
    val activePlan: ReadingPlan? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    preferencesRepository: UserPreferencesRepository,
    userLibraryRepository: UserLibraryRepository,
    bibleRepository: BibleRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        preferencesRepository.userPreferences,
        userLibraryRepository.observeReadingPlans(),
        bibleRepository.observeChapterVerses(versionId = 1, bookId = 43, chapterNumber = 3),
    ) { prefs, plans, john3 ->
        val verse16 = john3.find { it.verseNumber == 16 }?.verseText.orEmpty()
        HomeUiState(
            lastBookId = prefs.lastBookId,
            lastChapter = prefs.lastChapterNumber,
            dailyVerseText = verse16,
            activePlan = plans.firstOrNull(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}

@Composable
fun HomeScreen(
    onOpenChapter: (bookId: Int, chapter: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "வணக்கம் / Welcome",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "தமிழ் வேதாகமம் (1957) — 100% Offline",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("இன்றைய வசனம் / Verse of the Day", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (state.dailyVerseText.isNotBlank()) {
                            "${state.dailyVerseText}\n— யோவான் 3:16"
                        } else {
                            "Loading offline Scripture…"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { onOpenChapter(43, 3) }) {
                        Text("Read Chapter")
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("தொடர்ந்து வாசிக்க / Continue Reading", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Last position: Book #${state.lastBookId}, Chapter ${state.lastChapter}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { onOpenChapter(state.lastBookId, state.lastChapter) }) {
                        Text("Continue")
                    }
                }
            }
        }

        state.activePlan?.let { plan ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(plan.titleTa, style = MaterialTheme.typography.titleMedium)
                        Text(plan.titleEn, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        val progress = if (plan.totalDays > 0) {
                            plan.completedDays.toFloat() / plan.totalDays
                        } else 0f
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${plan.completedDays} / ${plan.totalDays} days completed",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
