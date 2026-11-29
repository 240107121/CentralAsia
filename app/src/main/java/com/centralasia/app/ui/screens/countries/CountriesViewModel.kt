package com.centralasia.app.ui.screens.countries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.model.Country
import com.centralasia.app.data.repository.TravelInfoRepository
import com.centralasia.app.ui.common.UiState
import com.centralasia.app.ui.common.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Requirement 8 – full API flow:
 * Retrofit (WorldBankApi) → Repository → ViewModel (StateFlow<UiState>) → Compose UI.
 */
class CountriesViewModel(private val repository: TravelInfoRepository) : ViewModel() {

    private val remote = MutableStateFlow<UiState<List<Country>>>(UiState.Loading)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Applies the local search filter; an empty result becomes the Empty state. */
    val uiState: StateFlow<UiState<List<Country>>> = combine(remote, _query) { state, q ->
        if (state is UiState.Success && q.isNotBlank()) {
            val filtered = state.data.filter {
                it.nameZh.contains(q) || it.nameEn.contains(q, true) || it.capital.contains(q, true)
            }
            if (filtered.isEmpty()) UiState.Empty else UiState.Success(filtered)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            remote.value = UiState.Loading
            remote.value = try {
                val countries = repository.getCentralAsiaCountries()
                if (countries.isEmpty()) UiState.Empty else UiState.Success(countries)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun onQueryChange(value: String) { _query.value = value }
}
