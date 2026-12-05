package com.centralasia.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.TravelInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.backgroundSyncDataStore: DataStore<Preferences> by preferencesDataStore(name = "background_sync")

/** Who wrote the cached travel info: the WorkManager worker or the Home screen. */
enum class SyncSource(val label: String) { BACKGROUND("Background Tasks"), APP("Home refresh") }

/** The last successful weather + exchange-rate snapshot. */
data class TravelInfoSnapshot(
    val info: TravelInfo,
    val syncedAt: Long,
    val source: SyncSource,
)

/** Result of the last booking-reminder check. */
data class ReminderCheck(val checkedAt: Long, val upcomingCount: Int)

/**
 * Requirement 10 – results written by the background workers.
 *
 * [com.centralasia.app.work.TravelInfoSyncWorker] stores the latest weather and exchange rate
 * here, so the Home screen can still show them when the device is offline.
 * [com.centralasia.app.work.BookingReminderWorker] stores when it last ran and what it found.
 */
class BackgroundSyncStore(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val CITY = stringPreferencesKey("travel_city")
        val TEMPERATURE = doublePreferencesKey("travel_temperature")
        val WEATHER_TEXT = stringPreferencesKey("travel_weather_text")
        val WIND_SPEED = doublePreferencesKey("travel_wind_speed")
        val CNY_TO_KZT = doublePreferencesKey("travel_cny_to_kzt")
        val RATE_UPDATED_AT = stringPreferencesKey("travel_rate_updated_at")
        val SYNCED_AT = longPreferencesKey("travel_synced_at")
        val SOURCE = stringPreferencesKey("travel_source")
        val REMINDER_CHECKED_AT = longPreferencesKey("reminder_checked_at")
        val REMINDER_COUNT = intPreferencesKey("reminder_count")
    }

    private val safeData: Flow<Preferences> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    val travelInfo: Flow<TravelInfoSnapshot?> = safeData.map { p ->
        val city = City.fromKey(p[Keys.CITY]) ?: return@map null
        val temperature = p[Keys.TEMPERATURE] ?: return@map null
        val syncedAt = p[Keys.SYNCED_AT] ?: return@map null
        TravelInfoSnapshot(
            info = TravelInfo(
                city = city,
                temperature = temperature,
                weatherText = p[Keys.WEATHER_TEXT].orEmpty(),
                windSpeed = p[Keys.WIND_SPEED] ?: 0.0,
                cnyToKzt = p[Keys.CNY_TO_KZT],
                rateUpdatedAt = p[Keys.RATE_UPDATED_AT],
            ),
            syncedAt = syncedAt,
            source = SyncSource.entries.firstOrNull { it.name == p[Keys.SOURCE] } ?: SyncSource.APP,
        )
    }

    val lastReminderCheck: Flow<ReminderCheck?> = safeData.map { p ->
        val checkedAt = p[Keys.REMINDER_CHECKED_AT] ?: return@map null
        ReminderCheck(checkedAt, p[Keys.REMINDER_COUNT] ?: 0)
    }

    suspend fun cachedTravelInfo(city: City): TravelInfoSnapshot? =
        travelInfo.first()?.takeIf { it.info.city == city }

    suspend fun saveTravelInfo(info: TravelInfo, source: SyncSource, now: Long = System.currentTimeMillis()) {
        dataStore.edit { p ->
            p[Keys.CITY] = info.city.key
            p[Keys.TEMPERATURE] = info.temperature
            p[Keys.WEATHER_TEXT] = info.weatherText
            p[Keys.WIND_SPEED] = info.windSpeed
            if (info.cnyToKzt != null) p[Keys.CNY_TO_KZT] = info.cnyToKzt else p.remove(Keys.CNY_TO_KZT)
            if (info.rateUpdatedAt != null) p[Keys.RATE_UPDATED_AT] = info.rateUpdatedAt else p.remove(Keys.RATE_UPDATED_AT)
            p[Keys.SYNCED_AT] = now
            p[Keys.SOURCE] = source.name
        }
    }

    suspend fun saveReminderCheck(upcomingCount: Int, now: Long = System.currentTimeMillis()) {
        dataStore.edit { p ->
            p[Keys.REMINDER_CHECKED_AT] = now
            p[Keys.REMINDER_COUNT] = upcomingCount
        }
    }
}
