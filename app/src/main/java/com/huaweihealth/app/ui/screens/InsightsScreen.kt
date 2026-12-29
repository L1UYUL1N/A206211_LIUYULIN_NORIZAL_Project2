package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.thousands
import com.huaweihealth.app.ui.components.DayBar
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.ProgressBar
import com.huaweihealth.app.ui.components.ProgressRing
import com.huaweihealth.app.ui.components.StatTile
import com.huaweihealth.app.ui.components.WeeklyBars
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Stroke
import com.huaweihealth.app.ui.theme.Surface2
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel
import kotlin.math.roundToInt

/**
 * 分屏 4 / 底部功能 4：Insights 周统计。
 * 【计算/处理】分数、平均值、柱状图都从 ViewModel 的 entries 计算，不硬编码。
 */
@Composable
fun InsightsScreen(viewModel: HealthViewModel, onAddClick: () -> Unit) {
    val state = viewModel.uiState
    val score = viewModel.weeklyAverageScore
    val breakdown = viewModel.scoreBreakdown(viewModel.today)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Insights",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Your last 7 days, in one view.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Surface2)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "7 DAYS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mint
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Orange)
                        .clickable(onClick = onAddClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add a check-in",
                        tint = Color(0xFF1B0D05),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Mint,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WEEKLY WELLNESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Mint
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$score",
                                style = MaterialTheme.typography.displayLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "/100",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 8.dp, start = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = insightMessage(score),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressRing(
                        progress = score / 100f,
                        color = Mint,
                        modifier = Modifier.size(92.dp),
                        strokeWidth = 8.dp
                    ) {
                        Text(
                            text = "AVG",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Movement",
                    value = "${viewModel.weeklyActiveMinutes} min",
                    caption = "Logged this week",
                    accent = Orange,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Check-ins",
                    value = "${viewModel.weeklyCheckIns}",
                    caption = "Across all habits",
                    accent = Mint,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Orange,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Movement this week",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Goal ${state.activityGoalMinutes} min/day",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Spacer(Modifier.height(18.dp))
                WeeklyBars(
                    bars = viewModel.weekDays.map {
                        DayBar(
                            label = it.label,
                            value = it.workoutMinutes.toFloat(),
                            isToday = it.date == viewModel.today
                        )
                    },
                    color = Orange,
                    goal = state.activityGoalMinutes.toFloat()
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Today is highlighted. Bars show logged workout minutes, not steps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AverageCard(
                    label = "SLEEP",
                    value = if (viewModel.averageSleep > 0f) {
                        formatHours(viewModel.averageSleep)
                    } else {
                        "—"
                    },
                    caption = "Nightly average",
                    progress = viewModel.averageSleep / state.sleepGoalHours,
                    color = Violet,
                    modifier = Modifier.weight(1f)
                )
                AverageCard(
                    label = "FOOD",
                    value = if (viewModel.averageCalories > 0) {
                        viewModel.averageCalories.thousands()
                    } else {
                        "—"
                    },
                    caption = "kcal daily average",
                    progress = viewModel.averageCalories.toFloat() / state.calorieGoal,
                    color = Mint,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Violet,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "Your targets",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Changes update Today and Insights immediately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(8.dp))

                GoalStepper(
                    label = "Daily movement",
                    caption = "Minutes of activity",
                    value = "${state.activityGoalMinutes} min",
                    canDecrease = state.activityGoalMinutes > 10,
                    canIncrease = state.activityGoalMinutes < 180,
                    onDecrease = {
                        viewModel.updateActivityGoal(state.activityGoalMinutes - 5)
                    },
                    onIncrease = {
                        viewModel.updateActivityGoal(state.activityGoalMinutes + 5)
                    }
                )
                HorizontalDivider(color = Stroke)
                GoalStepper(
                    label = "Sleep target",
                    caption = "Hours per night",
                    value = goalText(state.sleepGoalHours),
                    canDecrease = state.sleepGoalHours > 5f,
                    canIncrease = state.sleepGoalHours < 12f,
                    onDecrease = {
                        viewModel.updateSleepGoal(state.sleepGoalHours - 0.5f)
                    },
                    onIncrease = {
                        viewModel.updateSleepGoal(state.sleepGoalHours + 0.5f)
                    }
                )
                HorizontalDivider(color = Stroke)
                GoalStepper(
                    label = "Calorie target",
                    caption = "Daily intake",
                    value = state.calorieGoal.thousands(),
                    canDecrease = state.calorieGoal > 1200,
                    canIncrease = state.calorieGoal < 3500,
                    onDecrease = {
                        viewModel.updateCalorieGoal(state.calorieGoal - 100)
                    },
                    onIncrease = {
                        viewModel.updateCalorieGoal(state.calorieGoal + 100)
                    }
                )
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Orange,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Today's score breakdown",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${breakdown.total}/100",
                        style = MaterialTheme.typography.labelLarge,
                        color = Orange
                    )
                }
                Spacer(Modifier.height(14.dp))
                ScoreRow(
                    label = "Movement · 40%",
                    value = breakdown.movement,
                    max = 40,
                    color = Orange
                )
                Spacer(Modifier.height(12.dp))
                ScoreRow(
                    label = "Sleep · 35%",
                    value = breakdown.sleep,
                    max = 35,
                    color = Violet
                )
                Spacer(Modifier.height(12.dp))
                ScoreRow(
                    label = "Nutrition · 25%",
                    value = breakdown.food,
                    max = 25,
                    color = Mint
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Your score rewards meeting your movement goal, sleeping close to your target and eating near your daily calorie goal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun AverageCard(
    label: String,
    value: String,
    caption: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    HealthCard(
        modifier = modifier.height(154.dp),
        accent = color,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.weight(1f))
        ProgressBar(progress = progress, color = color, height = 6.dp)
    }
}

@Composable
private fun GoalStepper(
    label: String,
    caption: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        StepButton(
            icon = Icons.Rounded.Remove,
            description = "Decrease $label",
            enabled = canDecrease,
            onClick = onDecrease
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(68.dp)
        )
        StepButton(
            icon = Icons.Rounded.Add,
            description = "Increase $label",
            enabled = canIncrease,
            onClick = onIncrease
        )
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Surface2)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (enabled) TextPrimary else TextMuted,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun ScoreRow(label: String, value: Int, max: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$value / $max",
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
    Spacer(Modifier.height(5.dp))
    ProgressBar(
        progress = value.toFloat() / max,
        color = color,
        height = 5.dp
    )
}

private fun goalText(goal: Float): String =
    if (goal % 1f == 0f) "${goal.toInt()}h" else "${goal}h"

private fun insightMessage(score: Int): String = when {
    score >= 80 -> "Strong, balanced week. Keep the rhythm going."
    score >= 60 -> "Solid week. A little more consistency will lift your score."
    score > 0 -> "You have started — small steps add up."
    else -> "Log a few habits to unlock your weekly picture."
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun InsightsPreview() {
    HuaweiHealthTheme {
        InsightsScreen(viewModel = HealthViewModel(), onAddClick = {})
    }
}
