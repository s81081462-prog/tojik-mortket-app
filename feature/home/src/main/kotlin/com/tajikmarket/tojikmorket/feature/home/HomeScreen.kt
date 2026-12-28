package com.tajikmarket.tojikmorket.feature.home

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajikmarket.tojikmorket.core.designsystem.component.EmptyStateView
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTopAppBar
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.ui.DeliverConfirmationDialog
import com.tajikmarket.tojikmorket.core.ui.ExpandableParcelCard
import com.tajikmarket.tojikmorket.core.ui.FullscreenPhotoDialog
import com.tajikmarket.tojikmorket.core.ui.OfflineBanner

private const val LOAD_MORE_THRESHOLD = 3

@Composable
fun HomeRoute(
    onNavigateToAddItem: () -> Unit,
    addedTrackingCode: String? = null,
    onAddedTrackingCodeConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(addedTrackingCode) {
        if (!addedTrackingCode.isNullOrBlank()) {
            viewModel.onItemAdded(addedTrackingCode)
            onAddedTrackingCodeConsumed()
        }
    }

    val snackbarMessage = resolveSnackbarMessage(uiState.snackbarEvent)
    LaunchedEffect(uiState.snackbarEvent) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.onSnackbarConsumed()
        }
    }

    HomeScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onTabSelected = viewModel::onTabSelected,
        onToggleExpand = viewModel::onToggleExpand,
        onRefresh = viewModel::onRefresh,
        onLoadMore = viewModel::onLoadMore,
        onToggleTheme = viewModel::onToggleTheme,
        onLanguageSelected = viewModel::onLanguageSelected,
        onOpenProfileSheet = viewModel::onOpenProfileSheet,
        onDismissProfileSheet = viewModel::onDismissProfileSheet,
        onNavigateToAddItem = onNavigateToAddItem,
        onPhotoClick = viewModel::onOpenPhoto,
        onDismissPhoto = viewModel::onDismissPhoto,
        onCallPhone = { phone ->
            val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
            context.startActivity(dialIntent)
        },
        onDeliverClick = viewModel::onOpenDeliverDialog,
        onPickupCodeChanged = viewModel::onPickupCodeChanged,
        onConfirmDeliver = viewModel::onConfirmDeliver,
        onResendOtp = viewModel::onResendOtp,
        onDismissDeliverDialog = viewModel::onDismissDeliverDialog,
        onLogout = viewModel::onLogout,
        modifier = modifier,
    )
}

@Composable
private fun resolveSnackbarMessage(event: HomeSnackbarEvent?): String? =
    when (event) {
        is HomeSnackbarEvent.Delivered -> stringResource(R.string.home_snackbar_delivered, event.trackingCode)
        is HomeSnackbarEvent.ItemAdded -> stringResource(R.string.home_snackbar_item_added, event.trackingCode)
        HomeSnackbarEvent.OtpResent -> stringResource(R.string.home_snackbar_otp_resent)
        is HomeSnackbarEvent.Message -> event.text
        null -> null
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onTabSelected: (HomeTab) -> Unit,
    onToggleExpand: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOpenProfileSheet: () -> Unit,
    onDismissProfileSheet: () -> Unit,
    onNavigateToAddItem: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onDismissPhoto: () -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: (Parcel) -> Unit,
    onPickupCodeChanged: (String) -> Unit,
    onConfirmDeliver: () -> Unit,
    onResendOtp: () -> Unit,
    onDismissDeliverDialog: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark =
        when (uiState.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            HomeTopBar(
                isDark = isDark,
                onOpenProfileSheet = onOpenProfileSheet,
                onToggleTheme = { onToggleTheme(isDark) },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddItem) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.home_add_item),
                )
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (!uiState.isOnline) {
                OfflineBanner()
            }
            HomeTabRow(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected)
            HomeParcelList(
                uiState = uiState,
                onRefresh = onRefresh,
                onLoadMore = onLoadMore,
                onToggleExpand = onToggleExpand,
                onPhotoClick = onPhotoClick,
                onCallPhone = onCallPhone,
                onDeliverClick = onDeliverClick,
            )
        }
    }

    HomeOverlays(
        uiState = uiState,
        onDismissProfileSheet = onDismissProfileSheet,
        onLanguageSelected = onLanguageSelected,
        onLogout = onLogout,
        onPickupCodeChanged = onPickupCodeChanged,
        onConfirmDeliver = onConfirmDeliver,
        onResendOtp = onResendOtp,
        onDismissDeliverDialog = onDismissDeliverDialog,
        onDismissPhoto = onDismissPhoto,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    isDark: Boolean,
    onOpenProfileSheet: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    TojikTopAppBar(
        title = stringResource(R.string.home_title),
        navigationIcon = {
            IconButton(onClick = onOpenProfileSheet) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = stringResource(R.string.home_profile_desc),
                )
            }
        },
        actions = {
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription =
                        if (isDark) {
                            stringResource(R.string.home_theme_to_light_desc)
                        } else {
                            stringResource(R.string.home_theme_to_dark_desc)
                        },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabRow(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
) {
    PrimaryTabRow(selectedTabIndex = selectedTab.ordinal) {
        Tab(
            selected = selectedTab == HomeTab.ACTIVE,
            onClick = { onTabSelected(HomeTab.ACTIVE) },
            text = { Text(text = stringResource(R.string.home_tab_active)) },
        )
        Tab(
            selected = selectedTab == HomeTab.HANDED_OVER,
            onClick = { onTabSelected(HomeTab.HANDED_OVER) },
            text = { Text(text = stringResource(R.string.home_tab_handed_over)) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeParcelList(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: (Parcel) -> Unit,
) {
    val items = if (uiState.selectedTab == HomeTab.ACTIVE) uiState.activeParcels else uiState.handedOverParcels
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (items.isEmpty() && !uiState.isRefreshing) {
            HomeEmptyState(tab = uiState.selectedTab)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(items = items, key = { _, parcel -> parcel.id }) { index, parcel ->
                    if (index >= items.size - LOAD_MORE_THRESHOLD) {
                        LaunchedEffect(items.size, uiState.selectedTab) {
                            onLoadMore()
                        }
                    }
                    ExpandableParcelCard(
                        parcel = parcel,
                        expanded = uiState.expandedParcelId == parcel.id,
                        onToggleExpand = { onToggleExpand(parcel.id) },
                        onPhotoClick = onPhotoClick,
                        onCallPhone = onCallPhone,
                        onDeliverClick = { onDeliverClick(parcel) },
                    )
                }
                if (uiState.isLoadingMore) {
                    item(key = "loading_more") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeEmptyState(tab: HomeTab) {
    val icon = if (tab == HomeTab.ACTIVE) Icons.Rounded.Inventory2 else Icons.Rounded.TaskAlt
    val title =
        if (tab == HomeTab.ACTIVE) {
            stringResource(R.string.home_empty_active_title)
        } else {
            stringResource(R.string.home_empty_handed_over_title)
        }
    val desc =
        if (tab == HomeTab.ACTIVE) {
            stringResource(R.string.home_empty_active_desc)
        } else {
            stringResource(R.string.home_empty_handed_over_desc)
        }
    EmptyStateView(icon = icon, title = title, description = desc)
}

@Composable
private fun HomeOverlays(
    uiState: HomeUiState,
    onDismissProfileSheet: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onLogout: () -> Unit,
    onPickupCodeChanged: (String) -> Unit,
    onConfirmDeliver: () -> Unit,
    onResendOtp: () -> Unit,
    onDismissDeliverDialog: () -> Unit,
    onDismissPhoto: () -> Unit,
) {
    if (uiState.showProfileSheet) {
        KeeperProfileBottomSheet(
            profile = uiState.keeperProfile,
            dailyStorageFee = uiState.dailyStorageFee,
            currency = uiState.currency,
            currentLanguage = uiState.appLanguage,
            onLanguageSelected = onLanguageSelected,
            onLogout = onLogout,
            onDismiss = onDismissProfileSheet,
        )
    }

    uiState.deliverDialog?.let { dialog ->
        DeliverConfirmationDialog(
            parcel = dialog.parcel,
            pickupCode = dialog.pickupCode,
            isSubmitting = dialog.isSubmitting,
            errorMessage = dialog.errorMessage,
            isLocked = dialog.isLocked,
            isResendingOtp = dialog.isResendingOtp,
            resendCooldownSeconds = dialog.resendCooldownSeconds,
            onPickupCodeChanged = onPickupCodeChanged,
            onConfirm = onConfirmDeliver,
            onResendCode = onResendOtp,
            onDismiss = onDismissDeliverDialog,
        )
    }

    uiState.fullscreenPhotoUrl?.let { photoUrl ->
        FullscreenPhotoDialog(
            imageUrl = photoUrl,
            onDismiss = onDismissPhoto,
        )
    }
}

@Preview(name = "Home Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Home Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TojikMorketTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    activeParcels =
                        listOf(
                            Parcel(
                                id = "1",
                                trackingCode = "PK-74291038",
                                sellerName = "Farrukh Rahimov",
                                sellerPhone = "+992901234567",
                                receiverName = "Madina Saidova",
                                receiverPhone = "+992935551122",
                                imageUrl = "",
                                status = ParcelStatus.HELD,
                                notes = "Fragile box",
                                failedPickupAttempts = 0,
                                storageDays = 3,
                                dailyStorageFee = 10.0,
                                totalStorageCost = 30.0,
                                currency = "TJS",
                                createdAt = "2026-12-25T09:30:00Z",
                                updatedAt = "2026-12-28T09:30:00Z",
                                deliveredAt = null,
                            ),
                        ),
                    expandedParcelId = "1",
                ),
            snackbarHostState = remember { SnackbarHostState() },
            onTabSelected = {},
            onToggleExpand = {},
            onRefresh = {},
            onLoadMore = {},
            onToggleTheme = {},
            onLanguageSelected = {},
            onOpenProfileSheet = {},
            onDismissProfileSheet = {},
            onNavigateToAddItem = {},
            onPhotoClick = {},
            onDismissPhoto = {},
            onCallPhone = {},
            onDeliverClick = {},
            onPickupCodeChanged = {},
            onConfirmDeliver = {},
            onResendOtp = {},
            onDismissDeliverDialog = {},
            onLogout = {},
        )
    }
}
