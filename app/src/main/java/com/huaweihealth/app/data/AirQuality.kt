package com.huaweihealth.app.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query
import kotlin.math.roundToInt

/**
 * Project 2 — live data from the free Open-Meteo Air Quality REST API.
 * No API key is required. The response is mapped into a small UI model.
 */
data class AirQualityResponse(
    @SerializedName("current") val current: AirQualityCurrent? = null,
    @SerializedName("current_units") val currentUnits: Map<String, String>? = null
)

data class AirQualityCurrent(
    @SerializedName("time") val time: String? = null,
    @SerializedName("pm10") val pm10: Double? = null,
    @SerializedName("pm2_5") val pm25: Double? = null,
    @SerializedName("carbon_monoxide") val carbonMonoxide: Double? = null,
    @SerializedName("nitrogen_dioxide") val nitrogenDioxide: Double? = null,
    @SerializedName("ozone") val ozone: Double? = null,
    @SerializedName("sulphur_dioxide") val sulphurDioxide: Double? = null
)

data class AirQualityData(
    val current: AirQualityCurrent,
    val units: Map<String, String>,
    val fetchedAt: Long = System.currentTimeMillis()
)

data class AirQualityUiState(
    val loading: Boolean = false,
    val data: AirQualityData? = null,
    val error: String? = null,
    val latitude: Double = DEFAULT_LATITUDE,
    val longitude: Double = DEFAULT_LONGITUDE,
    val source: String = "Kuala Lumpur (default)"
) {
    companion object {
        const val DEFAULT_LATITUDE = 3.1390
        const val DEFAULT_LONGITUDE = 101.6869
    }
}

interface AirQualityApi {
    @GET("v1/air-quality")
    suspend fun getCurrent(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,ozone,sulphur_dioxide",
        @Query("timezone") timezone: String = "auto"
    ): AirQualityResponse
}

/**
 * Converts a PM2.5 concentration (µg/m³) to an approximate US AQI value.
 * The breakpoints follow the standard piecewise-linear PM2.5 scale.
 */
fun pm25ToUsAqi(pm25: Double?): Int? {
    if (pm25 == null || pm25.isNaN() || pm25 < 0.0) return null
    val value = pm25.coerceAtMost(500.4)
    val cLo: Double
    val cHi: Double
    val iLo: Double
    val iHi: Double
    when {
        value <= 12.0 -> { cLo = 0.0; cHi = 12.0; iLo = 0.0; iHi = 50.0 }
        value <= 35.4 -> { cLo = 12.1; cHi = 35.4; iLo = 51.0; iHi = 100.0 }
        value <= 55.4 -> { cLo = 35.5; cHi = 55.4; iLo = 101.0; iHi = 150.0 }
        value <= 150.4 -> { cLo = 55.5; cHi = 150.4; iLo = 151.0; iHi = 200.0 }
        value <= 250.4 -> { cLo = 150.5; cHi = 250.4; iLo = 201.0; iHi = 300.0 }
        value <= 350.4 -> { cLo = 250.5; cHi = 350.4; iLo = 301.0; iHi = 400.0 }
        else -> { cLo = 350.5; cHi = 500.4; iLo = 401.0; iHi = 500.0 }
    }
    return (((iHi - iLo) / (cHi - cLo)) * (value - cLo) + iLo).roundToInt().coerceIn(0, 500)
}

fun aqiCategory(aqi: Int?): String = when (aqi) {
    null -> "Unknown"
    in 0..50 -> "Good"
    in 51..100 -> "Moderate"
    in 101..150 -> "Unhealthy for sensitive groups"
    in 151..200 -> "Unhealthy"
    in 201..300 -> "Very unhealthy"
    else -> "Hazardous"
}

fun aqiAdvice(aqi: Int?): String = when (aqi) {
    null -> "Air quality data is not available yet."
    in 0..50 -> "A good day for outdoor exercise. Keep moving and hydrate."
    in 51..100 -> "Outdoor activity is fine for most people. Sensitive users may shorten hard sessions."
    in 101..150 -> "Consider a lighter or shorter outdoor workout; children and sensitive users should take it easy."
    in 151..200 -> "Move your workout indoors and reduce prolonged outdoor activity."
    else -> "Stay indoors where possible and avoid strenuous outdoor exercise."
}
