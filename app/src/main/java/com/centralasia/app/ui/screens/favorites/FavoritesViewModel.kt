package com.centralasia.app.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val loading: Boolean = true,
    val filter: ServiceCategory? = null,
    val totalCount: Int = 0,
    val items: List<ServiceItem> = emptyList(),
)

class FavoritesViewModel(private val serviceRepository: ServiceRepository) : ViewModel() {

    private val filter = MutableStateFlow<ServiceCategory?>(null)

    /** Room Flow → StateFlow: the list refreshes automatically after any add / remove. */
    val uiState: StateFlow<FavoritesUiState> =
        combine(serviceRepository.favoriteItems, filter) { items, category ->
            FavoritesUiState(
                loading = false,
                filter = category,
                totalCount = items.size,
                items = if (category == null) items else items.filter { it.category == category },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun setFilter(category: ServiceCategory?) { filter.value = category }

    fun remove(item: ServiceItem) {
        viewModelScope.launch { serviceRepository.toggleFavorite(item) }
    }
}
