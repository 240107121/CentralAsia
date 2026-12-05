package com.centralasia.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** One DataStore file per app process. */
val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val city: City = City.ALMATY,
    val sortOrder: SortOrder = SortOrder.RECOMMENDED,
    val nickname: String? = null,
    /** Requirement 10 – daily booking reminders (WorkManager) on / off. */
    val remindersEnabled: Boolean = true,
) {
    val isLoggedIn: Boolean get() = !nickname.isNullOrBlank()
}

/**
 * Requirement 9 – DataStore.
 * Stores user preferences that survive app restarts:
 *  - current city (selected on Home)
 *  - listing sort order (selected on Listing)
 *  - login nickname (Login screen)
 *  - booking reminders on / off (Background tasks screen)
 */
class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val CITY = stringPreferencesKey("city")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val NICKNAME = stringPreferencesKey("nickname")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    }

    val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            UserPreferences(
                city = City.fromKey(prefs[Keys.CITY]) ?: City.ALMATY,
                sortOrder = prefs[Keys.SORT_ORDER]
                    ?.let { name -> SortOrder.entries.firstOrNull { it.name == name } }
                    ?: SortOrder.RECOMMENDED,
                nickname = prefs[Keys.NICKNAME],
                remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            )
        }

    suspend fun setCity(city: City) {
        dataStore.edit { it[Keys.CITY] = city.key }
    }

    suspend fun setSortOrder(order: SortOrder) {
        dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun login(nickname: String) {
        dataStore.edit { it[Keys.NICKNAME] = nickname.trim() }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun logout() {
        dataStore.edit { it.remove(Keys.NICKNAME) }
    }
}
