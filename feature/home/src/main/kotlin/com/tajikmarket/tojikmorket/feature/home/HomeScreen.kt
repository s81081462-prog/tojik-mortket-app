@file:Suppress("TooManyFunctions")

package com.tajikmarket.tojikmorket.feature.home

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.tajikmarket.tojikmorket.core.common.format.RelativeDateBucket
import com.tajikmarket.tojikmorket.core.common.format.RelativeDateGrouper
import com.tajikmarket.tojikmorket.core.designsystem.component.EmptyStateView
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTopAppBar
import com.tajikmarket.tojikmorket.core.designsystem.theme.LocalAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.ui.DeliverConfirmationDialog
import com.tajikmarket.tojikmorket.core.ui.ExpandableParcelCard
import com.tajikmarket.tojikmorket.core.ui.FullscreenPhotoDialog
import com.tajikmarket.tojikmorket.core.ui.OfflineBanner
import kotlinx.coroutines.flow.distinctUntilChanged

private const val LOAD_MORE_THRESHOLD = 3
private const val TAB_SLIDE_DIVISOR = 10
private const val EXPAND_SCROLL_DURATION_MS = 260
private const val MIN_SCROLL_FRACTION = 0.001f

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

    HomeSideEffects(
        addedTrackingCode = addedTrackingCode,
        snackbarEvent = uiState.snackbarEvent,
        snackbarHostState = snackbarHostState,
        onItemAdded = viewModel::onItemAdded,
        onAddedTrackingCodeConsumed = onAddedTrackingCodeConsumed,
        onSnackbarConsumed = viewModel::onSnackbarConsumed,
    )
    ExpandedParcelBackHandler(
        hasExpandedParcel = uiState.expandedParcelId != null,
        onCollapse = viewModel::onCollapseExpandedParcel,
    )

    val appVersion = remember(context) { resolveAppVersion(context) }

    HomeScreen(
        uiState = uiState,
        appVersion = appVersion,
        snackbarHostState = snackbarHostState,
        onTabSelected = viewModel::onTabSelected,
        onToggleExpand = viewModel::onToggleExpand,
        onRefresh = viewModel::onRefresh,
        onLoadMore = viewModel::onLoadMore,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onLanguageSelected = viewModel::onLanguageSelected,
        onOpenSettingsSheet = viewModel::onOpenSettingsSheet,
        onDismissSettingsSheet = viewModel::onDismissSettingsSheet,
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
private fun HomeSideEffects(
    addedTrackingCode: String?,
    snackbarEvent: HomeSnackbarEvent?,
    snackbarHostState: SnackbarHostState,
    onItemAdded: (String) -> Unit,
    onAddedTrackingCodeConsumed: () -> Unit,
    onSnackbarConsumed: () -> Unit,
) {
    LaunchedEffect(addedTrackingCode) {
        if (!addedTrackingCode.isNullOrBlank()) {
            onItemAdded(addedTrackingCode)
            onAddedTrackingCodeConsumed()
        }
    }

    val snackbarMessage = resolveSnackbarMessage(snackbarEvent)
    LaunchedEffect(snackbarEvent) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onSnackbarConsumed()
        }
    }
}

@Composable
private fun ExpandedParcelBackHandler(
    hasExpandedParcel: Boolean,
    onCollapse: () -> Unit,
) {
    val navigationState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationState,
        isBackEnabled = hasExpandedParcel,
        onBackCompleted = onCollapse,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    appVersion: String,
    snackbarHostState: SnackbarHostState,
    onTabSelected: (HomeTab) -> Unit,
    onToggleExpand: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onDismissSettingsSheet: () -> Unit,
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
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            HomeTopBar(onOpenSettings = onOpenSettingsSheet)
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
            AnimatedOfflineBanner(isVisible = !uiState.isOnline)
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
        appVersion = appVersion,
        onDismissSettingsSheet = onDismissSettingsSheet,
        onLanguageSelected = onLanguageSelected,
        onThemeModeSelected = onThemeModeSelected,
        onLogout = onLogout,
        onPickupCodeChanged = onPickupCodeChanged,
        onConfirmDeliver = onConfirmDeliver,
        onResendOtp = onResendOtp,
        onDismissDeliverDialog = onDismissDeliverDialog,
        onDismissPhoto = onDismissPhoto,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnimatedOfflineBanner(isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter =
            expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit =
            shrinkVertically(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()) +
                fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
    ) {
        OfflineBanner()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(onOpenSettings: () -> Unit) {
    TojikTopAppBar(
        title = stringResource(R.string.home_title),
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.home_settings_desc),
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
    val activeListState = rememberLazyListState()
    val handedOverListState = rememberLazyListState()
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = {
                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                (
                    fadeIn(effectsSpec) +
                        slideInHorizontally(spatialSpec) { direction * (it / TAB_SLIDE_DIVISOR) }
                ).togetherWith(
                    fadeOut(fastEffectsSpec) +
                        slideOutHorizontally(spatialSpec) { -direction * (it / TAB_SLIDE_DIVISOR) },
                )
            },
            label = "home_tab_content",
        ) { tab ->
            val items = if (tab == HomeTab.ACTIVE) uiState.activeParcels else uiState.handedOverParcels
            val listState = if (tab == HomeTab.ACTIVE) activeListState else handedOverListState
            HomeTabPage(
                tab = tab,
                items = items,
                listState = listState,
                isRefreshing = uiState.isRefreshing,
                isLoadingMore = uiState.isLoadingMore,
                expandedParcelId = uiState.expandedParcelId,
                onLoadMore = onLoadMore,
                onToggleExpand = onToggleExpand,
                onPhotoClick = onPhotoClick,
                onCallPhone = onCallPhone,
                onDeliverClick = onDeliverClick,
            )
        }
    }
}

@Composable
private fun HomeTabPage(
    tab: HomeTab,
    items: List<Parcel>,
    listState: LazyListState,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    expandedParcelId: String?,
    onLoadMore: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: (Parcel) -> Unit,
) {
    val context = LocalContext.current
    val languageTag = LocalAppLanguage.current.languageTag
    val sections =
        remember(items, tab) {
            RelativeDateGrouper.groupByDate(items) { parcel ->
                if (tab == HomeTab.HANDED_OVER) parcel.deliveredAt ?: parcel.updatedAt else parcel.createdAt
            }
        }

    ScrollToExpandedParcelEffect(
        expandedParcelId = expandedParcelId,
        sections = sections,
        listState = listState,
    )
    PaginationLoadMoreEffect(
        listState = listState,
        totalItemCount = items.size,
        tab = tab,
        onLoadMore = onLoadMore,
    )

    if (items.isEmpty() && !isRefreshing) {
        HomeEmptyState(tab = tab)
    } else {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            renderParcelSections(
                ParcelSectionArgs(
                    tab = tab,
                    sections = sections,
                    expandedParcelId = expandedParcelId,
                    context = context,
                    languageTag = languageTag,
                    onToggleExpand = onToggleExpand,
                    onPhotoClick = onPhotoClick,
                    onCallPhone = onCallPhone,
                    onDeliverClick = onDeliverClick,
                ),
            )
            if (isLoadingMore) {
                item(key = "loading_more", contentType = "loading_more") {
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

@Composable
private fun PaginationLoadMoreEffect(
    listState: LazyListState,
    totalItemCount: Int,
    tab: HomeTab,
    onLoadMore: () -> Unit,
) {
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(listState, totalItemCount, tab) {
        if (totalItemCount > 0) {
            snapshotFlow {
                val layoutInfo = listState.layoutInfo
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                layoutInfo.totalItemsCount > 0 && lastVisible >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
            }.distinctUntilChanged().collect { shouldLoad ->
                if (shouldLoad) {
                    currentOnLoadMore()
                }
            }
        }
    }
}

@Composable
private fun ScrollToExpandedParcelEffect(
    expandedParcelId: String?,
    sections: List<Pair<RelativeDateBucket, List<Parcel>>>,
    listState: LazyListState,
) {
    val currentSections by rememberUpdatedState(sections)
    LaunchedEffect(expandedParcelId) {
        if (expandedParcelId != null) {
            val targetIndex = findParcelLazyIndex(currentSections, expandedParcelId)
            if (targetIndex >= 0) {
                scrollCardSmoothlyToTop(listState, targetIndex)
            }
        }
    }
}

private suspend fun scrollCardSmoothlyToTop(
    listState: LazyListState,
    targetIndex: Int,
) {
    val isVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
    if (!isVisible) {
        listState.animateScrollToItem(index = targetIndex)
    } else {
        var previousFraction = 0f
        listState.scroll {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = EXPAND_SCROLL_DURATION_MS, easing = FastOutSlowInEasing),
            ) { fraction, _ ->
                val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetIndex }
                if (itemInfo != null && itemInfo.offset != 0) {
                    val remaining = (1f - previousFraction).coerceAtLeast(MIN_SCROLL_FRACTION)
                    val stepFraction = ((fraction - previousFraction) / remaining).coerceIn(0f, 1f)
                    scrollBy(itemInfo.offset * stepFraction)
                }
                previousFraction = fraction
            }
        }
    }
}

private fun findParcelLazyIndex(
    sections: List<Pair<RelativeDateBucket, List<Parcel>>>,
    parcelId: String,
): Int {
    var lazyIndex = 0
    var targetIndex = -1
    sections.forEach { (_, sectionParcels) ->
        if (targetIndex < 0) {
            lazyIndex += 1
            val localIndex = sectionParcels.indexOfFirst { it.id == parcelId }
            if (localIndex >= 0) {
                targetIndex = lazyIndex + localIndex
            } else {
                lazyIndex += sectionParcels.size
            }
        }
    }
    return targetIndex
}

private data class ParcelSectionArgs(
    val tab: HomeTab,
    val sections: List<Pair<RelativeDateBucket, List<Parcel>>>,
    val expandedParcelId: String?,
    val context: Context,
    val languageTag: String,
    val onToggleExpand: (String) -> Unit,
    val onPhotoClick: (String) -> Unit,
    val onCallPhone: (String) -> Unit,
    val onDeliverClick: (Parcel) -> Unit,
)

private fun androidx.compose.foundation.lazy.LazyListScope.renderParcelSections(args: ParcelSectionArgs) {
    val expandedParcelId = args.expandedParcelId
    val context = args.context
    val languageTag = args.languageTag
    val onToggleExpand = args.onToggleExpand
    val onPhotoClick = args.onPhotoClick
    val onCallPhone = args.onCallPhone
    val onDeliverClick = args.onDeliverClick
    args.sections.forEach { (bucket, sectionParcels) ->
        item(
            key = "date_header_${args.tab.name}_${bucket.key}",
            contentType = "date_header",
        ) {
            DateSectionHeader(bucket = bucket)
        }
        itemsIndexed(
            items = sectionParcels,
            key = { _, parcel -> parcel.id },
            contentType = { _, _ -> "parcel_card" },
        ) { _, parcel ->
            ExpandableParcelCard(
                parcel = parcel,
                expanded = expandedParcelId == parcel.id,
                onToggleExpand = { onToggleExpand(parcel.id) },
                onPhotoClick = onPhotoClick,
                onCallPhone = onCallPhone,
                onDeliverClick = { onDeliverClick(parcel) },
                context = context,
                languageTag = languageTag,
            )
        }
    }
}

@Composable
private fun DateSectionHeader(
    bucket: RelativeDateBucket,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = formatDateBucketLabel(bucket),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun formatDateBucketLabel(bucket: RelativeDateBucket): String =
    when (bucket) {
        RelativeDateBucket.Today -> {
            stringResource(R.string.home_date_today)
        }

        is RelativeDateBucket.DaysAgo -> {
            if (bucket.days == 1) {
                stringResource(R.string.home_date_days_ago_single, bucket.days)
            } else {
                stringResource(R.string.home_date_days_ago_plural, bucket.days)
            }
        }

        is RelativeDateBucket.WeeksAgo -> {
            if (bucket.weeks == 1) {
                stringResource(R.string.home_date_weeks_ago_single, bucket.weeks)
            } else {
                stringResource(R.string.home_date_weeks_ago_plural, bucket.weeks)
            }
        }

        is RelativeDateBucket.MonthsAgo -> {
            if (bucket.months == 1) {
                stringResource(R.string.home_date_months_ago_single, bucket.months)
            } else {
                stringResource(R.string.home_date_months_ago_plural, bucket.months)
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
    appVersion: String,
    onDismissSettingsSheet: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onLogout: () -> Unit,
    onPickupCodeChanged: (String) -> Unit,
    onConfirmDeliver: () -> Unit,
    onResendOtp: () -> Unit,
    onDismissDeliverDialog: () -> Unit,
    onDismissPhoto: () -> Unit,
) {
    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            appLanguage = uiState.appLanguage,
            themeMode = uiState.themeMode,
            appVersion = appVersion,
            onLanguageSelected = onLanguageSelected,
            onThemeModeSelected = onThemeModeSelected,
            onLogout = onLogout,
            onDismiss = onDismissSettingsSheet,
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
                                title = "iPhone 15 Pro",
                                senderName = "Farrukh Rahimov",
                                senderPhone = "+992901234567",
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
            appVersion = "1.0.0",
            snackbarHostState = remember { SnackbarHostState() },
            onTabSelected = {},
            onToggleExpand = {},
            onRefresh = {},
            onLoadMore = {},
            onThemeModeSelected = {},
            onLanguageSelected = {},
            onOpenSettingsSheet = {},
            onDismissSettingsSheet = {},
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
