package com.maksimowiczm.findmyip.features.monitoring.infrastructure

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.maksimowiczm.findmyip.capabilities.monitoring.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.capabilities.monitoring.RefreshProvidersUseCase
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceStatus
import com.maksimowiczm.findmyip.resources.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.android.ext.android.inject

internal class MonitoringForegroundService : Service() {
    private val notificationDefaults: MonitoringNotificationDefaultsProvider by inject()
    private val refreshProviders: RefreshProvidersUseCase by inject()
    private val providerReadModel: ProviderReadModel by inject()
    private val transportsObserver: TransportsObserver by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var monitoringJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            monitoringJob?.cancel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            status.value = BackgroundServiceStatus.Disabled
            return START_NOT_STICKY
        }

        if (monitoringJob?.isActive != true) {
            startForegroundService()
            startMonitoring()
        }

        status.value = BackgroundServiceStatus.Active
        return START_STICKY
    }

    override fun onDestroy() {
        status.value = BackgroundServiceStatus.Disabled
        scope.cancel()
        super.onDestroy()
    }

    private fun startMonitoring() {
        monitoringJob = scope.launch {
            merge(transportsObserver.observe(), providerReadModel.observeAll()).collectLatest {
                refresh()
            }
        }
    }

    private suspend fun refresh() {
        try {
            val results = refreshProviders.refresh()
            val text =
                if (results.isEmpty()) {
                    getString(Res.string.message_no_ip_addresses_found)
                } else {
                    val lines = mutableListOf<String>()
                    for (result in results) {
                        val address =
                            when (result) {
                                is GetProviderIpAddressUseCase.Result.Success ->
                                    result.ipAddress.toString()
                                is GetProviderIpAddressUseCase.Result.Error ->
                                    getString(Res.string.error_failed_to_fetch)
                            }
                        lines.add(
                            getString(
                                Res.string.notification_message_address_changed,
                                result.providerName,
                                address,
                            ),
                        )
                    }
                    lines.joinToString("\n")
                }
            updateNotification(text)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            updateNotification(getString(Res.string.error_failed_to_fetch))
        }
    }

    private fun startForegroundService() {
        startForeground(
            NOTIFICATION_ID,
            createNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
    }

    private fun updateNotification(text: String) {
        val notification =
            notificationBuilder()
                .setContentText(text.replace('\n', ' '))
                .setStyle(Notification.BigTextStyle().bigText(text))
                .setOnlyAlertOnce(true)
                .build()
        checkNotNull(getSystemService<NotificationManager>()).notify(NOTIFICATION_ID, notification)
    }

    private fun createNotification(): Notification =
        notificationBuilder()
            .setContentTitle("Find My IP")
            .setContentText("Background monitoring is active")
            .build()

    private fun notificationBuilder(): Notification.Builder {
        val channelId = notificationDefaults.channelId()

        checkNotNull(getSystemService<NotificationManager>())
            .createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "Background Monitoring",
                    NotificationManager.IMPORTANCE_LOW,
                ),
            )

        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)?.let {
                PendingIntent.getActivity(
                    this,
                    0,
                    it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            }

        return Notification.Builder(this, channelId)
            .setSmallIcon(notificationDefaults.icon())
            .setOngoing(true)
            .setContentIntent(launchIntent)
    }

    companion object {
        const val ACTION_START = "com.maksimowiczm.findmyip.action.START_MONITORING"
        const val ACTION_STOP = "com.maksimowiczm.findmyip.action.STOP_MONITORING"
        const val NOTIFICATION_ID = 1001

        val status: StateFlow<BackgroundServiceStatus>
            field = MutableStateFlow<BackgroundServiceStatus>(BackgroundServiceStatus.Disabled)

        fun start(context: Context) {
            val intent =
                Intent(context, MonitoringForegroundService::class.java).apply {
                    action = ACTION_START
                }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent =
                Intent(context, MonitoringForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
            context.startService(intent)
        }
    }
}
