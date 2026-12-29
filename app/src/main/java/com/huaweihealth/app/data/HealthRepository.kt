package com.huaweihealth.app.data

import kotlinx.coroutines.flow.Flow

/**
 * 【Lab 5｜4. Repository】
 * Single access point between the ViewModel and the data sources.
 *
 * The ViewModel never talks to Room directly: it only knows this interface.
 * That keeps the UI code unchanged and makes the ViewModel testable with
 * [InMemoryHealthRepository] (no Android / Room needed in JVM unit tests).
 */
interface HealthRepository {

    /** Every stored check-in, re-emitted whenever the table changes. */
    val entries: Flow<List<HealthEntry>>

    /** The stored user profile (name + goals), or null on a brand-new install. */
    val profile: Flow<UserProfile?>

    /** First launch only: fill an empty database with the sample week. */
    suspend fun seedDefaults(entries: List<HealthEntry>, profile: UserProfile)

    /** Insert one check-in (the id comes from the ViewModel so navigation is instant). */
    suspend fun add(entry: HealthEntry)

    /** Delete one check-in by id. */
    suspend fun delete(id: Long)

    /** Atomic "delete everything, then insert these" used by Reset demo data. */
    suspend fun replaceAll(entries: List<HealthEntry>)

    /** Persist the display name and the three goals. */
    suspend fun saveProfile(profile: UserProfile)
}
