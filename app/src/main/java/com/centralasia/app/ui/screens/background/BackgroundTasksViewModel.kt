package com.centralasia.app.ui.screens.background

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.centralasia.app.data.prefs.BackgroundSyncStore
import com.centralasia.app.data.prefs.ReminderCheck
import com.centralasia.app.data.prefs.TravelInfoSnapshot
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.work.BackgroundWorkScheduler
import com.centralasia.app.work.BackgroundWorkScheduler.Companion.REMINDER_NOW
import com.centralasia.app.work.BackgroundWorkScheduler.Companion.REMINDER_PERIODIC
import com.centralasia.app.work.BackgroundWorkScheduler.Companion.SYNC_NOW
import com.centralasia.app.work.BackgroundWorkScheduler.Companion.SYNC_PERIODIC
import com.centralasia.app.work.BookingReminderWorker
import com.centralasia.app.work.TravelInfoSyncWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** UI-friendly view of one WorkManager task. */
data class TaskStatus(
    val label: String,
    val running: Boolean = false,
    val message: String? = null,
    val nextRunAt: Long? = null,
)

data class BackgroundTasksUiState(
    val periodicSync: TaskStatus = TaskStatus("Not scheduled"),
    val manualSync: TaskStatus? = null,
    val lastSync: TravelInfoSnapshot? = null,
    val remindersEnabled: Boolean = true,
    val periodicReminder: TaskStatus = TaskStatus("Not scheduled"),
    val manualReminder: TaskStatus? = null,
    val lastReminderCheck: ReminderCheck? = null,
)

/**
 * Requirement 10 – shows the live state of every WorkManager task and lets the user
 * start them by hand. WorkInfo, DataStore and preference Flows are combined into one StateFlow.
 */
class BackgroundTasksViewModel(
    private val scheduler: BackgroundWorkScheduler,
    syncStore: BackgroundSyncStore,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val syncState = combine(
        scheduler.observe(SYNC_PERIODIC),
        scheduler.observe(SYNC_NOW),
        syncStore.travelInfo,
    ) { periodic, manual, snapshot ->
        Triple(periodic.toStatus(TravelInfoSyncWorker.KEY_MESSAGE), manual?.toStatus(TravelInfoSyncWorker.KEY_MESSAGE), snapshot)
    }

    private val reminderState = combine(
        scheduler.observe(REMINDER_PERIODIC),
        scheduler.observe(REMINDER_NOW),
        syncStore.lastReminderCheck,
        preferencesRepository.userPreferences.map { it.remindersEnabled },
    ) { periodic, manual, check, enabled ->
        ReminderState(
            periodic.toStatus(BookingReminderWorker.KEY_MESSAGE),
            manual?.toStatus(BookingReminderWorker.KEY_MESSAGE),
            check,
            enabled,
        )
    }

    val uiState: StateFlow<BackgroundTasksUiState> = combine(syncState, reminderState) { sync, reminder ->
        BackgroundTasksUiState(
            periodicSync = sync.first,
            manualSync = sync.second,
            lastSync = sync.third,
            remindersEnabled = reminder.enabled,
            periodicReminder = reminder.periodic,
            manualReminder = reminder.manual,
            lastReminderCheck = reminder.check,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BackgroundTasksUiState())

    fun syncNow() = scheduler.syncNow()

    fun checkRemindersNow() = scheduler.checkRemindersNow()

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setRemindersEnabled(enabled)
            if (enabled) scheduler.scheduleDailyReminders() else scheduler.cancelDailyReminders()
        }
    }

    private data class ReminderState(
        val periodic: TaskStatus,
        val manual: TaskStatus?,
        val check: ReminderCheck?,
        val enabled: Boolean,
    )
}

private fun WorkInfo?.toStatus(messageKey: String): TaskStatus {
    if (this == null) return TaskStatus("Not scheduled")
    val message = outputData.getString(messageKey)
    return when (state) {
        WorkInfo.State.ENQUEUED -> TaskStatus(
            label = if (runAttemptCount > 0) "Waiting to retry (failed $runAttemptCount times)" else "Queued, waiting for constraints",
            nextRunAt = nextScheduleTimeMillis.takeIf { it != Long.MAX_VALUE },
        )
        WorkInfo.State.RUNNING -> TaskStatus("Running…", running = true)
        WorkInfo.State.SUCCEEDED -> TaskStatus("Completed", message = message)
        WorkInfo.State.FAILED -> TaskStatus("Failed", message = message)
        WorkInfo.State.BLOCKED -> TaskStatus("Waiting for prerequisite")
        WorkInfo.State.CANCELLED -> TaskStatus("Turned off")
    }
}
