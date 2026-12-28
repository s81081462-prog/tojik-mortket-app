package com.tajikmarket.tojikmorket.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.KeeperProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KeeperProfileBottomSheet(
    profile: KeeperProfile?,
    dailyStorageFee: Double?,
    currency: String?,
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text =
                    profile?.fullName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.home_profile_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            HorizontalDivider()
            ProfileDetailsSection(profile = profile, dailyStorageFee = dailyStorageFee, currency = currency)
            LanguageSelectorSection(
                currentLanguage = currentLanguage,
                onLanguageSelected = onLanguageSelected,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = CircleShape,
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
            ) {
                Text(
                    text = stringResource(R.string.home_profile_logout),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileDetailsSection(
    profile: KeeperProfile?,
    dailyStorageFee: Double?,
    currency: String?,
) {
    profile?.let { keeper ->
        ProfileInfoItem(label = stringResource(R.string.home_profile_shop_label), value = keeper.shopName)
        ProfileInfoItem(label = stringResource(R.string.home_profile_phone_label), value = keeper.phone)
        if (keeper.address.isNotBlank()) {
            ProfileInfoItem(label = stringResource(R.string.home_profile_address_label), value = keeper.address)
        }
    }
    if (dailyStorageFee != null && !currency.isNullOrBlank()) {
        val formattedRate = StorageCostFormatter.formatCost(dailyStorageFee, currency)
        ProfileInfoItem(
            label = stringResource(R.string.home_profile_daily_rate_label),
            value = stringResource(R.string.home_profile_daily_rate_value, formattedRate),
        )
    }
}

@Composable
private fun LanguageSelectorSection(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.home_profile_language_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = currentLanguage == AppLanguage.TAJIK,
                onClick = { onLanguageSelected(AppLanguage.TAJIK) },
                label = { Text(text = stringResource(R.string.home_profile_language_tajik)) },
            )
            FilterChip(
                selected = currentLanguage == AppLanguage.ENGLISH,
                onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                label = { Text(text = stringResource(R.string.home_profile_language_english)) },
            )
        }
    }
}

@Composable
private fun ProfileInfoItem(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
