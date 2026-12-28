package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.data.util.NetworkMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNetworkMonitor(
    initialOnline: Boolean = true,
) : NetworkMonitor {
    private val onlineState = MutableStateFlow(initialOnline)
    override val isOnline: Flow<Boolean> = onlineState

    fun setOnline(isOnline: Boolean) {
        onlineState.value = isOnline
    }
}
