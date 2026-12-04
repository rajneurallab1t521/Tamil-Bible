package com.tamilbible

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamilbible.core.designsystem.TamilBibleTheme
import com.tamilbible.data.preferences.UserPreferences
import com.tamilbible.data.preferences.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by userPreferencesRepository.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            TamilBibleTheme(themeMode = prefs.themeMode) {
                TamilBibleAppShell()
            }
        }
    }
}
