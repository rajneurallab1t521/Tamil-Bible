package com.tamilbible

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tamilbible.core.navigation.TopLevelDestination
import com.tamilbible.domain.voice.VoiceIntent
import com.tamilbible.feature.bible.AccessiblePassagePickerScreen
import com.tamilbible.feature.bible.BibleScreen
import com.tamilbible.feature.bible.BibleViewModel
import com.tamilbible.feature.home.HomeScreen
import com.tamilbible.feature.library.LibraryScreen
import com.tamilbible.feature.library.SettingsScreen
import com.tamilbible.feature.listen.ListenViewModel
import com.tamilbible.feature.search.SearchScreen
import com.tamilbible.feature.voice.VoiceViewModel

private data class NavItem(
    val destination: TopLevelDestination,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelNavItems = listOf(
    NavItem(TopLevelDestination.HOME, R.string.nav_home, Icons.Default.Home),
    NavItem(TopLevelDestination.BIBLE, R.string.nav_bible, Icons.AutoMirrored.Filled.MenuBook),
    NavItem(TopLevelDestination.SEARCH, R.string.nav_search, Icons.Default.Search),
    NavItem(TopLevelDestination.LIBRARY, R.string.nav_library, Icons.Default.Bookmarks),
    NavItem(TopLevelDestination.SETTINGS, R.string.nav_settings, Icons.Default.Settings),
)

private const val ACCESSIBLE_PICKER_ROUTE = "accessible_picker"

@Composable
fun TamilBibleAppShell(
    modifier: Modifier = Modifier,
    bibleViewModel: BibleViewModel = hiltViewModel(),
    listenViewModel: ListenViewModel = hiltViewModel(),
    voiceViewModel: VoiceViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val listenState by listenViewModel.uiState.collectAsStateWithLifecycle()
    val bibleState by bibleViewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by voiceViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            voiceViewModel.setLanguageTag("en-US")
            voiceViewModel.startListening()
        }
    }

    // Stop reading when navigating back to main/home/search/library/settings if background audio is disabled
    LaunchedEffect(currentRoute, listenState.allowBackgroundAudio) {
        if (!listenState.allowBackgroundAudio &&
            currentRoute != null &&
            currentRoute != TopLevelDestination.BIBLE.route
        ) {
            listenViewModel.stop()
        }
    }

    // Stop reading when changing chapters if background audio is disabled
    var lastChapterKey by remember { mutableStateOf<Pair<Int?, Int>?>(null) }
    var skipNextChapterStop by remember { mutableStateOf(false) }
    LaunchedEffect(bibleState.selectedBook?.id, bibleState.selectedChapter) {
        val currentKey = bibleState.selectedBook?.id to bibleState.selectedChapter
        if (lastChapterKey != null && lastChapterKey != currentKey) {
            if (skipNextChapterStop) {
                skipNextChapterStop = false
            } else if (!listenState.allowBackgroundAudio) {
                listenViewModel.stop()
            }
        }
        lastChapterKey = currentKey
    }

    // Stop reading when app goes to background unless allowBackgroundAudio is enabled
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, listenState.allowBackgroundAudio) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && !listenState.allowBackgroundAudio) {
                listenViewModel.stop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Handle 1-tap English voice results directly without any extra dialog
    LaunchedEffect(Unit) {
        voiceViewModel.navigatedCommands.collect { cmd ->
            when (cmd.intent) {
                VoiceIntent.OPEN_BOOK,
                VoiceIntent.OPEN_CHAPTER,
                VoiceIntent.OPEN_VERSE,
                VoiceIntent.OPEN_VERSE_RANGE -> {
                    val bookId = cmd.bookId ?: return@collect
                    val chapter = cmd.chapter ?: 1
                    skipNextChapterStop = true
                    bibleViewModel.selectBookAndChapter(bookId, chapter)
                    navController.navigate(TopLevelDestination.BIBLE.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    listenViewModel.playFromReference(bookId, chapter, cmd.startVerse)
                }
                VoiceIntent.NEXT_CHAPTER -> bibleViewModel.nextChapter()
                VoiceIntent.PREVIOUS_CHAPTER -> bibleViewModel.previousChapter()
                VoiceIntent.READ_CURRENT_CHAPTER -> {
                    val bState = bibleViewModel.uiState.value
                    val book = bState.selectedBook ?: return@collect
                    listenViewModel.playChapter(
                        bibleVersion = bState.version?.code ?: "TAMIL_OV_1957",
                        bookId = book.id,
                        osisId = book.osisId,
                        bookDisplayName = book.nameTa,
                        chapter = bState.selectedChapter,
                    )
                }
                VoiceIntent.PAUSE_AUDIO -> listenViewModel.pause()
                VoiceIntent.RESUME_AUDIO -> listenViewModel.resume()
                VoiceIntent.STOP_AUDIO -> listenViewModel.stop()
                else -> Unit
            }
        }
    }

    // Auto-confirm medium confidence voice matches for frictionless 1-tap navigation
    LaunchedEffect(voiceState.confirmationCommand) {
        if (voiceState.confirmationCommand != null) {
            voiceViewModel.confirmPendingCommand()
        }
    }

    LaunchedEffect(voiceState.errorMessage) {
        val err = voiceState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        voiceViewModel.clearError()
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (currentRoute == TopLevelDestination.HOME.route ||
                currentRoute == TopLevelDestination.BIBLE.route ||
                currentRoute == TopLevelDestination.SEARCH.route
            ) {
                FloatingActionButton(
                    onClick = {
                        if (voiceState.isListening) {
                            voiceViewModel.cancelListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                voiceViewModel.setLanguageTag("en-US")
                                voiceViewModel.startListening()
                            } else {
                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (voiceState.isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (voiceState.isListening) "Stop Listening" else "Voice Search (English)",
                    )
                }
            }
        },
        bottomBar = {
            if (currentRoute != ACCESSIBLE_PICKER_ROUTE) {
                NavigationBar {
                    topLevelNavItems.forEach { item ->
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = currentRoute == item.destination.route,
                            onClick = {
                                navController.navigate(item.destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = item.icon, contentDescription = label) },
                            label = { Text(text = label, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            val openInBible: (Int, Int) -> Unit = { bookId, chapter ->
                bibleViewModel.selectBookAndChapter(bookId, chapter)
                navController.navigate(TopLevelDestination.BIBLE.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            composable(TopLevelDestination.HOME.route) {
                HomeScreen(onOpenChapter = openInBible)
            }
            composable(TopLevelDestination.BIBLE.route) {
                BibleScreen(
                    isAudioPlaying = listenState.isPlaying,
                    isAudioPaused = listenState.isPaused,
                    onOpenAccessiblePicker = {
                        navController.navigate(ACCESSIBLE_PICKER_ROUTE)
                    },
                    onListenChapter = { versionCode, bookId, osisId, bookNameTa, chapter ->
                        listenViewModel.playChapter(
                            bibleVersion = versionCode,
                            bookId = bookId,
                            osisId = osisId,
                            bookDisplayName = bookNameTa,
                            chapter = chapter,
                        )
                    },
                    onListenVerse = { bookNameTa, chapter, verseNumber, verseText ->
                        listenViewModel.playVerse(
                            bookDisplayName = bookNameTa,
                            chapter = chapter,
                            verseNumber = verseNumber,
                            verseText = verseText,
                        )
                    },
                    onTogglePlayPause = listenViewModel::togglePlayPause,
                    onStopAudio = listenViewModel::stop,
                    viewModel = bibleViewModel,
                )
            }
            composable(ACCESSIBLE_PICKER_ROUTE) {
                AccessiblePassagePickerScreen(
                    onPassageSelected = { bookId, chapter, verseNumber ->
                        skipNextChapterStop = true
                        bibleViewModel.selectBookAndChapter(bookId, chapter)
                        navController.popBackStack()
                        listenViewModel.playFromReference(bookId, chapter, verseNumber)
                    },
                    onBack = { navController.popBackStack() },
                    viewModel = bibleViewModel,
                )
            }
            composable(TopLevelDestination.SEARCH.route) {
                SearchScreen(
                    onOpenReference = { bookId, chapter, verse ->
                        bibleViewModel.selectBookAndChapter(bookId, chapter, verse)
                        navController.navigate(TopLevelDestination.BIBLE.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(TopLevelDestination.LIBRARY.route) {
                LibraryScreen(onOpenChapter = openInBible)
            }
            composable(TopLevelDestination.SETTINGS.route) {
                SettingsScreen(
                    audioTitle = listenState.title,
                    isAudioPlaying = listenState.isPlaying,
                    sleepTimerMinutes = listenState.sleepTimerMinutes,
                    onTogglePlayPause = listenViewModel::togglePlayPause,
                    onStopAudio = listenViewModel::stop,
                    onSleepTimerSelected = listenViewModel::setSleepTimer,
                )
            }
        }

        if (voiceState.isListening) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = voiceState.partialTranscript.ifBlank { "Listening (English)… e.g. \"John 3 16\"" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = voiceViewModel::cancelListening) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
