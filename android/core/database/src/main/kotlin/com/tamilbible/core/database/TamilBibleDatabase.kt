package com.tamilbible.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(
    entities = [
        BibleVersionEntity::class,
        BibleBookEntity::class,
        BibleBookAliasEntity::class,
        BibleChapterEntity::class,
        BibleVerseEntity::class,
        BibleVerseFtsEntity::class,
        UserBookmarkEntity::class,
        UserHighlightEntity::class,
        UserNoteEntity::class,
        UserReadingHistoryEntity::class,
        ReadingPlanEntity::class,
        ReadingPlanDayEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class TamilBibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao
    abstract fun userLibraryDao(): UserLibraryDao
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TamilBibleDatabase =
        Room.databaseBuilder(
            context,
            TamilBibleDatabase::class.java,
            "tamil_bible.db",
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideBibleDao(database: TamilBibleDatabase): BibleDao = database.bibleDao()

    @Provides
    fun provideUserLibraryDao(database: TamilBibleDatabase): UserLibraryDao = database.userLibraryDao()
}
