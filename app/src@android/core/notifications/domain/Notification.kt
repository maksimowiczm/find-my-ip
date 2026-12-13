package com.maksimowiczm.findmyip.core.notifications.domain

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.history.domain.AddressHistoryId

sealed interface Notification {
    data class AddressChanged(
        val addressHistoryId: AddressHistoryId,
        val providerName: String,
        val newAddress: IpAddress,
    ) : Notification
}
