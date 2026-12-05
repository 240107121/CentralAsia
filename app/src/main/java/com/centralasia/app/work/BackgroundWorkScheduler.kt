package com.centralasia.app.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Requirement 10 – the only place that talks to WorkManager.
 *
 * Every task is enqueued as *unique* work, so opening the app many times never creates
 * duplicates. ViewModels observe the [WorkInfo] of each task as a Flow to show its state.
 */
class BackgroundWorkScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    private val networkConnected = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Weather + exchange rate every 6 hours, only with network. KEEP = don't reset an existing schedule. */
    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<TravelInfoSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConnected)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(SYNC_PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    /** One-off sync started from the Background tasks screen ("Sync now"). */
    fun syncNow() {
        val request = OneTimeWorkRequestBuilder<TravelInfoSyncWorker>()
            .setConstraints(networkConnected)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork(SYNC_NOW, ExistingWorkPolicy.REPLACE, request)
    }

    /** Daily booking check, first run at the next 9:00. */
    fun scheduleDailyReminders() {
        val request = PeriodicWorkRequestBuilder<BookingReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(millisUntilNext(hour = 9), TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(REMINDER_PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancelDailyReminders() {
        workManager.cancelUniqueWork(REMINDER_PERIODIC)
    }

    /** One-off reminder check ("Check now"), handy for the demo. */
    fun checkRemindersNow() {
        workManager.enqueueUniqueWork(
            REMINDER_NOW,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<BookingReminderWorker>().build(),
        )
    }

    /** Latest [WorkInfo] of a unique task, or null if it was never enqueued. */
    fun observe(uniqueName: String): Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(uniqueName).map { it.lastOrNull() }

    private fun millisUntilNext(hour: Int): Long {
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis - now.timeInMillis
    }

    companion object {
        const val SYNC_PERIODIC = "travel_info_sync_periodic"
        const val SYNC_NOW = "travel_info_sync_now"
        const val REMINDER_PERIODIC = "booking_reminder_daily"
        const val REMINDER_NOW = "booking_reminder_now"
    }
}
