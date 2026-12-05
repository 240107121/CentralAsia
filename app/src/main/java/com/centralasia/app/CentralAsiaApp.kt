package com.centralasia.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.centralasia.app.data.remote.NetworkModule
import com.centralasia.app.work.Notifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CentralAsiaApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    /** Lives as long as the process; used for short start-up work. */
    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Requirement 10: register background tasks (unique work → safe on every launch).
        Notifications.createChannels(this)
        container.workScheduler.schedulePeriodicSync()
        applicationScope.launch {
            if (container.userPreferencesRepository.userPreferences.first().remindersEnabled) {
                container.workScheduler.scheduleDailyReminders()
            }
        }
    }

    /** Coil shares the OkHttp client so image requests send a proper User-Agent. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(NetworkModule.okHttpClient)
            .crossfade(true)
            .build()
}
