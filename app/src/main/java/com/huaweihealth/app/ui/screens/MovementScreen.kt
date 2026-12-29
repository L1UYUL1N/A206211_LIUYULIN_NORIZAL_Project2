package com.huaweihealth.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.data.Intensity
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.SubScreenHeader
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.viewmodel.HealthViewModel
import java.util.Locale
import kotlin.math.sqrt

private data class MotionUiState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val magnitude: Float = 0f,
    val peaks: Int = 0,
    val tracking: Boolean = false
)

/**
 * Project 2 — Screen 8: Movement sensor.
 * Uses the on-device accelerometer (SensorManager) to show live acceleration
 * values and count motion peaks. No permission is required, and the screen can
 * add a Room-backed "Sensor stretch" workout to prove shared ViewModel state.
 */
@Composable
fun MovementScreen(
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var state by remember { mutableStateOf(MotionUiState()) }
    var savedMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(state.tracking, accelerometer) {
        val listener = object : SensorEventListener {
            private var lastUiUpdate = 0L
            private var lastPeak = 0L

            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)
                val now = SystemClock.elapsedRealtime()
                if (now - lastUiUpdate < 80) return
                lastUiUpdate = now

                var peaks = state.peaks
                if (magnitude > 12.5f && now - lastPeak > 350) {
                    peaks += 1
                    lastPeak = now
                }
                state = state.copy(
                    x = x,
                    y = y,
                    z = z,
                    magnitude = magnitude,
                    peaks = peaks
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (state.tracking && accelerometer != null) {
            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
        }
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Movement sensor", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Orange,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ACCELEROMETER",
                            style = MaterialTheme.typography.labelSmall,
                            color = Orange,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = Orange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f", state.magnitude),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "m/s² total acceleration",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (state.tracking) {
                            "Tracking live motion — move the phone to see values change."
                        } else {
                            "Sensor is idle. Start tracking to read the accelerometer."
                        },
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
                    AxisTile("X axis", state.x, Modifier.weight(1f))
                    AxisTile("Y axis", state.y, Modifier.weight(1f))
                    AxisTile("Z axis", state.z, Modifier.weight(1f))
                }
            }

            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Violet,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Motion peaks",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${state.peaks}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Violet
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "A peak is counted when total acceleration rises above 12.5 m/s². " +
                            "This demonstrates live input from a hardware sensor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        state = state.copy(tracking = !state.tracking)
                        savedMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = androidx.compose.ui.graphics.Color(0xFF1B0D05)
                    )
                ) {
                    Text(if (state.tracking) "Stop sensor" else "Start sensor")
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        viewModel.addEntry(
                            type = EntryType.WORKOUT,
                            title = "Sensor stretch",
                            amount = 10f,
                            note = "Logged from the accelerometer screen.",
                            intensity = Intensity.LIGHT
                        )
                        savedMessage = "10-minute stretch saved to Room and all screens."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsRun,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Log a 10-min stretch")
                }
            }

            if (accelerometer == null) {
                item {
                    Text(
                        text = "No accelerometer is available on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (savedMessage != null) {
                item {
                    Text(
                        text = savedMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Orange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AxisTile(label: String, value: Float, modifier: Modifier = Modifier) {
    HealthCard(
        modifier = modifier,
        accent = Orange,
        contentPadding = PaddingValues(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = String.format(Locale.US, "%.2f", value),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
    }
}
