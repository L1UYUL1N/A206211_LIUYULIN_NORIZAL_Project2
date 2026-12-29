package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.HealthEntry
import com.huaweihealth.app.data.formatHours
import com.huaweihealth.app.data.friendlyDate
import com.huaweihealth.app.ui.components.EmptyState
import com.huaweihealth.app.ui.components.EntryRow
import com.huaweihealth.app.ui.components.FilterPill
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.accentColor
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Surface1
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel

private enum class HistoryFilter(val label: String, val type: EntryType?) {
    ALL("All", null),
    WORKOUT("Workout", EntryType.WORKOUT),
    SLEEP("Sleep", EntryType.SLEEP),
    MEAL("Meal", EntryType.MEAL),
    WEIGHT("Weight", EntryType.WEIGHT)
}

/**
 * 分屏 3 / 底部功能 2：History 记录列表。
 * 【Summary List】按日期分组，可按 Workout / Sleep / Meal / Weight 筛选。
 */
@Composable
fun HistoryScreen(
    viewModel: HealthViewModel,
    onEntryClick: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf(HistoryFilter.ALL) }

    val filtered = viewModel.entries.filter { entry ->
        filter.type == null || entry.type == filter.type
    }
    val groups = filtered
        .groupBy { it.date }
        .entries
        .sortedByDescending { it.key }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "History",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${viewModel.entries.size} check-ins across all habits",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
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

        HealthCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            accent = Orange,
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                SummaryStat(
                    value = "${viewModel.weeklyCheckIns}",
                    label = "This week",
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    value = "${viewModel.weeklyActiveMinutes} min",
                    label = "Active",
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    value = if (viewModel.averageSleep > 0f) {
                        formatHours(viewModel.averageSleep)
                    } else {
                        "—"
                    },
                    label = "Avg sleep",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.entries.forEach { option ->
                FilterPill(
                    text = option.label,
                    selected = filter == option,
                    onClick = { filter = option },
                    accent = option.type?.accentColor ?: Orange
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.History,
                        title = "Nothing here yet",
                        message = if (filter == HistoryFilter.ALL) {
                            "Your check-ins will appear here once you log one."
                        } else {
                            "No ${filter.label.lowercase()} check-ins yet. Try another filter or add one."
                        },
                        actionLabel = "Add a check-in",
                        onAction = onAddClick
                    )
                }
            } else {
                groups.forEach { (date, entries) ->
                    item(key = "date-$date") {
                        DateHeader(date = date, entries = entries)
                    }
                    items(items = entries, key = { it.id }) { entry ->
                        HealthCard(
                            modifier = Modifier.fillMaxWidth(),
                            accent = entry.type.accentColor,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            EntryRow(
                                entry = entry,
                                onClick = { onEntryClick(entry.id) }
                            )
                        }
                    }
                    item(key = "space-$date") {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DateHeader(date: java.time.LocalDate, entries: List<HealthEntry>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = date.friendlyDate(),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "${entries.size} ${if (entries.size == 1) "entry" else "entries"}",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun SummaryStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HistoryPreview() {
    HuaweiHealthTheme {
        HistoryScreen(
            viewModel = HealthViewModel(),
            onEntryClick = {},
            onAddClick = {}
        )
    }
}
