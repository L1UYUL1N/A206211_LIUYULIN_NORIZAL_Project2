package com.huaweihealth.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * 【Lab 5｜3. Room Database】
 * The database owns both tables and exposes their DAOs.
 *
 * A singleton is used because building a Room database is expensive and the
 * whole app must share one connection (otherwise two instances could write to
 * the same file).
 */
@Database(
    entities = [HealthEntryEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HealthDatabase : RoomDatabase() {

    abstract fun healthEntryDao(): HealthEntryDao

    abstract fun userProfileDao(): UserProfileDao

    companion object {
        private const val DATABASE_NAME = "huawei_health.db"

        @Volatile
        private var instance: HealthDatabase? = null

        fun getInstance(context: Context): HealthDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    DATABASE_NAME
                )
                    .build()
                    .also { instance = it }
            }
    }
}
