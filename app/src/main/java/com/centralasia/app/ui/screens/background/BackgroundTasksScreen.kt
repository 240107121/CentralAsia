package com.centralasia.app.ui.screens.background

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.HorizontalDividerLine
import com.centralasia.app.ui.components.InfoRow
import com.centralasia.app.ui.components.PrimaryButton
import com.centralasia.app.ui.components.SmallTag
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Spacing
import com.centralasia.app.work.Notifications
import java.util.Locale
import kotlin.math.roundToInt

/** Requirement 10 – demo screen for the two WorkManager tasks. */
@Composable
fun BackgroundTasksScreen(
    onBack: () -> Unit,
    viewModel: BackgroundTasksViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Android 13+ asks for POST_NOTIFICATIONS at runtime; re-check when returning from Settings.
    var canNotify by remember { mutableStateOf(Notifications.canPost(context)) }
    LifecycleResumeEffect(Unit) {
        canNotify = Notifications.canPost(context)
        onPauseOrDispose { }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        canNotify = Notifications.canPost(context)
    }
    val requestPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = { AppTopBar("Background Tasks", onBack = onBack) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Text(
                "These tasks are managed by WorkManager: they keep running on schedule after the app is closed or the phone restarts, and only run when their conditions (such as network) are met.",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextSecondary,
            )

            // Task 1: periodic weather + exchange-rate sync
            TaskCard(
                icon = Icons.Outlined.CloudSync,
                title = "Weather & Exchange Rate Sync",
                tag = "Every 6 hours · Network required",
                description = "Downloads the weather and CNY→KZT exchange rate for your city in the background and saves them on the device. When you are offline, the Home screen shows this cached data.",
            ) {
                InfoRow("Periodic task", state.periodicSync.label)
                state.periodicSync.nextRunAt?.let { InfoRow("Next run", Formatters.dateTime(it)) }
                val last = state.lastSync
                InfoRow(
                    "Last sync",
                    last?.let { "${Formatters.dateTime(it.syncedAt)} (${it.source.label})" } ?: "Not synced yet",
                )
                if (last != null) {
                    val rate = last.info.cnyToKzt?.let { String.format(Locale.US, "%.2f", it) } ?: "—"
                    InfoRow(
                        "Cached data",
                        "${last.info.city.zh} ${last.info.temperature.roundToInt()}°C ${last.info.weatherText} · 1 CNY ≈ $rate KZT",
                    )
                }
                ManualRunRow(
                    buttonText = "Sync now",
                    status = state.manualSync?.let { it.message ?: it.label },
                    running = state.manualSync?.running == true,
                    onClick = viewModel::syncNow,
                )
            }

            // Task 2: daily booking reminders
            TaskCard(
                icon = Icons.Outlined.NotificationsActive,
                title = "Booking Reminders",
                tag = "Daily at 9:00",
                description = "Reads your saved bookings and sends a notification for every active booking scheduled for today or tomorrow.",
                trailing = {
                    Switch(
                        checked = state.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !canNotify) requestPermission()
                            viewModel.setRemindersEnabled(enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandColors.Red,
                        ),
                    )
                },
            ) {
                InfoRow("Periodic task", if (state.remindersEnabled) state.periodicReminder.label else "Turned off")
                if (state.remindersEnabled) {
                    state.periodicReminder.nextRunAt?.let { InfoRow("Next run", Formatters.dateTime(it)) }
                }
                InfoRow(
                    "Last check",
                    state.lastReminderCheck?.let {
                        "${Formatters.dateTime(it.checkedAt)} · ${it.upcomingCount} found"
                    } ?: "Not checked yet",
                )
                if (!canNotify) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Notifications are off, reminders can't be shown",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.Red,
                            modifier = Modifier.weight(1f),
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            TextButton(onClick = requestPermission) { Text("Enable", color = BrandColors.Red) }
                        }
                    }
                }
                ManualRunRow(
                    buttonText = "Check now",
                    status = state.manualReminder?.let { it.message ?: it.label },
                    running = state.manualReminder?.running == true,
                    onClick = viewModel::checkRemindersNow,
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    icon: ImageVector,
    title: String,
    tag: String,
    description: String,
    trailing: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = BrandColors.Red, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(Spacing.sm))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                    Spacer(Modifier.height(2.dp))
                    SmallTag(tag)
                }
                trailing()
            }
            Text(description, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            HorizontalDividerLine()
            content()
        }
    }
}

@Composable
private fun ManualRunRow(buttonText: String, status: String?, running: Boolean, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Spacing.xs)) {
        PrimaryButton(buttonText, onClick = onClick, enabled = !running)
        Spacer(Modifier.width(Spacing.md))
        if (running) {
            CircularProgressIndicator(color = BrandColors.Red, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(Spacing.sm))
        }
        Text(
            status ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}
