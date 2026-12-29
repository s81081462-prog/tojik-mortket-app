package com.tajikmarket.tojikmorket.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajikmarket.tojikmorket.core.common.validation.TajikistanPhoneValidator
import com.tajikmarket.tojikmorket.core.data.repository.AuthRepository
import com.tajikmarket.tojikmorket.core.data.repository.LanguageRepository
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

@HiltViewModel
class LoginViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val languageRepository: LanguageRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LoginUiState())

        val uiState: StateFlow<LoginUiState> =
            combine(_uiState, languageRepository.appLanguageFlow) { state, appLanguage ->
                state.copy(appLanguage = appLanguage)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = LoginUiState(),
            )

        fun onPhoneChanged(value: String) {
            _uiState.update {
                it.copy(
                    phone = value,
                    phoneError = null,
                    errorMessage = null,
                )
            }
        }

        fun onPasswordChanged(value: String) {
            _uiState.update {
                it.copy(
                    password = value,
                    passwordError = null,
                    errorMessage = null,
                )
            }
        }

        fun onTogglePasswordVisibility() {
            _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
        }

        fun onLanguageSelected(language: AppLanguage) {
            viewModelScope.launch {
                languageRepository.setAppLanguage(language)
            }
        }

        fun onSubmit() {
            val current = _uiState.value
            if (current.isLoading) {
                return
            }
            val normalizedPhone = TajikistanPhoneValidator.normalizeDigitsOnly(current.phone)
            val phoneError =
                when {
                    current.phone.isBlank() -> LoginFieldError.REQUIRED
                    normalizedPhone == null -> LoginFieldError.INVALID_PHONE
                    else -> null
                }
            val passwordError = if (current.password.isBlank()) LoginFieldError.REQUIRED else null

            if (phoneError != null || passwordError != null || normalizedPhone == null) {
                _uiState.update {
                    it.copy(
                        phoneError = phoneError,
                        passwordError = passwordError,
                        errorMessage = null,
                    )
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                when (val result = authRepository.login(phone = normalizedPhone, password = current.password)) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, loginSucceeded = true) }
                    }

                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.error.message,
                            )
                        }
                    }
                }
            }
        }

        fun onLoginSuccessConsumed() {
            _uiState.update { it.copy(loginSucceeded = false) }
        }
    }
