package com.tajikmarket.tojikmorket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntOffset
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

private const val SPLASH_ENTER_SCALE = 0.96f
private const val SPLASH_EXIT_SCALE = 1.04f
private const val NAV_ENTER_SLIDE_DIVISOR = 8
private const val NAV_EXIT_SLIDE_DIVISOR = 10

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
                        SplashToContentHost(
                            state = state,
                            onSplashFinished = viewModel::onSplashFinished,
                        )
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SplashToContentHost(
    state: MainActivityUiState.Success,
    onSplashFinished: () -> Unit,
) {
    val defaultEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val defaultSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    AnimatedContent(
        targetState = state.showSplash,
        transitionSpec = {
            (fadeIn(defaultEffects) + scaleIn(initialScale = SPLASH_ENTER_SCALE, animationSpec = defaultSpatial))
                .togetherWith(
                    fadeOut(fastEffects) + scaleOut(targetScale = SPLASH_EXIT_SCALE, animationSpec = fastSpatial),
                )
        },
        label = "splash_to_content",
    ) { showSplash ->
        if (showSplash) {
            SplashScreen(onFinished = onSplashFinished)
        } else {
            TojikMorketAppNavHost(isAuthenticated = state.isAuthenticated)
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TojikMorketAppNavHost(isAuthenticated: Boolean) {
    val navController = rememberNavController()
    var lastAuthState by remember { mutableStateOf(isAuthenticated) }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated != lastAuthState) {
            lastAuthState = isAuthenticated
            navigateForAuthState(navController, isAuthenticated)
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) HomeNavRoute else LoginNavRoute,
        enterTransition = { fadeIn(effectsSpec) + slideInHorizontally(spatialSpec) { it / NAV_ENTER_SLIDE_DIVISOR } },
        exitTransition = {
            fadeOut(fastEffectsSpec) + slideOutHorizontally(spatialSpec) { -it / NAV_EXIT_SLIDE_DIVISOR }
        },
        popEnterTransition = {
            fadeIn(effectsSpec) + slideInHorizontally(spatialSpec) { -it / NAV_ENTER_SLIDE_DIVISOR }
        },
        popExitTransition = {
            fadeOut(fastEffectsSpec) + slideOutHorizontally(spatialSpec) { it / NAV_EXIT_SLIDE_DIVISOR }
        },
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
        homeScreen(onNavigateToAddItem = { navController.navigateToAddItem() })
        addItemScreen(
            onNavigateBack = { navController.popBackStack() },
            onItemAdded = { trackingCode ->
                navController.previousBackStackEntry?.savedStateHandle?.set(ADDED_TRACKING_CODE_KEY, trackingCode)
                navController.popBackStack()
            },
        )
    }
}

private fun navigateForAuthState(
    navController: androidx.navigation.NavHostController,
    isAuthenticated: Boolean,
) {
    val targetOptions =
        navOptions {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    if (isAuthenticated) {
        navController.navigateToHome(targetOptions)
    } else {
        navController.navigateToLogin(targetOptions)
    }
}
