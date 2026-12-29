package com.huaweihealth.app.data

import android.content.SharedPreferences
import androidx.room.withTransaction
import com.huaweihealth.app.data.local.HealthDatabase
import com.huaweihealth.app.data.local.toEntity
import com.huaweihealth.app.data.local.toHealthEntry
import com.huaweihealth.app.data.local.toUserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 【Lab 5｜Repository (Room implementation)】
 * Maps Room rows to UI models and adds the two things a DAO should not know:
 *  • a database transaction for "replace everything";
 *  • a one-time "demo data already seeded" flag in SharedPreferences, so
 *    deleting all check-ins does not bring the sample week back on restart.
 */
class RoomHealthRepository(
    private val database: HealthDatabase,
    private val preferences: SharedPreferences
) : HealthRepository {

    private val entryDao = database.healthEntryDao()
    private val profileDao = database.userProfileDao()

    override val entries: Flow<List<HealthEntry>> =
        entryDao.observeAll().map { rows -> rows.map { it.toHealthEntry() } }

    override val profile: Flow<UserProfile?> =
        profileDao.observe().map { it?.toUserProfile() }

    override suspend fun seedDefaults(entries: List<HealthEntry>, profile: UserProfile) {
        if (!preferences.getBoolean(KEY_DEMO_SEEDED, false)) {
            if (entryDao.count() == 0) {
                entryDao.insertAll(entries.map { it.toEntity() })
            }
            preferences.edit().putBoolean(KEY_DEMO_SEEDED, true).apply()
        }
        if (profileDao.get() == null) {
            profileDao.upsert(profile.toEntity())
        }
    }

    override suspend fun add(entry: HealthEntry) {
        entryDao.insert(entry.toEntity())
    }

    override suspend fun delete(id: Long) {
        entryDao.deleteById(id)
    }

    override suspend fun replaceAll(entries: List<HealthEntry>) {
        database.withTransaction {
            entryDao.deleteAll()
            entryDao.insertAll(entries.map { it.toEntity() })
        }
    }

    override suspend fun saveProfile(profile: UserProfile) {
        profileDao.upsert(profile.toEntity())
    }

    private companion object {
        const val KEY_DEMO_SEEDED = "demo_data_seeded"
    }
}
