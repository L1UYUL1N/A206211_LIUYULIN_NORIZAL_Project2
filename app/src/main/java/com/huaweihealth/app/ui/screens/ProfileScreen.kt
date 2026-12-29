package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.thousands
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.ProgressBar
import com.huaweihealth.app.ui.components.StatTile
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Pink
import com.huaweihealth.app.ui.theme.Stroke
import com.huaweihealth.app.ui.theme.Surface2
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel

/**
 * 第 6 个分屏，也是底部任务栏的第 5 个功能：Profile。
 * 功能：修改显示名称、查看目标完成度、查看里程碑、重置演示数据。
 */
@Composable
fun ProfileScreen(
    viewModel: HealthViewModel,
    onInsightsClick: () -> Unit
) {
    val state = viewModel.uiState
    var showNameDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }

    val weightCount = viewModel.entries.count { it.type == EntryType.WEIGHT }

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
                        text = "Profile",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Your goals, milestones and app info.",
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
                        text = "SDG 3",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mint
                    )
                }
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Orange,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Orange, Pink))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.userName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF1B0D05),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "A206211 · Instructor: NORIZAL",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            draftName = state.userName
                            showNameDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit display name",
                            tint = Orange
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        text = "${viewModel.streak}-day streak",
                        color = Orange
                    )
                    MiniPill(
                        icon = Icons.Rounded.Check,
                        text = "${viewModel.entries.size} check-ins",
                        color = Mint
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "This week",
                    value = "${viewModel.weeklyCheckIns}",
                    caption = "check-ins logged",
                    accent = Orange,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Average score",
                    value = "${viewModel.weeklyAverageScore}",
                    caption = "last 7 days",
                    accent = Mint,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your targets",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Shared with Today and Insights",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    TextButton(onClick = onInsightsClick) {
                        Text(
                            text = "Edit",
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

                Spacer(Modifier.height(4.dp))

                GoalSummaryRow(
                    label = "Daily movement",
                    value = "${state.activityGoalMinutes} min",
                    progress = viewModel.todayWorkoutMinutes.toFloat() /
                        state.activityGoalMinutes,
                    color = Orange
                )
                GoalSummaryRow(
                    label = "Sleep target",
                    value = goalText(state.sleepGoalHours),
                    progress = viewModel.latestSleepHours / state.sleepGoalHours,
                    color = Violet
                )
                GoalSummaryRow(
                    label = "Calorie target",
                    value = "${state.calorieGoal.thousands()} kcal",
                    progress = viewModel.todayCalories.toFloat() / state.calorieGoal,
                    color = Mint
                )
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = Mint,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Small wins worth celebrating.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Achievement(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${viewModel.streak}",
                        label = "day streak",
                        unlocked = viewModel.streak >= 3,
                        accent = Orange,
                        modifier = Modifier.weight(1f)
                    )
                    Achievement(
                        icon = Icons.Rounded.DirectionsRun,
                        value = "${viewModel.weeklyActiveMinutes}",
                        label = "active min",
                        unlocked = viewModel.weeklyActiveMinutes >= 100,
                        accent = Mint,
                        modifier = Modifier.weight(1f)
                    )
                    Achievement(
                        icon = Icons.Rounded.MonitorWeight,
                        value = "$weightCount",
                        label = "weigh-ins",
                        unlocked = weightCount >= 2,
                        accent = Pink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            HealthCard(
                modifier = Modifier.fillMaxWidth(),
                accent = TextMuted,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "About Huawei Health",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "A private health journal built for SDG 3. Check-ins are saved " +
                        "locally with Room; live air quality uses Open-Meteo and the community " +
                        "board uses Firebase Firestore when configured.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallTag("9 screens")
                    SmallTag("1 ViewModel")
                    SmallTag("Compose")
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Stroke),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Reset demo data")
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Display name",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "This name appears on Today and Profile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { if (it.length <= 24) draftName = it },
                        singleLine = true,
                        label = { Text("Name") },
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateUserName(draftName)
                        showNameDialog = false
                    },
                    enabled = draftName.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Reset demo data?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "This restores the seven days of sample check-ins and the default goals. " +
                        "Any changes you made in this session will be lost.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetDemoData()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = Pink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MiniPill(icon: ImageVector, text: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
private fun GoalSummaryRow(
    label: String,
    value: String,
    progress: Float,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
    Spacer(Modifier.height(5.dp))
    ProgressBar(progress = progress, color = color, height = 5.dp)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun Achievement(
    icon: ImageVector,
    value: String,
    label: String,
    unlocked: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (unlocked) accent.copy(alpha = 0.16f) else Surface2),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (unlocked) accent else TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = if (unlocked) TextPrimary else TextMuted
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun SmallTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Surface2)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

private fun goalText(goal: Float): String =
    if (goal % 1f == 0f) "${goal.toInt()}h" else "${goal}h"

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfilePreview() {
    HuaweiHealthTheme {
        ProfileScreen(viewModel = HealthViewModel(), onInsightsClick = {})
    }
}
