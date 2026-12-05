package com.centralasia.app.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.centralasia.app.CentralAsiaApp
import com.centralasia.app.data.prefs.SyncSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/**
 * Requirement 10 – WorkManager background task #1.
 *
 * Downloads the weather and CNY→KZT exchange rate for the user's saved city and stores them
 * in DataStore ([com.centralasia.app.data.prefs.BackgroundSyncStore]). The Home screen falls
 * back to this cache when the device is offline, so travellers still see recent data.
 *
 * Runs every 6 hours, only when the network is connected (see [BackgroundWorkScheduler]).
 * [CoroutineWorker.doWork] is a suspend function, so the Retrofit calls run in a coroutine
 * on a background dispatcher – no threads or callbacks needed.
 */
class TravelInfoSyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CentralAsiaApp).container
        val city = container.userPreferencesRepository.userPreferences.first().city

        return try {
            val info = container.travelInfoRepository.getTravelInfo(city)
                ?: return Result.success(workDataOf(KEY_MESSAGE to "No weather data for ${city.zh}"))
            container.backgroundSyncStore.saveTravelInfo(info, SyncSource.BACKGROUND)
            Log.i(TAG, "Synced ${city.en}: ${info.temperature}°C, 1 CNY = ${info.cnyToKzt} KZT")
            Result.success(workDataOf(KEY_MESSAGE to "Synced weather and exchange rate for ${city.zh}"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Sync failed (attempt ${runAttemptCount + 1})", e)
            // WorkManager re-runs the task with exponential back-off; give up after 3 tries.
            if (runAttemptCount < MAX_RETRIES) {
                Result.retry()
            } else {
                Result.failure(workDataOf(KEY_MESSAGE to "Sync failed: ${e.message ?: "network error"}"))
            }
        }
    }

    companion object {
        const val KEY_MESSAGE = "message"
        private const val MAX_RETRIES = 3
        private const val TAG = "TravelInfoSyncWorker"
    }
}
