package com.tamilbible.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tamilbible.core.designsystem.AppThemeMode
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
)

enum class VoiceGender(val displayName: String) {
    FEMALE("Female (பெண்)"),
    MALE("Male (ஆண்)"),
}

enum class ReaderFontFamily(val displayName: String) {
    SANS_SERIF("Clean Sans"),
    SERIF("Classic Serif"),
    MONOSPACE("Fixed Mono"),
}

enum class SearchScaleSize(val label: String, val scale: Float) {
    XS("XS", 0.65f),
    S("S", 0.75f),
    M("M", 0.88f),
    L("L", 1.0f),
    XL("XL", 1.15f),
    XXL("XXL", 1.3f),
    XXXL("XXXL", 1.48f),
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val fontSizeSp: Float = 40f,
    val fontFamily: ReaderFontFamily = ReaderFontFamily.SANS_SERIF,
    val isBoldText: Boolean = true,
    val searchScaleSize: SearchScaleSize = SearchScaleSize.XXL,
    val appLanguage: String = "ta",
    val lastBookId: Int = 43,
    val lastChapterNumber: Int = 1,
    val lastVerseNumber: Int = 1,
    val voiceGender: VoiceGender = VoiceGender.MALE,
    val allowBackgroundAudio: Boolean = false,
    val playbackSpeed: Float = 1.0f,
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val LAST_BOOK_ID = intPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val LAST_VERSE = intPreferencesKey("last_verse")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val ALLOW_BACKGROUND_AUDIO = booleanPreferencesKey("allow_background_audio")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val IS_BOLD_TEXT = booleanPreferencesKey("is_bold_text")
        val SEARCH_SCALE_SIZE = stringPreferencesKey("search_scale_size")
    }

    val userPreferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        val theme = runCatching {
            AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name)
        }.getOrDefault(AppThemeMode.DARK)

        val gender = runCatching {
            VoiceGender.valueOf(prefs[Keys.VOICE_GENDER] ?: VoiceGender.MALE.name)
        }.getOrDefault(VoiceGender.MALE)

        val fontFamily = runCatching {
            ReaderFontFamily.valueOf(prefs[Keys.FONT_FAMILY] ?: ReaderFontFamily.SANS_SERIF.name)
        }.getOrDefault(ReaderFontFamily.SANS_SERIF)

        val searchScale = runCatching {
            SearchScaleSize.valueOf(prefs[Keys.SEARCH_SCALE_SIZE] ?: SearchScaleSize.XXL.name)
        }.getOrDefault(SearchScaleSize.XXL)

        UserPreferences(
            themeMode = theme,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 40f,
            fontFamily = fontFamily,
            isBoldText = prefs[Keys.IS_BOLD_TEXT] ?: true,
            searchScaleSize = searchScale,
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "ta",
            lastBookId = prefs[Keys.LAST_BOOK_ID] ?: 43,
            lastChapterNumber = prefs[Keys.LAST_CHAPTER] ?: 1,
            lastVerseNumber = prefs[Keys.LAST_VERSE] ?: 1,
            voiceGender = gender,
            allowBackgroundAudio = prefs[Keys.ALLOW_BACKGROUND_AUDIO] ?: false,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontSizeSp(sizeSp: Float) {
        dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 40f) }
    }

    suspend fun setAppLanguage(languageCode: String) {
        dataStore.edit { it[Keys.APP_LANGUAGE] = languageCode }
    }

    suspend fun setVoiceGender(gender: VoiceGender) {
        dataStore.edit { it[Keys.VOICE_GENDER] = gender.name }
    }

    suspend fun setAllowBackgroundAudio(allow: Boolean) {
        dataStore.edit { it[Keys.ALLOW_BACKGROUND_AUDIO] = allow }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }

    suspend fun setFontFamily(family: ReaderFontFamily) {
        dataStore.edit { it[Keys.FONT_FAMILY] = family.name }
    }

    suspend fun setIsBoldText(bold: Boolean) {
        dataStore.edit { it[Keys.IS_BOLD_TEXT] = bold }
    }

    suspend fun setSearchScaleSize(size: SearchScaleSize) {
        dataStore.edit { it[Keys.SEARCH_SCALE_SIZE] = size.name }
    }

    suspend fun saveLastReadPosition(bookId: Int, chapterNumber: Int, verseNumber: Int = 1) {
        dataStore.edit {
            it[Keys.LAST_BOOK_ID] = bookId
            it[Keys.LAST_CHAPTER] = chapterNumber
            it[Keys.LAST_VERSE] = verseNumber
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.userPreferencesDataStore
}
