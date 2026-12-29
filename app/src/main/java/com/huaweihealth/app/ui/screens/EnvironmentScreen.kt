package com.huaweihealth.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.huaweihealth.app.data.AirQualityUiState
import com.huaweihealth.app.data.aqiAdvice
import com.huaweihealth.app.data.aqiCategory
import com.huaweihealth.app.data.pm25ToUsAqi
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.StatTile
import com.huaweihealth.app.ui.components.SubScreenHeader
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Pink
import com.huaweihealth.app.ui.theme.Sky
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.ui.theme.Violet
import com.huaweihealth.app.viewmodel.HealthViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Project 2 — Screen 7: Environment.
 * Pillars demonstrated:
 *  • Web API: Retrofit + Open-Meteo Air Quality REST API (keyless).
 *  • Sensor: GPS / fused location supplies the latitude & longitude.
 */
@Composable
fun EnvironmentScreen(
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    // Coroutine that asks the GPS sensor for one current location and then
    // refreshes the REST API; falls back to Kuala Lumpur if unavailable.
    val loadLocation: suspend () -> Unit = {
        val location: Location? = try {
            withTimeoutOrNull(4_000) {
                locationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    null
                ).await()
            }
        } catch (_: Exception) {
            null
        }
        if (location != null) {
            viewModel.refreshAirQuality(
                latitude = location.latitude,
                longitude = location.longitude,
                source = "GPS sensor"
            )
        } else {
            viewModel.refreshAirQuality()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result.values.any { it }
        permissionDenied = !hasLocationPermission
        scope.launch {
            if (hasLocationPermission) {
                loadLocation()
            } else {
                viewModel.refreshAirQuality()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            loadLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val state = viewModel.airQuality

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Environment",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        scope.launch {
                            if (hasLocationPermission) loadLocation()
                            else viewModel.refreshAirQuality()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh air quality",
                        tint = Orange
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AirQualityHero(state = state)
            }

            item {
                AirQualityStateCard(
                    permissionDenied = permissionDenied,
                    hasPermission = hasLocationPermission,
                    onGrant = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
            }

            item {
                PollutantGrid(state = state)
            }

            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Mint,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "Outdoor activity advice",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = aqiAdvice(pm25ToUsAqi(state.data?.current?.pm25)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Sky,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Sky,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Sensor: GPS / fused location",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Source: ${state.source}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Coordinates: ${String.format(Locale.US, "%.4f", state.latitude)}, " +
                            String.format(Locale.US, "%.4f", state.longitude),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Location is used only for this API call and is not stored in Room.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun AirQualityHero(state: AirQualityUiState) {
    val current = state.data?.current
    val aqi = pm25ToUsAqi(current?.pm25)
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = if ((aqi ?: 0) <= 50) Mint else if ((aqi ?: 0) <= 100) Orange else Pink,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "LIVE AIR QUALITY",
                style = MaterialTheme.typography.labelSmall,
                color = Mint,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.Air,
                contentDescription = null,
                tint = Mint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(10.dp))

        if (state.loading && state.data == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = Mint
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = "Fetching live data from Open-Meteo…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = current?.pm25?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "µg/m³ PM2.5",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Estimated US AQI ${aqi ?: "—"} · ${aqiCategory(aqi)}",
                style = MaterialTheme.typography.titleSmall,
                color = if ((aqi ?: 0) <= 50) Mint else if ((aqi ?: 0) <= 100) Orange else Pink
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Updated " + (state.data?.current?.time ?: "—") + " · ${state.source}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.error,
                style = MaterialTheme.typography.bodySmall,
                color = Pink
            )
        }
    }
}

@Composable
private fun AirQualityStateCard(
    permissionDenied: Boolean,
    hasPermission: Boolean,
    onGrant: () -> Unit
) {
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Violet,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = "Sensor status",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                permissionDenied -> "Location permission denied — using Kuala Lumpur as the default location."
                hasPermission -> "GPS permission granted; the latest location is used for the air-quality request."
                else -> "Location permission is required to use the GPS sensor."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (!hasPermission) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onGrant) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text("Use my location")
            }
        }
    }
}

@Composable
private fun PollutantGrid(state: AirQualityUiState) {
    val current = state.data?.current
    val units = state.data?.units ?: emptyMap()
    val unit = { key: String -> units[key] ?: "" }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            label = "PM10",
            value = current?.pm10?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
            caption = unit("pm10").ifBlank { "µg/m³" },
            accent = Orange,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "NO₂",
            value = current?.nitrogenDioxide?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
            caption = unit("nitrogen_dioxide").ifBlank { "µg/m³" },
            accent = Violet,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            label = "O₃",
            value = current?.ozone?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
            caption = unit("ozone").ifBlank { "µg/m³" },
            accent = Mint,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "CO / SO₂",
            value = listOfNotNull(
                current?.carbonMonoxide?.let { String.format(Locale.US, "%.0f", it) },
                current?.sulphurDioxide?.let { String.format(Locale.US, "%.1f", it) }
            ).joinToString(" / ").ifBlank { "—" },
            caption = "µg/m³",
            accent = Pink,
            modifier = Modifier.weight(1f)
        )
    }
}
