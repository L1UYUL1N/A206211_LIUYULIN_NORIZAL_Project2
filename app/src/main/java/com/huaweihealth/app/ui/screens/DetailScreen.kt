package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthEntry
import com.huaweihealth.app.data.Intensity
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.friendlyDate
import com.huaweihealth.app.data.friendlyTime
import com.huaweihealth.app.data.signed
import com.huaweihealth.app.data.thousands
import com.huaweihealth.app.ui.components.EmptyState
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.ProgressBar
import com.huaweihealth.app.ui.components.Sparkline
import com.huaweihealth.app.ui.components.StatTile
import com.huaweihealth.app.ui.components.SubScreenHeader
import com.huaweihealth.app.ui.components.TypeBadge
import com.huaweihealth.app.ui.components.accentColor
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.OrangeDeep
import com.huaweihealth.app.ui.theme.Pink
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel
import kotlin.math.roundToInt

/**
 * 分屏 6：Check-in detail 详情页（不在底部任务栏，从列表点进来）。
 * 【Lab 4｜Navigation 参数】只接收 entryId，再从 ViewModel 读取最新数据。
 */
@Composable
fun DetailScreen(
    entryId: Long,
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val entry = viewModel.entryById(entryId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        SubScreenHeader(
            title = "Check-in detail",
            onBack = onBack,
            actions = {
                if (entry != null) {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete check-in",
                            tint = Pink
                        )
                    }
                }
            }
        )

        if (entry == null) {
            EmptyState(
                icon = Icons.Rounded.History,
                title = "Check-in not found",
                message = "This entry may have been deleted. Go back to see your remaining check-ins.",
                actionLabel = "Go back",
                onAction = onBack,
                modifier = Modifier.padding(top = 40.dp)
            )
        } else {
            DetailContent(entry = entry, viewModel = viewModel)
        }
    }

    if (showDeleteDialog && entry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Delete this check-in?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "\"${entry.title}\" will be removed from Home, History and Insights.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteEntry(entry.id)
                        onBack()
                    }
                ) {
                    Text("Delete", color = Pink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DetailContent(entry: HealthEntry, viewModel: HealthViewModel) {
    val accent = entry.type.accentColor

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = accent,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TypeBadge(type = entry.type, size = 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.type.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = entry.displayNumber,
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = entry.displayUnit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 9.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${entry.date.friendlyDate()} · ${entry.time.friendlyTime()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            DetailStats(entry = entry, viewModel = viewModel)
        }

        item {
            when (entry.type) {
                EntryType.WORKOUT -> GoalCard(
                    title = "Daily movement",
                    value = "${entry.amount.roundToInt()} of ${viewModel.uiState.activityGoalMinutes} min",
                    progress = entry.amount / viewModel.uiState.activityGoalMinutes.toFloat(),
                    color = Orange,
                    caption = "A brisk 30-minute session already covers the daily goal."
                )
                EntryType.SLEEP -> GoalCard(
                    title = "Sleep goal",
                    value = "${formatHours(entry.amount)} of ${goalText(viewModel.uiState.sleepGoalHours)}",
                    progress = entry.amount / viewModel.uiState.sleepGoalHours,
                    color = Violet,
                    caption = "Adults generally benefit from 7–9 hours of sleep each night."
                )
                EntryType.MEAL -> GoalCard(
                    title = "Daily energy",
                    value = "${viewModel.todayCalories.thousands()} of ${viewModel.uiState.calorieGoal.thousands()} kcal",
                    progress = viewModel.todayCalories.toFloat() / viewModel.uiState.calorieGoal,
                    color = Mint,
                    caption = "This meal is ${((entry.amount / viewModel.uiState.calorieGoal) * 100).roundToInt()}% of today's goal."
                )
                EntryType.WEIGHT -> WeightTrendCard(entry = entry, viewModel = viewModel)
            }
        }

        if (entry.note.isNotBlank()) {
            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = accent,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "NOTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailStats(entry: HealthEntry, viewModel: HealthViewModel) {
    when (entry.type) {
        EntryType.WORKOUT -> {
            val burned = viewModel.estimatedBurn(entry)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Intensity",
                    value = entry.intensity.label,
                    caption = "MET ${entry.intensity.met}",
                    accent = Orange,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Estimated burn",
                    value = "$burned kcal",
                    caption = "Based on your latest weight",
                    accent = OrangeDeep,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        EntryType.SLEEP -> {
            val difference = entry.amount - viewModel.uiState.sleepGoalHours
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Goal",
                    value = goalText(viewModel.uiState.sleepGoalHours),
                    caption = "Your nightly target",
                    accent = Violet,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Difference",
                    value = signed(difference),
                    caption = if (difference >= 0f) "Above target" else "Below target",
                    accent = Violet,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        EntryType.MEAL -> {
            val percent = (entry.amount / viewModel.uiState.calorieGoal * 100f).roundToInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Today's total",
                    value = "${viewModel.todayCalories.thousands()} kcal",
                    caption = "Including this meal",
                    accent = Mint,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Share of goal",
                    value = "$percent%",
                    caption = "of ${viewModel.uiState.calorieGoal.thousands()} kcal",
                    accent = Mint,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        EntryType.WEIGHT -> {
            val previous = viewModel.previousWeight(entry)
            val change = viewModel.weightChange(entry)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Previous",
                    value = previous?.let { String.format(java.util.Locale.US, "%.1f kg", it) } ?: "—",
                    caption = "Last weigh-in before this",
                    accent = Pink,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Change",
                    value = change?.let { signed(it) } ?: "—",
                    caption = when {
                        change == null -> "First weigh-in"
                        change < 0f -> "Down from last time"
                        change > 0f -> "Up from last time"
                        else -> "No change"
                    },
                    accent = Pink,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GoalCard(
    title: String,
    value: String,
    progress: Float,
    color: androidx.compose.ui.graphics.Color,
    caption: String
) {
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = color,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(progress.coerceIn(0f, 1f) * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(Modifier.height(10.dp))
        ProgressBar(progress = progress, color = color)
        Spacer(Modifier.height(10.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun WeightTrendCard(entry: HealthEntry, viewModel: HealthViewModel) {
    val weights = viewModel.entries
        .filter { it.type == EntryType.WEIGHT }
        .sortedBy { it.createdAt }
        .takeLast(7)
        .map { it.amount }

    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Pink,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Weight trend",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${weights.size} weigh-ins",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Spacer(Modifier.height(8.dp))
        if (weights.size >= 2) {
            Sparkline(
                values = weights,
                color = Pink,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            )
        } else {
            Text(
                text = "Add one more weigh-in to see a trend line.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your latest weight is ${entry.displayValue}. Weight naturally fluctuates by 1–2 kg a day.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

private fun goalText(goal: Float): String =
    if (goal % 1f == 0f) "${goal.toInt()}h" else "${goal}h"

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailPreview() {
    HuaweiHealthTheme {
        DetailScreen(
            entryId = 3,
            viewModel = HealthViewModel(),
            onBack = {}
        )
    }
}
