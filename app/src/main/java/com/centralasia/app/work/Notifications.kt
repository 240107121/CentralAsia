package com.centralasia.app.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.centralasia.app.MainActivity
import com.centralasia.app.R
import com.centralasia.app.data.local.BookingEntity
import com.centralasia.app.data.model.BookingKind

/** Notification channel + builder for the booking reminders posted by [BookingReminderWorker]. */
object Notifications {
    private const val CHANNEL_REMINDERS = "booking_reminders"

    /** Called once from Application.onCreate (safe to call repeatedly). */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Booking Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = "Reminds you of bookings and inquiries the day before and on the day of service" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Android 13+ needs the POST_NOTIFICATIONS runtime permission; older versions always allow it. */
    fun canPost(context: Context): Boolean =
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun showBookingReminder(context: Context, booking: BookingEntity, dayLabel: String) {
        if (!canPost(context)) return

        val kind = BookingKind.entries.firstOrNull { it.name == booking.kind }?.label ?: "Booking"
        val title = "$dayLabel ${booking.time} · ${booking.itemTitle ?: booking.serviceType}"
        val text = "Your ${kind.lowercase()} is at ${booking.location.ifBlank { "a location to be confirmed" }}. Please be ready in time."

        val openApp = PendingIntent.getActivity(
            context,
            booking.id.toInt(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFC8102E.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(booking.id.toInt(), notification)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and the call – nothing to do.
        }
    }
}
