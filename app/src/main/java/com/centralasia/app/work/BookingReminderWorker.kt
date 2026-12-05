package com.centralasia.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.centralasia.app.CentralAsiaApp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Requirement 10 – WorkManager background task #2.
 *
 * Reads the Room `bookings` table and posts a notification for every active booking or
 * consultation whose service date is today or tomorrow. Scheduled once a day around 9:00
 * (see [BackgroundWorkScheduler]); it keeps running even if the app is closed or the
 * phone restarts, because WorkManager persists its schedule.
 */
class BookingReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CentralAsiaApp).container

        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val calendar = Calendar.getInstance()
        val today = format.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = format.format(calendar.time)

        val upcoming = container.bookingRepository.activeOn(listOf(today, tomorrow))
        upcoming.forEach { booking ->
            Notifications.showBookingReminder(
                context = applicationContext,
                booking = booking,
                dayLabel = if (booking.date == today) "Today" else "Tomorrow",
            )
        }
        container.backgroundSyncStore.saveReminderCheck(upcoming.size)

        val message = if (upcoming.isEmpty()) "No bookings today or tomorrow" else "Reminded ${upcoming.size} booking(s)"
        return Result.success(workDataOf(KEY_MESSAGE to message))
    }

    companion object {
        const val KEY_MESSAGE = "message"
    }
}
