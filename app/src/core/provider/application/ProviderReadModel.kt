package com.maksimowiczm.findmyip.core.provider.application

import com.maksimowiczm.findmyip.core.provider.domain.Provider
import kotlinx.coroutines.flow.Flow

interface ProviderReadModel {
    fun observeAll(): Flow<List<Provider>>
}
