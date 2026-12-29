package com.tajikmarket.tojikmorket.feature.auth

import com.tajikmarket.tojikmorket.core.model.AppLanguage

enum class LoginFieldError {
    REQUIRED,
    INVALID_PHONE,
}

data class LoginUiState(
    val phone: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val phoneError: LoginFieldError? = null,
    val passwordError: LoginFieldError? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val loginSucceeded: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.TAJIK,
)
