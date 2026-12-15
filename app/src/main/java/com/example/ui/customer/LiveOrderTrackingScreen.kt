package com.example.ui.customer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.RestaurantEntity
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.VegNonVegBadge
import com.example.ui.components.formatOrderDateTime
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharOrangeLight
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharRedDark
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.NonVegCrimson
import com.example.ui.theme.VegGreen

private data class TrackingMilestone(
    val status: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveOrderTrackingScreen(
    orderWithItems: OrderWithItems?,
    restaurant: RestaurantEntity?,
    onBack: () -> Unit,
    onOrderMore: () -> Unit,
    onViewAllOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Live Order Tracking",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        if (orderWithItems != null) {
                            Text(
                                text = "${orderWithItems.order.orderCode} • Katihar Express",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("tracking_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to orders"
                        )
                    }
                },
                actions = {
                    if (orderWithItems != null && !OrderStatus.isTerminal(orderWithItems.order.status)) {
                        LiveStatusBadge(
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (orderWithItems == null) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = KatiharOrange,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Order not found", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "This order record is unavailable. Check your full order history below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onViewAllOrders,
                        colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                    ) {
                        Text("View All Orders")
                    }
                }
                return@Box
            }

            val order = orderWithItems.order
            val isRejected = order.status == OrderStatus.REJECTED
            val isDelivered = order.status == OrderStatus.DELIVERED
            val targetProgress = OrderStatus.progressFraction(order.status)
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                label = "order_progress"
            )

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Status & Visual Progress Bar Card
                item {
                    TrackingHeroProgressCard(
                        orderCode = order.orderCode,
                        restaurantName = order.restaurantName,
                        restaurantLocality = restaurant?.locality ?: "Katihar City",
                        customerLocality = order.locality,
                        status = order.status,
                        deliveryMins = restaurant?.deliveryTimeMins ?: 30,
                        animatedProgress = animatedProgress,
                        isRejected = isRejected,
                        isDelivered = isDelivered
                    )
                }

                // Rejection Notice OR Vertical Milestone Timeline
                item {
                    if (isRejected) {
                        RejectedOrderNoticeCard(
                            reason = order.rejectionReason,
                            paymentMethod = order.paymentMethod,
                            paymentStatus = order.paymentStatus
                        )
                    } else {
                        LiveMilestoneTimelineCard(
                            status = order.status,
                            createdAt = order.createdAt,
                            updatedAt = order.updatedAt,
                            restaurantName = order.restaurantName,
                            locality = order.locality
                        )
                    }
                }

                // Katihar Delivery Route & Customer/Payment Details
                item {
                    DeliveryAndPaymentSummaryCard(
                        orderWithItems = orderWithItems,
                        restaurant = restaurant
                    )
                }

                // Itemized Order Receipt
                item {
                    OrderReceiptCard(orderWithItems = orderWithItems)
                }

                // Bottom Action Row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onViewAllOrders,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("tracking_all_orders_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, KatiharRed)
                        ) {
                            Text("All Orders", color = KatiharRed, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onOrderMore,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("tracking_order_more_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                        ) {
                            Text("Order More Food", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStatusBadge(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = KatiharRed.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, KatiharRed.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(KatiharRed)
            )
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                color = KatiharRed,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun TrackingHeroProgressCard(
    orderCode: String,
    restaurantName: String,
    restaurantLocality: String,
    customerLocality: String,
    status: String,
    deliveryMins: Int,
    animatedProgress: Float,
    isRejected: Boolean,
    isDelivered: Boolean
) {
    val headerGradient = when {
        isRejected -> listOf(NonVegCrimson, Color(0xFF991B1B))
        isDelivered -> listOf(VegGreen, Color(0xFF0E7452))
        else -> listOf(KatiharRedDark, KatiharRed, KatiharOrange)
    }

    val etaHeadline = when (status) {
        OrderStatus.PLACED -> "~$deliveryMins mins"
        OrderStatus.ACCEPTED -> "~${(deliveryMins - 4).coerceAtLeast(15)} mins"
        OrderStatus.PREPARING -> "~${(deliveryMins - 12).coerceAtLeast(10)} mins"
        OrderStatus.OUT_FOR_DELIVERY -> "Arriving in 5–10 mins"
        OrderStatus.DELIVERED -> "Delivered"
        OrderStatus.REJECTED -> "Cancelled"
        else -> "~$deliveryMins mins"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Gradient Banner Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(headerGradient))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = KatiharWhite.copy(alpha = 0.20f)
                        ) {
                            Text(
                                text = etaHeadline,
                                color = KatiharWhite,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = KatiharWhite
                        ) {
                            Text(
                                text = OrderStatus.label(status),
                                color = when {
                                    isRejected -> NonVegCrimson
                                    isDelivered -> VegGreen
                                    else -> KatiharRed
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = OrderStatus.trackingHeadline(status),
                        style = MaterialTheme.typography.headlineSmall,
                        color = KatiharWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$restaurantName • Order $orderCode",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KatiharWhite.copy(alpha = 0.92f)
                    )
                }
            }

            // Visual Progress Track Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRejected) "Delivery Halted" else "Katihar Delivery Progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isRejected) "Closed" else "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            isRejected -> NonVegCrimson
                            isDelivered -> VegGreen
                            else -> KatiharRed
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Visual Animated Route Bar with Moving Rider Marker
                VisualRouteProgressBar(
                    progress = animatedProgress,
                    status = status,
                    modifier = Modifier.testTag("tracking_progress_bar")
                )

                // Linear M3 progress indicator reinforcement
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = when {
                        isRejected -> NonVegCrimson
                        isDelivered -> VegGreen
                        else -> KatiharRed
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                // Route Endpoints Row (Kitchen -> Customer in Katihar)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = "Restaurant location",
                            tint = KatiharOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = restaurantLocality.substringBefore(","),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Delivery location",
                            tint = VegGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = customerLocality.substringBefore(","),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualRouteProgressBar(
    progress: Float,
    status: String,
    modifier: Modifier = Modifier
) {
    val isRejected = status == OrderStatus.REJECTED
    val isDelivered = status == OrderStatus.DELIVERED
    val activeColor by animateColorAsState(
        targetValue = when {
            isRejected -> NonVegCrimson
            isDelivered -> VegGreen
            else -> KatiharRed
        },
        label = "route_active_color"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceVariant

    val infiniteTransition = rememberInfiniteTransition(label = "rider_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val stepNodes = listOf("Placed", "Accepted", "Cooking", "On Way", "Done")
    val currentStep = OrderStatus.stepIndex(status)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            val totalWidth = maxWidth
            val badgeSize = 36.dp
            val travelWidth = (totalWidth - badgeSize).coerceAtLeast(0.dp)
            val riderOffset = travelWidth * progress.coerceIn(0f, 1f)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                val centerY = size.height / 2f
                val pad = 18.dp.toPx()
                val usableWidth = (size.width - 2 * pad).coerceAtLeast(1f)

                // Inactive Track
                drawLine(
                    color = trackBg,
                    start = Offset(pad, centerY),
                    end = Offset(pad + usableWidth, centerY),
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Active Gradient Progress Track
                val endX = pad + usableWidth * progress.coerceIn(0f, 1f)
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = if (isRejected) {
                            listOf(NonVegCrimson, NonVegCrimson)
                        } else if (isDelivered) {
                            listOf(KatiharOrange, VegGreen)
                        } else {
                            listOf(KatiharOrange, KatiharRed)
                        }
                    ),
                    start = Offset(pad, centerY),
                    end = Offset(endX, centerY),
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // 5 Milestone Dots along Track
                val nodeCount = 5
                for (i in 0 until nodeCount) {
                    val x = pad + usableWidth * (i.toFloat() / (nodeCount - 1))
                    val reached = !isRejected && i <= currentStep
                    drawCircle(
                        color = if (reached) activeColor else trackBg,
                        radius = 6.dp.toPx(),
                        center = Offset(x, centerY)
                    )
                    if (reached) {
                        drawCircle(
                            color = Color.White,
                            radius = 2.5.dp.toPx(),
                            center = Offset(x, centerY)
                        )
                    }
                }
            }

            // Moving Rider / Status Pin
            Box(
                modifier = Modifier
                    .offset(x = riderOffset)
                    .align(Alignment.CenterStart)
                    .size(badgeSize),
                contentAlignment = Alignment.Center
            ) {
                if (!OrderStatus.isTerminal(status)) {
                    Box(
                        modifier = Modifier
                            .size(badgeSize * pulseScale)
                            .clip(CircleShape)
                            .background(activeColor.copy(alpha = 0.22f))
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                        .border(2.dp, KatiharWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val riderIcon = when {
                        isRejected -> Icons.Rounded.Close
                        isDelivered -> Icons.Rounded.CheckCircle
                        status == OrderStatus.OUT_FOR_DELIVERY -> Icons.Rounded.DeliveryDining
                        status == OrderStatus.PREPARING -> Icons.Rounded.SoupKitchen
                        else -> Icons.Rounded.Restaurant
                    }
                    Icon(
                        imageVector = riderIcon,
                        contentDescription = OrderStatus.label(status),
                        tint = KatiharWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Milestone Labels Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stepNodes.forEachIndexed { idx, label ->
                val active = !isRejected && idx == currentStep
                val reached = !isRejected && idx <= currentStep
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                    color = when {
                        isRejected -> MaterialTheme.colorScheme.onSurfaceVariant
                        active -> activeColor
                        reached -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun LiveMilestoneTimelineCard(
    status: String,
    createdAt: Long,
    updatedAt: Long,
    restaurantName: String,
    locality: String
) {
    val milestones = listOf(
        TrackingMilestone(
            status = OrderStatus.PLACED,
            title = "Order Placed",
            description = "Received at $restaurantName in Katihar.",
            icon = Icons.Rounded.Schedule
        ),
        TrackingMilestone(
            status = OrderStatus.ACCEPTED,
            title = "Accepted by Restaurant",
            description = "The kitchen has confirmed your dishes.",
            icon = Icons.Rounded.Check
        ),
        TrackingMilestone(
            status = OrderStatus.PREPARING,
            title = "Preparing Fresh Food",
            description = "Chefs are cooking & packing your meal hot.",
            icon = Icons.Rounded.SoupKitchen
        ),
        TrackingMilestone(
            status = OrderStatus.OUT_FOR_DELIVERY,
            title = "Out for Delivery",
            description = "Rider is heading to $locality.",
            icon = Icons.Rounded.DeliveryDining
        ),
        TrackingMilestone(
            status = OrderStatus.DELIVERED,
            title = "Delivered",
            description = "Handed over safely. Enjoy your meal!",
            icon = Icons.Rounded.CheckCircle
        )
    )
    val currentStep = OrderStatus.stepIndex(status)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Order Timeline",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))

            milestones.forEachIndexed { index, milestone ->
                val reached = index <= currentStep
                val isCurrent = index == currentStep
                val tintColor = when {
                    status == OrderStatus.DELIVERED && reached -> VegGreen
                    isCurrent -> KatiharRed
                    reached -> KatiharOrange
                    else -> MaterialTheme.colorScheme.outline
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (reached) tintColor else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = milestone.icon,
                                contentDescription = milestone.title,
                                tint = if (reached) KatiharWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (index < milestones.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(34.dp)
                                    .background(
                                        if (index < currentStep) tintColor.copy(alpha = 0.7f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (index < milestones.lastIndex) 12.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = milestone.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (index == 0) {
                                Text(
                                    text = formatOrderDateTime(createdAt).substringAfter(", "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else if (isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = KatiharOrangeLight
                                ) {
                                    Text(
                                        text = "Updated ${formatOrderDateTime(updatedAt).substringAfter(", ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KatiharRed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = milestone.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RejectedOrderNoticeCard(
    reason: String,
    paymentMethod: String,
    paymentStatus: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NonVegCrimson.copy(alpha = 0.08f),
        border = BorderStroke(1.5.dp, NonVegCrimson.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NonVegCrimson),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Rejected", tint = KatiharWhite)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Order Could Not Be Accepted",
                    style = MaterialTheme.typography.titleMedium,
                    color = NonVegCrimson,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = reason.ifBlank { "The restaurant was unable to accept this order right now." },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (paymentMethod != PaymentMethod.COD) {
                    Text(
                        text = "Payment Status ($paymentMethod): $paymentStatus. Any online charge is eligible for automatic reversal.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DeliveryAndPaymentSummaryCard(
    orderWithItems: OrderWithItems,
    restaurant: RestaurantEntity?
) {
    val order = orderWithItems.order
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Delivery & Payment Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OrderStatusChip(status = order.status)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KatiharRed, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "Deliver to ${order.customerName}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${order.deliveryAddress}, ${order.locality}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Phone, contentDescription = null, tint = KatiharOrange, modifier = Modifier.size(20.dp))
                Text(
                    text = "Customer: ${order.customerPhone}" +
                        if (restaurant != null) " • Kitchen: ${restaurant.ownerPhone}" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Payments, contentDescription = null, tint = VegGreen, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "${order.paymentMethod} • ${order.paymentStatus}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (order.transactionRef.isNotBlank()) {
                        Text(
                            text = "Txn Ref: ${order.transactionRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderReceiptCard(orderWithItems: OrderWithItems) {
    val order = orderWithItems.order
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Items (${orderWithItems.items.sumOf { it.quantity }})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatOrderDateTime(order.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            orderWithItems.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        VegNonVegBadge(isVeg = item.isVeg, size = 14.dp)
                        Text(
                            text = "${item.quantity} × ${item.itemName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "₹${item.unitPrice * item.quantity}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Item Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${order.subtotal}", style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Katihar Delivery Fee", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${order.deliveryFee}", style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Paid / Payable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "₹${order.totalPrice}",
                    style = MaterialTheme.typography.titleMedium,
                    color = KatiharRed,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
