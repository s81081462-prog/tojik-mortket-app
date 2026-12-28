@file:Suppress("TooManyFunctions")

package com.tajikmarket.tojikmorket.core.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.tajikmarket.tojikmorket.core.common.format.IsoDateFormatter
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.designsystem.theme.LocalAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

private const val COLLAPSED_ROTATION = 0f
private const val EXPANDED_ROTATION = 180f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpandableParcelCard(
    parcel: Parcel,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
    ElevatedCard(
        modifier =
            modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = spatialSpec),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CollapsedParcelHeader(
                parcel = parcel,
                expanded = expanded,
                onClick = onToggleExpand,
            )
            AnimatedVisibility(visible = expanded) {
                ExpandedParcelBody(
                    parcel = parcel,
                    onPhotoClick = onPhotoClick,
                    onCallPhone = onCallPhone,
                    onDeliverClick = onDeliverClick,
                )
            }
        }
    }
}

@Composable
private fun CollapsedParcelHeader(
    parcel: Parcel,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) EXPANDED_ROTATION else COLLAPSED_ROTATION,
        label = "expand_chevron",
    )
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ParcelImageBox(
            imageUrl = parcel.imageUrl,
            trackingCode = parcel.trackingCode,
            modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.medium),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = parcel.trackingCode,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = parcel.receiverName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StorageCostBadge(
                storageDays = parcel.storageDays,
                totalStorageCost = parcel.totalStorageCost,
                currency = parcel.currency,
            )
        }
        val expandDesc =
            if (expanded) {
                stringResource(R.string.ui_collapse_card_desc)
            } else {
                stringResource(R.string.ui_expand_card_desc)
            }
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = expandDesc,
            modifier = Modifier.rotate(rotation),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ExpandedParcelBody(
    parcel: Parcel,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
) {
    val languageTag = LocalAppLanguage.current.languageTag
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider()
        ParcelImageBox(
            imageUrl = parcel.imageUrl,
            trackingCode = parcel.trackingCode,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(enabled = parcel.imageUrl.isNotBlank()) {
                        onPhotoClick(parcel.imageUrl)
                    },
        )
        ContactDetailRow(
            label = stringResource(R.string.ui_seller_label),
            name = parcel.sellerName,
            phone = parcel.sellerPhone,
            onCallPhone = onCallPhone,
        )
        ContactDetailRow(
            label = stringResource(R.string.ui_buyer_label),
            name = parcel.receiverName,
            phone = parcel.receiverPhone,
            onCallPhone = onCallPhone,
        )
        DateDetailRow(
            icon = Icons.Rounded.CalendarToday,
            label = stringResource(R.string.ui_received_label),
            value = IsoDateFormatter.format(parcel.createdAt, languageTag = languageTag),
        )
        parcel.deliveredAt?.takeIf { parcel.status == ParcelStatus.DELIVERED }?.let { deliveredAt ->
            DateDetailRow(
                icon = Icons.Rounded.CheckCircle,
                label = stringResource(R.string.ui_handed_over_label),
                value = IsoDateFormatter.format(deliveredAt, languageTag = languageTag),
            )
        }
        parcel.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            ParcelNotesBlock(notes = notes)
        }
        StorageCostBreakdownCard(parcel = parcel)
        if (parcel.status == ParcelStatus.HELD) {
            Spacer(modifier = Modifier.height(2.dp))
            DeliveredActionButton(onClick = onDeliverClick)
        }
    }
}

@Composable
private fun DeliveredActionButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = CircleShape,
    ) {
        Text(
            text = stringResource(R.string.ui_delivered_button),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
    }
}

@Composable
private fun ParcelImageBox(
    imageUrl: String,
    trackingCode: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = stringResource(R.string.ui_parcel_photo_desc, trackingCode),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun ContactDetailRow(
    label: String,
    name: String,
    phone: String,
    onCallPhone: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.clickable { onCallPhone(phone) },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = phone,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun DateDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ParcelNotesBlock(notes: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(R.string.ui_notes_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = notes,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun StorageCostBreakdownCard(parcel: Parcel) {
    val dailyCost = StorageCostFormatter.formatCost(parcel.dailyStorageFee, parcel.currency)
    val totalCost = StorageCostFormatter.formatCost(parcel.totalStorageCost, parcel.currency)
    val breakdown =
        if (parcel.storageDays == 1) {
            stringResource(R.string.ui_storage_breakdown_single, parcel.storageDays, dailyCost, totalCost)
        } else {
            stringResource(R.string.ui_storage_breakdown_plural, parcel.storageDays, dailyCost, totalCost)
        }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.ui_storage_breakdown_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = breakdown,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Preview(name = "Card Collapsed Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Card Collapsed Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpandableParcelCardCollapsedPreview() {
    TojikMorketTheme {
        Surface {
            ExpandableParcelCard(
                parcel = previewParcel(),
                expanded = false,
                onToggleExpand = {},
                onPhotoClick = {},
                onCallPhone = {},
                onDeliverClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Card Expanded Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Card Expanded Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpandableParcelCardExpandedPreview() {
    TojikMorketTheme {
        Surface {
            ExpandableParcelCard(
                parcel = previewParcel(),
                expanded = true,
                onToggleExpand = {},
                onPhotoClick = {},
                onCallPhone = {},
                onDeliverClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private fun previewParcel(): Parcel =
    Parcel(
        id = "preview-1",
        trackingCode = "PK-74291038",
        sellerName = "Farrukh Rahimov",
        sellerPhone = "+992901234567",
        receiverName = "Madina Saidova",
        receiverPhone = "+992935551122",
        imageUrl = "",
        status = ParcelStatus.HELD,
        notes = "Fragile box — keep upright.",
        failedPickupAttempts = 0,
        storageDays = 3,
        dailyStorageFee = 10.0,
        totalStorageCost = 30.0,
        currency = "TJS",
        createdAt = "2026-12-25T09:30:00Z",
        updatedAt = "2026-12-28T09:30:00Z",
        deliveredAt = null,
    )
