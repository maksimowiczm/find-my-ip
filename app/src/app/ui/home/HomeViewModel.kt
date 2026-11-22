package com.maksimowiczm.findmyip.app.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class HomeViewModel : ViewModel() {
    val uiState: StateFlow<HomeUiState>
        field =
            MutableStateFlow(
                HomeUiState(
                    current = emptyList(),
                    recent = emptyList(),
                    searchHistory = emptyList(),
                    searchFilter =
                        SearchFilter(
                            connectionTypes = emptySet(),
                            dateRange = null,
                        ),
                ),
            )

    fun updateSearchFilter(searchFilter: SearchFilter) {
        uiState.value = uiState.value.copy(searchFilter = searchFilter)
    }
}
