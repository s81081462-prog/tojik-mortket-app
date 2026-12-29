package com.tajikmarket.tojikmorket.feature.auth

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikPrimaryButton
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTextField
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.loginSucceeded) {
        if (uiState.loginSucceeded) {
            viewModel.onLoginSuccessConsumed()
            onLoginSuccess()
        }
    }

    LoginScreen(
        uiState = uiState,
        onPhoneChanged = viewModel::onPhoneChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onLanguageSelected = viewModel::onLanguageSelected,
        onSubmit = viewModel::onSubmit,
        modifier = modifier,
    )
}

@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                LoginHeader()
                Spacer(modifier = Modifier.height(32.dp))
                LoginFields(
                    uiState = uiState,
                    onPhoneChanged = onPhoneChanged,
                    onPasswordChanged = onPasswordChanged,
                    onTogglePasswordVisibility = onTogglePasswordVisibility,
                    onSubmit = onSubmit,
                )
                AnimatedLoginErrorBanner(errorMessage = uiState.errorMessage)
                Spacer(modifier = Modifier.height(24.dp))
                TojikPrimaryButton(
                    text = stringResource(R.string.auth_sign_in),
                    onClick = onSubmit,
                    isLoading = uiState.isLoading,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.ime))
            }
            LoginLanguagePicker(
                currentLanguage = uiState.appLanguage,
                onLanguageSelected = onLanguageSelected,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun LoginLanguagePicker(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledTonalIconButton(
            onClick = { expanded = true },
            modifier = Modifier.focusProperties { canFocus = false },
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = stringResource(R.string.auth_change_language_desc),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            AppLanguage.entries.forEach { language ->
                val labelRes =
                    when (language) {
                        AppLanguage.TAJIK -> R.string.auth_language_tajik
                        AppLanguage.ENGLISH -> R.string.auth_language_english
                    }
                val isSelected = language == currentLanguage
                DropdownMenuItem(
                    text = { Text(text = stringResource(labelRes)) },
                    onClick = {
                        expanded = false
                        onLanguageSelected(language)
                    },
                    trailingIcon =
                        if (isSelected) {
                            { Icon(imageVector = Icons.Rounded.Check, contentDescription = null) }
                        } else {
                            null
                        },
                )
            }
        }
    }
}

@Composable
private fun LoginHeader() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(72.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(18.dp),
        )
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
        text = stringResource(R.string.auth_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.auth_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun LoginFields(
    uiState: LoginUiState,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
) {
    val passwordFocusRequester = remember { FocusRequester() }
    PhoneInputField(
        phone = uiState.phone,
        error = uiState.phoneError,
        enabled = !uiState.isLoading,
        onPhoneChanged = onPhoneChanged,
        onNext = { passwordFocusRequester.requestFocus() },
    )
    Spacer(modifier = Modifier.height(12.dp))
    PasswordInputField(
        password = uiState.password,
        error = uiState.passwordError,
        isVisible = uiState.isPasswordVisible,
        enabled = !uiState.isLoading,
        focusRequester = passwordFocusRequester,
        onPasswordChanged = onPasswordChanged,
        onToggleVisibility = onTogglePasswordVisibility,
        onSubmit = onSubmit,
    )
}

@Composable
private fun PhoneInputField(
    phone: String,
    error: LoginFieldError?,
    enabled: Boolean,
    onPhoneChanged: (String) -> Unit,
    onNext: () -> Unit,
) {
    val phoneErrorText =
        when (error) {
            LoginFieldError.REQUIRED -> stringResource(R.string.auth_error_phone_required)
            LoginFieldError.INVALID_PHONE -> stringResource(R.string.auth_error_phone_invalid)
            null -> null
        }
    TojikTextField(
        value = phone,
        onValueChange = onPhoneChanged,
        label = stringResource(R.string.auth_phone_label),
        placeholder = stringResource(R.string.auth_phone_placeholder),
        supportingText = phoneErrorText,
        isError = phoneErrorText != null,
        enabled = enabled,
        leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
    )
}

@Composable
private fun PasswordInputField(
    password: String,
    error: LoginFieldError?,
    isVisible: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    onPasswordChanged: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    onSubmit: () -> Unit,
) {
    val passwordErrorText =
        if (error == LoginFieldError.REQUIRED) {
            stringResource(R.string.auth_error_password_required)
        } else {
            null
        }
    TojikTextField(
        value = password,
        onValueChange = onPasswordChanged,
        label = stringResource(R.string.auth_password_label),
        modifier = Modifier.focusRequester(focusRequester),
        supportingText = passwordErrorText,
        isError = passwordErrorText != null,
        enabled = enabled,
        leadingIcon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
            PasswordVisibilityToggle(
                isVisible = isVisible,
                enabled = enabled,
                onClick = onToggleVisibility,
            )
        },
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
    )
}

@Composable
private fun PasswordVisibilityToggle(
    isVisible: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val visibilityIcon = if (isVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
    val contentDescription =
        if (isVisible) {
            stringResource(R.string.auth_hide_password)
        } else {
            stringResource(R.string.auth_show_password)
        }
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.focusProperties { canFocus = false },
    ) {
        Icon(imageVector = visibilityIcon, contentDescription = contentDescription)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnimatedLoginErrorBanner(errorMessage: String?) {
    var displayedMessage by remember { mutableStateOf("") }
    if (errorMessage != null) {
        displayedMessage = errorMessage
    }

    AnimatedVisibility(
        visible = errorMessage != null,
        enter =
            expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit =
            shrinkVertically(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()) +
                fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            LoginErrorBanner(message = displayedMessage)
        }
    }
}

@Composable
private fun LoginErrorBanner(message: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Preview(name = "Login Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Login Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun LoginScreenPreview() {
    TojikMorketTheme {
        LoginScreen(
            uiState = LoginUiState(phone = "+992 90 000 00 01"),
            onPhoneChanged = {},
            onPasswordChanged = {},
            onTogglePasswordVisibility = {},
            onLanguageSelected = {},
            onSubmit = {},
        )
    }
}
