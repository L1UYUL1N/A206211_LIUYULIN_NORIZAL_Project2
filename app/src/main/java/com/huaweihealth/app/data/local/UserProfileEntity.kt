package com.huaweihealth.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.huaweihealth.app.data.UserProfile

/**
 * 【Lab 5｜Entity】
 * A second, single-row table that keeps the user profile and the three goals,
 * so they also survive an app restart.
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    /** Only one profile row is ever stored, so the primary key is always 1. */
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = SINGLE_PROFILE_ID,

    @ColumnInfo(name = "user_name")
    val userName: String,

    @ColumnInfo(name = "activity_goal_minutes")
    val activityGoalMinutes: Int,

    @ColumnInfo(name = "sleep_goal_hours")
    val sleepGoalHours: Float,

    @ColumnInfo(name = "calorie_goal")
    val calorieGoal: Int
) {
    companion object {
        const val SINGLE_PROFILE_ID = 1
    }
}

fun UserProfileEntity.toUserProfile(): UserProfile = UserProfile(
    userName = userName,
    activityGoalMinutes = activityGoalMinutes,
    sleepGoalHours = sleepGoalHours,
    calorieGoal = calorieGoal
)

fun UserProfile.toEntity(): UserProfileEntity = UserProfileEntity(
    id = UserProfileEntity.SINGLE_PROFILE_ID,
    userName = userName,
    activityGoalMinutes = activityGoalMinutes,
    sleepGoalHours = sleepGoalHours,
    calorieGoal = calorieGoal
)
