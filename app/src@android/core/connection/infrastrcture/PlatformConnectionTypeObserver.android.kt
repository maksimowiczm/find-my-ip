package com.maksimowiczm.findmyip.core.connection.infrastrcture

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

internal actual class PlatformConnectionTypeObserver(context: Context) : ConnectionTypeObserver {
    private val connectivityManager =
        context.applicationContext.getSystemService(ConnectivityManager::class.java)

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    actual override fun observe(): Flow<ConnectionType> = callbackFlow {
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    val connectionType =
                        when {
                            networkCapabilities.hasTransport(
                                NetworkCapabilities.TRANSPORT_ETHERNET,
                            ) -> ConnectionType.Ethernet
                            networkCapabilities.hasTransport(
                                NetworkCapabilities.TRANSPORT_WIFI,
                            ) -> ConnectionType.Wifi
                            networkCapabilities.hasTransport(
                                NetworkCapabilities.TRANSPORT_CELLULAR,
                            ) -> ConnectionType.Cellular
                            else -> null
                        }
                    if (connectionType != null) trySend(connectionType)
                }
            }
        connectivityManager.registerDefaultNetworkCallback(callback)
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }
        .distinctUntilChanged()
}
