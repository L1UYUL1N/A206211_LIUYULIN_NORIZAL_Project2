package com.huaweihealth.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A repository that keeps everything in memory.
 *
 * It is not used by the real app (that one uses [RoomHealthRepository]); it
 * exists for:
 *  • @Preview composables — they cannot open a database;
 *  • JVM unit tests — no emulator required;
 *  • showing why the repository interface is useful: the ViewModel does not
 *    change at all when the storage implementation changes.
 */
class InMemoryHealthRepository(
    initialEntries: List<HealthEntry> = emptyList(),
    initialProfile: UserProfile? = UserProfile()
) : HealthRepository {

    private val entryState = MutableStateFlow(initialEntries)
    private val profileState = MutableStateFlow(initialProfile)

    override val entries: Flow<List<HealthEntry>> = entryState.asStateFlow()

    override val profile: Flow<UserProfile?> = profileState.asStateFlow()

    override suspend fun seedDefaults(entries: List<HealthEntry>, profile: UserProfile) {
        if (entryState.value.isEmpty()) {
            entryState.value = entries
        }
        if (profileState.value == null) {
            profileState.value = profile
        }
    }

    override suspend fun add(entry: HealthEntry) {
        entryState.update { current -> current.filterNot { it.id == entry.id } + entry }
    }

    override suspend fun delete(id: Long) {
        entryState.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun replaceAll(entries: List<HealthEntry>) {
        entryState.value = entries
    }

    override suspend fun saveProfile(profile: UserProfile) {
        profileState.value = profile
    }
}
