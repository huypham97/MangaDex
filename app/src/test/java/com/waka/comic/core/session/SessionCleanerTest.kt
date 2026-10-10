package com.waka.comic.core.session

import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.database.SearchHistoryDao
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class SessionCleanerTest {

    private val storage = mockk<SessionStorage>()
    private val searchDao = mockk<SearchHistoryDao>()
    private val readingDao = mockk<ReadingHistoryDao>()
    private val cleaner = SessionCleanerImpl(storage, searchDao, readingDao)

    private fun stubAllOk() {
        coEvery { storage.clear() } just Runs
        coEvery { searchDao.deleteAll() } just Runs
        coEvery { readingDao.deleteAll() } just Runs
    }

    @Test
    fun `clear wipes tokens and both room tables`() = runTest {
        stubAllOk()

        cleaner.clear()

        coVerify(exactly = 1) { storage.clear() }
        coVerify(exactly = 1) { searchDao.deleteAll() }
        coVerify(exactly = 1) { readingDao.deleteAll() }
    }

    @Test
    fun `storage failure does not stop room cleanup`() = runTest {
        stubAllOk()
        coEvery { storage.clear() } throws IOException("disk")

        cleaner.clear() // không ném lỗi

        coVerify(exactly = 1) { searchDao.deleteAll() }
        coVerify(exactly = 1) { readingDao.deleteAll() }
    }

    @Test
    fun `room failure does not stop the other steps`() = runTest {
        stubAllOk()
        coEvery { searchDao.deleteAll() } throws IllegalStateException("room")

        cleaner.clear()

        coVerify(exactly = 1) { storage.clear() }
        coVerify(exactly = 1) { readingDao.deleteAll() }
    }
}
