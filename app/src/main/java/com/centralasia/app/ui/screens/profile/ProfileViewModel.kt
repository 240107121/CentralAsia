package com.centralasia.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.City
import com.centralasia.app.data.prefs.UserPreferences
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.data.repository.BookingRepository
import com.centralasia.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val preferences: UserPreferences = UserPreferences(),
    val bookingCount: Int = 0,
    val consultCount: Int = 0,
    val favoriteCount: Int = 0,
)

class ProfileViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    bookingRepository: BookingRepository,
    serviceRepository: ServiceRepository,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.userPreferences,
        bookingRepository.observeBookings(BookingKind.BOOKING),
        bookingRepository.observeBookings(BookingKind.CONSULT),
        serviceRepository.favoriteIds,
    ) { prefs, bookings, consults, favorites ->
        ProfileUiState(prefs, bookings.size, consults.size, favorites.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setCity(city: City) {
        viewModelScope.launch { preferencesRepository.setCity(city) }
    }

    fun logout() {
        viewModelScope.launch { preferencesRepository.logout() }
    }
}
