package com.centralasia.app.data.repository

import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.Country
import com.centralasia.app.data.model.TravelInfo
import com.centralasia.app.data.remote.ExchangeRateApi
import com.centralasia.app.data.remote.WeatherApi
import com.centralasia.app.data.remote.WorldBankApi
import com.centralasia.app.data.remote.dto.WorldBankCountryDto
import com.centralasia.app.data.remote.dto.WorldBankIndicatorDto
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Requirement 8 – Repository that owns all REST API communication.
 * ViewModels never touch Retrofit directly; they call these suspend functions
 * from viewModelScope, and receive plain domain models (not DTOs).
 */
class TravelInfoRepository(
    private val weatherApi: WeatherApi,
    private val exchangeRateApi: ExchangeRateApi,
    private val worldBankApi: WorldBankApi,
) {
    private val gson = Gson()

    /**
     * Weather for [city] + CNY→KZT rate. Both requests run in parallel with `async`.
     * Returns null when the weather API answered but contained no data (→ Empty state).
     * The exchange rate is optional: if only that call fails we still show the weather.
     */
    suspend fun getTravelInfo(city: City): TravelInfo? = coroutineScope {
        val weatherDeferred = async { weatherApi.getCurrentWeather(city.latitude, city.longitude) }
        val rateDeferred = async { runCatching { exchangeRateApi.getLatestRates("CNY") }.getOrNull() }

        val current = weatherDeferred.await().current
        val rates = rateDeferred.await()

        val temperature = current?.temperature ?: return@coroutineScope null
        TravelInfo(
            city = city,
            temperature = temperature,
            weatherText = weatherCodeToText(current.weatherCode),
            windSpeed = current.windSpeed ?: 0.0,
            cnyToKzt = rates?.rates?.get("KZT"),
            rateUpdatedAt = rates?.lastUpdateUtc,
        )
    }

    /** The five Central Asian countries with live population data from the World Bank. */
    suspend fun getCentralAsiaCountries(): List<Country> = coroutineScope {
        val codes = CENTRAL_ASIA_ISO3.joinToString(";")
        val countriesDeferred = async { worldBankApi.getCountries(codes) }
        val populationDeferred = async { runCatching { worldBankApi.getPopulation(codes) }.getOrNull() }

        val countries: List<WorldBankCountryDto> = parsePage(countriesDeferred.await())
        val population: List<WorldBankIndicatorDto> =
            populationDeferred.await()?.let { parsePage(it) } ?: emptyList()
        val populationByIso3 = population.associateBy { it.iso3 }

        countries.mapNotNull { dto ->
            val iso2 = dto.iso2 ?: return@mapNotNull null
            val pop = populationByIso3[dto.iso3]
            Country(
                iso2 = iso2,
                nameZh = CHINESE_NAMES[iso2] ?: dto.name.orEmpty(),
                nameEn = dto.name.orEmpty(),
                capital = dto.capitalCity.orEmpty(),
                region = dto.region?.value.orEmpty(),
                incomeLevel = dto.incomeLevel?.value.orEmpty(),
                population = pop?.value?.toLong(),
                populationYear = pop?.date,
                flagUrl = "https://flagcdn.com/w320/${iso2.lowercase()}.png",
            )
        }.sortedBy { CENTRAL_ASIA_ISO3.indexOf(it.iso2.toIso3()) }
    }

    /** World Bank responses look like `[ {page info}, [ items ] ]`; the items are element 1. */
    private inline fun <reified T> parsePage(array: JsonArray): List<T> {
        if (array.size() < 2 || !array[1].isJsonArray) return emptyList()
        val type = object : TypeToken<List<T>>() {}.type
        return gson.fromJson(array[1], type)
    }

    private fun String.toIso3(): String = ISO2_TO_ISO3[this] ?: this

    companion object {
        private val CENTRAL_ASIA_ISO3 = listOf("KAZ", "UZB", "KGZ", "TJK", "TKM")
        private val ISO2_TO_ISO3 = mapOf("KZ" to "KAZ", "UZ" to "UZB", "KG" to "KGZ", "TJ" to "TJK", "TM" to "TKM")
        private val CHINESE_NAMES = mapOf(
            "KZ" to "Kazakhstan",
            "UZ" to "Uzbekistan",
            "KG" to "Kyrgyzstan",
            "TJ" to "Tajikistan",
            "TM" to "Turkmenistan",
        )

        /** WMO weather interpretation codes used by Open-Meteo. */
        fun weatherCodeToText(code: Int?): String = when (code) {
            0 -> "Clear"
            1, 2 -> "Partly cloudy"
            3 -> "Overcast"
            45, 48 -> "Fog"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
            71, 73, 75, 77, 85, 86 -> "Snow"
            95, 96, 99 -> "Thunderstorm"
            else -> "—"
        }
    }
}
