package com.example.ui.customer

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.MenuItemEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.RestaurantEntity
import com.example.data.local.SessionState
import com.example.ui.components.FoodArtworkImage
import com.example.ui.components.KatiharLocalities
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.VegGreen
import com.example.ui.viewmodel.CartState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantMenuScreen(
    restaurant: RestaurantEntity,
    menuItems: List<MenuItemEntity>,
    cartState: CartState,
    onBack: () -> Unit,
    onAddItem: (RestaurantEntity, MenuItemEntity) -> Unit,
    onDecrementItem: (Long) -> Unit,
    onOpenCart: () -> Unit
) {
    BackHandler(onBack = onBack)

    var vegOnly by remember { mutableStateOf(false) }
    val filteredMenu = remember(menuItems, vegOnly) {
        if (vegOnly) menuItems.filter { it.isVeg } else menuItems
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(restaurant.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("menu_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (cartState.totalCount > 0) {
                Surface(
                    onClick = onOpenCart,
                    color = KatiharRed,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_view_cart_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${cartState.totalCount} item${if (cartState.totalCount > 1) "s" else ""} added",
                                color = KatiharWhite,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Subtotal ₹${cartState.subtotal} + ₹${cartState.deliveryFee} delivery",
                                color = KatiharWhite.copy(alpha = 0.88f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = KatiharWhite)
                            Spacer(Modifier.width(6.dp))
                            Text("Checkout", color = KatiharWhite, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        FoodArtworkImage(
                            imageKey = restaurant.imageKey,
                            contentDescription = restaurant.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(restaurant.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                                Surface(shape = RoundedCornerShape(10.dp), color = VegGreen) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(String.format("%.1f", restaurant.rating), color = KatiharWhite, style = MaterialTheme.typography.labelMedium)
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = KatiharWhite, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            Text(restaurant.cuisine, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KatiharRed, modifier = Modifier.size(15.dp))
                                    Text(restaurant.locality, style = MaterialTheme.typography.labelMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.DeliveryDining, contentDescription = null, tint = KatiharOrange, modifier = Modifier.size(15.dp))
                                    Text("${restaurant.deliveryTimeMins} mins • ₹${restaurant.deliveryFee}", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Full Menu (${filteredMenu.size})", style = MaterialTheme.typography.titleLarge)
                    FilterChip(
                        selected = vegOnly,
                        onClick = { vegOnly = !vegOnly },
                        label = { Text("Veg Only") },
                        leadingIcon = { VegNonVegBadge(isVeg = true, size = 13.dp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VegGreen.copy(alpha = 0.16f),
                            selectedLabelColor = VegGreen
                        )
                    )
                }
            }

            items(filteredMenu, key = { it.id }) { item ->
                val qty = cartState.items[item.id]?.quantity ?: 0
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VegNonVegBadge(isVeg = item.isVeg, size = 15.dp)
                                if (item.isBestseller) {
                                    Surface(
                                        color = KatiharOrange.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Bestseller",
                                            color = KatiharOrange,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("₹${item.price}", style = MaterialTheme.typography.titleSmall, color = KatiharRed)
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FoodArtworkImage(
                                imageKey = item.imageKey,
                                contentDescription = item.name,
                                modifier = Modifier
                                    .size(94.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            if (!item.isAvailable) {
                                Text("Out of stock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            } else if (qty == 0) {
                                Button(
                                    onClick = { onAddItem(restaurant, item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = KatiharRed),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("add_item_${item.id}")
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
                                    IconButton(onClick = { onDecrementItem(item.id) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = KatiharWhite, modifier = Modifier.size(16.dp))
                                    }
                                    Text("$qty", color = KatiharWhite, style = MaterialTheme.typography.labelLarge)
                                    IconButton(onClick = { onAddItem(restaurant, item) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = KatiharWhite, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    cartState: CartState,
    sessionState: SessionState,
    onBack: () -> Unit,
    onAddItem: (RestaurantEntity, MenuItemEntity) -> Unit,
    onDecrementItem: (Long) -> Unit,
    onPlaceOrder: (
        name: String,
        phone: String,
        address: String,
        locality: String,
        paymentMethod: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var customerName by remember { mutableStateOf(sessionState.lastCustomerName) }
    var customerPhone by remember { mutableStateOf(sessionState.lastCustomerPhone) }
    var deliveryAddress by remember { mutableStateOf(sessionState.lastCustomerAddress) }
    var locality by remember {
        mutableStateOf(
            if (sessionState.selectedLocality == "All Katihar") "Mangal Bazar, Katihar" else sessionState.selectedLocality
        )
    }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.COD) }
    var upiId by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val restaurant = cartState.restaurant

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout • No Login Required") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (restaurant == null || cartState.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = KatiharOrange, modifier = Modifier.size(56.dp))
                    Text("Your Katihar Food cart is empty", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)) {
                        Text("Browse Restaurants")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Order from ${restaurant.name}", style = MaterialTheme.typography.titleMedium, color = KatiharRed)
                            cartState.items.values.forEach { line ->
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
                                        VegNonVegBadge(isVeg = line.menuItem.isVeg, size = 14.dp)
                                        Column {
                                            Text(line.menuItem.name, style = MaterialTheme.typography.bodyLarge)
                                            Text("₹${line.menuItem.price} each", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(KatiharRed.copy(alpha = 0.1f))
                                        ) {
                                            IconButton(onClick = { onDecrementItem(line.menuItem.id) }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = KatiharRed, modifier = Modifier.size(16.dp))
                                            }
                                            Text("${line.quantity}", style = MaterialTheme.typography.labelLarge, color = KatiharRed)
                                            IconButton(onClick = { onAddItem(restaurant, line.menuItem) }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = KatiharRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text("₹${line.menuItem.price * line.quantity}", style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Item Subtotal", style = MaterialTheme.typography.bodyMedium)
                                Text("₹${cartState.subtotal}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Katihar Delivery Fee", style = MaterialTheme.typography.bodyMedium)
                                Text("₹${cartState.deliveryFee}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Grand Total", style = MaterialTheme.typography.titleMedium)
                                Text("₹${cartState.grandTotal}", style = MaterialTheme.typography.titleLarge, color = KatiharRed)
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Delivery Details in Katihar", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it; errorMessage = null },
                                label = { Text("Your Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                            )
                            OutlinedTextField(
                                value = customerPhone,
                                onValueChange = { customerPhone = it; errorMessage = null },
                                label = { Text("10-Digit Mobile Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                            )
                            Text("Select Katihar Area", style = MaterialTheme.typography.labelMedium)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                KatiharLocalities.areas.drop(1).chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { area ->
                                            val selected = locality == area
                                            FilterChip(
                                                selected = selected,
                                                onClick = { locality = area },
                                                label = { Text(area.substringBefore(","), maxLines = 1) },
                                                modifier = Modifier.weight(1f),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = KatiharOrange,
                                                    selectedLabelColor = KatiharWhite
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = deliveryAddress,
                                onValueChange = { deliveryAddress = it; errorMessage = null },
                                label = { Text("House / Flat / Landmark in Katihar") },
                                placeholder = { Text("e.g. Near Durga Mandir, Ward 14, Katihar") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                            val methods = listOf(
                                Triple(PaymentMethod.COD, "Pay cash or UPI when food arrives", Icons.Rounded.Payments),
                                Triple(PaymentMethod.UPI, "Instant GPay / PhonePe / Paytm UPI", Icons.Rounded.AccountBalanceWallet),
                                Triple(PaymentMethod.CARD, "Visa / Mastercard / RuPay Online", Icons.Rounded.CreditCard)
                            )
                            methods.forEach { (method, desc, icon) ->
                                val selected = selectedPayment == method
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPayment = method },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) KatiharRed else MaterialTheme.colorScheme.outline
                                    ),
                                    color = if (selected) KatiharRed.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selectedPayment = method },
                                            colors = RadioButtonDefaults.colors(selectedColor = KatiharRed)
                                        )
                                        Icon(icon, contentDescription = null, tint = KatiharOrange)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(method, style = MaterialTheme.typography.titleSmall)
                                            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }

                            if (selectedPayment == PaymentMethod.UPI) {
                                OutlinedTextField(
                                    value = upiId,
                                    onValueChange = { upiId = it },
                                    label = { Text("UPI ID (optional, e.g. name@okaxis)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            onPlaceOrder(
                                customerName,
                                customerPhone,
                                deliveryAddress,
                                locality,
                                selectedPayment
                            ) { err -> errorMessage = err }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                    ) {
                        Text(
                            text = "Place Order • ₹${cartState.grandTotal}",
                            style = MaterialTheme.typography.titleMedium,
                            color = KatiharWhite
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun ReplaceCartDialog(
    currentRestaurantName: String,
    newRestaurantName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Replace cart items?") },
        text = {
            Text("Your cart contains dishes from $currentRestaurantName. Clear it and add dishes from $newRestaurantName instead?")
        },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)) {
                Text("Replace Cart")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Current")
            }
        }
    )
}
