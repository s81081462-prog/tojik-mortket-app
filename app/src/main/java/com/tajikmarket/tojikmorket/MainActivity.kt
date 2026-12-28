package com.tajikmarket.tojikmorket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.tajikmarket.tojikmorket.core.designsystem.theme.ProvideAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.feature.additem.navigation.addItemScreen
import com.tajikmarket.tojikmorket.feature.additem.navigation.navigateToAddItem
import com.tajikmarket.tojikmorket.feature.auth.navigation.LoginNavRoute
import com.tajikmarket.tojikmorket.feature.auth.navigation.loginScreen
import com.tajikmarket.tojikmorket.feature.auth.navigation.navigateToLogin
import com.tajikmarket.tojikmorket.feature.home.navigation.ADDED_TRACKING_CODE_KEY
import com.tajikmarket.tojikmorket.feature.home.navigation.HomeNavRoute
import com.tajikmarket.tojikmorket.feature.home.navigation.homeScreen
import com.tajikmarket.tojikmorket.feature.home.navigation.navigateToHome
import com.tajikmarket.tojikmorket.splash.SplashScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var uiState: MainActivityUiState by mutableStateOf(MainActivityUiState.Loading)

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState
                    .onEach { uiState = it }
                    .collect()
            }
        }

        splashScreen.setKeepOnScreenCondition {
            uiState is MainActivityUiState.Loading
        }

        enableEdgeToEdge()

        setContent {
            val state = uiState
            if (state is MainActivityUiState.Success) {
                val darkTheme = shouldUseDarkTheme(state.themeMode)
                UpdateEdgeToEdge(darkTheme = darkTheme)
                ProvideAppLanguage(language = state.appLanguage) {
                    TojikMorketTheme(darkTheme = darkTheme) {
                        Crossfade(targetState = state.showSplash, label = "splash_to_content") { showSplash ->
                            if (showSplash) {
                                SplashScreen(
                                    currentLanguage = state.appLanguage,
                                    onLanguageSelected = viewModel::onLanguageSelected,
                                    onContinue = viewModel::onSplashFinished,
                                )
                            } else {
                                TojikMorketAppNavHost(isAuthenticated = state.isAuthenticated)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun UpdateEdgeToEdge(darkTheme: Boolean) {
        DisposableEffect(darkTheme) {
            enableEdgeToEdge(
                statusBarStyle =
                    SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme },
                navigationBarStyle =
                    SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme },
            )
            onDispose {}
        }
    }
}

@Composable
private fun shouldUseDarkTheme(themeMode: ThemeMode): Boolean =
    when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

@Composable
private fun TojikMorketAppNavHost(isAuthenticated: Boolean) {
    val navController = rememberNavController()
    var lastAuthState by androidx.compose.runtime.remember { mutableStateOf(isAuthenticated) }

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated != lastAuthState) {
            lastAuthState = isAuthenticated
            val targetOptions =
                navOptions {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            if (isAuthenticated) {
                navController.navigateToHome(targetOptions)
            } else {
                navController.navigateToLogin(targetOptions)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) HomeNavRoute else LoginNavRoute,
    ) {
        loginScreen(
            onLoginSuccess = {
                val options =
                    navOptions {
                        popUpTo(LoginNavRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                navController.navigateToHome(options)
            },
        )
        homeScreen(
            onNavigateToAddItem = { navController.navigateToAddItem() },
        )
        addItemScreen(
            onNavigateBack = { navController.popBackStack() },
            onItemAdded = { trackingCode ->
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(ADDED_TRACKING_CODE_KEY, trackingCode)
                navController.popBackStack()
            },
        )
    }
}
