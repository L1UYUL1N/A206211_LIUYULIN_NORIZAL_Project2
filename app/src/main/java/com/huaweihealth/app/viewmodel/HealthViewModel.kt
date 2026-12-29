package com.huaweihealth.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.huaweihealth.app.data.AirQualityApiClient
import com.huaweihealth.app.data.AirQualityData
import com.huaweihealth.app.data.AirQualityUiState
import com.huaweihealth.app.data.CloudRepository
import com.huaweihealth.app.data.CommunityPost
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthEntry
import com.huaweihealth.app.data.HealthRepository
import com.huaweihealth.app.data.HealthUiState
import com.huaweihealth.app.data.InMemoryHealthRepository
import com.huaweihealth.app.data.Intensity
import com.huaweihealth.app.data.UserProfile
import com.huaweihealth.app.data.demoCommunityPosts
import com.huaweihealth.app.data.demoEntries
import com.huaweihealth.app.data.toUserProfile
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** One calendar day summarised for the weekly charts. */
data class DaySummary(
    val date: LocalDate,
    val label: String,
    val workoutMinutes: Int,
    val calories: Int,
    val sleepHours: Float,
    val score: Int,
    val hasEntries: Boolean
)

/** The three weighted pieces of the daily wellness score. */
data class ScoreBreakdown(
    val movement: Int,
    val sleep: Int,
    val food: Int
) {
    val total: Int
        get() = (movement + sleep + food).coerceIn(0, 100)
}

/**
 * 【Lab 5｜5. ViewModel + Repository】
 *
 * The ViewModel is still the single source of truth for the UI, but it no
 * longer owns the data: every read comes from [HealthRepository] (Room), and
 * every write is forwarded to the repository, which stores it in the database.
 *
 * The public API is unchanged, so Home / History / Add / Insights / Profile /
 * Detail compile and behave exactly as before — the UI did not need any change.
 */
class HealthViewModel(
    private val repository: HealthRepository,
    private val cloudRepository: CloudRepository? = null
) : ViewModel() {

    /**
     * Used by @Preview composables and JVM unit tests: an in-memory repository
     * with the sample week, so no database or emulator is required.
     */
    constructor() : this(InMemoryHealthRepository(initialEntries = demoEntries()))

    // 【Lab 2｜State】状态变量名 uiState；mutableStateOf 让 Compose 自动重组。
    var uiState by mutableStateOf(HealthUiState())
        private set

    /** Project 2 — live air-quality data from the REST API. */
    var airQuality by mutableStateOf(AirQualityUiState())
        private set

    /** Project 2 — Firestore community board; local demo fallback when unconfigured. */
    var communityPosts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set

    var communityLoading by mutableStateOf(false)
        private set

    var cloudStatus by mutableStateOf("Cloud not checked yet")
        private set

    /** Next id to hand to a new row; kept in sync with the ids stored in Room. */
    private var nextId: Long = 1L

    // Rows written/deleted in this session whose database round-trip is not
    // visible in the current Flow snapshot yet. They protect the optimistic
    // in-memory update from a stale emissions race.
    private val insertingIds = mutableSetOf<Long>()
    private val deletingIds = mutableSetOf<Long>()

    init {
        // 1) First launch only: put the sample week into the empty database.
        viewModelScope.launch {
            repository.seedDefaults(demoEntries(), UserProfile())
        }
        // 2) Observe Room: every insert/delete re-emits the table and updates uiState.
        observeEntries()
        observeProfile()
    }

    // ---------------------------------------------------------------------
    // Room -> ViewModel
    // ---------------------------------------------------------------------

    private fun observeEntries() {
        viewModelScope.launch {
            repository.entries.collect { stored ->
                val storedIds = stored.mapTo(HashSet()) { it.id }

                // Hide rows whose delete has not reached Room yet, and keep rows
                // whose insert has not been read back yet (instant UI feedback).
                val pendingInserts = uiState.entries
                    .filter { it.id in insertingIds && it.id !in storedIds }
                insertingIds.retainAll(storedIds)
                deletingIds.retainAll(storedIds)

                nextId = maxOf(nextId, (storedIds.maxOrNull() ?: 0L) + 1L)

                uiState = uiState.copy(
                    entries = stored.filterNot { it.id in deletingIds } + pendingInserts
                )
            }
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            repository.profile.collect { profile ->
                if (profile != null) {
                    uiState = uiState.copy(
                        userName = profile.userName,
                        activityGoalMinutes = profile.activityGoalMinutes,
                        sleepGoalHours = profile.sleepGoalHours,
                        calorieGoal = profile.calorieGoal
                    )
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Shared state readers
    // ---------------------------------------------------------------------

    val entries: List<HealthEntry>
        get() = uiState.entries.sortedWith(
            compareByDescending<HealthEntry> { it.date }
                .thenByDescending { it.createdAt }
        )

    val today: LocalDate
        get() = LocalDate.now()

    val todayEntries: List<HealthEntry>
        get() = entries.filter { it.date == today }

    val todayWorkoutMinutes: Int
        get() = todayEntries
            .filter { it.type == EntryType.WORKOUT }
            .sumOf { it.amount.roundToInt() }

    val todayCalories: Int
        get() = todayEntries
            .filter { it.type == EntryType.MEAL }
            .sumOf { it.amount.roundToInt() }

    val todayBurn: Int
        get() = todayEntries
            .filter { it.type == EntryType.WORKOUT }
            .sumOf { estimatedBurn(it) }

    val latestSleep: HealthEntry?
        get() = entries
            .filter { it.type == EntryType.SLEEP }
            .maxWithOrNull(compareBy<HealthEntry> { it.date }.thenBy { it.time })

    val latestSleepHours: Float
        get() = latestSleep?.amount ?: 0f

    val latestWeightEntry: HealthEntry?
        get() = entries
            .filter { it.type == EntryType.WEIGHT }
            .maxWithOrNull(compareBy<HealthEntry> { it.date }.thenBy { it.time })

    val latestWeight: Float?
        get() = latestWeightEntry?.amount

    val wellnessScore: Int
        get() = scoreFor(today)

    val greeting: String
        get() = when (LocalTime.now().hour) {
            in 0..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }

    val todayLabel: String
        get() = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH))

    val streak: Int
        get() {
            var cursor = if (entries.any { it.date == today }) today else today.minusDays(1)
            var count = 0
            while (entries.any { it.date == cursor }) {
                count++
                cursor = cursor.minusDays(1)
            }
            return count
        }

    val weekDays: List<DaySummary>
        get() = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val dayEntries = entries.filter { it.date == date }
            DaySummary(
                date = date,
                label = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.ENGLISH),
                workoutMinutes = dayEntries
                    .filter { it.type == EntryType.WORKOUT }
                    .sumOf { it.amount.roundToInt() },
                calories = dayEntries
                    .filter { it.type == EntryType.MEAL }
                    .sumOf { it.amount.roundToInt() },
                sleepHours = dayEntries
                    .filter { it.type == EntryType.SLEEP }
                    .maxOfOrNull { it.amount } ?: 0f,
                score = scoreFor(date),
                hasEntries = dayEntries.isNotEmpty()
            )
        }

    val weeklyActiveMinutes: Int
        get() = weekDays.sumOf { it.workoutMinutes }

    val weeklyCheckIns: Int
        get() = entries.count { !it.date.isBefore(today.minusDays(6)) }

    val weeklyAverageScore: Int
        get() {
            val activeDays = weekDays.filter { it.hasEntries }
            if (activeDays.isEmpty()) return 0
            return (activeDays.sumOf { it.score }.toFloat() / activeDays.size).roundToInt()
        }

    val averageSleep: Float
        get() {
            val values = weekDays.map { it.sleepHours }.filter { it > 0f }
            if (values.isEmpty()) return 0f
            return values.average().toFloat()
        }

    val averageCalories: Int
        get() {
            val values = weekDays.map { it.calories }.filter { it > 0 }
            if (values.isEmpty()) return 0
            return values.average().roundToInt()
        }

    // ---------------------------------------------------------------------
    // Calculations
    // ---------------------------------------------------------------------

    fun workoutMinutesFor(date: LocalDate): Int = entries
        .filter { it.date == date && it.type == EntryType.WORKOUT }
        .sumOf { it.amount.roundToInt() }

    fun caloriesFor(date: LocalDate): Int = entries
        .filter { it.date == date && it.type == EntryType.MEAL }
        .sumOf { it.amount.roundToInt() }

    fun sleepFor(date: LocalDate): Float = entries
        .filter { it.date == date && it.type == EntryType.SLEEP }
        .maxOfOrNull { it.amount } ?: 0f

    /** 40% movement + 35% sleep + 25% nutrition, capped at 100. */
    fun scoreBreakdown(date: LocalDate): ScoreBreakdown {
        val dayEntries = entries.filter { it.date == date }
        if (dayEntries.isEmpty()) return ScoreBreakdown(0, 0, 0)

        val minutes = dayEntries
            .filter { it.type == EntryType.WORKOUT }
            .sumOf { it.amount.roundToInt() }
        val sleep = dayEntries
            .filter { it.type == EntryType.SLEEP }
            .maxOfOrNull { it.amount } ?: 0f
        val calories = dayEntries
            .filter { it.type == EntryType.MEAL }
            .sumOf { it.amount.roundToInt() }

        if (minutes == 0 && sleep == 0f && calories == 0) {
            return ScoreBreakdown(0, 0, 0)
        }

        val activityScore =
            40f * (minutes.toFloat() / uiState.activityGoalMinutes).coerceIn(0f, 1f)

        val sleepScore = if (sleep <= 0f) {
            0f
        } else {
            val closeness =
                1f - abs(sleep - uiState.sleepGoalHours) / uiState.sleepGoalHours
            35f * closeness.coerceIn(0f, 1f)
        }

        val foodScore = if (calories <= 0) {
            0f
        } else {
            val closeness =
                1f - abs(calories - uiState.calorieGoal) / uiState.calorieGoal.toFloat()
            25f * closeness.coerceIn(0f, 1f)
        }

        return ScoreBreakdown(
            movement = activityScore.roundToInt(),
            sleep = sleepScore.roundToInt(),
            food = foodScore.roundToInt()
        )
    }

    fun scoreFor(date: LocalDate): Int = scoreBreakdown(date).total

    fun estimatedBurn(minutes: Float, intensity: Intensity): Int {
        val weight = latestWeight ?: 68f
        return (intensity.met * 3.5f * weight / 200f * minutes).roundToInt()
    }

    fun estimatedBurn(entry: HealthEntry): Int {
        if (entry.type != EntryType.WORKOUT) return 0
        return estimatedBurn(entry.amount, entry.intensity)
    }

    fun entryById(id: Long): HealthEntry? = uiState.entries.firstOrNull { it.id == id }

    fun previousWeight(entry: HealthEntry): Float? = entries
        .filter { it.type == EntryType.WEIGHT && it.createdAt < entry.createdAt }
        .maxByOrNull { it.createdAt }
        ?.amount

    fun weightChange(entry: HealthEntry): Float? {
        val previous = previousWeight(entry) ?: return null
        return entry.amount - previous
    }

    fun weightChangeThisWeek(): Float? {
        val weights = entries
            .filter { it.type == EntryType.WEIGHT && !it.date.isBefore(today.minusDays(6)) }
            .sortedBy { it.createdAt }
        if (weights.size < 2) return null
        return weights.last().amount - weights.first().amount
    }

    // ---------------------------------------------------------------------
    // Shared state writers -> Room
    // ---------------------------------------------------------------------

    /**
     * 【Lab 5｜write】Insert a check-in.
     *
     * The UI needs the new id immediately (it navigates to `detail/{entryId}`),
     * so the id is taken from [nextId] and the entry is shown right away; the
     * actual Room insert runs in [viewModelScope] and the Flow emission then
     * confirms it (same id, so the UI never flickers).
     */
    fun addEntry(
        type: EntryType,
        title: String,
        amount: Float,
        note: String,
        intensity: Intensity = Intensity.MODERATE
    ): Long {
        val entry = HealthEntry(
            id = nextId++,
            type = type,
            title = title.trim(),
            amount = amount,
            note = note.trim(),
            date = LocalDate.now(),
            time = LocalTime.now(),
            intensity = intensity,
            createdAt = System.currentTimeMillis()
        )

        insertingIds += entry.id
        uiState = uiState.copy(entries = uiState.entries + entry)

        viewModelScope.launch {
            runCatching { repository.add(entry) }.onFailure {
                // Roll back the optimistic row if Room could not store it.
                insertingIds -= entry.id
                uiState = uiState.copy(
                    entries = uiState.entries.filterNot { row -> row.id == entry.id }
                )
            }
        }
        return entry.id
    }

    /** 【Lab 5｜delete】Removes the row from Room; the Flow then refreshes every screen. */
    fun deleteEntry(id: Long) {
        deletingIds += id
        uiState = uiState.copy(entries = uiState.entries.filterNot { it.id == id })

        viewModelScope.launch {
            runCatching { repository.delete(id) }.onFailure { deletingIds -= id }
        }
    }

    /** Profile 分屏：修改显示名称，同步更新首页头像与问候语。 */
    fun updateUserName(name: String) {
        val cleaned = name.trim().take(24)
        if (cleaned.isNotEmpty()) {
            uiState = uiState.copy(userName = cleaned)
            persistProfile()
        }
    }

    /** Profile 分屏：一键恢复 7 天演示数据 + 默认目标（同时写回 Room）。 */
    fun resetDemoData() {
        val demo = demoEntries()
        uiState = HealthUiState(entries = demo)
        nextId = (demo.maxOfOrNull { it.id } ?: 0L) + 1L
        insertingIds.clear()
        deletingIds.clear()

        viewModelScope.launch {
            runCatching {
                repository.replaceAll(demo)
                repository.saveProfile(UserProfile())
            }
        }
    }

    fun updateActivityGoal(minutes: Int) {
        uiState = uiState.copy(
            activityGoalMinutes = minutes.coerceIn(10, 180)
        )
        persistProfile()
    }

    fun updateSleepGoal(hours: Float) {
        uiState = uiState.copy(
            sleepGoalHours = hours.coerceIn(5f, 12f)
        )
        persistProfile()
    }

    fun updateCalorieGoal(calories: Int) {
        uiState = uiState.copy(
            calorieGoal = calories.coerceIn(1200, 3500)
        )
        persistProfile()
    }

    private fun persistProfile() {
        val snapshot = uiState.toUserProfile()
        viewModelScope.launch {
            runCatching { repository.saveProfile(snapshot) }
        }
    }

    // ---------------------------------------------------------------------
    // Project 2 — REST API (Open-Meteo Air Quality)
    // ---------------------------------------------------------------------

    /**
     * Fetches live air quality for the supplied coordinates.
     * Retrofit + Gson turn the JSON into [AirQualityData]; every screen reading
     * [airQuality] recomposes automatically.
     */
    fun refreshAirQuality(
        latitude: Double = AirQualityUiState.DEFAULT_LATITUDE,
        longitude: Double = AirQualityUiState.DEFAULT_LONGITUDE,
        source: String = "Kuala Lumpur (default)"
    ) {
        airQuality = airQuality.copy(
            loading = true,
            error = null,
            latitude = latitude,
            longitude = longitude,
            source = source
        )
        viewModelScope.launch {
            try {
                val response = AirQualityApiClient.api.getCurrent(latitude, longitude)
                val current = response.current ?: error("The API returned no current data")
                airQuality = AirQualityUiState(
                    loading = false,
                    data = AirQualityData(
                        current = current,
                        units = response.currentUnits ?: emptyMap()
                    ),
                    error = null,
                    latitude = latitude,
                    longitude = longitude,
                    source = source
                )
            } catch (e: Exception) {
                airQuality = airQuality.copy(
                    loading = false,
                    error = e.localizedMessage ?: "Could not load live air quality"
                )
            }
        }
    }

    // ---------------------------------------------------------------------
    // Project 2 — Firebase Firestore community + backup
    // ---------------------------------------------------------------------

    fun refreshCommunity() {
        communityLoading = true
        viewModelScope.launch {
            val cloud = cloudRepository
            if (cloud == null || !cloud.isConfigured) {
                communityPosts = demoCommunityPosts()
                cloudStatus = "Local demo mode — add google-services.json for live Firestore"
                communityLoading = false
                return@launch
            }
            try {
                communityPosts = cloud.fetchCommunityPosts()
                cloudStatus = "Live from Firestore"
            } catch (e: Exception) {
                communityPosts = demoCommunityPosts()
                cloudStatus = "Firestore error: ${e.localizedMessage}"
            }
            communityLoading = false
        }
    }

    fun shareCommunityPost(title: String, note: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val post = CommunityPost(
            author = uiState.userName,
            title = cleanTitle,
            note = note.trim()
        )
        viewModelScope.launch {
            val cloud = cloudRepository
            if (cloud != null && cloud.isConfigured) {
                try {
                    val saved = cloud.addCommunityPost(post)
                    communityPosts = listOf(saved) + communityPosts
                    cloudStatus = "Shared to Firestore"
                } catch (e: Exception) {
                    cloudStatus = "Could not share: ${e.localizedMessage}"
                }
            } else {
                communityPosts = listOf(
                    post.copy(id = "local-${System.currentTimeMillis()}")
                ) + communityPosts
                cloudStatus = "Saved locally — add google-services.json for Firestore"
            }
        }
    }

    fun backupToCloud() {
        viewModelScope.launch {
            val cloud = cloudRepository
            if (cloud == null || !cloud.isConfigured) {
                cloudStatus = "Cloud backup unavailable — add google-services.json first"
                return@launch
            }
            cloudStatus = "Backing up ${entries.size} check-ins..."
            try {
                val count = cloud.backup(entries, uiState.toUserProfile())
                cloudStatus = "Backed up $count check-ins to Firestore"
            } catch (e: Exception) {
                cloudStatus = "Backup failed: ${e.localizedMessage}"
            }
        }
    }

    companion object {
        /** 【Lab 5】Factory so MainActivity can hand the Room + cloud repositories to the ViewModel. */
        fun factory(
            repository: HealthRepository,
            cloudRepository: CloudRepository? = null
        ) = viewModelFactory {
            initializer { HealthViewModel(repository, cloudRepository) }
        }
    }
}
