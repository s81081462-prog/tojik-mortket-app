package com.tajikmarket.tojikmorket.splash

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tajikmarket.tojikmorket.R
import com.tajikmarket.tojikmorket.core.designsystem.theme.ProvideAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val DEFAULT_SPLASH_AUTO_ADVANCE_MS = 1_500L
private const val SPLASH_BRAND_INITIAL_SCALE = 0.92f
private const val SPLASH_BRAND_TARGET = 1f
private const val SPLASH_BRAND_INITIAL_ALPHA = 0f

@Composable
internal fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoAdvanceDelayMs: Long? = DEFAULT_SPLASH_AUTO_ADVANCE_MS,
) {
    LaunchedEffect(autoAdvanceDelayMs) {
        if (autoAdvanceDelayMs != null) {
            delay(autoAdvanceDelayMs)
            onFinished()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(24.dp),
        ) {
            SplashBranding(modifier = Modifier.align(Alignment.Center))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SplashBranding(modifier: Modifier = Modifier) {
    val scale = remember { Animatable(SPLASH_BRAND_INITIAL_SCALE) }
    val alpha = remember { Animatable(SPLASH_BRAND_INITIAL_ALPHA) }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    LaunchedEffect(Unit) {
        launch { scale.animateTo(targetValue = SPLASH_BRAND_TARGET, animationSpec = spatialSpec) }
        launch { alpha.animateTo(targetValue = SPLASH_BRAND_TARGET, animationSpec = effectsSpec) }
    }

    Column(
        modifier =
            modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(96.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.splash_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "Splash Tajik Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Splash Tajik Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SplashScreenTajikPreview() {
    ProvideAppLanguage(language = AppLanguage.TAJIK) {
        TojikMorketTheme {
            SplashScreen(
                onFinished = {},
                autoAdvanceDelayMs = null,
            )
        }
    }
}

@Preview(name = "Splash English Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun SplashScreenEnglishPreview() {
    ProvideAppLanguage(language = AppLanguage.ENGLISH) {
        TojikMorketTheme {
            SplashScreen(
                onFinished = {},
                autoAdvanceDelayMs = null,
            )
        }
    }
}
