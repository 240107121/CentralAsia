package com.centralasia.app.ui.screens.records

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.local.BookingEntity
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.repository.BookingRepository
import com.centralasia.app.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordsUiState(
    val loading: Boolean = true,
    val records: List<BookingEntity> = emptyList(),
)

/** "My Bookings" / "My Inquiries": Read, Update (cancel) and Delete on Room records. */
class RecordsViewModel(
    savedStateHandle: SavedStateHandle,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    val kind: BookingKind = BookingKind.entries.firstOrNull {
        it.name == savedStateHandle.get<String>(Routes.Args.KIND)
    } ?: BookingKind.BOOKING

    val uiState: StateFlow<RecordsUiState> = bookingRepository.observeBookings(kind)
        .map { RecordsUiState(loading = false, records = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState())

    fun cancel(id: Long) {
        viewModelScope.launch { bookingRepository.cancel(id) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { bookingRepository.delete(id) }
    }
}
