package com.huaweihealth.app.data

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** The four kinds of check-in that Huawei Health can record. */
enum class EntryType(val label: String) {
    WORKOUT("Workout"),
    SLEEP("Sleep"),
    MEAL("Meal"),
    WEIGHT("Weight")
}

/** Workout intensity is used to estimate calories burned from MET values. */
enum class Intensity(val label: String, val met: Float) {
    LIGHT("Light", 3.5f),
    MODERATE("Moderate", 6.0f),
    VIGOROUS("Vigorous", 9.0f)
}

/**
 * 数据模型：一条记录 = 类型 + 标题 + 数值 + 备注 + 日期/时间。
 * Workout 用 minutes，Sleep 用 hours，Meal 用 kcal，Weight 用 kg。
 */
data class HealthEntry(
    val id: Long,
    val type: EntryType,
    val title: String,
    val amount: Float,
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val intensity: Intensity = Intensity.MODERATE,
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Large number shown on cards and the detail hero. */
    val displayNumber: String
        get() = when (type) {
            EntryType.WORKOUT -> amount.roundToInt().toString()
            EntryType.SLEEP -> String.format(Locale.US, "%.1f", amount)
            EntryType.MEAL -> amount.roundToInt().thousands()
            EntryType.WEIGHT -> String.format(Locale.US, "%.1f", amount)
        }

    /** Unit that follows [displayNumber]. */
    val displayUnit: String
        get() = when (type) {
            EntryType.WORKOUT -> "minutes"
            EntryType.SLEEP -> "hours"
            EntryType.MEAL -> "kcal"
            EntryType.WEIGHT -> "kg"
        }

    /** Compact one-line value used in lists. */
    val displayValue: String
        get() = when (type) {
            EntryType.WORKOUT -> "${amount.roundToInt()} min"
            EntryType.SLEEP -> formatHours(amount)
            EntryType.MEAL -> "${amount.roundToInt().thousands()} kcal"
            EntryType.WEIGHT -> "${String.format(Locale.US, "%.1f", amount)} kg"
        }
}

fun formatHours(hours: Float): String {
    val totalMinutes = (hours * 60f).roundToInt().coerceAtLeast(0)
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return when {
        h == 0 -> "${m}m"
        m == 0 -> "${h}h"
        else -> "${h}h ${m}m"
    }
}

fun signed(value: Float, decimals: Int = 1): String {
    val text = String.format(Locale.US, "%.${decimals}f", abs(value))
    return if (value >= 0f) "+$text" else "-$text"
}

fun Int.thousands(): String = NumberFormat.getIntegerInstance(Locale.US).format(this)

fun LocalDate.friendlyDate(): String = when (this) {
    LocalDate.now() -> "Today"
    LocalDate.now().minusDays(1) -> "Yesterday"
    else -> format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))
}

fun LocalDate.shortDate(): String =
    format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))

fun LocalTime.friendlyTime(): String =
    format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
