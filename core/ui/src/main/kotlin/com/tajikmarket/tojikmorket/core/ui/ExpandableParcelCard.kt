@file:Suppress("TooManyFunctions")

package com.tajikmarket.tojikmorket.core.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Precision
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.designsystem.theme.LocalAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

private const val COLLAPSED_PROGRESS = 0f
private const val EXPANDED_PROGRESS = 1f
private const val EXPANDED_ROTATION = 180f
private const val CARD_EXPAND_DURATION_MS = 240
private const val DETAILS_FADE_START = 0.15f
private const val DETAILS_FADE_RANGE = 0.85f
private const val THUMB_SIZE_DP = 64
private const val EXPANDED_PHOTO_HEIGHT_DP = 200
private const val HEADER_GAP_DP = 12
private const val DIVIDER_GAP_DP = 14
private const val DETAILS_SLOT_INDEX = 4
private const val PARCEL_IMAGE_DECODE_WIDTH = 720
private const val PARCEL_IMAGE_DECODE_HEIGHT = 480

@Composable
fun ExpandableParcelCard(
    parcel: Parcel,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current,
    languageTag: String = LocalAppLanguage.current.languageTag,
) {
    val expandProgress =
        animateFloatAsState(
            targetValue = if (expanded) EXPANDED_PROGRESS else COLLAPSED_PROGRESS,
            animationSpec = tween(durationMillis = CARD_EXPAND_DURATION_MS, easing = FastOutSlowInEasing),
            label = "card_expand_progress",
        )
    val showDetails by remember(expanded) {
        derivedStateOf { expanded || expandProgress.value > COLLAPSED_PROGRESS }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        ExpandableParcelCardLayout(
            parcel = parcel,
            expanded = expanded,
            showDetails = showDetails,
            context = context,
            languageTag = languageTag,
            progressProvider = { expandProgress.value },
            onToggleExpand = onToggleExpand,
            onPhotoClick = onPhotoClick,
            onCallPhone = onCallPhone,
            onDeliverClick = onDeliverClick,
        )
    }
}

@Composable
private fun ExpandableParcelCardLayout(
    parcel: Parcel,
    expanded: Boolean,
    showDetails: Boolean,
    context: Context,
    languageTag: String,
    progressProvider: () -> Float,
    onToggleExpand: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
) {
    val imageClick =
        if (expanded && parcel.imageUrl.isNotBlank()) {
            { onPhotoClick(parcel.imageUrl) }
        } else {
            onToggleExpand
        }

    Layout(
        content = {
            ParcelImageBox(
                imageUrl = parcel.imageUrl,
                trackingCode = parcel.trackingCode,
                context = context,
                modifier = Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = imageClick),
            )
            ParcelCardHeaderText(
                parcel = parcel,
                expanded = expanded,
                onToggleExpand = onToggleExpand,
            )
            ExpandChevronIcon(
                rotationProvider = { progressProvider() * EXPANDED_ROTATION },
                expanded = expanded,
                modifier = Modifier.clickable(onClick = onToggleExpand),
            )
            HorizontalDivider(modifier = Modifier.graphicsLayer { alpha = progressProvider() })
            if (showDetails) {
                ExpandableDetailsSlot(
                    parcel = parcel,
                    languageTag = languageTag,
                    progressProvider = progressProvider,
                    onCallPhone = onCallPhone,
                    onDeliverClick = onDeliverClick,
                )
            }
        },
        modifier = Modifier.fillMaxWidth().clipToBounds().padding(16.dp),
    ) { measurables, constraints ->
        val sizes =
            CardMorphSizes(
                contentWidth = constraints.maxWidth,
                thumbPx = THUMB_SIZE_DP.dp.roundToPx().coerceAtMost(constraints.maxWidth),
                expandedPhotoHeightPx = EXPANDED_PHOTO_HEIGHT_DP.dp.roundToPx(),
                gapPx = HEADER_GAP_DP.dp.roundToPx(),
                dividerGapPx = DIVIDER_GAP_DP.dp.roundToPx(),
            )
        val progress = progressProvider().coerceIn(COLLAPSED_PROGRESS, EXPANDED_PROGRESS)
        val measured = measureCardMorph(measurables, expanded, progress, sizes)
        val placement = computeCardMorphPlacement(measured, progress, sizes)
        layout(sizes.contentWidth, placement.totalHeight) {
            measured.headerText.placeRelative(x = placement.headerTextX, y = placement.headerTextY)
            measured.chevron.placeRelative(x = placement.chevronX, y = placement.chevronY)
            measured.divider.placeRelative(x = 0, y = placement.dividerY)
            measured.photo.placeRelative(x = 0, y = placement.photoY)
            measured.details?.placeRelative(x = 0, y = placement.detailsY)
        }
    }
}

@Composable
private fun ExpandableDetailsSlot(
    parcel: Parcel,
    languageTag: String,
    progressProvider: () -> Float,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha =
                        ((progressProvider() - DETAILS_FADE_START) / DETAILS_FADE_RANGE)
                            .coerceIn(COLLAPSED_PROGRESS, EXPANDED_PROGRESS)
                },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExpandedParcelDetails(
            parcel = parcel,
            languageTag = languageTag,
            onCallPhone = onCallPhone,
            onDeliverClick = onDeliverClick,
        )
    }
}

private data class CardMorphSizes(
    val contentWidth: Int,
    val thumbPx: Int,
    val expandedPhotoHeightPx: Int,
    val gapPx: Int,
    val dividerGapPx: Int,
)

private data class MeasuredCardMorph(
    val photo: Placeable,
    val headerText: Placeable,
    val chevron: Placeable,
    val divider: Placeable,
    val details: Placeable?,
)

private data class CardMorphPlacement(
    val totalHeight: Int,
    val headerTextX: Int,
    val headerTextY: Int,
    val chevronX: Int,
    val chevronY: Int,
    val dividerY: Int,
    val photoY: Int,
    val detailsY: Int,
)

private fun measureCardMorph(
    measurables: List<Measurable>,
    expanded: Boolean,
    progress: Float,
    sizes: CardMorphSizes,
): MeasuredCardMorph {
    val chevron = measurables[2].measure(Constraints())
    val targetHeaderWidth =
        if (expanded) {
            sizes.contentWidth - chevron.width - sizes.gapPx
        } else {
            sizes.contentWidth - sizes.thumbPx - sizes.gapPx - chevron.width - sizes.gapPx
        }.coerceAtLeast(0)
    val headerText =
        measurables[1].measure(
            Constraints(minWidth = targetHeaderWidth, maxWidth = targetHeaderWidth),
        )
    val photoWidth = lerp(sizes.thumbPx, sizes.contentWidth, progress).coerceAtLeast(0)
    val photoHeight = lerp(sizes.thumbPx, sizes.expandedPhotoHeightPx, progress).coerceAtLeast(0)
    val photo = measurables[0].measure(Constraints.fixed(photoWidth, photoHeight))
    val divider = measurables[3].measure(Constraints(minWidth = sizes.contentWidth, maxWidth = sizes.contentWidth))
    val details =
        measurables.getOrNull(DETAILS_SLOT_INDEX)?.measure(
            Constraints(minWidth = sizes.contentWidth, maxWidth = sizes.contentWidth),
        )
    return MeasuredCardMorph(photo, headerText, chevron, divider, details)
}

private fun computeCardMorphPlacement(
    measured: MeasuredCardMorph,
    progress: Float,
    sizes: CardMorphSizes,
): CardMorphPlacement {
    val collapsedHeight = maxOf(sizes.thumbPx, measured.headerText.height, measured.chevron.height)
    val headerRowHeight = maxOf(measured.headerText.height, measured.chevron.height)
    val expandedTopHeight = headerRowHeight + sizes.dividerGapPx + sizes.expandedPhotoHeightPx
    val detailsExtra = measured.details?.let { sizes.gapPx + it.height } ?: 0
    val totalHeight = lerp(collapsedHeight, expandedTopHeight + detailsExtra, progress)
    val headerTextX = lerp(sizes.thumbPx + sizes.gapPx, 0, progress).coerceIn(0, sizes.contentWidth)
    val headerTextY =
        lerp(
            (collapsedHeight - measured.headerText.height) / 2,
            (headerRowHeight - measured.headerText.height) / 2,
            progress,
        )
    val chevronX = (sizes.contentWidth - measured.chevron.width).coerceAtLeast(0)
    val chevronY =
        lerp(
            (collapsedHeight - measured.chevron.height) / 2,
            (headerRowHeight - measured.chevron.height) / 2,
            progress,
        )
    val photoY = lerp((collapsedHeight - sizes.thumbPx) / 2, headerRowHeight + sizes.dividerGapPx, progress)
    val dividerY = headerRowHeight + (sizes.dividerGapPx / 2)
    val detailsY = photoY + measured.photo.height + sizes.gapPx
    return CardMorphPlacement(
        totalHeight = totalHeight,
        headerTextX = headerTextX,
        headerTextY = headerTextY,
        chevronX = chevronX,
        chevronY = chevronY,
        dividerY = dividerY,
        photoY = photoY,
        detailsY = detailsY,
    )
}

@Composable
private fun ParcelCardHeaderText(
    parcel: Parcel,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    Column(
        modifier = Modifier.clickable(onClick = onToggleExpand),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CollapsedParcelTitle(title = parcel.title, trackingCode = parcel.trackingCode)
        if (!expanded) {
            Text(
                text = parcel.receiverName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StorageCostBadge(storageDays = parcel.storageDays)
    }
}

@Composable
private fun ExpandedParcelDetails(
    parcel: Parcel,
    languageTag: String,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
) {
    ContactDetailRow(
        label = stringResource(R.string.ui_sender_label),
        name = parcel.senderName,
        phone = parcel.senderPhone,
        onCallPhone = onCallPhone,
    )
    ContactDetailRow(
        label = stringResource(R.string.ui_receiver_label),
        name = parcel.receiverName,
        phone = parcel.receiverPhone,
        onCallPhone = onCallPhone,
    )
    ParcelEventTimeline(parcel = parcel, languageTag = languageTag)
    parcel.notes?.takeIf { it.isNotBlank() }?.let { notes ->
        ParcelNotesBlock(notes = notes)
    }
    StorageCostSummaryCard(parcel = parcel)
    if (parcel.status == ParcelStatus.HELD) {
        Spacer(modifier = Modifier.height(2.dp))
        DeliveredActionButton(onClick = onDeliverClick)
    }
}

@Composable
private fun ExpandChevronIcon(
    rotationProvider: () -> Float,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val expandDesc =
        if (expanded) {
            stringResource(R.string.ui_collapse_card_desc)
        } else {
            stringResource(R.string.ui_expand_card_desc)
        }
    Icon(
        imageVector = Icons.Rounded.ExpandMore,
        contentDescription = expandDesc,
        modifier = modifier.graphicsLayer { rotationZ = rotationProvider() },
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun CollapsedParcelTitle(
    title: String?,
    trackingCode: String,
) {
    val displayTitle = title?.takeIf { it.isNotBlank() }
    if (displayTitle != null) {
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = trackingCode,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    } else {
        Text(
            text = trackingCode,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
    context: Context,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNotBlank()) {
            val imageRequest =
                remember(imageUrl, context) {
                    ImageRequest
                        .Builder(context)
                        .data(imageUrl)
                        .size(PARCEL_IMAGE_DECODE_WIDTH, PARCEL_IMAGE_DECODE_HEIGHT)
                        .precision(Precision.INEXACT)
                        .crossfade(false)
                        .build()
                }
            AsyncImage(
                model = imageRequest,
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
private fun StorageCostSummaryCard(parcel: Parcel) {
    val totalCost =
        remember(parcel.totalStorageCost, parcel.currency) {
            StorageCostFormatter.formatCost(parcel.totalStorageCost, parcel.currency)
        }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = stringResource(R.string.ui_storage_cost_message, totalCost),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(14.dp),
        )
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
        title = "iPhone 15 Pro",
        senderName = "Farrukh Rahimov",
        senderPhone = "+992901234567",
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
