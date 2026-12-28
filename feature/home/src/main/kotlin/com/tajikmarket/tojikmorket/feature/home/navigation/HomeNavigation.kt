@file:Suppress("MatchingDeclarationName")

package com.tajikmarket.tojikmorket.feature.home.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object HomeNavRoute

const val ADDED_TRACKING_CODE_KEY = "added_tracking_code"

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(route = HomeNavRoute, navOptions = navOptions)
}

fun NavGraphBuilder.homeScreen(onNavigateToAddItem: () -> Unit = {}) {
    composable<HomeNavRoute> {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "Tojik morket")
        }
    }
}
