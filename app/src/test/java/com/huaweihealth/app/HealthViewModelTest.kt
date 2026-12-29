package com.huaweihealth.app

import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthRepository
import com.huaweihealth.app.data.InMemoryHealthRepository
import com.huaweihealth.app.data.demoEntries
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.pm25ToUsAqi
import com.huaweihealth.app.viewmodel.HealthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * 【Lab 5】The ViewModel now talks to a [HealthRepository]. These JVM tests use
 * [InMemoryHealthRepository], so they run on the computer without Room or an
 * emulator, while still going through the same ViewModel code as the app.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModelTest {

    private val mainDispatcher = UnconfinedTestDispatcher()

    private fun newRepository() = InMemoryHealthRepository(demoEntries())

    private fun newViewModel(repository: HealthRepository = newRepository()) =
        HealthViewModel(repository)

    @Before
    fun setUp() {
        // viewModelScope runs on Dispatchers.Main: give it a test dispatcher.
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addEntry_appearsInSharedStateAndHistory() {
        val viewModel = newViewModel()
        val beforeCount = viewModel.entries.size
        val beforeMinutes = viewModel.todayWorkoutMinutes

        val id = viewModel.addEntry(
            type = EntryType.WORKOUT,
            title = "Unit-test run",
            amount = 20f,
            note = "Added from JUnit"
        )

        assertEquals(beforeCount + 1, viewModel.entries.size)
        assertEquals(beforeMinutes + 20, viewModel.todayWorkoutMinutes)
        assertNotNull(viewModel.entryById(id))
        assertEquals("Unit-test run", viewModel.entryById(id)?.title)
    }

    @Test
    fun deleteEntry_removesItEverywhere() {
        val viewModel = newViewModel()
        val id = viewModel.addEntry(
            type = EntryType.MEAL,
            title = "Test meal",
            amount = 500f,
            note = ""
        )

        viewModel.deleteEntry(id)

        assertNull(viewModel.entryById(id))
        assertTrue(viewModel.entries.none { it.id == id })
    }

    @Test
    fun changingActivityGoal_changesMovementScore() {
        val viewModel = newViewModel()
        val originalScore = viewModel.scoreBreakdown(viewModel.today).movement

        viewModel.updateActivityGoal(120)

        val newScore = viewModel.scoreBreakdown(viewModel.today).movement
        assertTrue("A larger goal should reduce the movement points", newScore < originalScore)
    }

    @Test
    fun formatHours_convertsDecimalHours() {
        assertEquals("7h 30m", formatHours(7.5f))
        assertEquals("8h", formatHours(8f))
        assertEquals("45m", formatHours(0.75f))
    }

    @Test
    fun profileName_isSharedThroughUiState() {
        val viewModel = newViewModel()

        viewModel.updateUserName("  Mei Ling  ")

        assertEquals("Mei Ling", viewModel.uiState.userName)
    }

    @Test
    fun resetDemoData_restoresEntriesAndGoals() {
        val viewModel = newViewModel()
        viewModel.addEntry(EntryType.MEAL, "Extra snack", 300f, "")
        viewModel.updateActivityGoal(90)
        viewModel.deleteEntry(viewModel.entries.first().id)

        viewModel.resetDemoData()

        assertEquals(18, viewModel.entries.size)
        assertEquals(30, viewModel.uiState.activityGoalMinutes)
        assertEquals("LIUYULIN", viewModel.uiState.userName)
    }

    // ------------------------------------------------------------------
    // New in Lab 5: the ViewModel really writes through the repository.
    // ------------------------------------------------------------------

    @Test
    fun addedEntry_isWrittenToTheRepository() = runBlocking {
        val repository = newRepository()
        val viewModel = HealthViewModel(repository)

        val id = viewModel.addEntry(EntryType.WORKOUT, "Room run", 25f, "")

        val stored = repository.entries.first().firstOrNull { it.id == id }
        assertNotNull("The repository should receive the new row", stored)
        assertEquals("Room run", stored?.title)
    }

    @Test
    fun deletedEntry_isRemovedFromTheRepository() = runBlocking {
        val repository = newRepository()
        val viewModel = HealthViewModel(repository)
        val id = viewModel.addEntry(EntryType.SLEEP, "Nap", 1.5f, "")

        viewModel.deleteEntry(id)

        assertTrue(repository.entries.first().none { it.id == id })
    }

    @Test
    fun goalChange_isPersistedInTheRepository() = runBlocking {
        val repository = newRepository()
        val viewModel = HealthViewModel(repository)

        viewModel.updateSleepGoal(9f)

        val storedProfile = repository.profile.first()
        assertNotNull(storedProfile)
        assertEquals(9f, storedProfile!!.sleepGoalHours, 0.001f)
    }

    @Test
    fun userName_isPersistedInTheRepository() = runBlocking {
        val repository = newRepository()
        val viewModel = HealthViewModel(repository)

        viewModel.updateUserName("Mei Ling")

        assertEquals("Mei Ling", repository.profile.first()?.userName)
    }

    @Test
    fun pm25_isConvertedToApproximateUsAqi() {
        assertEquals(58, pm25ToUsAqi(15.5))
        assertNull(pm25ToUsAqi(null))
    }
}
