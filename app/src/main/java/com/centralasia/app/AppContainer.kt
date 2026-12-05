package com.centralasia.app

import android.content.Context
import com.centralasia.app.data.local.AppDatabase
import com.centralasia.app.data.prefs.BackgroundSyncStore
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.data.prefs.backgroundSyncDataStore
import com.centralasia.app.data.prefs.userPreferencesDataStore
import com.centralasia.app.data.remote.NetworkModule
import com.centralasia.app.data.repository.BookingRepository
import com.centralasia.app.data.repository.ServiceRepository
import com.centralasia.app.data.repository.TravelInfoRepository
import com.centralasia.app.work.BackgroundWorkScheduler

/**
 * Manual dependency container (no DI framework needed for a project this size).
 * Created once in [CentralAsiaApp] and shared by all ViewModels.
 */
class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context.applicationContext)

    val userPreferencesRepository = UserPreferencesRepository(context.userPreferencesDataStore)
    val backgroundSyncStore = BackgroundSyncStore(context.backgroundSyncDataStore)
    val workScheduler = BackgroundWorkScheduler(context)
    val serviceRepository = ServiceRepository(database.favoriteDao())
    val bookingRepository = BookingRepository(database.bookingDao())
    val travelInfoRepository = TravelInfoRepository(
        weatherApi = NetworkModule.weatherApi,
        exchangeRateApi = NetworkModule.exchangeRateApi,
        worldBankApi = NetworkModule.worldBankApi,
    )
}
