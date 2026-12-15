package com.example.ui.restaurant

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ApprovalStatus
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.RestaurantEntity
import com.example.ui.components.ApprovalStatusChip
import com.example.ui.components.FoodArtworkImage
import com.example.ui.components.KatiharFoodBrandBadge
import com.example.ui.components.KatiharLocalities
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.VegNonVegBadge
import com.example.ui.components.formatOrderDateTime
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.NonVegCrimson
import com.example.ui.theme.VegGreen

@Composable
fun RestaurantPortalScreen(
    loggedInRestaurant: RestaurantEntity?,
    allRestaurants: List<RestaurantEntity>,
    partnerOrders: List<OrderWithItems>,
    partnerMenuItems: List<MenuItemEntity>,
    onLogin: (String, String, (Result<RestaurantEntity>) -> Unit) -> Unit,
    onRegister: (
        name: String, cuisine: String, locality: String, ownerName: String,
        email: String, phone: String, password: String, deliveryTimeMins: Int,
        deliveryFee: Int, imageKey: String, onResult: (Result<RestaurantEntity>) -> Unit
    ) -> Unit,
    onClaimPassword: (Long, String, (Result<RestaurantEntity>) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onToggleOpen: (Long, Boolean) -> Unit,
    onUpdateOrderStatus: (Long, Long, String, String) -> Unit,
    onSaveMenuItem: (
        restaurantId: Long, itemId: Long?, name: String, desc: String, category: String,
        price: Int, isVeg: Boolean, isAvailable: Boolean, isBestseller: Boolean,
        imageKey: String, onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onToggleMenuAvailability: (Long, Long, Boolean) -> Unit,
    onDeleteMenuItem: (Long, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (loggedInRestaurant == null) {
        RestaurantAuthScreen(
            unclaimedRestaurants = allRestaurants.filter { it.passwordHash.isBlank() },
            onLogin = onLogin,
            onRegister = onRegister,
            onClaimPassword = onClaimPassword,
            modifier = modifier
        )
    } else {
        RestaurantDashboardContent(
            restaurant = loggedInRestaurant,
            orders = partnerOrders,
            menuItems = partnerMenuItems,
            onLogout = onLogout,
            onToggleOpen = { onToggleOpen(loggedInRestaurant.id, it) },
            onUpdateOrderStatus = { orderId, status, reason ->
                onUpdateOrderStatus(orderId, loggedInRestaurant.id, status, reason)
            },
            onSaveMenuItem = { itemId, name, desc, cat, price, veg, avail, best, img, cb ->
                onSaveMenuItem(loggedInRestaurant.id, itemId, name, desc, cat, price, veg, avail, best, img, cb)
            },
            onToggleMenuAvailability = { itemId, avail ->
                onToggleMenuAvailability(itemId, loggedInRestaurant.id, avail)
            },
            onDeleteMenuItem = { itemId ->
                onDeleteMenuItem(itemId, loggedInRestaurant.id)
            },
            modifier = modifier
        )
    }
}

@Composable
private fun RestaurantAuthScreen(
    unclaimedRestaurants: List<RestaurantEntity>,
    onLogin: (String, String, (Result<RestaurantEntity>) -> Unit) -> Unit,
    onRegister: (
        name: String, cuisine: String, locality: String, ownerName: String,
        email: String, phone: String, password: String, deliveryTimeMins: Int,
        deliveryFee: Int, imageKey: String, onResult: (Result<RestaurantEntity>) -> Unit
    ) -> Unit,
    onClaimPassword: (Long, String, (Result<RestaurantEntity>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Register, 2 = Claim Seeded
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Register fields
    var regName by remember { mutableStateOf("") }
    var regCuisine by remember { mutableStateOf("") }
    var regLocality by remember { mutableStateOf("Mangal Bazar, Katihar") }
    var regOwner by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regImageKey by remember { mutableStateOf("thali") }

    // Claim fields
    var selectedClaimId by remember(unclaimedRestaurants) {
        mutableStateOf(unclaimedRestaurants.firstOrNull()?.id)
    }
    var claimPassword by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KatiharFoodBrandBadge(subtitle = "Restaurant Partner Portal")
        }

        item {
            TabRow(selectedTabIndex = modeTab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = modeTab == 0, onClick = { modeTab = 0; errorMsg = null }, text = { Text("Partner Login") })
                Tab(selected = modeTab == 1, onClick = { modeTab = 1; errorMsg = null }, text = { Text("Register Kitchen") })
                if (unclaimedRestaurants.isNotEmpty()) {
                    Tab(selected = modeTab == 2, onClick = { modeTab = 2; errorMsg = null }, text = { Text("Claim Demo") })
                }
            }
        }

        if (errorMsg != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        when (modeTab) {
            0 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Sign In to Your Restaurant", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "View and manage ONLY your restaurant's orders, menu prices, and availability.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; errorMsg = null },
                                label = { Text("Partner Email") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("partner_login_email")
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; errorMsg = null },
                                label = { Text("Password") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth().testTag("partner_login_password")
                            )
                            Button(
                                onClick = {
                                    onLogin(email, password) { res ->
                                        res.onFailure { errorMsg = it.message }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("partner_login_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                            ) {
                                Text("Sign In to Dashboard")
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Register Your Katihar Kitchen", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "New restaurants require Admin approval before appearing on the Customer homepage.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text("Restaurant Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("partner_reg_name")
                            )
                            OutlinedTextField(
                                value = regCuisine,
                                onValueChange = { regCuisine = it },
                                label = { Text("Cuisines (e.g. Biryani • North Indian)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Katihar Locality", style = MaterialTheme.typography.labelMedium)
                            KatiharLocalities.areas.drop(1).take(6).chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { area ->
                                        FilterChip(
                                            selected = regLocality == area,
                                            onClick = { regLocality = area },
                                            label = { Text(area.substringBefore(",")) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = regOwner,
                                onValueChange = { regOwner = it },
                                label = { Text("Owner Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text("Partner Login Email") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("partner_reg_email")
                            )
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text("Owner Phone Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text("Create Password (min 4 chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("partner_reg_password")
                            )
                            Text("Cover Style", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("thali" to "Thali", "biryani" to "Biryani", "snacks" to "Snacks").forEach { (key, label) ->
                                    FilterChip(
                                        selected = regImageKey == key,
                                        onClick = { regImageKey = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    onRegister(
                                        regName, regCuisine, regLocality, regOwner,
                                        regEmail, regPhone, regPassword, 25, 20, regImageKey
                                    ) { res ->
                                        res.onFailure { errorMsg = it.message }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("partner_register_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = KatiharOrange)
                            ) {
                                Text("Create Partner Account")
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Claim a Pre-Loaded Katihar Restaurant", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Set an owner password for one of the seeded Katihar restaurants to manage its live dashboard.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            unclaimedRestaurants.forEach { rest ->
                                val selected = selectedClaimId == rest.id
                                Surface(
                                    onClick = { selectedClaimId = rest.id },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (selected) KatiharRed else MaterialTheme.colorScheme.outline),
                                    color = if (selected) KatiharRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rest.name, style = MaterialTheme.typography.titleSmall)
                                            Text("${rest.ownerEmail} • ${rest.locality}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        ApprovalStatusChip(status = rest.approvalStatus)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = claimPassword,
                                onValueChange = { claimPassword = it; errorMsg = null },
                                label = { Text("Set Partner Password (min 4 chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("partner_claim_password")
                            )
                            Button(
                                onClick = {
                                    val id = selectedClaimId ?: return@Button
                                    onClaimPassword(id, claimPassword) { res ->
                                        res.onFailure { errorMsg = it.message }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("partner_claim_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                            ) {
                                Text("Claim & Open Dashboard")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantDashboardContent(
    restaurant: RestaurantEntity,
    orders: List<OrderWithItems>,
    menuItems: List<MenuItemEntity>,
    onLogout: () -> Unit,
    onToggleOpen: (Boolean) -> Unit,
    onUpdateOrderStatus: (Long, String, String) -> Unit,
    onSaveMenuItem: (
        itemId: Long?, name: String, desc: String, category: String,
        price: Int, isVeg: Boolean, isAvailable: Boolean, isBestseller: Boolean,
        imageKey: String, onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onToggleMenuAvailability: (Long, Boolean) -> Unit,
    onDeleteMenuItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Active Orders, 1 = Menu Manager, 2 = Previous Orders
    var editingItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showAddMenuDialog by remember { mutableStateOf(false) }
    var rejectingOrder by remember { mutableStateOf<OrderWithItems?>(null) }

    val activeOrders = remember(orders) { orders.filter { !OrderStatus.isTerminal(it.order.status) } }
    val pastOrders = remember(orders) { orders.filter { OrderStatus.isTerminal(it.order.status) } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (activeTab == 1) {
                FloatingActionButton(
                    onClick = { editingItem = null; showAddMenuDialog = true },
                    containerColor = KatiharRed,
                    contentColor = KatiharWhite,
                    modifier = Modifier.testTag("add_menu_item_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Menu Item")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Partner Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = KatiharRed)
                                Text(restaurant.name, style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                "${restaurant.locality} • ${restaurant.ownerEmail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onLogout, modifier = Modifier.testTag("partner_logout_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = KatiharRed)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ApprovalStatusChip(status = restaurant.approvalStatus)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (restaurant.isOpen) "Kitchen Open" else "Kitchen Closed",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (restaurant.isOpen) VegGreen else NonVegCrimson
                            )
                            Switch(
                                checked = restaurant.isOpen,
                                onCheckedChange = onToggleOpen,
                                colors = SwitchDefaults.colors(checkedThumbColor = KatiharWhite, checkedTrackColor = VegGreen)
                            )
                        }
                    }

                    if (restaurant.approvalStatus != ApprovalStatus.APPROVED) {
                        Surface(
                            color = KatiharOrange.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (restaurant.approvalStatus == ApprovalStatus.PENDING)
                                    "Pending Admin Approval: You can set up your menu now; once Admin approves, customers in Katihar can order."
                                else
                                    "Your listing is currently Rejected/Suspended by Admin.",
                                style = MaterialTheme.typography.labelMedium,
                                color = KatiharOrange,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Live (${activeOrders.size})") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Menu (${menuItems.size})") })
                Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("History (${pastOrders.size})") })
            }

            when (activeTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeOrders.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No incoming active orders for ${restaurant.name} right now. Orders placed for your restaurant appear here immediately.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                }
                            }
                        } else {
                            items(activeOrders, key = { it.order.id }) { item ->
                                PartnerOrderCard(
                                    orderWithItems = item,
                                    onAccept = { onUpdateOrderStatus(item.order.id, OrderStatus.ACCEPTED, "") },
                                    onReject = { rejectingOrder = item },
                                    onAdvanceStatus = { next -> onUpdateOrderStatus(item.order.id, next, "") }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(menuItems, key = { it.id }) { dish ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FoodArtworkImage(
                                        imageKey = dish.imageKey,
                                        contentDescription = dish.name,
                                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            VegNonVegBadge(isVeg = dish.isVeg, size = 14.dp)
                                            Text(dish.name, style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text("${dish.category} • ₹${dish.price}", style = MaterialTheme.typography.bodyMedium, color = KatiharRed, fontWeight = FontWeight.Bold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                if (dish.isAvailable) "In Stock" else "Unavailable",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (dish.isAvailable) VegGreen else NonVegCrimson
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Switch(
                                                checked = dish.isAvailable,
                                                onCheckedChange = { onToggleMenuAvailability(dish.id, it) }
                                            )
                                        }
                                    }
                                    Column {
                                        IconButton(onClick = { editingItem = dish; showAddMenuDialog = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Dish", tint = KatiharOrange)
                                        }
                                        IconButton(onClick = { onDeleteMenuItem(dish.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Dish", tint = NonVegCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (pastOrders.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No completed or rejected orders yet. All previous orders are permanently stored here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                }
                            }
                        } else {
                            items(pastOrders, key = { it.order.id }) { item ->
                                PartnerOrderCard(
                                    orderWithItems = item,
                                    onAccept = {},
                                    onReject = {},
                                    onAdvanceStatus = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMenuDialog) {
        MenuEditorDialog(
            initialItem = editingItem,
            onDismiss = { showAddMenuDialog = false },
            onSave = { name, desc, cat, price, veg, avail, best, imgKey, onError ->
                onSaveMenuItem(editingItem?.id, name, desc, cat, price, veg, avail, best, imgKey) { res ->
                    res.onSuccess { showAddMenuDialog = false }
                        .onFailure { onError(it.message ?: "Failed to save dish") }
                }
            }
        )
    }

    rejectingOrder?.let { target ->
        var reason by remember { mutableStateOf("Item currently unavailable in kitchen") }
        AlertDialog(
            onDismissRequest = { rejectingOrder = null },
            title = { Text("Reject Order ${target.order.orderCode}?") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for customer") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateOrderStatus(target.order.id, OrderStatus.REJECTED, reason)
                        rejectingOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NonVegCrimson)
                ) { Text("Reject Order") }
            },
            dismissButton = {
                TextButton(onClick = { rejectingOrder = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PartnerOrderCard(
    orderWithItems: OrderWithItems,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onAdvanceStatus: (String) -> Unit
) {
    val order = orderWithItems.order
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("${order.orderCode} • ₹${order.totalPrice}", style = MaterialTheme.typography.titleMedium, color = KatiharRed)
                    Text(formatOrderDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OrderStatusChip(status = order.status)
            }

            Text(
                text = "Customer: ${order.customerName} (${order.customerPhone})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Address: ${order.deliveryAddress}, ${order.locality}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Payment: ${order.paymentMethod} • ${order.paymentStatus}",
                style = MaterialTheme.typography.labelMedium,
                color = KatiharOrange
            )

            HorizontalDivider()
            orderWithItems.items.forEach { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${line.quantity}x ${line.itemName}", style = MaterialTheme.typography.bodyMedium)
                    Text("₹${line.unitPrice * line.quantity}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (order.status == OrderStatus.PLACED) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NonVegCrimson),
                        border = BorderStroke(1.dp, NonVegCrimson)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reject")
                    }
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = VegGreen)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Accept")
                    }
                }
            } else if (!OrderStatus.isTerminal(order.status)) {
                val (nextStatus, nextLabel) = when (order.status) {
                    OrderStatus.ACCEPTED -> OrderStatus.PREPARING to "Mark Preparing"
                    OrderStatus.PREPARING -> OrderStatus.OUT_FOR_DELIVERY to "Out for Delivery"
                    OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED to "Mark Delivered"
                    else -> OrderStatus.DELIVERED to "Complete"
                }
                Button(
                    onClick = { onAdvanceStatus(nextStatus) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = KatiharOrange)
                ) {
                    Text(nextLabel)
                }
            }
        }
    }
}

@Composable
private fun MenuEditorDialog(
    initialItem: MenuItemEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String, desc: String, category: String, price: Int,
        isVeg: Boolean, isAvailable: Boolean, isBestseller: Boolean,
        imageKey: String, onError: (String) -> Unit
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var desc by remember { mutableStateOf(initialItem?.description ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Main Course") }
    var priceText by remember { mutableStateOf(initialItem?.price?.toString() ?: "") }
    var isVeg by remember { mutableStateOf(initialItem?.isVeg ?: true) }
    var isAvailable by remember { mutableStateOf(initialItem?.isAvailable ?: true) }
    var isBestseller by remember { mutableStateOf(initialItem?.isBestseller ?: false) }
    var imageKey by remember { mutableStateOf(initialItem?.imageKey ?: "thali") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageKey = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, tint = KatiharRed)
                Text(if (initialItem == null) "Add Menu Item" else "Edit Menu Item")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Dish Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isVeg,
                        onClick = { isVeg = !isVeg },
                        label = { Text(if (isVeg) "Pure Veg" else "Non-Veg") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VegGreen.copy(alpha = 0.16f),
                            selectedLabelColor = VegGreen
                        )
                    )
                    FilterChip(
                        selected = isBestseller,
                        onClick = { isBestseller = !isBestseller },
                        label = { Text("Bestseller") }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Available for Order")
                    Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("thali", "biryani", "snacks").forEach { preset ->
                        FilterChip(selected = imageKey == preset, onClick = { imageKey = preset }, label = { Text(preset.replaceFirstChar { it.uppercase() }) })
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Dish Photo from Gallery")
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toIntOrNull() ?: 0
                    onSave(name, desc, category, price, isVeg, isAvailable, isBestseller, imageKey) {
                        errorMsg = it
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
            ) { Text("Save Dish") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
