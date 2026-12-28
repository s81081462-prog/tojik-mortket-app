package com.tajikmarket.tojikmorket.core.designsystem.theme

import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.TAJIK }

@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = remember(language) { Locale.forLanguageTag(language.languageTag) }
    val localizedConfiguration =
        remember(baseConfiguration, locale) {
            Configuration(baseConfiguration).apply {
                setLocales(LocaleList(locale))
            }
        }
    val localizedResources =
        remember(baseContext, localizedConfiguration) {
            baseContext.createConfigurationContext(localizedConfiguration).resources
        }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalConfiguration provides localizedConfiguration,
        LocalResources provides localizedResources,
        content = content,
    )
}
