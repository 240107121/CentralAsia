package com.centralasia.app.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.repository.ServiceRepository
import com.centralasia.app.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val serviceRepository: ServiceRepository,
) : ViewModel() {

    /** The item ID passed as a navigation argument from Home / Listing / Favorites. */
    private val itemId: String = checkNotNull(savedStateHandle[Routes.Args.ITEM_ID])

    val item: ServiceItem? = serviceRepository.getItem(itemId)

    val isFavorite: StateFlow<Boolean> =
        (if (item != null) serviceRepository.isFavorite(itemId) else flowOf(false))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun toggleFavorite() {
        val current = item ?: return
        viewModelScope.launch { serviceRepository.toggleFavorite(current) }
    }
}
