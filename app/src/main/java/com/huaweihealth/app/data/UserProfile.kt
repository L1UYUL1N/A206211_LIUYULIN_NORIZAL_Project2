package com.huaweihealth.app.data

/**
 * The profile slice of [HealthUiState] as an immutable value that can be
 * written to the `user_profile` table.
 */
data class UserProfile(
    val userName: String = DEFAULT_USER_NAME,
    val activityGoalMinutes: Int = DEFAULT_ACTIVITY_GOAL_MINUTES,
    val sleepGoalHours: Float = DEFAULT_SLEEP_GOAL_HOURS,
    val calorieGoal: Int = DEFAULT_CALORIE_GOAL
) {
    companion object {
        const val DEFAULT_USER_NAME = "LIUYULIN"
        const val DEFAULT_ACTIVITY_GOAL_MINUTES = 30
        const val DEFAULT_SLEEP_GOAL_HOURS = 8f
        const val DEFAULT_CALORIE_GOAL = 2200
    }
}

fun HealthUiState.toUserProfile(): UserProfile = UserProfile(
    userName = userName,
    activityGoalMinutes = activityGoalMinutes,
    sleepGoalHours = sleepGoalHours,
    calorieGoal = calorieGoal
)
