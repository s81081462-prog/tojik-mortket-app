@file:Suppress("TooManyFunctions")

package com.tajikmarket.tojikmorket.core.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.tajikmarket.tojikmorket.core.common.format.StorageCostFormatter
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

private const val COLLAPSED_ROTATION = 0f
private const val EXPANDED_ROTATION = 180f

private data class ParcelPhotoSharedKey(
    val parcelId: String,
)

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
    val defaultEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatialSizeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val spatialRectSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val boundsTransform = BoundsTransform { _, _ -> spatialRectSpec }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    (fadeIn(defaultEffects) togetherWith fadeOut(fastEffects))
                        .using(SizeTransform(clip = true) { _, _ -> spatialSizeSpec })
                },
                label = "parcel_card_expand",
            ) { isExpanded ->
                if (!isExpanded) {
                    CollapsedParcelCardContent(
                        parcel = parcel,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedContent,
                        boundsTransform = boundsTransform,
                        onToggleExpand = onToggleExpand,
                    )
                } else {
                    ExpandedParcelCardContent(
                        parcel = parcel,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedContent,
                        boundsTransform = boundsTransform,
                        onToggleExpand = onToggleExpand,
                        onPhotoClick = onPhotoClick,
                        onCallPhone = onCallPhone,
                        onDeliverClick = onDeliverClick,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CollapsedParcelCardContent(
    parcel: Parcel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    onToggleExpand: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = COLLAPSED_ROTATION,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expand_chevron",
    )
    with(sharedTransitionScope) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParcelImageBox(
                imageUrl = parcel.imageUrl,
                trackingCode = parcel.trackingCode,
                modifier =
                    Modifier
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(key = ParcelPhotoSharedKey(parcel.id)),
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = boundsTransform,
                        ).size(64.dp)
                        .clip(MaterialTheme.shapes.medium),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CollapsedParcelTitle(title = parcel.title, trackingCode = parcel.trackingCode)
                Text(
                    text = parcel.receiverName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StorageCostBadge(storageDays = parcel.storageDays)
            }
            ExpandChevronIcon(rotation = rotation, expanded = false)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpandedParcelCardContent(
    parcel: Parcel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    onToggleExpand: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onDeliverClick: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = EXPANDED_ROTATION,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expand_chevron",
    )
    with(sharedTransitionScope) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ExpandedCardHeader(
                parcel = parcel,
                rotation = rotation,
                onClick = onToggleExpand,
            )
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
                            .sharedElement(
                                sharedContentState = rememberSharedContentState(key = ParcelPhotoSharedKey(parcel.id)),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = boundsTransform,
                            ).fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = parcel.imageUrl.isNotBlank()) {
                                onPhotoClick(parcel.imageUrl)
                            },
                )
                ExpandedParcelDetails(
                    parcel = parcel,
                    onCallPhone = onCallPhone,
                    onDeliverClick = onDeliverClick,
                )
            }
        }
    }
}

@Composable
private fun ExpandedCardHeader(
    parcel: Parcel,
    rotation: Float,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CollapsedParcelTitle(title = parcel.title, trackingCode = parcel.trackingCode)
            StorageCostBadge(storageDays = parcel.storageDays)
        }
        ExpandChevronIcon(rotation = rotation, expanded = true)
    }
}

@Composable
private fun ExpandedParcelDetails(
    parcel: Parcel,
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
    ParcelEventTimeline(parcel = parcel)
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
    rotation: Float,
    expanded: Boolean,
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
        modifier = Modifier.graphicsLayer { rotationZ = rotation },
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
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNotBlank()) {
            val context = LocalContext.current
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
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
    val totalCost = StorageCostFormatter.formatCost(parcel.totalStorageCost, parcel.currency)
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
