package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.data.repository.LanguageRepository
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLanguageRepository(
    initialLanguage: AppLanguage = AppLanguage.TAJIK,
) : LanguageRepository {
    private val languageState = MutableStateFlow(initialLanguage)
    override val appLanguageFlow: Flow<AppLanguage> = languageState

    val currentLanguage: AppLanguage
        get() = languageState.value

    override suspend fun setAppLanguage(language: AppLanguage) {
        languageState.value = language
    }
}
