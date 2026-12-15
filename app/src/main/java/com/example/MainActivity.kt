package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.KatiharFoodDatabase
import com.example.data.local.OrderStatus
import com.example.data.local.SessionPreferences
import com.example.data.repository.KatiharFoodRepository
import com.example.ui.admin.AdminPortalScreen
import com.example.ui.customer.CartCheckoutScreen
import com.example.ui.customer.CustomerHomeScreen
import com.example.ui.customer.CustomerOrdersScreen
import com.example.ui.customer.LiveOrderTrackingScreen
import com.example.ui.customer.ReplaceCartDialog
import com.example.ui.customer.RestaurantMenuScreen
import com.example.ui.restaurant.RestaurantPortalScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.KatiharFoodTheme
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.viewmodel.KatiharFoodViewModel
import kotlinx.coroutines.launch

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    FOOD("Food", Icons.Rounded.Fastfood, Icons.Outlined.Fastfood, "nav_food"),
    ORDERS("Orders", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, "nav_orders"),
    PARTNER("Partner", Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_partner"),
    ADMIN("Admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin"),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatiharFoodTheme {
                KatiharFoodApp()
            }
        }
    }
}

@Composable
fun KatiharFoodApp() {
    val viewModel: KatiharFoodViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = KatiharFoodDatabase.getInstance(app)
                val prefs = SessionPreferences(app)
                KatiharFoodViewModel(KatiharFoodRepository(db, prefs))
            }
        }
    )

    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val approvedRestaurants by viewModel.approvedRestaurants.collectAsStateWithLifecycle()
    val allRestaurants by viewModel.allRestaurants.collectAsStateWithLifecycle()
    val allMenuItems by viewModel.allMenuItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val vegOnly by viewModel.vegOnlyFilter.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val activeTrackedOrder by viewModel.activeTrackedOrder.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val customerLookupPhone by viewModel.customerLookupPhone.collectAsStateWithLifecycle()
    val loggedInRestaurant by viewModel.loggedInRestaurant.collectAsStateWithLifecycle()
    val partnerOrders by viewModel.partnerOrders.collectAsStateWithLifecycle()
    val partnerMenuItems by viewModel.partnerMenuItems.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val hasAdminAccount by viewModel.hasAdminAccount.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.FOOD) }
    var selectedRestaurantId by remember { mutableStateOf<Long?>(null) }
    var showCheckoutScreen by remember { mutableStateOf(false) }
    var trackingOrderId by remember { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val activeCustomerOrderCount = remember(customerOrders) {
        customerOrders.count { !OrderStatus.isTerminal(it.order.status) }
    }

    val selectedRestaurant = remember(selectedRestaurantId, approvedRestaurants) {
        approvedRestaurants.firstOrNull { it.id == selectedRestaurantId }
    }

    val trackedOrderWithItems = remember(trackingOrderId, allOrders, activeTrackedOrder) {
        val id = trackingOrderId
        if (id == null) null
        else allOrders.firstOrNull { it.order.id == id } ?: activeTrackedOrder?.takeIf { it.order.id == id }
    }
    val trackedOrderRestaurant = remember(trackedOrderWithItems, allRestaurants) {
        val restId = trackedOrderWithItems?.order?.restaurantId
        if (restId == null) null else allRestaurants.firstOrNull { it.id == restId }
    }

    if (showCheckoutScreen) {
        CartCheckoutScreen(
            cartState = cartState,
            sessionState = sessionState,
            onBack = { showCheckoutScreen = false },
            onAddItem = viewModel::addToCart,
            onDecrementItem = viewModel::decrementCartItem,
            onPlaceOrder = { name, phone, address, locality, paymentMethod, onError ->
                viewModel.placeOrder(
                    customerName = name,
                    customerPhone = phone,
                    deliveryAddress = address,
                    locality = locality,
                    paymentMethod = paymentMethod,
                    onSuccess = { newOrderId ->
                        showCheckoutScreen = false
                        selectedRestaurantId = null
                        currentTab = AppTab.ORDERS
                        trackingOrderId = newOrderId
                        scope.launch {
                            snackbarHostState.showSnackbar("Order placed! Live tracking started.")
                        }
                    },
                    onError = onError
                )
            }
        )
    } else if (trackingOrderId != null) {
        LiveOrderTrackingScreen(
            orderWithItems = trackedOrderWithItems,
            restaurant = trackedOrderRestaurant,
            onBack = { trackingOrderId = null },
            onOrderMore = {
                trackingOrderId = null
                selectedRestaurantId = null
                currentTab = AppTab.FOOD
            },
            onViewAllOrders = {
                trackingOrderId = null
                currentTab = AppTab.ORDERS
            }
        )
    } else if (selectedRestaurant != null && currentTab == AppTab.FOOD) {
        val menuForRestaurant = remember(allMenuItems, selectedRestaurant.id) {
            allMenuItems.filter { it.restaurantId == selectedRestaurant.id }
        }
        RestaurantMenuScreen(
            restaurant = selectedRestaurant,
            menuItems = menuForRestaurant,
            cartState = cartState,
            onBack = { selectedRestaurantId = null },
            onAddItem = viewModel::addToCart,
            onDecrementItem = viewModel::decrementCartItem,
            onOpenCart = { showCheckoutScreen = true }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        activeOrderCount = activeCustomerOrderCount
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = KatiharRed,
                                    selectedTextColor = KatiharRed,
                                    indicatorColor = KatiharOrange.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            TabIconWithBadge(
                                                tab = tab,
                                                selected = selected,
                                                activeOrderCount = activeCustomerOrderCount
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                maxLines = 1,
                                                softWrap = false,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = KatiharRed,
                                            selectedTextColor = KatiharRed,
                                            indicatorColor = KatiharOrange.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)

                        when (currentTab) {
                            AppTab.FOOD -> CustomerHomeScreen(
                                restaurants = approvedRestaurants,
                                allMenuItems = allMenuItems,
                                selectedLocality = sessionState.selectedLocality,
                                searchQuery = searchQuery,
                                vegOnly = vegOnly,
                                selectedCategory = selectedCategory,
                                cartState = cartState,
                                activeOrder = activeTrackedOrder,
                                onLocalityChange = viewModel::setSelectedLocality,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onToggleVegOnly = viewModel::toggleVegOnly,
                                onSelectCategory = viewModel::selectCategoryFilter,
                                onOpenRestaurant = { selectedRestaurantId = it.id },
                                onAddFoodItem = viewModel::addToCart,
                                onDecrementFoodItem = viewModel::decrementCartItem,
                                onOpenCart = { showCheckoutScreen = true },
                                onTrackOrder = { orderId -> trackingOrderId = orderId },
                                onOpenSettings = { currentTab = AppTab.SETTINGS },
                                modifier = contentModifier
                            )

                            AppTab.ORDERS -> CustomerOrdersScreen(
                                orders = customerOrders,
                                phoneFilter = customerLookupPhone,
                                onPhoneFilterChange = viewModel::updateCustomerLookupPhone,
                                onTrackOrder = { orderId -> trackingOrderId = orderId },
                                modifier = contentModifier
                            )

                            AppTab.PARTNER -> RestaurantPortalScreen(
                                loggedInRestaurant = loggedInRestaurant,
                                allRestaurants = allRestaurants,
                                partnerOrders = partnerOrders,
                                partnerMenuItems = partnerMenuItems,
                                onLogin = viewModel::loginRestaurantPartner,
                                onRegister = viewModel::registerRestaurantPartner,
                                onClaimPassword = viewModel::claimRestaurantPartnerPassword,
                                onLogout = viewModel::logoutRestaurantPartner,
                                onToggleOpen = viewModel::toggleRestaurantOpen,
                                onUpdateOrderStatus = viewModel::updatePartnerOrderStatus,
                                onSaveMenuItem = viewModel::saveMenuItem,
                                onToggleMenuAvailability = viewModel::toggleMenuItemAvailability,
                                onDeleteMenuItem = viewModel::deleteMenuItem,
                                modifier = contentModifier
                            )

                            AppTab.ADMIN -> AdminPortalScreen(
                                loggedInAdminEmail = sessionState.loggedInAdminEmail,
                                hasAdminAccount = hasAdminAccount,
                                allOrders = allOrders,
                                allRestaurants = allRestaurants,
                                allCustomers = allCustomers,
                                onClaimAdmin = viewModel::claimAdminAccount,
                                onLoginAdmin = viewModel::loginAdmin,
                                onLogoutAdmin = viewModel::logoutAdmin,
                                onUpdateRestaurantApproval = viewModel::updateRestaurantApproval,
                                onUpdateOrderStatus = viewModel::updateAdminOrderStatus,
                                onSetCustomerBlocked = viewModel::setCustomerBlocked,
                                modifier = contentModifier
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                sessionState = sessionState,
                                loggedInRestaurant = loggedInRestaurant,
                                onSelectLocality = viewModel::setSelectedLocality,
                                onSaveHostedApkUrl = viewModel::saveHostedApkUrl,
                                onClearGuestProfile = viewModel::clearGuestCheckoutProfile,
                                onLogoutPartner = viewModel::logoutRestaurantPartner,
                                onLogoutAdmin = viewModel::logoutAdmin,
                                onLogoutAll = viewModel::logoutAllSessions,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingReplace = cartState.pendingReplaceItem
    if (pendingReplace != null && cartState.restaurant != null) {
        ReplaceCartDialog(
            currentRestaurantName = cartState.restaurant!!.name,
            newRestaurantName = pendingReplace.first.name,
            onConfirm = viewModel::confirmReplaceCart,
            onDismiss = viewModel::dismissReplaceCart
        )
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    activeOrderCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == AppTab.ORDERS && activeOrderCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = KatiharRed) {
                    Text("$activeOrderCount")
                }
            }
        ) {
            Icon(icon, contentDescription = tab.label)
        }
    } else {
        Icon(icon, contentDescription = tab.label)
    }
}
