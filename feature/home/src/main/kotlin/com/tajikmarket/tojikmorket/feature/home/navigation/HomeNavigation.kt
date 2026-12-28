@file:Suppress("MatchingDeclarationName")

package com.tajikmarket.tojikmorket.feature.home.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.tajikmarket.tojikmorket.feature.home.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeNavRoute

const val ADDED_TRACKING_CODE_KEY = "added_tracking_code"

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(route = HomeNavRoute, navOptions = navOptions)
}

fun NavGraphBuilder.homeScreen(onNavigateToAddItem: () -> Unit) {
    composable<HomeNavRoute> { backStackEntry ->
        val addedTrackingCode by backStackEntry.savedStateHandle
            .getStateFlow<String?>(ADDED_TRACKING_CODE_KEY, null)
            .collectAsStateWithLifecycle()

        HomeRoute(
            onNavigateToAddItem = onNavigateToAddItem,
            addedTrackingCode = addedTrackingCode,
            onAddedTrackingCodeConsumed = {
                backStackEntry.savedStateHandle[ADDED_TRACKING_CODE_KEY] = null
            },
        )
    }
}
