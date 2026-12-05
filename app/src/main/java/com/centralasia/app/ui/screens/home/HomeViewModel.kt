package com.centralasia.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.model.TravelInfo
import com.centralasia.app.data.prefs.BackgroundSyncStore
import com.centralasia.app.data.prefs.SyncSource
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.data.repository.ServiceRepository
import com.centralasia.app.data.repository.TravelInfoRepository
import com.centralasia.app.ui.common.UiState
import com.centralasia.app.ui.common.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val city: City = City.ALMATY,
    val translators: List<ServiceItem> = emptyList(),
    val vehicles: List<ServiceItem> = emptyList(),
    val properties: List<ServiceItem> = emptyList(),
    val localServices: List<ServiceItem> = emptyList(),
)

class HomeViewModel(
    private val serviceRepository: ServiceRepository,
    private val travelInfoRepository: TravelInfoRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val backgroundSyncStore: BackgroundSyncStore,
) : ViewModel() {

    /** Recommendations re-sort whenever the saved city (DataStore) changes. */
    val uiState: StateFlow<HomeUiState> = preferencesRepository.userPreferences
        .map { prefs ->
            val city = prefs.city
            HomeUiState(
                city = city,
                translators = serviceRepository.recommended(ServiceCategory.TRANSLATION, city),
                vehicles = serviceRepository.recommended(ServiceCategory.FLEET, city),
                properties = serviceRepository.recommended(ServiceCategory.PROPERTY, city),
                localServices = serviceRepository.recommended(ServiceCategory.LOCAL, city, limit = 3),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    // Requirement 8: API data exposed to the UI as StateFlow<UiState<…>>
    private val _travelInfo = MutableStateFlow<UiState<TravelInfo>>(UiState.Loading)
    val travelInfo: StateFlow<UiState<TravelInfo>> = _travelInfo.asStateFlow()

    private var currentCity: City = City.ALMATY
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.city }
                .distinctUntilChanged()
                .collect { city ->
                    currentCity = city
                    loadTravelInfo()
                }
        }
    }

    /** Called on start, on city change and by the Retry button. */
    fun loadTravelInfo() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _travelInfo.value = UiState.Loading
            val city = currentCity
            _travelInfo.value = try {
                val info = travelInfoRepository.getTravelInfo(city)
                if (info == null) {
                    UiState.Empty
                } else {
                    backgroundSyncStore.saveTravelInfo(info, SyncSource.APP)
                    UiState.Success(info)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Requirement 10: offline → show the snapshot saved by TravelInfoSyncWorker.
                val cached = backgroundSyncStore.cachedTravelInfo(city)
                if (cached != null) {
                    UiState.Success(cached.info.copy(cachedAt = cached.syncedAt))
                } else {
                    UiState.Error(e.toUserMessage())
                }
            }
        }
    }

    fun selectCity(city: City) {
        if (!city.available) return
        viewModelScope.launch { preferencesRepository.setCity(city) }
    }
}
