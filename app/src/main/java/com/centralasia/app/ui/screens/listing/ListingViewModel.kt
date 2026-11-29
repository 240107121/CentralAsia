package com.centralasia.app.ui.screens.listing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.model.SortOrder
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.data.repository.ServiceRepository
import com.centralasia.app.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ListingUiState(
    val category: ServiceCategory,
    val query: String = "",
    val city: City? = null,
    val tag: String? = null,
    val sortOrder: SortOrder = SortOrder.RECOMMENDED,
    val items: List<ServiceItem> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
) {
    val hasFilters: Boolean get() = query.isNotBlank() || city != null || tag != null
}

class ListingViewModel(
    savedStateHandle: SavedStateHandle,
    private val serviceRepository: ServiceRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    /** Navigation argument: which business line to show. */
    val category: ServiceCategory =
        ServiceCategory.fromKey(savedStateHandle[Routes.Args.CATEGORY]) ?: ServiceCategory.TRANSLATION

    private val query = MutableStateFlow(savedStateHandle.get<String>(Routes.Args.QUERY).orEmpty())
    private val city = MutableStateFlow<City?>(null)
    private val tag = MutableStateFlow<String?>(null)

    private data class Filters(val query: String, val city: City?, val tag: String?)

    private val filters = combine(query, city, tag) { q, c, t -> Filters(q, c, t) }

    val uiState: StateFlow<ListingUiState> = combine(
        filters,
        preferencesRepository.userPreferences.map { it.sortOrder },
        serviceRepository.favoriteIds,
    ) { f, sort, favorites ->
        ListingUiState(
            category = category,
            query = f.query,
            city = f.city,
            tag = f.tag,
            sortOrder = sort,
            items = serviceRepository.query(category, f.query, f.city, f.tag, sort),
            favoriteIds = favorites,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListingUiState(category, query = query.value))

    fun onQueryChange(value: String) { query.value = value }
    fun onCityChange(value: City?) { city.value = value }
    fun onTagChange(value: String?) { tag.value = value }

    /** Sort order is a DataStore preference, so it is remembered after restart. */
    fun onSortChange(order: SortOrder) {
        viewModelScope.launch { preferencesRepository.setSortOrder(order) }
    }

    fun clearFilters() {
        query.value = ""
        city.value = null
        tag.value = null
    }

    fun toggleFavorite(item: ServiceItem) {
        viewModelScope.launch { serviceRepository.toggleFavorite(item) }
    }
}
