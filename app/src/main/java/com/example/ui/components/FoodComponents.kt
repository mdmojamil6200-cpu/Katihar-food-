package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ApprovalStatus
import com.example.data.local.OrderStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.NonVegCrimson
import com.example.ui.theme.VegGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object KatiharLocalities {
    val areas = listOf(
        "All Katihar",
        "Mangal Bazar, Katihar",
        "Mirchaibari, Katihar",
        "Sahid Chowk, Katihar",
        "Station Road, Katihar",
        "Binodpur, Katihar",
        "Bara Bazar, Katihar",
        "Tingachhia, Katihar",
        "Durgapur, Katihar"
    )
}

fun formatOrderDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

@Composable
fun FoodArtworkImage(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (imageKey.startsWith("content://") || imageKey.startsWith("file://")) {
        AsyncImage(
            model = Uri.parse(imageKey),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val resId = when (imageKey) {
            "hero" -> R.drawable.img_hero_katihar
            "biryani" -> R.drawable.img_biryani_feast
            "snacks" -> R.drawable.img_street_snacks
            else -> R.drawable.img_thali_paneer
        }
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun KatiharFoodBrandBadge(
    modifier: Modifier = Modifier,
    subtitle: String = "Katihar City • Bihar"
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(KatiharRed, KatiharOrange))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Katihar Food Logo",
                tint = KatiharWhite,
                modifier = Modifier.size(24.dp)
            )
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "KATIHAR ",
                    style = MaterialTheme.typography.titleLarge,
                    color = KatiharRed,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "FOOD",
                    style = MaterialTheme.typography.titleLarge,
                    color = KatiharOrange,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VegNonVegBadge(
    isVeg: Boolean,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val badgeColor = if (isVeg) VegGreen else NonVegCrimson
    Box(
        modifier = modifier
            .size(size)
            .border(1.5.dp, badgeColor, RoundedCornerShape(4.dp))
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(badgeColor)
        )
    }
}

@Composable
fun OrderStatusChip(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatus.PLACED -> KatiharOrange.copy(alpha = 0.14f) to KatiharOrange
        OrderStatus.ACCEPTED -> InfoBlue.copy(alpha = 0.14f) to InfoBlue
        OrderStatus.PREPARING -> AmberGold.copy(alpha = 0.18f) to Color(0xFFB45309)
        OrderStatus.OUT_FOR_DELIVERY -> KatiharRed.copy(alpha = 0.14f) to KatiharRed
        OrderStatus.DELIVERED -> VegGreen.copy(alpha = 0.15f) to VegGreen
        OrderStatus.REJECTED -> NonVegCrimson.copy(alpha = 0.15f) to NonVegCrimson
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = OrderStatus.label(status),
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ApprovalStatusChip(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ApprovalStatus.APPROVED -> VegGreen.copy(alpha = 0.15f) to VegGreen
        ApprovalStatus.PENDING -> AmberGold.copy(alpha = 0.18f) to Color(0xFFB45309)
        ApprovalStatus.REJECTED -> NonVegCrimson.copy(alpha = 0.15f) to NonVegCrimson
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LiveOrderStepper(
    status: String,
    rejectionReason: String = "",
    modifier: Modifier = Modifier
) {
    if (status == OrderStatus.REJECTED) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = NonVegCrimson.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NonVegCrimson.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Rejected", tint = NonVegCrimson)
                Column {
                    Text(
                        text = "Order Rejected",
                        style = MaterialTheme.typography.titleSmall,
                        color = NonVegCrimson
                    )
                    if (rejectionReason.isNotBlank()) {
                        Text(
                            text = rejectionReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        return
    }

    val steps = listOf(
        OrderStatus.PLACED to "Placed",
        OrderStatus.ACCEPTED to "Accepted",
        OrderStatus.PREPARING to "Cooking",
        OrderStatus.OUT_FOR_DELIVERY to "On Way",
        OrderStatus.DELIVERED to "Delivered"
    )
    val currentIndex = steps.indexOfFirst { it.first == status }.coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, (_, label) ->
            val reached = index <= currentIndex
            val active = index == currentIndex
            val color = when {
                status == OrderStatus.DELIVERED -> VegGreen
                active -> KatiharRed
                reached -> KatiharOrange
                else -> MaterialTheme.colorScheme.outline
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (reached) color else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (index) {
                        0 -> Icons.Rounded.Schedule
                        1, 2 -> Icons.Rounded.Restaurant
                        3 -> Icons.Rounded.DeliveryDining
                        else -> Icons.Rounded.CheckCircle
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (reached) KatiharWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) color else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}
