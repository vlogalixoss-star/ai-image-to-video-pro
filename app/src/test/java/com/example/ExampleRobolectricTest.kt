package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.StudioDraftEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app_name matches AI Image to Video Pro`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("AI Image to Video Pro", appName)
    }

    @Test
    fun `idempotent credit deduction prevents double charge and insufficient overdraft`() = runTest {
        val creditDao = db.creditDao()
        creditDao.ensureInitialized(welcomeBonus = 100)
        assertEquals(100, creditDao.getWallet()?.balance)

        // First deduction succeeds
        val first = creditDao.deductCreditsIdempotent("gen_job_1", 20, "job_1", "30s 720p")
        assertTrue(first)
        assertEquals(80, creditDao.getWallet()?.balance)

        // Duplicate call with same referenceKey does NOT deduct again
        val duplicate = creditDao.deductCreditsIdempotent("gen_job_1", 20, "job_1", "30s 720p")
        assertTrue(duplicate)
        assertEquals(80, creditDao.getWallet()?.balance)

        // Overdraft deduction fails without changing balance
        val overdraft = creditDao.deductCreditsIdempotent("gen_job_2", 120, "job_2", "90s 1080p")
        assertFalse(overdraft)
        assertEquals(80, creditDao.getWallet()?.balance)
    }

    @Test
    fun `studio draft persists scenario and image across reload`() = runTest {
        val draftDao = db.studioDraftDao()
        draftDao.upsertDraft(
            StudioDraftEntity(
                imagePath = "/tmp/sample.jpg",
                scenarioText = "Person opens car door and drives away smoothly.",
                durationSeconds = 30
            )
        )
        val loaded = draftDao.getDraft()
        assertEquals("/tmp/sample.jpg", loaded?.imagePath)
        assertEquals("Person opens car door and drives away smoothly.", loaded?.scenarioText)
        assertEquals(30, loaded?.durationSeconds)
    }
}
