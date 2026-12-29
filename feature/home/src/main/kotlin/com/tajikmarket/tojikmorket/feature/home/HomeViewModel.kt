package com.tajikmarket.tojikmorket.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajikmarket.tojikmorket.core.data.repository.AuthRepository
import com.tajikmarket.tojikmorket.core.data.repository.LanguageRepository
import com.tajikmarket.tojikmorket.core.data.repository.ParcelRepository
import com.tajikmarket.tojikmorket.core.data.repository.ThemeRepository
import com.tajikmarket.tojikmorket.core.data.util.NetworkMonitor
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.model.isPickupLocked
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L
private const val PICKUP_CODE_LENGTH = 4
private const val RESEND_COOLDOWN_SECONDS = 120
private const val ONE_SECOND_MS = 1_000L

private data class HomeLocalState(
    val selectedTab: HomeTab = HomeTab.ACTIVE,
    val expandedParcelId: String? = null,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMoreActive: Boolean = false,
    val canLoadMoreHandedOver: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val deliverDialog: DeliverDialogState? = null,
    val fullscreenPhotoUrl: String? = null,
    val snackbarEvent: HomeSnackbarEvent? = null,
)

@Suppress("TooManyFunctions")
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val parcelRepository: ParcelRepository,
        private val authRepository: AuthRepository,
        private val themeRepository: ThemeRepository,
        private val languageRepository: LanguageRepository,
        networkMonitor: NetworkMonitor,
    ) : ViewModel() {
        private val localState = MutableStateFlow(HomeLocalState())
        private val cooldownByParcelId = MutableStateFlow<Map<String, Int>>(emptyMap())
        private val cooldownJobs = mutableMapOf<String, Job>()
        private var activePage = 1
        private var handedOverPage = 1

        val uiState: StateFlow<HomeUiState> =
            combine(
                combine(
                    parcelRepository.observeParcels(ParcelStatus.HELD),
                    parcelRepository.observeParcels(ParcelStatus.DELIVERED),
                    authRepository.userSessionFlow,
                ) { active, handedOver, session ->
                    Triple(active, handedOver, session)
                },
                combine(
                    themeRepository.themeModeFlow,
                    languageRepository.appLanguageFlow,
                    networkMonitor.isOnline,
                    localState,
                    cooldownByParcelId,
                ) { themeMode, appLanguage, isOnline, local, cooldowns ->
                    UiAuxState(themeMode, appLanguage, isOnline, local, cooldowns)
                },
            ) { (active, handedOver, session), aux ->
                buildUiState(active, handedOver, session, aux)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = HomeUiState(),
            )

        init {
            onRefresh()
        }

        fun onTabSelected(tab: HomeTab) {
            localState.update { it.copy(selectedTab = tab, expandedParcelId = null) }
        }

        fun onToggleExpand(parcelId: String) {
            localState.update { current ->
                current.copy(
                    expandedParcelId = if (current.expandedParcelId == parcelId) null else parcelId,
                )
            }
        }

        fun onCollapseExpandedParcel() {
            localState.update { it.copy(expandedParcelId = null) }
        }

        fun onRefresh() {
            if (localState.value.isRefreshing) {
                return
            }
            viewModelScope.launch {
                localState.update { it.copy(isRefreshing = true) }
                activePage = 1
                handedOverPage = 1
                val activeResult = parcelRepository.syncParcels(ParcelStatus.HELD, page = 1)
                val deliveredResult = parcelRepository.syncParcels(ParcelStatus.DELIVERED, page = 1)
                parcelRepository.getParcelStats()
                val firstError =
                    (activeResult as? AppResult.Error)?.error
                        ?: (deliveredResult as? AppResult.Error)?.error
                localState.update { current ->
                    current.copy(
                        isRefreshing = false,
                        canLoadMoreActive = (activeResult as? AppResult.Success)?.data?.hasNextPage ?: false,
                        canLoadMoreHandedOver = (deliveredResult as? AppResult.Success)?.data?.hasNextPage ?: false,
                        snackbarEvent =
                            firstError?.let { HomeSnackbarEvent.Message(it.message) } ?: current.snackbarEvent,
                    )
                }
            }
        }

        fun onLoadMore() {
            val state = localState.value
            val isActive = state.selectedTab == HomeTab.ACTIVE
            val canLoad = if (isActive) state.canLoadMoreActive else state.canLoadMoreHandedOver
            if (state.isLoadingMore || state.isRefreshing || !canLoad) {
                return
            }
            viewModelScope.launch {
                localState.update { it.copy(isLoadingMore = true) }
                val nextPage = if (isActive) activePage + 1 else handedOverPage + 1
                val status = if (isActive) ParcelStatus.HELD else ParcelStatus.DELIVERED
                when (val result = parcelRepository.syncParcels(status, page = nextPage)) {
                    is AppResult.Success -> {
                        if (isActive) activePage = nextPage else handedOverPage = nextPage
                        localState.update {
                            it.copy(
                                isLoadingMore = false,
                                canLoadMoreActive = if (isActive) result.data.hasNextPage else it.canLoadMoreActive,
                                canLoadMoreHandedOver =
                                    if (!isActive) result.data.hasNextPage else it.canLoadMoreHandedOver,
                            )
                        }
                    }

                    is AppResult.Error -> {
                        localState.update {
                            it.copy(
                                isLoadingMore = false,
                                snackbarEvent = HomeSnackbarEvent.Message(result.error.message),
                            )
                        }
                    }
                }
            }
        }

        fun onThemeModeSelected(themeMode: ThemeMode) {
            viewModelScope.launch {
                themeRepository.setThemeMode(themeMode)
            }
        }

        fun onOpenSettingsSheet() {
            localState.update { it.copy(showSettingsSheet = true) }
        }

        fun onDismissSettingsSheet() {
            localState.update { it.copy(showSettingsSheet = false) }
        }

        fun onOpenDeliverDialog(parcel: Parcel) {
            val cooldown = cooldownByParcelId.value[parcel.id] ?: 0
            localState.update {
                it.copy(
                    deliverDialog =
                        DeliverDialogState(
                            parcel = parcel,
                            resendCooldownSeconds = cooldown,
                        ),
                )
            }
        }

        fun onPickupCodeChanged(code: String) {
            val filtered = code.filter { it.isDigit() }.take(PICKUP_CODE_LENGTH)
            localState.update { state ->
                state.copy(
                    deliverDialog = state.deliverDialog?.copy(pickupCode = filtered, errorMessage = null),
                )
            }
        }

        fun onConfirmDeliver() {
            val dialog = localState.value.deliverDialog ?: return
            if (dialog.isSubmitting || dialog.isLocked || dialog.pickupCode.length != PICKUP_CODE_LENGTH) {
                return
            }
            viewModelScope.launch {
                localState.update { state ->
                    state.copy(deliverDialog = dialog.copy(isSubmitting = true, errorMessage = null))
                }
                when (val result = parcelRepository.deliverParcel(dialog.parcel.id, dialog.pickupCode)) {
                    is AppResult.Success -> {
                        parcelRepository.getParcelStats()
                        localState.update { state ->
                            state.copy(
                                deliverDialog = null,
                                expandedParcelId = null,
                                snackbarEvent = HomeSnackbarEvent.Delivered(result.data.trackingCode),
                            )
                        }
                    }

                    is AppResult.Error -> {
                        localState.update { state ->
                            state.copy(
                                deliverDialog =
                                    state.deliverDialog?.copy(
                                        isSubmitting = false,
                                        isLocked = result.error.isPickupLocked,
                                        errorMessage = result.error.message,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        fun onResendOtp() {
            val dialog = localState.value.deliverDialog ?: return
            val activeCooldown = cooldownByParcelId.value[dialog.parcel.id] ?: 0
            if (dialog.isResendingOtp || activeCooldown > 0) {
                return
            }
            viewModelScope.launch {
                localState.update { state ->
                    state.copy(deliverDialog = dialog.copy(isResendingOtp = true, errorMessage = null))
                }
                when (val result = parcelRepository.resendOtp(dialog.parcel.id)) {
                    is AppResult.Success -> {
                        startResendCooldown(dialog.parcel.id)
                        localState.update { state ->
                            state.copy(
                                deliverDialog = state.deliverDialog?.copy(isResendingOtp = false),
                                snackbarEvent = HomeSnackbarEvent.OtpResent,
                            )
                        }
                    }

                    is AppResult.Error -> {
                        localState.update { state ->
                            state.copy(
                                deliverDialog =
                                    state.deliverDialog?.copy(
                                        isResendingOtp = false,
                                        errorMessage = result.error.message,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        fun onDismissDeliverDialog() {
            localState.update { it.copy(deliverDialog = null) }
        }

        fun onOpenPhoto(imageUrl: String) {
            if (imageUrl.isNotBlank()) {
                localState.update { it.copy(fullscreenPhotoUrl = imageUrl) }
            }
        }

        fun onDismissPhoto() {
            localState.update { it.copy(fullscreenPhotoUrl = null) }
        }

        fun onItemAdded(trackingCode: String) {
            localState.update {
                it.copy(
                    selectedTab = HomeTab.ACTIVE,
                    snackbarEvent = HomeSnackbarEvent.ItemAdded(trackingCode),
                )
            }
        }

        fun onSnackbarConsumed() {
            localState.update { it.copy(snackbarEvent = null) }
        }

        fun onLanguageSelected(language: AppLanguage) {
            viewModelScope.launch {
                languageRepository.setAppLanguage(language)
            }
        }

        fun onLogout() {
            viewModelScope.launch {
                localState.update { it.copy(showSettingsSheet = false, deliverDialog = null) }
                authRepository.logout()
            }
        }

        private fun startResendCooldown(parcelId: String) {
            cooldownJobs[parcelId]?.cancel()
            cooldownByParcelId.update { it + (parcelId to RESEND_COOLDOWN_SECONDS) }
            cooldownJobs[parcelId] =
                viewModelScope.launch {
                    var remaining = RESEND_COOLDOWN_SECONDS
                    while (remaining > 0) {
                        delay(ONE_SECOND_MS)
                        remaining--
                        cooldownByParcelId.update { map ->
                            if (remaining == 0) map - parcelId else map + (parcelId to remaining)
                        }
                    }
                }
        }

        private fun buildUiState(
            active: List<Parcel>,
            handedOver: List<Parcel>,
            session: UserSession,
            aux: UiAuxState,
        ): HomeUiState {
            val local = aux.local
            val dialogWithCooldown =
                local.deliverDialog?.let { dialog ->
                    dialog.copy(resendCooldownSeconds = aux.cooldowns[dialog.parcel.id] ?: 0)
                }
            return HomeUiState(
                selectedTab = local.selectedTab,
                activeParcels = active,
                handedOverParcels = handedOver,
                expandedParcelId = local.expandedParcelId,
                keeperProfile = session.keeperProfile,
                dailyStorageFee = session.cachedDailyStorageFee,
                currency = session.cachedCurrency,
                themeMode = aux.themeMode,
                appLanguage = aux.appLanguage,
                isOnline = aux.isOnline,
                isRefreshing = local.isRefreshing,
                isLoadingMore = local.isLoadingMore,
                canLoadMoreActive = local.canLoadMoreActive,
                canLoadMoreHandedOver = local.canLoadMoreHandedOver,
                showSettingsSheet = local.showSettingsSheet,
                deliverDialog = dialogWithCooldown,
                fullscreenPhotoUrl = local.fullscreenPhotoUrl,
                snackbarEvent = local.snackbarEvent,
            )
        }

        private data class UiAuxState(
            val themeMode: ThemeMode,
            val appLanguage: AppLanguage,
            val isOnline: Boolean,
            val local: HomeLocalState,
            val cooldowns: Map<String, Int>,
        )
    }
