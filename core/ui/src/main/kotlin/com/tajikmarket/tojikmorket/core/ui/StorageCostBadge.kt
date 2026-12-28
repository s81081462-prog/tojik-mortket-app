package com.tajikmarket.tojikmorket.core.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme

@Composable
fun StorageCostBadge(
    storageDays: Int,
    totalStorageCost: Double,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val formattedTotal = StorageCostFormatter.formatCost(totalStorageCost, currency)
    val label =
        if (storageDays == 1) {
            stringResource(R.string.ui_storage_badge_single, storageDays, formattedTotal)
        } else {
            stringResource(R.string.ui_storage_badge_plural, storageDays, formattedTotal)
        }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Preview(name = "Badge Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Badge Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun StorageCostBadgePreview() {
    TojikMorketTheme {
        Surface {
            StorageCostBadge(
                storageDays = 3,
                totalStorageCost = 30.0,
                currency = "TJS",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
