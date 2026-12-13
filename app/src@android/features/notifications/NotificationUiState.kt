package com.maksimowiczm.findmyip.features.notifications

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId

@Immutable
internal data class NotificationUiState(
    val isNotifyOnIpChangeEnabled: Boolean,
    val transportStates: List<TransportNotificationUiState>,
    val providerStates: List<ProviderNotificationUiState>,
)

@Immutable
internal data class TransportNotificationUiState(
    val transport: Transport,
    val isEnabled: Boolean,
)

@Immutable
internal data class ProviderNotificationUiState(
    val id: ProviderId,
    val name: String,
    val isEnabled: Boolean,
)
