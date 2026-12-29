package com.huaweihealth.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthEntry
import com.huaweihealth.app.data.Intensity
import java.time.LocalDate
import java.time.LocalTime

/**
 * 【Lab 5｜1. Entity】
 * One row of the `health_entries` table = one check-in.
 *
 * Room can only persist primitive types, so the domain model is flattened:
 *  • `EntryType` / `Intensity`  -> String (enum name)
 *  • `LocalDate`               -> Long  (epoch day, e.g. 2026-12-03 = 20320)
 *  • `LocalTime`               -> Int   (minute of day, e.g. 07:30 = 450)
 *
 * The UI keeps using the clean `HealthEntry` model; the two mappers at the
 * bottom of this file convert between the table row and the domain object.
 */
@Entity(
    tableName = "health_entries",
    indices = [Index(value = ["date_epoch_day"])]
)
data class HealthEntryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "amount")
    val amount: Float,

    @ColumnInfo(name = "note")
    val note: String,

    @ColumnInfo(name = "date_epoch_day")
    val dateEpochDay: Long,

    @ColumnInfo(name = "time_minute_of_day")
    val timeMinuteOfDay: Int,

    @ColumnInfo(name = "intensity")
    val intensity: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

/** Row -> UI model. Unknown enum names fall back to safe defaults. */
fun HealthEntryEntity.toHealthEntry(): HealthEntry = HealthEntry(
    id = id,
    type = EntryType.entries.firstOrNull { it.name == type } ?: EntryType.WORKOUT,
    title = title,
    amount = amount,
    note = note,
    date = LocalDate.ofEpochDay(dateEpochDay),
    time = LocalTime.ofSecondOfDay(timeMinuteOfDay * 60L),
    intensity = Intensity.entries.firstOrNull { it.name == intensity } ?: Intensity.MODERATE,
    createdAt = createdAt
)

/** UI model -> row that Room can store. */
fun HealthEntry.toEntity(): HealthEntryEntity = HealthEntryEntity(
    id = id,
    type = type.name,
    title = title,
    amount = amount,
    note = note,
    dateEpochDay = date.toEpochDay(),
    timeMinuteOfDay = time.hour * 60 + time.minute,
    intensity = intensity.name,
    createdAt = createdAt
)
