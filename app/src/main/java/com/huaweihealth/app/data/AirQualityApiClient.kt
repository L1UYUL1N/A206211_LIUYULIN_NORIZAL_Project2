package com.huaweihealth.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Project 2 — Retrofit singleton.
 * Base URL: https://air-quality-api.open-meteo.com/
 * Free, keyless public REST API used to display live PM2.5 / PM10 / NO2 / O3 data.
 */
object AirQualityApiClient {
    private const val BASE_URL = "https://air-quality-api.open-meteo.com/"

    val api: AirQualityApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AirQualityApi::class.java)
    }
}
