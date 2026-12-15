package com.example.ui.customer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.RestaurantEntity
import com.example.ui.components.FoodArtworkImage
import com.example.ui.components.KatiharFoodBrandBadge
import com.example.ui.components.KatiharLocalities
import com.example.ui.components.LiveOrderStepper
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.VegNonVegBadge
import com.example.ui.components.formatOrderDateTime
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.VegGreen
import com.example.ui.viewmodel.CartState

@Composable
fun CustomerHomeScreen(
    restaurants: List<RestaurantEntity>,
    allMenuItems: List<MenuItemEntity>,
    selectedLocality: String,
    searchQuery: String,
    vegOnly: Boolean,
    selectedCategory: String,
    cartState: CartState,
    activeOrder: OrderWithItems?,
    onLocalityChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleVegOnly: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenRestaurant: (RestaurantEntity) -> Unit,
    onAddFoodItem: (RestaurantEntity, MenuItemEntity) -> Unit,
    onDecrementFoodItem: (Long) -> Unit,
    onOpenCart: () -> Unit,
    onTrackOrder: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localityDropdownExpanded by remember { mutableStateOf(false) }

    val categories = remember {
        listOf("All", "Biryani", "Thali", "Bihari Special", "Main Course", "Snacks & Momos", "Chinese")
    }

    val restaurantMap = remember(restaurants) { restaurants.associateBy { it.id } }

    val filteredRestaurants = remember(restaurants, allMenuItems, selectedLocality, searchQuery, vegOnly, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        restaurants.filter { rest ->
            val matchesLocality = selectedLocality == "All Katihar" ||
                rest.locality.contains(selectedLocality.substringBefore(","), ignoreCase = true)
            val restMenu = allMenuItems.filter { it.restaurantId == rest.id }
            val matchesCategory = selectedCategory == "All" ||
                restMenu.any { it.category.equals(selectedCategory, ignoreCase = true) }
            val matchesVeg = !vegOnly || restMenu.any { it.isVeg }
            val matchesQuery = q.isEmpty() ||
                rest.name.lowercase().contains(q) ||
                rest.cuisine.lowercase().contains(q) ||
                rest.locality.lowercase().contains(q) ||
                restMenu.any { it.name.lowercase().contains(q) || it.category.lowercase().contains(q) }
            matchesLocality && matchesCategory && matchesVeg && matchesQuery
        }
    }

    val matchingDishes = remember(allMenuItems, restaurantMap, searchQuery, vegOnly, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty() && selectedCategory == "All") {
            emptyList()
        } else {
            allMenuItems.filter { item ->
                val rest = restaurantMap[item.restaurantId] ?: return@filter false
                val matchesQ = q.isEmpty() || item.name.lowercase().contains(q) || item.description.lowercase().contains(q)
                val matchesCat = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
                val matchesVeg = !vegOnly || item.isVeg
                matchesQ && matchesCat && matchesVeg && item.isAvailable && rest.isOpen
            }.take(8)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cartState.totalCount > 0) 96.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KatiharFoodBrandBadge(
                            subtitle = "Delivering across Katihar",
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box {
                                Surface(
                                    onClick = { localityDropdownExpanded = true },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.testTag("locality_selector_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocationOn,
                                            contentDescription = "Katihar Area",
                                            tint = KatiharRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = selectedLocality.substringBefore(","),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1
                                        )
                                        Icon(
                                            Icons.Rounded.ArrowDropDown,
                                            contentDescription = "Select Area",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = localityDropdownExpanded,
                                    onDismissRequest = { localityDropdownExpanded = false }
                                ) {
                                    KatiharLocalities.areas.forEach { area ->
                                        DropdownMenuItem(
                                            text = { Text(area) },
                                            onClick = {
                                                onLocalityChange(area)
                                                localityDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = onOpenSettings,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp).testTag("home_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = "Open Settings",
                                        tint = KatiharRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_search_input"),
                        placeholder = { Text("Search biryani, litti chokha, momos, restaurants...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = KatiharRed)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear Search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = KatiharRed,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }

            // Hero Banner
            if (searchQuery.isBlank()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(176.dp),
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            FoodArtworkImage(
                                imageKey = "hero",
                                contentDescription = "Katihar Food Featured Spread",
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xE6B71C2B),
                                                Color(0x99FF6B00),
                                                Color(0x33000000)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = KatiharWhite.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "KATIHAR EXPRESS • NO LOGIN NEEDED",
                                        color = KatiharWhite,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Craving Fresh Food\nin Katihar City?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = KatiharWhite
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Hot biryani, thalis & street snacks in 20–30 mins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = KatiharWhite.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Active Order Banner if user recently placed one
            if (activeOrder != null && !OrderStatus.isTerminal(activeOrder.order.status)) {
                item {
                    val bannerProgress by animateFloatAsState(
                        targetValue = OrderStatus.progressFraction(activeOrder.order.status),
                        label = "home_banner_progress"
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onTrackOrder(activeOrder.order.id) }
                            .testTag("home_live_order_banner"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, KatiharOrange)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Live Order • ${activeOrder.order.orderCode}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KatiharRed
                                )
                                OrderStatusChip(status = activeOrder.order.status)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeOrder.order.restaurantName} • ₹${activeOrder.order.totalPrice}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = KatiharRed.copy(alpha = 0.10f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Track Live",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KatiharRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Track live order",
                                            tint = KatiharRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { bannerProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = KatiharRed,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            LiveOrderStepper(
                                status = activeOrder.order.status,
                                rejectionReason = activeOrder.order.rejectionReason
                            )
                        }
                    }
                }
            }

            // Category & Veg Filters
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = vegOnly,
                            onClick = onToggleVegOnly,
                            label = { Text("Pure Veg") },
                            leadingIcon = { VegNonVegBadge(isVeg = true, size = 14.dp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VegGreen.copy(alpha = 0.16f),
                                selectedLabelColor = VegGreen
                            ),
                            modifier = Modifier.testTag("veg_only_chip")
                        )
                    }
                    items(categories) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KatiharRed,
                                selectedLabelColor = KatiharWhite
                            )
                        )
                    }
                }
            }

            // Matching Food Items section when searching or filtering category
            if (matchingDishes.isNotEmpty()) {
                item {
                    Text(
                        text = "Dishes Matching Your Craving (${matchingDishes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(matchingDishes, key = { "dish_${it.id}" }) { dish ->
                    val rest = restaurantMap[dish.restaurantId]
                    if (rest != null) {
                        val qty = cartState.items[dish.id]?.quantity ?: 0
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenRestaurant(rest) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FoodArtworkImage(
                                    imageKey = dish.imageKey,
                                    contentDescription = dish.name,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        VegNonVegBadge(isVeg = dish.isVeg, size = 14.dp)
                                        Text(
                                            text = dish.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${rest.name} • ₹${dish.price}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (qty == 0) {
                                    Button(
                                        onClick = { onAddFoodItem(rest, dish) },
                                        colors = ButtonDefaults.buttonColors(containerColor = KatiharRed),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("ADD")
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(KatiharRed)
                                    ) {
                                        IconButton(onClick = { onDecrementFoodItem(dish.id) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = KatiharWhite, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "$qty",
                                            color = KatiharWhite,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        IconButton(onClick = { onAddFoodItem(rest, dish) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = KatiharWhite, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Nearby Katihar Restaurants Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Restaurants in Katihar (${filteredRestaurants.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            if (filteredRestaurants.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = KatiharOrange,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("No restaurants match this filter", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Try switching locality to 'All Katihar' or clearing your search.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredRestaurants, key = { it.id }) { rest ->
                    RestaurantShowcaseCard(
                        restaurant = rest,
                        onClick = { onOpenRestaurant(rest) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("restaurant_card_${rest.id}")
                    )
                }
            }
        }

        // Sticky Floating Cart Bar
        AnimatedVisibility(
            visible = cartState.totalCount > 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Surface(
                onClick = onOpenCart,
                shape = RoundedCornerShape(18.dp),
                color = KatiharRed,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_cart_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(KatiharWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = "Cart", tint = KatiharWhite, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(
                                text = "${cartState.totalCount} item${if (cartState.totalCount > 1) "s" else ""} | ₹${cartState.subtotal}",
                                color = KatiharWhite,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "From ${cartState.restaurant?.name.orEmpty()}",
                                color = KatiharWhite.copy(alpha = 0.88f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("View Cart", color = KatiharWhite, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = KatiharWhite, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantShowcaseCard(
    restaurant: RestaurantEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
            ) {
                FoodArtworkImage(
                    imageKey = restaurant.imageKey,
                    contentDescription = restaurant.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x99000000))
                            )
                        )
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(50),
                    color = if (restaurant.isOpen) KatiharWhite.copy(alpha = 0.94f) else Color(0xDD1C1917)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.DeliveryDining,
                            contentDescription = null,
                            tint = if (restaurant.isOpen) KatiharOrange else Color.LightGray,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (restaurant.isOpen) "${restaurant.deliveryTimeMins} mins • ₹${restaurant.deliveryFee} delivery" else "Currently Closed",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (restaurant.isOpen) Color(0xFF1C1917) else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = VegGreen
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = String.format("%.1f", restaurant.rating),
                            color = KatiharWhite,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = "Rating",
                            tint = KatiharWhite,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = restaurant.cuisine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = KatiharRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${restaurant.locality} • Min order ₹${restaurant.minOrder}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerOrdersScreen(
    orders: List<OrderWithItems>,
    phoneFilter: String,
    onPhoneFilterChange: (String) -> Unit,
    onTrackOrder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KatiharFoodBrandBadge(subtitle = "Live Order Tracking & Permanent History")
        }

        item {
            OutlinedTextField(
                value = phoneFilter,
                onValueChange = onPhoneFilterChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_order_phone_filter"),
                label = { Text("Filter by your mobile number (optional)") },
                placeholder = { Text("Enter phone used during guest checkout") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    if (phoneFilter.isNotEmpty()) {
                        IconButton(onClick = { onPhoneFilterChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear filter")
                        }
                    }
                }
            )
        }

        if (orders.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = KatiharOrange,
                            modifier = Modifier.size(44.dp)
                        )
                        Text("No orders placed yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Browse Katihar restaurants and place your first order without signing in.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(orders, key = { it.order.id }) { item ->
                CustomerOrderCard(
                    orderWithItems = item,
                    onTrackOrder = { onTrackOrder(item.order.id) }
                )
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    orderWithItems: OrderWithItems,
    onTrackOrder: () -> Unit
) {
    val order = orderWithItems.order
    val isActive = !OrderStatus.isTerminal(order.status)
    val cardProgress by animateFloatAsState(
        targetValue = OrderStatus.progressFraction(order.status),
        label = "order_card_progress"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTrackOrder),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (isActive) BorderStroke(1.dp, KatiharOrange.copy(alpha = 0.65f)) else null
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.restaurantName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${order.orderCode} • ${formatOrderDateTime(order.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OrderStatusChip(status = order.status)
            }

            if (order.status != OrderStatus.REJECTED) {
                LinearProgressIndicator(
                    progress = { cardProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (order.status == OrderStatus.DELIVERED) VegGreen else KatiharRed,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            LiveOrderStepper(status = order.status, rejectionReason = order.rejectionReason)

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            orderWithItems.items.forEach { line ->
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
                        VegNonVegBadge(isVeg = line.isVeg, size = 13.dp)
                        Text(
                            text = "${line.quantity}x ${line.itemName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "₹${line.unitPrice * line.quantity}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${order.paymentMethod} (${order.paymentStatus})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Deliver to: ${order.customerName}, ${order.deliveryAddress}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "₹${order.totalPrice}",
                    style = MaterialTheme.typography.titleMedium,
                    color = KatiharRed,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Button(
                onClick = onTrackOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("track_order_button_${order.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) KatiharRed else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isActive) KatiharWhite else MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Text(
                    text = if (isActive) "Open Live Tracking & Progress" else "View Order Status & Receipt",
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
