package com.tajikmarket.tojikmorket.core.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTextField
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

private const val PICKUP_CODE_LENGTH = 4

@Composable
fun DeliverConfirmationDialog(
    parcel: Parcel,
    pickupCode: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    isLocked: Boolean,
    isResendingOtp: Boolean,
    resendCooldownSeconds: Int,
    onPickupCodeChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onResendCode: () -> Unit,
    onDismiss: () -> Unit,
) {
    val totalFormatted = StorageCostFormatter.formatCost(parcel.totalStorageCost, parcel.currency)
    val breakdownText = formatBreakdown(parcel = parcel, totalFormatted = totalFormatted)
    val lockedFallback = stringResource(R.string.ui_deliver_locked_message)

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
        title = {
            Text(
                text = stringResource(R.string.ui_deliver_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            DeliverDialogBody(
                collectMessage =
                    stringResource(
                        R.string.ui_deliver_collect_message,
                        totalFormatted,
                        breakdownText,
                        parcel.receiverName,
                    ),
                pickupCode = pickupCode,
                isSubmitting = isSubmitting,
                isLocked = isLocked,
                errorMessage = if (isLocked && errorMessage.isNullOrBlank()) lockedFallback else errorMessage,
                isResendingOtp = isResendingOtp,
                resendCooldownSeconds = resendCooldownSeconds,
                onPickupCodeChanged = onPickupCodeChanged,
                onResendCode = onResendCode,
            )
        },
        confirmButton = {
            DeliverConfirmButton(
                enabled = !isSubmitting && !isLocked && pickupCode.length == PICKUP_CODE_LENGTH,
                isSubmitting = isSubmitting,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text(text = stringResource(R.string.ui_cancel))
            }
        },
    )
}

@Composable
private fun formatBreakdown(
    parcel: Parcel,
    totalFormatted: String,
): String {
    val dailyFormatted = StorageCostFormatter.formatCost(parcel.dailyStorageFee, parcel.currency)
    return if (parcel.storageDays == 1) {
        stringResource(R.string.ui_storage_breakdown_single, parcel.storageDays, dailyFormatted, totalFormatted)
    } else {
        stringResource(R.string.ui_storage_breakdown_plural, parcel.storageDays, dailyFormatted, totalFormatted)
    }
}

@Composable
private fun DeliverConfirmButton(
    enabled: Boolean,
    isSubmitting: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(
                text = stringResource(R.string.ui_deliver_confirm),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DeliverDialogBody(
    collectMessage: String,
    pickupCode: String,
    isSubmitting: Boolean,
    isLocked: Boolean,
    errorMessage: String?,
    isResendingOtp: Boolean,
    resendCooldownSeconds: Int,
    onPickupCodeChanged: (String) -> Unit,
    onResendCode: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = collectMessage,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(14.dp),
            )
        }
        TojikTextField(
            value = pickupCode,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }.take(PICKUP_CODE_LENGTH)
                onPickupCodeChanged(filtered)
            },
            label = stringResource(R.string.ui_deliver_pickup_code_label),
            enabled = !isSubmitting && !isLocked,
            isError = errorMessage != null,
            supportingText = errorMessage,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        )
        val resendEnabled = !isSubmitting && !isResendingOtp && resendCooldownSeconds == 0
        val resendLabel =
            if (resendCooldownSeconds > 0) {
                stringResource(R.string.ui_deliver_resend_cooldown, resendCooldownSeconds)
            } else {
                stringResource(R.string.ui_deliver_resend_code)
            }
        TextButton(
            onClick = onResendCode,
            enabled = resendEnabled,
        ) {
            Text(text = resendLabel)
        }
    }
}

@Preview(name = "Deliver Dialog Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Deliver Dialog Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun DeliverConfirmationDialogPreview() {
    TojikMorketTheme {
        DeliverConfirmationDialog(
            parcel =
                Parcel(
                    id = "1",
                    trackingCode = "PK-74291038",
                    title = "iPhone 15 Pro",
                    senderName = "Farrukh",
                    senderPhone = "+992901234567",
                    receiverName = "Madina Saidova",
                    receiverPhone = "+992935551122",
                    imageUrl = "",
                    status = ParcelStatus.HELD,
                    notes = null,
                    failedPickupAttempts = 0,
                    storageDays = 3,
                    dailyStorageFee = 10.0,
                    totalStorageCost = 30.0,
                    currency = "TJS",
                    createdAt = "2026-12-25T09:30:00Z",
                    updatedAt = "2026-12-28T09:30:00Z",
                    deliveredAt = null,
                ),
            pickupCode = "123",
            isSubmitting = false,
            errorMessage = null,
            isLocked = false,
            isResendingOtp = false,
            resendCooldownSeconds = 0,
            onPickupCodeChanged = {},
            onConfirm = {},
            onResendCode = {},
            onDismiss = {},
        )
    }
}
