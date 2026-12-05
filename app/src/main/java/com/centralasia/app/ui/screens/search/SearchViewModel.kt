package com.centralasia.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<ServiceItem> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
)

/** Global search across all four business lines. */
class SearchViewModel(private val serviceRepository: ServiceRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(query, serviceRepository.favoriteIds) { q, favorites ->
        SearchUiState(
            query = q,
            results = if (q.isBlank()) emptyList() else serviceRepository.query(query = q),
            favoriteIds = favorites,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    val suggestions = listOf("Airport transfer", "Business negotiation", "Exhibition", "Apartment", "Astana", "Business trip")

    fun onQueryChange(value: String) { query.value = value }

    fun toggleFavorite(item: ServiceItem) {
        viewModelScope.launch { serviceRepository.toggleFavorite(item) }
    }
}
