package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.thousands
import com.huaweihealth.app.ui.components.DayBar
import com.huaweihealth.app.ui.components.EntryRow
import com.huaweihealth.app.ui.components.GradientBar
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.ProgressBar
import com.huaweihealth.app.ui.components.ProgressRing
import com.huaweihealth.app.ui.components.SectionTitle
import com.huaweihealth.app.ui.components.Sparkline
import com.huaweihealth.app.ui.components.WeeklyBars
import com.huaweihealth.app.ui.components.typeIcon
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Pink
import com.huaweihealth.app.ui.theme.Sky
import com.huaweihealth.app.ui.theme.Stroke
import com.huaweihealth.app.ui.theme.Surface1
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel
import kotlin.math.roundToInt

/**
 * 分屏 1 / 底部功能 1：Today 仪表盘。
 * 【Lab 1｜UI Components】这里用 Text、Card、Icon、LazyVerticalGrid、
 * ProgressBar、Canvas 图表等组件拼出参考图的深色卡片网格。
 */
@Composable
fun HomeScreen(
    viewModel: HealthViewModel,
    onLogClick: (EntryType?) -> Unit,
    onEntryClick: (Long) -> Unit,
    onSeeAll: () -> Unit,
    onInsights: () -> Unit,
    onEnvironment: () -> Unit,
    onMovement: () -> Unit,
    onCommunity: () -> Unit
) {
    // 2 列网格：大卡片 + 跨 2 列的区域（顶部标题、周统计、最近记录）。
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            HomeHeader(
                viewModel = viewModel,
                onInsights = onInsights
            )
        }

        item(span = { GridItemSpan(2) }) {
            DailyPrompt(
                streak = viewModel.streak,
                onClick = { onLogClick(null) }
            )
        }

        item {
            ActivityCard(viewModel)
        }
        item {
            NutritionCard(viewModel)
        }
        item {
            SleepCard(viewModel)
        }
        item {
            WellnessCard(viewModel)
        }

        item(span = { GridItemSpan(2) }) {
            Project2ToolsCard(
                onEnvironment = onEnvironment,
                onMovement = onMovement,
                onCommunity = onCommunity
            )
        }

        item(span = { GridItemSpan(2) }) {
            WeeklyRhythmCard(viewModel = viewModel, onInsights = onInsights)
        }

        item(span = { GridItemSpan(2) }) {
            RecentCheckIns(
                viewModel = viewModel,
                onEntryClick = onEntryClick,
                onSeeAll = onSeeAll
            )
        }
    }
}

@Composable
private fun HomeHeader(viewModel: HealthViewModel, onInsights: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "HUAWEI HEALTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = Orange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "· ${viewModel.greeting}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Surface1)
                    .border(1.dp, Stroke, CircleShape)
                    .clickable(onClick = onInsights),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Insights,
                    contentDescription = "Open insights",
                    tint = Mint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(Orange, Pink))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.uiState.userName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1B0D05),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = viewModel.todayLabel,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(Modifier.weight(1f))
            if (viewModel.streak > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Orange.copy(alpha = 0.12f))
                        .border(1.dp, Orange.copy(alpha = 0.24f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Orange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${viewModel.streak}-day streak",
                        style = MaterialTheme.typography.labelSmall,
                        color = Orange
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyPrompt(streak: Int, onClick: () -> Unit) {
    HealthCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        accent = Orange,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Orange.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily check-in",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (streak > 0) {
                        "One quick log keeps your $streak-day streak alive."
                    } else {
                        "Log one habit to start your first streak."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Orange),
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
}

@Composable
private fun ActivityCard(viewModel: HealthViewModel) {
    HealthCard(
        modifier = Modifier.height(196.dp),
        accent = Orange,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Activity",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.DirectionsRun,
                contentDescription = null,
                tint = Orange,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${viewModel.todayWorkoutMinutes}",
                style = MaterialTheme.typography.displayMedium,
                fontSize = 34.sp,
                color = TextPrimary
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "min",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Text(
            text = "${viewModel.todayBurn} kcal burned",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.weight(1f))
        Sparkline(
            values = viewModel.weekDays.map { it.workoutMinutes.toFloat() },
            color = Orange,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        )
    }
}

@Composable
private fun NutritionCard(viewModel: HealthViewModel) {
    val calories = viewModel.todayCalories
    val goal = viewModel.uiState.calorieGoal
    val progress = if (goal > 0) calories.toFloat() / goal else 0f

    HealthCard(
        modifier = Modifier.height(196.dp),
        accent = Mint,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Nutrition",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.Restaurant,
                contentDescription = null,
                tint = Mint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = calories.thousands(),
            style = MaterialTheme.typography.displayMedium,
            fontSize = 32.sp,
            color = TextPrimary
        )
        Text(
            text = "of ${goal.thousands()} kcal",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.weight(1f))
        ProgressBar(progress = progress, color = Mint)
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${(progress * 100).roundToInt()}% of goal",
                style = MaterialTheme.typography.labelSmall,
                color = Mint
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${(goal - calories).coerceAtLeast(0).thousands()} left",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun SleepCard(viewModel: HealthViewModel) {
    val hours = viewModel.latestSleepHours
    val goal = viewModel.uiState.sleepGoalHours
    val progress = if (goal > 0) hours / goal else 0f

    HealthCard(
        modifier = Modifier.height(196.dp),
        accent = Violet,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Sleep",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = EntryType.SLEEP.typeIcon,
                contentDescription = null,
                tint = Violet,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (hours > 0f) formatHours(hours) else "—",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "Last night · goal ${goalText(goal)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.weight(1f))
        GradientBar(progress = progress)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Sleep quality",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = sleepQuality(hours),
                style = MaterialTheme.typography.labelSmall,
                color = Violet
            )
        }
    }
}

@Composable
private fun WellnessCard(viewModel: HealthViewModel) {
    val score = viewModel.wellnessScore

    HealthCard(
        modifier = Modifier.height(196.dp),
        accent = Mint,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Wellness",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "TODAY",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            ProgressRing(
                progress = score / 100f,
                color = Mint,
                modifier = Modifier.size(100.dp),
                strokeWidth = 8.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "OUT OF 100",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 8.sp
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = scoreLabel(score),
            style = MaterialTheme.typography.labelSmall,
            color = Mint,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Project 2 entry points from Today: live API + sensor + Firestore community.
 */
@Composable
private fun Project2ToolsCard(
    onEnvironment: () -> Unit,
    onMovement: () -> Unit,
    onCommunity: () -> Unit
) {
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Sky,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = "LIVE TOOLS · PROJECT 2",
            style = MaterialTheme.typography.labelSmall,
            color = Sky
        )
        Spacer(Modifier.height(8.dp))
        LiveToolRow(
            icon = Icons.Rounded.LocationOn,
            title = "Environment",
            subtitle = "Live air quality + GPS sensor",
            color = Sky,
            onClick = onEnvironment
        )
        HorizontalDivider(color = Stroke, modifier = Modifier.padding(vertical = 4.dp))
        LiveToolRow(
            icon = Icons.Rounded.DirectionsRun,
            title = "Movement sensor",
            subtitle = "Accelerometer motion check",
            color = Orange,
            onClick = onMovement
        )
        HorizontalDivider(color = Stroke, modifier = Modifier.padding(vertical = 4.dp))
        LiveToolRow(
            icon = Icons.Rounded.Cloud,
            title = "Community & cloud",
            subtitle = "Firestore wellness board + backup",
            color = Mint,
            onClick = onCommunity
        )
    }
}

@Composable
private fun LiveToolRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun WeeklyRhythmCard(viewModel: HealthViewModel, onInsights: () -> Unit) {
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Orange,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "This week",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Movement rhythm",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            TextButton(onClick = onInsights) {
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.labelMedium,
                    color = Orange
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            WeekStat(
                label = "Active",
                value = "${viewModel.weeklyActiveMinutes} min",
                modifier = Modifier.weight(1f)
            )
            WeekStat(
                label = "Check-ins",
                value = "${viewModel.weeklyCheckIns}",
                modifier = Modifier.weight(1f)
            )
            WeekStat(
                label = "Avg score",
                value = "${viewModel.weeklyAverageScore}",
                modifier = Modifier.weight(1f)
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
            goal = viewModel.uiState.activityGoalMinutes.toFloat()
        )
    }
}

@Composable
private fun WeekStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun RecentCheckIns(
    viewModel: HealthViewModel,
    onEntryClick: (Long) -> Unit,
    onSeeAll: () -> Unit
) {
    val recent = viewModel.entries.take(3)

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionTitle(
            title = "Recent check-ins",
            actionLabel = "See all",
            onAction = onSeeAll
        )
        Spacer(Modifier.height(10.dp))

        if (recent.isEmpty()) {
            HealthCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "No check-ins yet. Tap the + button to add your first one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = TextMuted,
                contentPadding = PaddingValues(0.dp)
            ) {
                recent.forEachIndexed { index, entry ->
                    EntryRow(
                        entry = entry,
                        onClick = { onEntryClick(entry.id) }
                    )
                    if (index != recent.lastIndex) {
                        HorizontalDivider(
                            color = Stroke,
                            modifier = Modifier.padding(start = 68.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun goalText(goal: Float): String =
    if (goal % 1f == 0f) "${goal.toInt()}h" else "${goal}h"

private fun sleepQuality(hours: Float): String = when {
    hours <= 0f -> "No data"
    hours >= 7f && hours <= 9f -> "Optimal"
    hours >= 6f -> "Fair"
    else -> "Short"
}

private fun scoreLabel(score: Int): String = when {
    score >= 80 -> "Balanced day"
    score >= 60 -> "On track"
    score > 0 -> "Keep building"
    score == 0 -> "Start with one log"
    else -> "—"
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    HuaweiHealthTheme {
        HomeScreen(
            viewModel = HealthViewModel(),
            onLogClick = {},
            onEntryClick = {},
            onSeeAll = {},
            onInsights = {},
            onEnvironment = {},
            onMovement = {},
            onCommunity = {}
        )
    }
}
