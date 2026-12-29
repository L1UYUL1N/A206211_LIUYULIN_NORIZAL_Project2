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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.Intensity
import com.huaweihealth.app.data.thousands
import com.huaweihealth.app.ui.components.FilterPill
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.SubScreenHeader
import com.huaweihealth.app.ui.components.accentColor
import com.huaweihealth.app.ui.components.typeIcon
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Pink
import com.huaweihealth.app.ui.theme.Stroke
import com.huaweihealth.app.ui.theme.Surface1
import com.huaweihealth.app.ui.theme.Surface2
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.HuaweiHealthTheme
import com.huaweihealth.app.viewmodel.HealthViewModel

@Composable
fun LogEntryScreen(
    initialType: EntryType,
    viewModel: HealthViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {

    var selectedType by rememberSaveable { mutableStateOf(initialType) }
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var intensity by rememberSaveable { mutableStateOf(Intensity.MODERATE) }
    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var amountError by rememberSaveable { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val copy = formCopy(selectedType)
    val parsedAmount = amount.replace(',', '.').toFloatOrNull()

    fun submit() {
        val trimmedTitle = title.trim()
        val titleProblem = when {
            trimmedTitle.isEmpty() -> "Give this check-in a name"
            trimmedTitle.length < 3 -> "Use at least 3 characters"
            else -> null
        }
        val amountProblem = when {
            parsedAmount == null -> "Enter a number"
            selectedType == EntryType.WORKOUT && parsedAmount !in 1f..300f ->
                "Enter 1–300 minutes"
            selectedType == EntryType.SLEEP && parsedAmount !in 0.5f..16f ->
                "Enter 0.5–16 hours"
            selectedType == EntryType.MEAL && parsedAmount !in 1f..5000f ->
                "Enter 1–5,000 kcal"
            selectedType == EntryType.WEIGHT && parsedAmount !in 20f..300f ->
                "Enter 20–300 kg"
            else -> null
        }

        titleError = titleProblem
        amountError = amountProblem

        if (titleProblem == null && amountProblem == null && parsedAmount != null) {
            focusManager.clearFocus()
            // 【Part 3｜共享状态】写入唯一 ViewModel；返回 id 后由 Navigation 打开详情页。
            val newId = viewModel.addEntry(
                type = selectedType,
                title = trimmedTitle,
                amount = parsedAmount,
                note = note,
                intensity = intensity
            )
            onSaved(newId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        SubScreenHeader(
            title = "New check-in",
            onBack = onBack,
            actions = {
                TextButton(onClick = { submit() }) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelLarge,
                        color = Orange
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "What would you like to log?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pick a category, add the details, and it will appear across the app.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    EntryTypeSelector(
                        selected = selectedType,
                        onSelect = { newType ->
                            if (newType != selectedType) {
                                selectedType = newType
                                title = ""
                                amount = ""
                                note = ""
                                titleError = null
                                amountError = null
                            }
                        }
                    )
                }
            }

            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = selectedType.accentColor,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "DETAILS",
                        style = MaterialTheme.typography.labelSmall,
                        color = selectedType.accentColor
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(copy.titleLabel) },
                        placeholder = { Text(copy.titlePlaceholder, color = TextMuted) },
                        singleLine = true,
                        isError = titleError != null,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = huaweiTextFieldColors()
                    )
                    if (titleError != null) {
                        Text(
                            text = titleError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Pink,
                            modifier = Modifier.padding(start = 4.dp, top = 5.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it.filter { char ->
                                char.isDigit() || char == '.' || char == ','
                            }.take(7)
                            amountError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(copy.amountLabel) },
                        suffix = {
                            Text(
                                text = copy.unit,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        },
                        singleLine = true,
                        isError = amountError != null,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        colors = huaweiTextFieldColors()
                    )
                    if (amountError != null) {
                        Text(
                            text = amountError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Pink,
                            modifier = Modifier.padding(start = 4.dp, top = 5.dp)
                        )
                    }

                    if (selectedType == EntryType.WORKOUT) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "INTENSITY",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Intensity.entries.forEach { level ->
                                FilterPill(
                                    text = level.label,
                                    selected = intensity == level,
                                    onClick = { intensity = level },
                                    accent = Orange,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 160) note = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Note (optional)") },
                        placeholder = { Text("How did it feel?", color = TextMuted) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        colors = huaweiTextFieldColors()
                    )

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = copy.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (selectedType == EntryType.WORKOUT && (parsedAmount ?: 0f) > 0f) {
                item {
                    HealthCard(
                        modifier = Modifier.fillMaxWidth(),
                        accent = Orange,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Orange.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Orange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Estimated burn",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${viewModel.estimatedBurn(parsedAmount ?: 0f, intensity)} kcal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${viewModel.latestWeight?.let { "${it.toInt()} kg" } ?: "68 kg"} · ${intensity.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            if (selectedType == EntryType.MEAL) {
                item {
                    MealContextCard(
                        todayCalories = viewModel.todayCalories,
                        goal = viewModel.uiState.calorieGoal,
                        newCalories = parsedAmount?.toInt() ?: 0
                    )
                }
            }

            item {
                Button(
                    onClick = { submit() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = Color(0xFF1B0D05)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Save check-in",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun EntryTypeSelector(
    selected: EntryType,
    onSelect: (EntryType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EntryType.entries.forEach { type ->
            val isSelected = type == selected
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(
                        if (isSelected) type.accentColor.copy(alpha = 0.15f) else Surface1
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) type.accentColor.copy(alpha = 0.55f) else Stroke,
                        shape = shape
                    )
                    .clickable { onSelect(type) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = type.typeIcon,
                    contentDescription = null,
                    tint = if (isSelected) type.accentColor else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = type.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) type.accentColor else TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun MealContextCard(todayCalories: Int, goal: Int, newCalories: Int) {
    val projected = todayCalories + newCalories
    val remaining = (goal - projected).coerceAtLeast(0)

    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Mint,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = "TODAY'S ENERGY BALANCE",
            style = MaterialTheme.typography.labelSmall,
            color = Mint
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = projected.thousands(),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "of ${goal.thousands()} kcal",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (remaining > 0) {
                "${remaining.thousands()} kcal left after this meal."
            } else {
                "This meal takes you over today's goal."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun huaweiTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = Surface2,
    unfocusedContainerColor = Surface2,
    focusedBorderColor = Orange,
    unfocusedBorderColor = Stroke,
    errorBorderColor = Pink,
    focusedLabelColor = Orange,
    unfocusedLabelColor = TextMuted,
    errorLabelColor = Pink,
    cursorColor = Orange
)

private data class FormCopy(
    val titleLabel: String,
    val titlePlaceholder: String,
    val amountLabel: String,
    val unit: String,
    val hint: String
)

private fun formCopy(type: EntryType): FormCopy = when (type) {
    EntryType.WORKOUT -> FormCopy(
        titleLabel = "Workout name",
        titlePlaceholder = "Morning run",
        amountLabel = "Duration",
        unit = "min",
        hint = "Calories are estimated from duration, intensity and your latest weight."
    )
    EntryType.SLEEP -> FormCopy(
        titleLabel = "Sleep label",
        titlePlaceholder = "Night sleep",
        amountLabel = "Hours slept",
        unit = "h",
        hint = "Log your main sleep block. Decimal hours are fine, e.g. 7.5."
    )
    EntryType.MEAL -> FormCopy(
        titleLabel = "Meal name",
        titlePlaceholder = "Chicken rice",
        amountLabel = "Calories",
        unit = "kcal",
        hint = "An estimate is enough — consistency matters more than perfection."
    )
    EntryType.WEIGHT -> FormCopy(
        titleLabel = "Weigh-in label",
        titlePlaceholder = "Morning weigh-in",
        amountLabel = "Weight",
        unit = "kg",
        hint = "Weigh yourself at the same time of day for a useful trend."
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LogEntryPreview() {
    HuaweiHealthTheme {
        LogEntryScreen(
            initialType = EntryType.WORKOUT,
            viewModel = HealthViewModel(),
            onBack = {},
            onSaved = {}
        )
    }
}
