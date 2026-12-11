package com.damminhchien.qrscan.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class CodeRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: CodeRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = CodeRepository(database.scanDao(), database.savedCodeDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `chong trung trong 3000ms hoat dong dung`() = runBlocking {
        val now = 10_000L
        val added1 = repository.addScan("https://example.com", "QR_CODE", now)
        assertTrue(added1)

        val added2 = repository.addScan("https://example.com", "QR_CODE", now + 1000)
        assertFalse(added2)

        val history1 = repository.history().first()
        assertEquals(1, history1.size)

        val added3 = repository.addScan("https://example.com", "QR_CODE", now + 4000)
        assertTrue(added3)

        val history2 = repository.history().first()
        assertEquals(2, history2.size)
    }

    @Test
    fun `xoa tung muc va xoa tat ca lich su`() = runBlocking {
        repository.addScan("raw1", "QR_CODE", 1000L)
        repository.addScan("raw2", "QR_CODE", 2000L)

        val history = repository.history().first()
        assertEquals(2, history.size)

        repository.deleteScan(history.first().id)
        val afterDelete = repository.history().first()
        assertEquals(1, afterDelete.size)
        assertEquals("raw1", afterDelete.first().raw)

        repository.clearHistory()
        val afterClear = repository.history().first()
        assertTrue(afterClear.isEmpty())
    }

    @Test
    fun `luu va xoa ma da luu`() = runBlocking {
        repository.save("Wifi Cafe", "WIFI:S:Cafe;;", 5000L)
        val savedList = repository.saved().first()
        assertEquals(1, savedList.size)
        assertEquals("Wifi Cafe", savedList.first().title)

        repository.deleteSaved(savedList.first().id)
        val emptySaved = repository.saved().first()
        assertTrue(emptySaved.isEmpty())
    }
}
