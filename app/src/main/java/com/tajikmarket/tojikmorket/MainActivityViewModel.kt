package com.tajikmarket.tojikmorket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajikmarket.tojikmorket.core.data.repository.AuthRepository
import com.tajikmarket.tojikmorket.core.data.repository.ThemeRepository
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState

    data class Success(
        val isAuthenticated: Boolean,
        val themeMode: ThemeMode,
    ) : MainActivityUiState
}

@HiltViewModel
class MainActivityViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        themeRepository: ThemeRepository,
    ) : ViewModel() {
        private var profileRefreshedForCurrentSession = false

        val uiState: StateFlow<MainActivityUiState> =
            combine(
                authRepository.userSessionFlow,
                themeRepository.themeModeFlow,
            ) { session, themeMode ->
                MainActivityUiState.Success(
                    isAuthenticated = session.isAuthenticated,
                    themeMode = themeMode,
                )
            }.onEach { state ->
                if (state.isAuthenticated && !profileRefreshedForCurrentSession) {
                    profileRefreshedForCurrentSession = true
                    viewModelScope.launch {
                        authRepository.refreshProfile()
                    }
                } else if (!state.isAuthenticated) {
                    profileRefreshedForCurrentSession = false
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = MainActivityUiState.Loading,
            )
    }
