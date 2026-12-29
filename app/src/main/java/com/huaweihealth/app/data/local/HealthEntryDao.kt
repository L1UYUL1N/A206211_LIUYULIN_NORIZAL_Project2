package com.huaweihealth.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 【Lab 5｜2. DAO】
 * All database access for the check-in table goes through this interface.
 * Room generates the implementation at build time (KSP).
 *
 * `observeAll()` returns a Flow, so the ViewModel is notified automatically
 * every time a row is inserted, updated or deleted.
 */
@Dao
interface HealthEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HealthEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<HealthEntryEntity>)

    @Update
    suspend fun update(entry: HealthEntryEntity)

    @Delete
    suspend fun delete(entry: HealthEntryEntity)

    @Query("DELETE FROM health_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM health_entries")
    suspend fun deleteAll()

    @Query("SELECT * FROM health_entries ORDER BY date_epoch_day DESC, created_at DESC")
    fun observeAll(): Flow<List<HealthEntryEntity>>

    @Query("SELECT * FROM health_entries WHERE id = :id")
    fun observeById(id: Long): Flow<HealthEntryEntity?>

    @Query("SELECT * FROM health_entries WHERE id = :id")
    suspend fun findById(id: Long): HealthEntryEntity?

    @Query("SELECT COUNT(*) FROM health_entries")
    suspend fun count(): Int
}
