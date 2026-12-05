package com.centralasia.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.centralasia.app.AppContainer
import com.centralasia.app.CentralAsiaApp
import com.centralasia.app.ui.screens.background.BackgroundTasksViewModel
import com.centralasia.app.ui.screens.booking.BookingViewModel
import com.centralasia.app.ui.screens.countries.CountriesViewModel
import com.centralasia.app.ui.screens.detail.DetailViewModel
import com.centralasia.app.ui.screens.favorites.FavoritesViewModel
import com.centralasia.app.ui.screens.home.HomeViewModel
import com.centralasia.app.ui.screens.listing.ListingViewModel
import com.centralasia.app.ui.screens.login.LoginViewModel
import com.centralasia.app.ui.screens.profile.ProfileViewModel
import com.centralasia.app.ui.screens.records.RecordsViewModel
import com.centralasia.app.ui.screens.search.SearchViewModel

/**
 * One factory for every ViewModel. Repositories come from [AppContainer];
 * navigation arguments arrive through SavedStateHandle.
 */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val c = container()
            HomeViewModel(c.serviceRepository, c.travelInfoRepository, c.userPreferencesRepository, c.backgroundSyncStore)
        }
        initializer {
            val c = container()
            ListingViewModel(createSavedStateHandle(), c.serviceRepository, c.userPreferencesRepository)
        }
        initializer { DetailViewModel(createSavedStateHandle(), container().serviceRepository) }
        initializer {
            val c = container()
            BookingViewModel(createSavedStateHandle(), c.serviceRepository, c.bookingRepository, c.userPreferencesRepository)
        }
        initializer { FavoritesViewModel(container().serviceRepository) }
        initializer {
            val c = container()
            ProfileViewModel(c.userPreferencesRepository, c.bookingRepository, c.serviceRepository)
        }
        initializer { LoginViewModel(container().userPreferencesRepository) }
        initializer { RecordsViewModel(createSavedStateHandle(), container().bookingRepository) }
        initializer { SearchViewModel(container().serviceRepository) }
        initializer { CountriesViewModel(container().travelInfoRepository) }
        initializer {
            val c = container()
            BackgroundTasksViewModel(c.workScheduler, c.backgroundSyncStore, c.userPreferencesRepository)
        }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CentralAsiaApp).container
