package com.tajikmarket.tojikmorket.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tajikmarket.tojikmorket.R
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikPrimaryButton
import com.tajikmarket.tojikmorket.core.designsystem.theme.ProvideAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import kotlinx.coroutines.delay

internal const val DEFAULT_SPLASH_AUTO_ADVANCE_MS = 2_500L

@Composable
internal fun SplashScreen(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    autoAdvanceDelayMs: Long? = DEFAULT_SPLASH_AUTO_ADVANCE_MS,
) {
    var languageMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(autoAdvanceDelayMs, languageMenuExpanded, currentLanguage) {
        if (autoAdvanceDelayMs != null && !languageMenuExpanded) {
            delay(autoAdvanceDelayMs)
            onContinue()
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
            SplashLanguagePicker(
                currentLanguage = currentLanguage,
                expanded = languageMenuExpanded,
                onExpandedChange = { languageMenuExpanded = it },
                onLanguageSelected = { language ->
                    languageMenuExpanded = false
                    onLanguageSelected(language)
                },
                modifier = Modifier.align(Alignment.TopEnd),
            )
            SplashBranding(modifier = Modifier.align(Alignment.Center))
            TojikPrimaryButton(
                text = stringResource(R.string.splash_continue),
                onClick = onContinue,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun SplashLanguagePicker(
    currentLanguage: AppLanguage,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        FilledTonalIconButton(onClick = { onExpandedChange(true) }) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = stringResource(R.string.splash_change_language_desc),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            LanguageDropdownItem(
                label = stringResource(R.string.language_tajik),
                selected = currentLanguage == AppLanguage.TAJIK,
                onClick = { onLanguageSelected(AppLanguage.TAJIK) },
            )
            LanguageDropdownItem(
                label = stringResource(R.string.language_english),
                selected = currentLanguage == AppLanguage.ENGLISH,
                onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
            )
        }
    }
}

@Composable
private fun LanguageDropdownItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = label) },
        onClick = onClick,
        trailingIcon =
            if (selected) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                    )
                }
            } else {
                null
            },
    )
}

@Composable
private fun SplashBranding(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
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
                currentLanguage = AppLanguage.TAJIK,
                onLanguageSelected = {},
                onContinue = {},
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
                currentLanguage = AppLanguage.ENGLISH,
                onLanguageSelected = {},
                onContinue = {},
                autoAdvanceDelayMs = null,
            )
        }
    }
}
