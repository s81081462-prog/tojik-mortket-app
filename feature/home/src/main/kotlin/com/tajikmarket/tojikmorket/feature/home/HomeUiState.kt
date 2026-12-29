package com.tajikmarket.tojikmorket.feature.home

import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ThemeMode

enum class HomeTab {
    ACTIVE,
    HANDED_OVER,
}

data class DeliverDialogState(
    val parcel: Parcel,
    val pickupCode: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isLocked: Boolean = false,
    val isResendingOtp: Boolean = false,
    val resendCooldownSeconds: Int = 0,
)

sealed interface HomeSnackbarEvent {
    data class Delivered(
        val trackingCode: String,
    ) : HomeSnackbarEvent

    data class ItemAdded(
        val trackingCode: String,
    ) : HomeSnackbarEvent

    data object OtpResent : HomeSnackbarEvent

    data class Message(
        val text: String,
    ) : HomeSnackbarEvent
}

data class HomeUiState(
    val selectedTab: HomeTab = HomeTab.ACTIVE,
    val activeParcels: List<Parcel> = emptyList(),
    val handedOverParcels: List<Parcel> = emptyList(),
    val expandedParcelId: String? = null,
    val keeperProfile: KeeperProfile? = null,
    val dailyStorageFee: Double? = null,
    val currency: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.TAJIK,
    val isOnline: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMoreActive: Boolean = false,
    val canLoadMoreHandedOver: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val deliverDialog: DeliverDialogState? = null,
    val fullscreenPhotoUrl: String? = null,
    val snackbarEvent: HomeSnackbarEvent? = null,
)
