package com.maksimowiczm.findmyip.features.provider

import androidx.compose.runtime.Immutable
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId

@Immutable
internal data class ProviderUiState(
    val providers: List<ProviderItemUiState>,
)

@Immutable
internal data class ProviderItemUiState(
    val id: ProviderId,
    val title: String,
    val url: String,
    val isSelected: Boolean,
)
