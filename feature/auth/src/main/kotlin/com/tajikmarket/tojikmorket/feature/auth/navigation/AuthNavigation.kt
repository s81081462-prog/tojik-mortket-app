@file:Suppress("MatchingDeclarationName")

package com.tajikmarket.tojikmorket.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.tajikmarket.tojikmorket.feature.auth.LoginRoute
import kotlinx.serialization.Serializable

@Serializable
data object LoginNavRoute

fun NavController.navigateToLogin(navOptions: NavOptions? = null) {
    navigate(route = LoginNavRoute, navOptions = navOptions)
}

fun NavGraphBuilder.loginScreen(onLoginSuccess: () -> Unit) {
    composable<LoginNavRoute> {
        LoginRoute(onLoginSuccess = onLoginSuccess)
    }
}
