package com.centralasia.app.data.remote

import com.centralasia.app.data.remote.dto.ExchangeRateResponseDto
import com.centralasia.app.data.remote.dto.WeatherResponseDto
import com.google.gson.JsonArray
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Requirement 8 – Retrofit interfaces. Each function is a `suspend` function,
 * so Retrofit runs the HTTP call off the main thread and we call it from a coroutine.
 */
interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "auto",
    ): WeatherResponseDto
}

interface ExchangeRateApi {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(@Path("base") base: String): ExchangeRateResponseDto
}

interface WorldBankApi {
    /** Country metadata (name, capital, region, income level). */
    @GET("v2/country/{codes}")
    suspend fun getCountries(
        @Path("codes", encoded = true) codes: String,
        @Query("format") format: String = "json",
    ): JsonArray

    /** Latest available total population for each country. */
    @GET("v2/country/{codes}/indicator/SP.POP.TOTL")
    suspend fun getPopulation(
        @Path("codes", encoded = true) codes: String,
        @Query("format") format: String = "json",
        @Query("mrnev") mostRecentValues: Int = 1,
    ): JsonArray
}
