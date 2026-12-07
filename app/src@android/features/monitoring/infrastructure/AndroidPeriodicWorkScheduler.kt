package com.maksimowiczm.findmyip.features.monitoring.infrastructure

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.await
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkSchedule
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkScheduler
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class AndroidPeriodicWorkScheduler(context: Context) : PeriodicWorkScheduler {
    private val workManager = WorkManager.getInstance(context.applicationContext)
    private val mutex = Mutex()

    override val status: Flow<PeriodicWorkSchedule> =
        workManager
            .getWorkInfosForUniqueWorkFlow(WORK_NAME)
            .map { workInfos ->
                val work = workInfos.firstOrNull { !it.state.isFinished }
                if (work == null) {
                    PeriodicWorkSchedule.Disabled
                } else {
                    val periodicity =
                        checkNotNull(work.periodicityInfo) {
                            "Scheduled monitoring work is not periodic"
                        }
                    PeriodicWorkSchedule.RepeatInterval(
                        periodicity.repeatIntervalMillis.milliseconds,
                    )
                }
            }
            .distinctUntilChanged()

    override suspend fun schedule(status: PeriodicWorkSchedule) {
        mutex.withLock {
            when (status) {
                PeriodicWorkSchedule.Disabled -> workManager.cancelUniqueWork(WORK_NAME).await()
                is PeriodicWorkSchedule.RepeatInterval -> {
                    val millis = status.interval.inWholeMilliseconds
                    val request =
                        PeriodicWorkRequest.Builder(
                                MonitoringWorker::class.java,
                                millis,
                                TimeUnit.MILLISECONDS,
                            )
                            .setConstraints(
                                Constraints.Builder()
                                    .setRequiredNetworkType(NetworkType.CONNECTED)
                                    .build(),
                            )
                            .build()
                    workManager
                        .enqueueUniquePeriodicWork(
                            WORK_NAME,
                            ExistingPeriodicWorkPolicy.UPDATE,
                            request,
                        )
                        .await()
                }
            }
        }
    }

    private companion object {
        const val WORK_NAME = "monitoring"
    }
}
