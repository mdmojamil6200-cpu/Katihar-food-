package com.example.ui.admin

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ApprovalStatus
import com.example.data.local.CustomerRecordEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.RestaurantEntity
import com.example.ui.components.ApprovalStatusChip
import com.example.ui.components.KatiharFoodBrandBadge
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatOrderDateTime
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.NonVegCrimson
import com.example.ui.theme.VegGreen

@Composable
fun AdminPortalScreen(
    loggedInAdminEmail: String?,
    hasAdminAccount: Boolean,
    allOrders: List<OrderWithItems>,
    allRestaurants: List<RestaurantEntity>,
    allCustomers: List<CustomerRecordEntity>,
    onClaimAdmin: (String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onLoginAdmin: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onLogoutAdmin: () -> Unit,
    onUpdateRestaurantApproval: (Long, String) -> Unit,
    onUpdateOrderStatus: (Long, String, String) -> Unit,
    onSetCustomerBlocked: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (loggedInAdminEmail == null) {
        AdminAuthScreen(
            hasAdminAccount = hasAdminAccount,
            onClaimAdmin = onClaimAdmin,
            onLoginAdmin = onLoginAdmin,
            modifier = modifier
        )
    } else {
        AdminDashboardContent(
            adminEmail = loggedInAdminEmail,
            allOrders = allOrders,
            allRestaurants = allRestaurants,
            allCustomers = allCustomers,
            onLogout = onLogoutAdmin,
            onUpdateRestaurantApproval = onUpdateRestaurantApproval,
            onUpdateOrderStatus = onUpdateOrderStatus,
            onSetCustomerBlocked = onSetCustomerBlocked,
            modifier = modifier
        )
    }
}

@Composable
private fun AdminAuthScreen(
    hasAdminAccount: Boolean,
    onClaimAdmin: (String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onLoginAdmin: (String, String, (Result<Unit>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KatiharFoodBrandBadge(subtitle = "Secure Platform Admin Console")
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = KatiharRed, modifier = Modifier.size(28.dp))
                        Text(
                            text = if (hasAdminAccount) "Admin Sign In" else "First-Time Admin Setup",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Text(
                        text = if (hasAdminAccount)
                            "Restricted to Katihar Food administrators. Sign in to oversee all orders, restaurants, and customers."
                        else
                            "Claim the secure Administrator account for Katihar Food. Your password is salted and hashed before permanent storage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!hasAdminAccount) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMsg = null },
                            label = { Text("Admin Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_claim_name")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMsg = null },
                        label = { Text("Admin Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text(if (hasAdminAccount) "Admin Password" else "Create Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                    )

                    if (errorMsg != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (hasAdminAccount) {
                                onLoginAdmin(email, password) { res ->
                                    res.onFailure { errorMsg = it.message }
                                }
                            } else {
                                onClaimAdmin(name, email, password) { res ->
                                    res.onFailure { errorMsg = it.message }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = KatiharRed)
                    ) {
                        Text(if (hasAdminAccount) "Sign In as Admin" else "Create & Lock Admin Account")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    adminEmail: String,
    allOrders: List<OrderWithItems>,
    allRestaurants: List<RestaurantEntity>,
    allCustomers: List<CustomerRecordEntity>,
    onLogout: () -> Unit,
    onUpdateRestaurantApproval: (Long, String) -> Unit,
    onUpdateOrderStatus: (Long, String, String) -> Unit,
    onSetCustomerBlocked: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = All Orders, 1 = Restaurants, 2 = Customers
    var orderSearch by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }

    val totalRevenue = remember(allOrders) {
        allOrders.filter { it.order.status != OrderStatus.REJECTED }.sumOf { it.order.totalPrice }
    }
    val pendingRestCount = remember(allRestaurants) {
        allRestaurants.count { it.approvalStatus == ApprovalStatus.PENDING }
    }

    val filteredOrders = remember(allOrders, orderSearch, statusFilter) {
        val q = orderSearch.trim().lowercase()
        allOrders.filter { item ->
            val o = item.order
            val matchesStatus = statusFilter == "ALL" || o.status == statusFilter
            val matchesQuery = q.isEmpty() ||
                o.orderCode.lowercase().contains(q) ||
                o.customerName.lowercase().contains(q) ||
                o.customerPhone.lowercase().contains(q) ||
                o.restaurantName.lowercase().contains(q) ||
                o.locality.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    val sortedRestaurants = remember(allRestaurants) {
        allRestaurants.sortedBy {
            when (it.approvalStatus) {
                ApprovalStatus.PENDING -> 0
                ApprovalStatus.APPROVED -> 1
                else -> 2
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = KatiharRed)
                            Text("Katihar Food Admin", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(adminEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Lock Admin", tint = KatiharRed)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminMetricPill("Orders", "${allOrders.size}", Modifier.weight(1f))
                    AdminMetricPill("Revenue", "₹$totalRevenue", Modifier.weight(1f))
                    AdminMetricPill("Pending Rest.", "$pendingRestCount", Modifier.weight(1f))
                }
            }
        }

        TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Orders (${allOrders.size})") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Kitchens (${allRestaurants.size})") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Users (${allCustomers.size})") })
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = orderSearch,
                            onValueChange = { orderSearch = it },
                            label = { Text("Search orders (code, customer, phone, restaurant)") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (orderSearch.isNotEmpty()) {
                                    IconButton(onClick = { orderSearch = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_order_search")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = statusFilter == "ALL",
                                    onClick = { statusFilter = "ALL" },
                                    label = { Text("All") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KatiharRed,
                                        selectedLabelColor = KatiharWhite
                                    )
                                )
                            }
                            items(OrderStatus.allStatuses) { status ->
                                FilterChip(
                                    selected = statusFilter == status,
                                    onClick = { statusFilter = status },
                                    label = { Text(OrderStatus.label(status)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KatiharOrange,
                                        selectedLabelColor = KatiharWhite
                                    )
                                )
                            }
                        }
                    }

                    if (filteredOrders.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No permanent orders match your search.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredOrders, key = { it.order.id }) { item ->
                            AdminOrderCard(
                                orderWithItems = item,
                                onUpdateStatus = { newStatus ->
                                    onUpdateOrderStatus(item.order.id, newStatus, if (newStatus == OrderStatus.REJECTED) "Cancelled by Admin" else "")
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedRestaurants, key = { it.id }) { rest ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rest.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${rest.locality} • Owner: ${rest.ownerName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${rest.ownerEmail} • ${rest.ownerPhone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    ApprovalStatusChip(status = rest.approvalStatus)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (rest.approvalStatus != ApprovalStatus.APPROVED) {
                                        Button(
                                            onClick = { onUpdateRestaurantApproval(rest.id, ApprovalStatus.APPROVED) },
                                            modifier = Modifier.weight(1f).testTag("approve_rest_${rest.id}"),
                                            colors = ButtonDefaults.buttonColors(containerColor = VegGreen)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve")
                                        }
                                    }
                                    if (rest.approvalStatus != ApprovalStatus.REJECTED) {
                                        OutlinedButton(
                                            onClick = { onUpdateRestaurantApproval(rest.id, ApprovalStatus.REJECTED) },
                                            modifier = Modifier.weight(1f).testTag("reject_rest_${rest.id}"),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NonVegCrimson),
                                            border = BorderStroke(1.dp, NonVegCrimson)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject")
                                        }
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
                    if (allCustomers.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No customers recorded yet. Customers appear automatically when they place orders.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(allCustomers, key = { it.id }) { cust ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(cust.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${cust.phone} • ${cust.locality}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${cust.totalOrders} orders • ₹${cust.totalSpent} spent", style = MaterialTheme.typography.labelMedium, color = KatiharRed)
                                    }
                                    OutlinedButton(
                                        onClick = { onSetCustomerBlocked(cust.id, !cust.isBlocked) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = if (cust.isBlocked) VegGreen else NonVegCrimson
                                        )
                                    ) {
                                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (cust.isBlocked) "Unblock" else "Block")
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

@Composable
private fun AdminMetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = KatiharRed, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun AdminOrderCard(
    orderWithItems: OrderWithItems,
    onUpdateStatus: (String) -> Unit
) {
    val order = orderWithItems.order
    var statusMenuOpen by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${order.orderCode} • ${order.restaurantName}", style = MaterialTheme.typography.titleSmall, color = KatiharRed)
                    Text(formatOrderDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OrderStatusChip(status = order.status)
            }
            Text("Customer: ${order.customerName} (${order.customerPhone})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("Address: ${order.deliveryAddress}, ${order.locality}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Items: ${orderWithItems.items.joinToString { "${it.quantity}x ${it.itemName}" }}", style = MaterialTheme.typography.labelMedium)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total ₹${order.totalPrice} • ${order.paymentMethod}", style = MaterialTheme.typography.titleSmall)
                Column {
                    OutlinedButton(onClick = { statusMenuOpen = true }) {
                        Text("Change Status")
                    }
                    DropdownMenu(expanded = statusMenuOpen, onDismissRequest = { statusMenuOpen = false }) {
                        OrderStatus.allStatuses.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(OrderStatus.label(st)) },
                                onClick = {
                                    onUpdateStatus(st)
                                    statusMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
