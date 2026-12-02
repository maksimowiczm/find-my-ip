package com.maksimowiczm.findmyip.features.provider.list

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId

@Immutable
internal data class ProviderItemUiState(
    val id: ProviderId,
    val title: String,
    val url: String,
    val isActive: Boolean,
)
