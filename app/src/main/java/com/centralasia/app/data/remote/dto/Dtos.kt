package com.centralasia.app.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Open-Meteo (weather) ----------
// GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,weather_code,wind_speed_10m

data class WeatherResponseDto(
    @SerializedName("timezone") val timezone: String?,
    @SerializedName("current") val current: CurrentWeatherDto?,
)

data class CurrentWeatherDto(
    @SerializedName("time") val time: String?,
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("weather_code") val weatherCode: Int?,
    @SerializedName("wind_speed_10m") val windSpeed: Double?,
)

// ---------- ExchangeRate-API open endpoint ----------
// GET https://open.er-api.com/v6/latest/CNY

data class ExchangeRateResponseDto(
    @SerializedName("result") val result: String?,
    @SerializedName("base_code") val baseCode: String?,
    @SerializedName("time_last_update_utc") val lastUpdateUtc: String?,
    @SerializedName("rates") val rates: Map<String, Double>?,
)

// ---------- World Bank API ----------
// Responses are a JSON array: [ pageInfo, [ items... ] ]. The repository parses element [1].

/** GET https://api.worldbank.org/v2/country/KAZ;UZB;...?format=json */
data class WorldBankCountryDto(
    @SerializedName("id") val iso3: String?,
    @SerializedName("iso2Code") val iso2: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("capitalCity") val capitalCity: String?,
    @SerializedName("region") val region: WorldBankValueDto?,
    @SerializedName("incomeLevel") val incomeLevel: WorldBankValueDto?,
)

/** GET https://api.worldbank.org/v2/country/.../indicator/SP.POP.TOTL?format=json&mrnev=1 */
data class WorldBankIndicatorDto(
    @SerializedName("country") val country: WorldBankValueDto?,
    @SerializedName("countryiso3code") val iso3: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("value") val value: Double?,
)

data class WorldBankValueDto(
    @SerializedName("id") val id: String?,
    @SerializedName("value") val value: String?,
)
