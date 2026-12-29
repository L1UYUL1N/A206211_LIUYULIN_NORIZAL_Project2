package com.huaweihealth.app

import android.app.Application
import com.huaweihealth.app.data.CloudRepository
import com.huaweihealth.app.data.FirestoreCloudRepository
import com.huaweihealth.app.data.HealthRepository
import com.huaweihealth.app.data.RoomHealthRepository
import com.huaweihealth.app.data.local.HealthDatabase

/**
 * 【Lab 5｜手动依赖注入】
 * Creates the single database + repository instance for the whole app, so the
 * Activity and the ViewModel never build a database themselves.
 */
class HuaweiHealthApplication : Application() {

    val healthRepository: HealthRepository by lazy {
        RoomHealthRepository(
            database = HealthDatabase.getInstance(this),
            preferences = getSharedPreferences("health_prefs", MODE_PRIVATE)
        )
    }

    /** Project 2: Firestore community + backup repository. */
    val cloudRepository: CloudRepository by lazy {
        FirestoreCloudRepository(this)
    }
}
