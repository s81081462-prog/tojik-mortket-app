@file:Suppress("MatchingDeclarationName")

package com.tajikmarket.tojikmorket.feature.additem.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tajikmarket.tojikmorket.feature.additem.AddItemRoute
import kotlinx.serialization.Serializable

@Serializable
data object AddItemNavRoute

fun NavController.navigateToAddItem() {
    navigate(route = AddItemNavRoute)
}

fun NavGraphBuilder.addItemScreen(
    onNavigateBack: () -> Unit,
    onItemAdded: (trackingCode: String) -> Unit,
) {
    composable<AddItemNavRoute> {
        AddItemRoute(
            onNavigateBack = onNavigateBack,
            onItemAdded = onItemAdded,
        )
    }
}
