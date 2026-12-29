package com.tajikmarket.tojikmorket.core.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tajikmarket.tojikmorket.core.common.format.IsoDateFormatter
import com.tajikmarket.tojikmorket.core.designsystem.theme.LocalAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

private const val MAX_VISIBLE_DAY_DOTS = 7
private const val TIMELINE_TRACK_WIDTH_DP = 20
private const val ENDPOINT_DOT_SIZE_DP = 10
private const val DAY_DOT_SIZE_DP = 5
private const val DAY_DOT_ALPHA = 0.45f

@Composable
fun ParcelEventTimeline(
    parcel: Parcel,
    modifier: Modifier = Modifier,
) {
    val languageTag = LocalAppLanguage.current.languageTag
    val isDelivered = parcel.status == ParcelStatus.DELIVERED && !parcel.deliveredAt.isNullOrBlank()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            TimelineEndpointRow(
                bulletColor = MaterialTheme.colorScheme.primary,
                filled = true,
                title = stringResource(R.string.ui_timeline_received),
                dateText = IsoDateFormatter.format(parcel.createdAt, languageTag = languageTag),
                titleColor = MaterialTheme.colorScheme.onSurface,
            )
            TimelineDayDotsRail(storageDays = parcel.storageDays)
            if (isDelivered) {
                TimelineEndpointRow(
                    bulletColor = MaterialTheme.colorScheme.tertiary,
                    filled = true,
                    title = stringResource(R.string.ui_timeline_handed_over),
                    dateText = IsoDateFormatter.format(parcel.deliveredAt.orEmpty(), languageTag = languageTag),
                    titleColor = MaterialTheme.colorScheme.onSurface,
                )
            } else {
                TimelineEndpointRow(
                    bulletColor = MaterialTheme.colorScheme.primary,
                    filled = false,
                    title = stringResource(R.string.ui_timeline_in_storage),
                    dateText = null,
                    titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TimelineEndpointRow(
    bulletColor: Color,
    filled: Boolean,
    title: String,
    dateText: String?,
    titleColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier.width(TIMELINE_TRACK_WIDTH_DP.dp),
            contentAlignment = Alignment.Center,
        ) {
            val dotModifier =
                if (filled) {
                    Modifier.size(ENDPOINT_DOT_SIZE_DP.dp).background(bulletColor, CircleShape)
                } else {
                    Modifier.size(ENDPOINT_DOT_SIZE_DP.dp).border(2.dp, bulletColor, CircleShape)
                }
            Box(modifier = dotModifier)
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
            )
            dateText?.let { date ->
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TimelineDayDotsRail(storageDays: Int) {
    val visibleDays = storageDays.coerceAtLeast(1).coerceAtMost(MAX_VISIBLE_DAY_DOTS)
    val extraDays = (storageDays - MAX_VISIBLE_DAY_DOTS).coerceAtLeast(0)
    val connectorColor = MaterialTheme.colorScheme.outlineVariant
    val dayDotColor = MaterialTheme.colorScheme.primary.copy(alpha = DAY_DOT_ALPHA)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.width(TIMELINE_TRACK_WIDTH_DP.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(visibleDays) {
                Box(modifier = Modifier.width(2.dp).height(6.dp).background(connectorColor))
                Box(modifier = Modifier.size(DAY_DOT_SIZE_DP.dp).background(dayDotColor, CircleShape))
            }
            Box(modifier = Modifier.width(2.dp).height(6.dp).background(connectorColor))
        }
        if (extraDays > 0) {
            Text(
                text = stringResource(R.string.ui_timeline_extra_days, extraDays),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Timeline Held Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Timeline Held Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ParcelEventTimelineHeldPreview() {
    TojikMorketTheme {
        Surface {
            ParcelEventTimeline(
                parcel = previewTimelineParcel(status = ParcelStatus.HELD, storageDays = 3, deliveredAt = null),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Timeline Delivered Long", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun ParcelEventTimelineDeliveredPreview() {
    TojikMorketTheme {
        Surface {
            ParcelEventTimeline(
                parcel =
                    previewTimelineParcel(
                        status = ParcelStatus.DELIVERED,
                        storageDays = 10,
                        deliveredAt = "2026-12-28T14:20:00Z",
                    ),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private fun previewTimelineParcel(
    status: ParcelStatus,
    storageDays: Int,
    deliveredAt: String?,
): Parcel =
    Parcel(
        id = "timeline-preview",
        trackingCode = "PK-74291038",
        title = "iPhone 15 Pro",
        senderName = "Farrukh Rahimov",
        senderPhone = "+992901234567",
        receiverName = "Madina Saidova",
        receiverPhone = "+992935551122",
        imageUrl = "",
        status = status,
        notes = null,
        failedPickupAttempts = 0,
        storageDays = storageDays,
        dailyStorageFee = 10.0,
        totalStorageCost = storageDays * 10.0,
        currency = "TJS",
        createdAt = "2026-12-18T09:30:00Z",
        updatedAt = "2026-12-28T14:20:00Z",
        deliveredAt = deliveredAt,
    )
