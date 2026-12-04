package com.tamilbible.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.tamilbible.core.designsystem.AppThemeMode
import com.tamilbible.data.preferences.ReaderFontFamily
import com.tamilbible.data.preferences.SearchScaleSize
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.data.preferences.VoiceGender
import com.tamilbible.domain.user.Bookmark
import com.tamilbible.domain.user.Highlight
import com.tamilbible.domain.user.ReadingHistoryEntry
import com.tamilbible.domain.user.ReadingPlanDay
import com.tamilbible.domain.user.UserLibraryRepository
import com.tamilbible.domain.user.UserNote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val bookmarks: List<Bookmark> = emptyList(),
    val highlights: List<Highlight> = emptyList(),
    val notes: List<UserNote> = emptyList(),
    val history: List<ReadingHistoryEntry> = emptyList(),
    val planDays: List<ReadingPlanDay> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val fontSizeSp: Float = 40f,
    val fontFamily: ReaderFontFamily = ReaderFontFamily.SANS_SERIF,
    val isBoldText: Boolean = true,
    val searchScaleSize: SearchScaleSize = SearchScaleSize.XXL,
    val voiceGender: VoiceGender = VoiceGender.MALE,
    val allowBackgroundAudio: Boolean = false,
    val playbackSpeed: Float = 1.0f,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val userLibraryRepository: UserLibraryRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<LibraryUiState> = combine(
        userLibraryRepository.observeBookmarks(),
        userLibraryRepository.observeAllHighlights(),
        userLibraryRepository.observeNotes(),
        userLibraryRepository.observeHistory(),
        combine(
            userLibraryRepository.observePlanDays(planId = 1),
            preferencesRepository.userPreferences,
        ) { days, prefs -> days to prefs },
    ) { bookmarks, highlights, notes, history, (days, prefs) ->
        LibraryUiState(
            bookmarks = bookmarks,
            highlights = highlights,
            notes = notes,
            history = history,
            planDays = days,
            themeMode = prefs.themeMode,
            fontSizeSp = prefs.fontSizeSp,
            fontFamily = prefs.fontFamily,
            isBoldText = prefs.isBoldText,
            searchScaleSize = prefs.searchScaleSize,
            voiceGender = prefs.voiceGender,
            allowBackgroundAudio = prefs.allowBackgroundAudio,
            playbackSpeed = prefs.playbackSpeed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.setFontSizeSp(sizeSp) }
    }

    fun setVoiceGender(gender: VoiceGender) {
        viewModelScope.launch { preferencesRepository.setVoiceGender(gender) }
    }

    fun setAllowBackgroundAudio(allow: Boolean) {
        viewModelScope.launch { preferencesRepository.setAllowBackgroundAudio(allow) }
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { preferencesRepository.setPlaybackSpeed(speed) }
    }

    fun setFontFamily(family: ReaderFontFamily) {
        viewModelScope.launch { preferencesRepository.setFontFamily(family) }
    }

    fun setIsBoldText(bold: Boolean) {
        viewModelScope.launch { preferencesRepository.setIsBoldText(bold) }
    }

    fun setSearchScaleSize(size: SearchScaleSize) {
        viewModelScope.launch { preferencesRepository.setSearchScaleSize(size) }
    }

    fun togglePlanDay(dayId: Long, completed: Boolean) {
        viewModelScope.launch { userLibraryRepository.setPlanDayCompleted(dayId, completed) }
    }
}

@Composable
fun LibraryScreen(
    onOpenChapter: (bookId: Int, chapter: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Saved", "Plans")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(title) },
                )
            }
        }

        when (tabIndex) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item { Text("Bookmarks (${state.bookmarks.size})", style = MaterialTheme.typography.titleMedium) }
                items(state.bookmarks, key = { "b_${it.id}" }) { bm ->
                    Text(
                        text = "${bm.bookNameTa} ${bm.chapterNumber}:${bm.verseNumber}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(bm.bookId, bm.chapterNumber) }
                            .padding(vertical = 6.dp),
                    )
                    HorizontalDivider()
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Notes (${state.notes.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(state.notes, key = { "n_${it.id}" }) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(note.bookId, note.chapterNumber) }
                            .padding(vertical = 6.dp),
                    ) {
                        Text(
                            text = "${note.bookNameTa} ${note.chapterNumber}:${note.verseNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = note.noteText, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Recent History (${state.history.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(state.history, key = { "h_${it.id}" }) { h ->
                    Text(
                        text = "${h.bookNameTa} ${h.chapterNumber}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(h.bookId, h.chapterNumber) }
                            .padding(vertical = 6.dp),
                    )
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Text("நற்செய்தி 3-நாள் வாசிப்புத் திட்டம்", style = MaterialTheme.typography.titleMedium)
                }
                items(state.planDays, key = { it.id }) { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(day.bookId, day.chapterNumber) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Day ${day.dayNumber}: ${day.bookNameTa} ${day.chapterNumber}")
                        Checkbox(
                            checked = day.isCompleted,
                            onCheckedChange = { viewModel.togglePlanDay(day.id, it) },
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    audioTitle: String = "",
    isAudioPlaying: Boolean = false,
    sleepTimerMinutes: Int? = null,
    onTogglePlayPause: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onSleepTimerSelected: (Int?) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings / அமைப்புகள்", style = MaterialTheme.typography.headlineSmall)

        // Voice & Audio Settings (moved from Listen)
        Text("Voice & Audio (குரல் மற்றும் ஒலி)", style = MaterialTheme.typography.titleMedium)

        if (audioTitle.isNotBlank()) {
            Text(text = audioTitle, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onTogglePlayPause) {
                    Text(if (isAudioPlaying) "Pause" else "Play")
                }
                OutlinedButton(onClick = onStopAudio) {
                    Text("Stop")
                }
            }
        }

        Text("Voice Gender", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceGender.entries.forEach { gender ->
                FilterChip(
                    selected = state.voiceGender == gender,
                    onClick = { viewModel.setVoiceGender(gender) },
                    label = { Text(gender.displayName) },
                )
            }
        }

        Text("Playback Speed", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                FilterChip(
                    selected = state.playbackSpeed == speed,
                    onClick = { viewModel.setPlaybackSpeed(speed) },
                    label = { Text("${speed}x") },
                )
            }
        }

        Text("Sleep Timer", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null, 15, 30, 60).forEach { mins ->
                FilterChip(
                    selected = sleepTimerMinutes == mins,
                    onClick = { onSleepTimerSelected(mins) },
                    label = { Text(if (mins == null) "Off" else "${mins}m") },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Allow Background Reading", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "When off, audio stops when leaving Bible, changing chapters, or minimizing the app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = state.allowBackgroundAudio,
                onCheckedChange = viewModel::setAllowBackgroundAudio,
            )
        }

        HorizontalDivider()

        // Color Theme
        Text("Color Theme (நிறத் தீம்)", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.themeMode == mode,
                    onClick = { viewModel.setThemeMode(mode) },
                    label = { Text(mode.displayName) },
                )
            }
        }

        HorizontalDivider()

        // Font Size & Style
        Text("Reader Font Size: ${state.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = state.fontSizeSp,
            onValueChange = viewModel::setFontSize,
            valueRange = 14f..40f,
        )

        Text("Font Style", style = MaterialTheme.typography.labelMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReaderFontFamily.entries.forEach { family ->
                FilterChip(
                    selected = state.fontFamily == family,
                    onClick = { viewModel.setFontFamily(family) },
                    label = { Text(family.displayName) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Bold Scripture Text", style = MaterialTheme.typography.titleSmall)
            Switch(
                checked = state.isBoldText,
                onCheckedChange = viewModel::setIsBoldText,
            )
        }

        HorizontalDivider()

        Text("Search Page Size", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SearchScaleSize.entries.forEach { size ->
                FilterChip(
                    selected = state.searchScaleSize == size,
                    onClick = { viewModel.setSearchScaleSize(size) },
                    label = { Text(size.label) },
                )
            }
        }

        Text(
            text = "Privacy: All bookmarks, highlights, notes, and reading history are stored locally on your device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}
