package com.maksimowiczm.findmyip.features.monitoring.infrastructure

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.maksimowiczm.findmyip.capabilities.monitoring.RefreshProvidersUseCase
import kotlinx.coroutines.coroutineScope

class MonitoringWorker(
    context: Context,
    parameters: WorkerParameters,
    private val refreshUseCase: RefreshProvidersUseCase,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = coroutineScope {
        refreshUseCase.refresh()
        Result.success()
    }
}
