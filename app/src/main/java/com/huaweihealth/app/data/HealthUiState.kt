package com.huaweihealth.app.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * 【Lab 5｜唯一状态对象】entries + 用户目标。
 * HealthViewModel 只持有这一个对象；修改后所有分屏一起重组更新。
 *
 * `entries` starts empty: the real data now comes from Room (see
 * HealthViewModel), and the sample week is inserted into the database once on
 * the first launch.
 */
data class HealthUiState(
    val userName: String = "LIUYULIN",
    val entries: List<HealthEntry> = emptyList(),
    val activityGoalMinutes: Int = 30,
    val sleepGoalHours: Float = 8f,
    val calorieGoal: Int = 2200
)

/**
 * Seven days of realistic sample check-ins, inserted into Room once on the
 * first launch so the dashboard is not empty during the lab demo. They can be
 * deleted like any other entry, and "Reset demo data" puts them back.
 */
fun demoEntries(): List<HealthEntry> {
    val today = LocalDate.now()

    fun entry(
        id: Long,
        type: EntryType,
        title: String,
        amount: Float,
        note: String = "",
        daysAgo: Long = 0,
        hour: Int = 8,
        minute: Int = 0,
        intensity: Intensity = Intensity.MODERATE
    ): HealthEntry {
        val date = today.minusDays(daysAgo)
        val time = LocalTime.of(hour, minute)
        val createdAt = date.atTime(time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        return HealthEntry(
            id = id,
            type = type,
            title = title,
            amount = amount,
            note = note,
            date = date,
            time = time,
            intensity = intensity,
            createdAt = createdAt
        )
    }

    return listOf(
        entry(1, EntryType.WEIGHT, "Morning weigh-in", 68.4f, daysAgo = 0, hour = 7, minute = 10),
        entry(2, EntryType.SLEEP, "Night sleep", 7.5f, "Woke up once around 3am.", daysAgo = 0, hour = 6, minute = 50),
        entry(3, EntryType.WORKOUT, "Morning run", 32f, "Easy 5K around the park.", daysAgo = 0, hour = 7, minute = 30),
        entry(4, EntryType.MEAL, "Oatmeal & coffee", 420f, daysAgo = 0, hour = 8, minute = 15),
        entry(5, EntryType.MEAL, "Chicken rice lunch", 740f, "Added extra greens.", daysAgo = 0, hour = 12, minute = 40),

        entry(6, EntryType.WORKOUT, "Badminton with friends", 45f, daysAgo = 1, hour = 18, minute = 0, intensity = Intensity.VIGOROUS),
        entry(7, EntryType.SLEEP, "Night sleep", 6.8f, "Late night study session.", daysAgo = 1, hour = 7, minute = 5),
        entry(8, EntryType.MEAL, "Nasi lemak", 640f, daysAgo = 1, hour = 8, minute = 0),
        entry(9, EntryType.MEAL, "Grilled fish & rice", 780f, daysAgo = 1, hour = 19, minute = 20),
        entry(10, EntryType.WEIGHT, "Morning weigh-in", 68.7f, daysAgo = 1, hour = 7, minute = 15),

        entry(11, EntryType.WORKOUT, "Evening walk", 25f, daysAgo = 2, hour = 19, minute = 10, intensity = Intensity.LIGHT),
        entry(12, EntryType.SLEEP, "Night sleep", 8.1f, daysAgo = 2, hour = 7, minute = 0),

        entry(13, EntryType.WORKOUT, "Gym — upper body", 40f, daysAgo = 3, hour = 18, minute = 30, intensity = Intensity.VIGOROUS),
        entry(14, EntryType.SLEEP, "Night sleep", 7.2f, daysAgo = 3, hour = 6, minute = 45),

        entry(15, EntryType.WORKOUT, "Cycling", 35f, daysAgo = 4, hour = 17, minute = 30),
        entry(16, EntryType.SLEEP, "Night sleep", 7.8f, daysAgo = 5, hour = 7, minute = 20),

        entry(17, EntryType.WORKOUT, "Yoga flow", 20f, daysAgo = 6, hour = 8, minute = 0, intensity = Intensity.LIGHT),
        entry(18, EntryType.SLEEP, "Night sleep", 6.5f, daysAgo = 6, hour = 6, minute = 55)
    )
}
