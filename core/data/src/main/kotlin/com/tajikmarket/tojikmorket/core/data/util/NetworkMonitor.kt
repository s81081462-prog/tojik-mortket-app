package com.tajikmarket.tojikmorket.core.data.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.core.content.getSystemService
import com.tajikmarket.tojikmorket.core.common.network.Dispatcher
import com.tajikmarket.tojikmorket.core.common.network.TojikDispatchers
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}

@Singleton
internal class ConnectivityManagerNetworkMonitor
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        @Dispatcher(TojikDispatchers.IO) ioDispatcher: CoroutineDispatcher,
    ) : NetworkMonitor {
        override val isOnline: Flow<Boolean> =
            callbackFlow {
                val connectivityManager = context.getSystemService<ConnectivityManager>()
                if (connectivityManager == null) {
                    channel.trySend(false)
                    channel.close()
                    return@callbackFlow
                }

                val callback =
                    object : ConnectivityManager.NetworkCallback() {
                        private val networks = mutableSetOf<Network>()

                        override fun onAvailable(network: Network) {
                            networks += network
                            channel.trySend(true)
                        }

                        override fun onLost(network: Network) {
                            networks -= network
                            channel.trySend(networks.isNotEmpty())
                        }
                    }

                val request =
                    NetworkRequest
                        .Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build()
                connectivityManager.registerNetworkCallback(request, callback)

                channel.trySend(connectivityManager.isCurrentlyConnected())

                awaitClose {
                    connectivityManager.unregisterNetworkCallback(callback)
                }
            }.flowOn(ioDispatcher)
                .conflate()

        private fun ConnectivityManager.isCurrentlyConnected(): Boolean {
            val activeNetwork = activeNetwork ?: return false
            val capabilities = getNetworkCapabilities(activeNetwork)
            return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }
    }
