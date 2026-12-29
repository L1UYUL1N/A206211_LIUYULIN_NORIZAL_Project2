package com.huaweihealth.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthEntry
import com.huaweihealth.app.data.Intensity
import com.huaweihealth.app.data.local.HealthDatabase
import com.huaweihealth.app.data.local.UserProfileEntity
import com.huaweihealth.app.data.local.toEntity
import com.huaweihealth.app.data.local.toHealthEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

/**
 * 【Lab 5】Real Room test: it only runs on a device/emulator
 * (`./gradlew connectedDebugAndroidTest`).
 *
 * It proves that the DAO actually stores rows in SQLite and that the Flow
 * emits the new data — the same behaviour the app relies on.
 */
@RunWith(AndroidJUnit4::class)
class HealthDatabaseTest {

    private lateinit var database: HealthDatabase

    private fun entry(id: Long, title: String = "Room test") = HealthEntry(
        id = id,
        type = EntryType.WORKOUT,
        title = title,
        amount = 30f,
        note = "stored by Room",
        date = LocalDate.of(2026, 12, 3),
        time = LocalTime.of(7, 30),
        intensity = Intensity.MODERATE,
        createdAt = 1_800_000_000_000L
    )

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, HealthDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedEntry_isReadBackByTheFlow() = runBlocking {
        val dao = database.healthEntryDao()

        dao.insert(entry(id = 1).toEntity())

        val stored = dao.observeAll().first()
        assertEquals(1, stored.size)
        assertEquals("Room test", stored.single().toHealthEntry().title)
    }

    @Test
    fun dateAndTime_areStoredWithoutLosingValues() = runBlocking {
        val dao = database.healthEntryDao()
        val original = entry(id = 2)

        dao.insert(original.toEntity())

        val restored = dao.observeAll().first().single().toHealthEntry()
        assertEquals(original.date, restored.date)
        assertEquals(original.time, restored.time)
        assertEquals(original.type, restored.type)
        assertEquals(original.intensity, restored.intensity)
    }

    @Test
    fun deleteById_removesTheRow() = runBlocking {
        val dao = database.healthEntryDao()
        dao.insert(entry(id = 3).toEntity())

        dao.deleteById(3)

        assertTrue(dao.observeAll().first().isEmpty())
        assertNull(dao.findById(3))
    }

    @Test
    fun replaceAll_deletesOldRowsAndInsertsTheNewOnes() = runBlocking {
        val dao = database.healthEntryDao()
        dao.insert(entry(id = 4, title = "old").toEntity())

        dao.deleteAll()
        dao.insertAll(listOf(entry(id = 5, title = "new one").toEntity()))

        val stored = dao.observeAll().first()
        assertEquals(1, stored.size)
        assertEquals("new one", stored.single().toHealthEntry().title)
    }

    @Test
    fun profile_isUpsertedIntoTheSingleRow() = runBlocking {
        val dao = database.userProfileDao()

        dao.upsert(
            UserProfileEntity(
                userName = "Mei Ling",
                activityGoalMinutes = 45,
                sleepGoalHours = 7.5f,
                calorieGoal = 2000
            )
        )

        val stored = dao.observe().first()
        assertEquals("Mei Ling", stored?.userName)
        assertEquals(45, stored?.activityGoalMinutes)
        assertEquals(7.5f, stored?.sleepGoalHours ?: 0f, 0.001f)
    }
}
