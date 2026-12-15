package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomerRecordEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.RestaurantEntity
import com.example.data.local.SessionState
import com.example.data.repository.CartLineItem
import com.example.data.repository.KatiharFoodRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PortalRole {
    CUSTOMER,
    RESTAURANT,
    ADMIN
}

data class CartState(
    val restaurant: RestaurantEntity? = null,
    val items: Map<Long, CartLineItem> = emptyMap(),
    val pendingReplaceItem: Pair<RestaurantEntity, MenuItemEntity>? = null
) {
    val totalCount: Int get() = items.values.sumOf { it.quantity }
    val subtotal: Int get() = items.values.sumOf { it.menuItem.price * it.quantity }
    val deliveryFee: Int get() = if (items.isEmpty()) 0 else (restaurant?.deliveryFee ?: 0)
    val grandTotal: Int get() = subtotal + deliveryFee
}

@OptIn(ExperimentalCoroutinesApi::class)
class KatiharFoodViewModel(
    private val repository: KatiharFoodRepository
) : ViewModel() {

    private val _selectedRole = MutableStateFlow(PortalRole.CUSTOMER)
    val selectedRole: StateFlow<PortalRole> = _selectedRole.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _vegOnlyFilter = MutableStateFlow(false)
    val vegOnlyFilter: StateFlow<Boolean> = _vegOnlyFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState.asStateFlow()

    private val _activeTrackedOrderId = MutableStateFlow<Long?>(null)
    val activeTrackedOrderId: StateFlow<Long?> = _activeTrackedOrderId.asStateFlow()

    private val _customerLookupPhone = MutableStateFlow("")
    val customerLookupPhone: StateFlow<String> = _customerLookupPhone.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    val sessionState: StateFlow<SessionState> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState())

    val approvedRestaurants: StateFlow<List<RestaurantEntity>> = repository.approvedRestaurantsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRestaurants: StateFlow<List<RestaurantEntity>> = repository.allRestaurantsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMenuItems: StateFlow<List<MenuItemEntity>> = repository.allMenuItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderWithItems>> = repository.allOrdersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<CustomerRecordEntity>> = repository.allCustomersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hasAdminAccount: StateFlow<Boolean> = repository.hasAdminAccountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val loggedInRestaurant: StateFlow<RestaurantEntity?> = sessionState
        .flatMapLatest { session ->
            val id = session.loggedInRestaurantId
            if (id == null) flowOf(null) else repository.observeRestaurantById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val partnerMenuItems: StateFlow<List<MenuItemEntity>> = sessionState
        .flatMapLatest { session ->
            val id = session.loggedInRestaurantId
            if (id == null) flowOf(emptyList()) else repository.observeMenuForRestaurant(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val partnerOrders: StateFlow<List<OrderWithItems>> = sessionState
        .flatMapLatest { session ->
            val id = session.loggedInRestaurantId
            if (id == null) flowOf(emptyList()) else repository.observeOrdersForRestaurant(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTrackedOrder: StateFlow<OrderWithItems?> = _activeTrackedOrderId
        .flatMapLatest { orderId ->
            if (orderId == null) flowOf(null) else repository.observeOrderById(orderId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Orders visible on Customer "My Orders" tab without login:
    // filters by entered/last phone if present, or shows all orders placed on this device
    val customerOrders: StateFlow<List<OrderWithItems>> = combine(
        allOrders,
        _customerLookupPhone,
        sessionState
    ) { orders, lookupPhone, session ->
        val phoneFilter = lookupPhone.ifBlank { session.lastCustomerPhone }.filter { it.isDigit() }
        if (phoneFilter.length >= 4) {
            orders.filter { it.order.customerPhone.contains(phoneFilter) }
        } else {
            orders
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun selectRole(role: PortalRole) {
        _selectedRole.value = role
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleVegOnly() {
        _vegOnlyFilter.update { !it }
    }

    fun selectCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun setSelectedLocality(locality: String) {
        viewModelScope.launch {
            repository.setSelectedLocality(locality)
        }
    }

    fun updateCustomerLookupPhone(phone: String) {
        _customerLookupPhone.value = phone
    }

    fun setActiveTrackedOrder(orderId: Long?) {
        _activeTrackedOrderId.value = orderId
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    // --- Cart Operations ---
    fun addToCart(restaurant: RestaurantEntity, item: MenuItemEntity) {
        if (!restaurant.isOpen) {
            _bannerMessage.value = "${restaurant.name} is currently closed"
            return
        }
        if (!item.isAvailable) {
            _bannerMessage.value = "${item.name} is currently unavailable"
            return
        }
        _cartState.update { state ->
            val currentRest = state.restaurant
            if (currentRest != null && currentRest.id != restaurant.id && state.items.isNotEmpty()) {
                state.copy(pendingReplaceItem = restaurant to item)
            } else {
                val existing = state.items[item.id]
                val updated = state.items.toMutableMap()
                updated[item.id] = CartLineItem(item, (existing?.quantity ?: 0) + 1)
                state.copy(restaurant = restaurant, items = updated, pendingReplaceItem = null)
            }
        }
    }

    fun confirmReplaceCart() {
        _cartState.update { state ->
            val pending = state.pendingReplaceItem ?: return@update state
            CartState(
                restaurant = pending.first,
                items = mapOf(pending.second.id to CartLineItem(pending.second, 1)),
                pendingReplaceItem = null
            )
        }
    }

    fun dismissReplaceCart() {
        _cartState.update { it.copy(pendingReplaceItem = null) }
    }

    fun decrementCartItem(itemId: Long) {
        _cartState.update { state ->
            val existing = state.items[itemId] ?: return@update state
            val updated = state.items.toMutableMap()
            if (existing.quantity <= 1) {
                updated.remove(itemId)
            } else {
                updated[itemId] = existing.copy(quantity = existing.quantity - 1)
            }
            state.copy(
                restaurant = if (updated.isEmpty()) null else state.restaurant,
                items = updated
            )
        }
    }

    fun clearCart() {
        _cartState.value = CartState()
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        locality: String,
        paymentMethod: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentCart = _cartState.value
        val restaurant = currentCart.restaurant ?: run {
            onError("Your cart is empty")
            return
        }
        viewModelScope.launch {
            val result = repository.placeOrder(
                restaurant = restaurant,
                cartItems = currentCart.items.values.toList(),
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                locality = locality,
                paymentMethod = paymentMethod
            )
            result.onSuccess { created ->
                clearCart()
                _activeTrackedOrderId.value = created.order.id
                _customerLookupPhone.value = created.order.customerPhone
                onSuccess(created.order.id)
            }.onFailure { err ->
                onError(err.message ?: "Unable to place order")
            }
        }
    }

    // --- Restaurant Partner Operations ---
    fun registerRestaurantPartner(
        name: String,
        cuisine: String,
        locality: String,
        ownerName: String,
        email: String,
        phone: String,
        password: String,
        deliveryTimeMins: Int,
        deliveryFee: Int,
        imageKey: String,
        onResult: (Result<RestaurantEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.registerRestaurantPartner(
                name, cuisine, locality, ownerName, email, phone, password,
                deliveryTimeMins, deliveryFee, imageKey
            )
            onResult(res)
        }
    }

    fun loginRestaurantPartner(email: String, password: String, onResult: (Result<RestaurantEntity>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.loginRestaurantPartner(email, password))
        }
    }

    fun claimRestaurantPartnerPassword(restaurantId: Long, password: String, onResult: (Result<RestaurantEntity>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.claimRestaurantPartnerPassword(restaurantId, password))
        }
    }

    fun logoutRestaurantPartner() {
        viewModelScope.launch { repository.logoutRestaurantPartner() }
    }

    fun toggleRestaurantOpen(restaurantId: Long, isOpen: Boolean) {
        viewModelScope.launch { repository.updateRestaurantOpenStatus(restaurantId, isOpen) }
    }

    fun updatePartnerOrderStatus(orderId: Long, restaurantId: Long, status: String, reason: String = "") {
        viewModelScope.launch {
            repository.updateOrderStatusByRestaurant(orderId, restaurantId, status, reason)
        }
    }

    fun saveMenuItem(
        restaurantId: Long,
        itemId: Long?,
        name: String,
        description: String,
        category: String,
        price: Int,
        isVeg: Boolean,
        isAvailable: Boolean,
        isBestseller: Boolean,
        imageKey: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.saveMenuItem(
                restaurantId, itemId, name, description, category, price,
                isVeg, isAvailable, isBestseller, imageKey
            )
            onResult(res)
        }
    }

    fun toggleMenuItemAvailability(itemId: Long, restaurantId: Long, available: Boolean) {
        viewModelScope.launch {
            repository.toggleMenuItemAvailability(itemId, restaurantId, available)
        }
    }

    fun deleteMenuItem(itemId: Long, restaurantId: Long) {
        viewModelScope.launch {
            repository.deleteMenuItem(itemId, restaurantId)
        }
    }

    // --- Admin Operations ---
    fun claimAdminAccount(name: String, email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.claimAdminAccount(name, email, password)
            onResult(res.map { })
        }
    }

    fun loginAdmin(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.loginAdmin(email, password)
            onResult(res.map { })
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch { repository.logoutAdmin() }
    }

    fun updateRestaurantApproval(restaurantId: Long, status: String) {
        viewModelScope.launch { repository.updateRestaurantApproval(restaurantId, status) }
    }

    fun updateAdminOrderStatus(orderId: Long, status: String, reason: String = "") {
        viewModelScope.launch { repository.updateOrderStatusByAdmin(orderId, status, reason) }
    }

    fun setCustomerBlocked(customerId: Long, blocked: Boolean) {
        viewModelScope.launch { repository.setCustomerBlocked(customerId, blocked) }
    }

    fun clearGuestCheckoutProfile() {
        viewModelScope.launch {
            repository.clearGuestCheckoutProfile()
            _customerLookupPhone.value = ""
            _bannerMessage.value = "Saved checkout info cleared"
        }
    }

    fun logoutAllSessions() {
        viewModelScope.launch {
            repository.logoutAllSessions()
            _customerLookupPhone.value = ""
            _activeTrackedOrderId.value = null
            _bannerMessage.value = "All sessions logged out safely"
        }
    }

    fun saveHostedApkUrl(url: String) {
        val clean = url.trim()
        if (clean.isNotEmpty() && !clean.startsWith("https://") && !clean.startsWith("http://")) {
            _bannerMessage.value = "Enter a valid http:// or https:// APK link"
            return
        }
        viewModelScope.launch {
            repository.saveHostedApkUrl(clean)
            _bannerMessage.value = if (clean.isEmpty()) "Custom APK link cleared" else "Direct APK link saved"
        }
    }
}
