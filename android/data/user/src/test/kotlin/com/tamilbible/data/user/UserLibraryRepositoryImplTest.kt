package com.tamilbible.data.user

import com.tamilbible.core.database.UserBookmarkEntity
import com.tamilbible.core.database.UserLibraryDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UserLibraryRepositoryImplTest {

    private val dao: UserLibraryDao = mockk(relaxed = true)
    private val repository = UserLibraryRepositoryImpl(dao)

    @Test
    fun `toggleBookmark inserts when absent and deletes when present`() = runTest {
        coEvery { dao.findBookmark(1, 43, 3, 16) } returns null
        repository.toggleBookmark(1, 43, "யோவான்", 3, 16)
        coVerify(exactly = 1) { dao.insertBookmark(any()) }

        coEvery { dao.findBookmark(1, 43, 3, 16) } returns UserBookmarkEntity(
            id = 5L,
            versionId = 1,
            bookId = 43,
            bookNameTa = "யோவான்",
            chapterNumber = 3,
            verseNumber = 16,
            createdAt = 100L,
        )
        repository.toggleBookmark(1, 43, "யோவான்", 3, 16)
        coVerify(exactly = 1) { dao.deleteBookmarkById(5L) }
    }
}
