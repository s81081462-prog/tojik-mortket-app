package com.tajikmarket.tojikmorket.feature.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LoginHeader()
            Spacer(modifier = Modifier.height(32.dp))
            LoginFields(
                uiState = uiState,
                onPhoneChanged = onPhoneChanged,
                onPasswordChanged = onPasswordChanged,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                onSubmit = onSubmit,
            )
            uiState.errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                LoginErrorBanner(message = message)
            }
            Spacer(modifier = Modifier.height(24.dp))
            TojikPrimaryButton(
                text = stringResource(R.string.auth_sign_in),
                onClick = onSubmit,
                isLoading = uiState.isLoading,
            )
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
    val phoneErrorText =
        when (uiState.phoneError) {
            LoginFieldError.REQUIRED -> stringResource(R.string.auth_error_phone_required)
            LoginFieldError.INVALID_PHONE -> stringResource(R.string.auth_error_phone_invalid)
            null -> null
        }
    TojikTextField(
        value = uiState.phone,
        onValueChange = onPhoneChanged,
        label = stringResource(R.string.auth_phone_label),
        placeholder = stringResource(R.string.auth_phone_placeholder),
        supportingText = phoneErrorText,
        isError = phoneErrorText != null,
        enabled = !uiState.isLoading,
        leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
    )
    Spacer(modifier = Modifier.height(12.dp))
    val passwordErrorText =
        if (uiState.passwordError == LoginFieldError.REQUIRED) {
            stringResource(R.string.auth_error_password_required)
        } else {
            null
        }
    TojikTextField(
        value = uiState.password,
        onValueChange = onPasswordChanged,
        label = stringResource(R.string.auth_password_label),
        supportingText = passwordErrorText,
        isError = passwordErrorText != null,
        enabled = !uiState.isLoading,
        leadingIcon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
            PasswordVisibilityToggle(
                isVisible = uiState.isPasswordVisible,
                enabled = !uiState.isLoading,
                onClick = onTogglePasswordVisibility,
            )
        },
        visualTransformation =
            if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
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
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(imageVector = visibilityIcon, contentDescription = contentDescription)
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
            onSubmit = {},
        )
    }
}
