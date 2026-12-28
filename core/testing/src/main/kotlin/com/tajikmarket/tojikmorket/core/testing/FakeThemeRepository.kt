package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.data.repository.ThemeRepository
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeThemeRepository(
    initialMode: ThemeMode = ThemeMode.SYSTEM,
) : ThemeRepository {
    private val modeState = MutableStateFlow(initialMode)
    override val themeModeFlow: Flow<ThemeMode> = modeState

    val currentMode: ThemeMode
        get() = modeState.value

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        modeState.value = themeMode
    }
}
