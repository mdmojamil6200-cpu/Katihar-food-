package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AdminAccountEntity
import com.example.data.local.ApprovalStatus
import com.example.data.local.CustomerRecordEntity
import com.example.data.local.KatiharFoodDatabase
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.RestaurantEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.util.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

data class CartLineItem(
    val menuItem: MenuItemEntity,
    val quantity: Int
)

class KatiharFoodRepository(
    private val db: KatiharFoodDatabase,
    private val prefs: SessionPreferences
) {
    private val restaurantDao = db.restaurantDao()
    private val menuItemDao = db.menuItemDao()
    private val orderDao = db.orderDao()
    private val customerDao = db.customerDao()
    private val adminDao = db.adminDao()

    val sessionFlow: Flow<SessionState> = prefs.sessionFlow
    val approvedRestaurantsFlow: Flow<List<RestaurantEntity>> = restaurantDao.observeApprovedRestaurants()
    val allRestaurantsFlow: Flow<List<RestaurantEntity>> = restaurantDao.observeAllRestaurants()
    val allMenuItemsFlow: Flow<List<MenuItemEntity>> = menuItemDao.observeAllMenuItems()
    val allOrdersFlow: Flow<List<OrderWithItems>> = orderDao.observeAllOrdersWithItems()
    val allCustomersFlow: Flow<List<CustomerRecordEntity>> = customerDao.observeAllCustomers()
    val hasAdminAccountFlow: Flow<Boolean> = adminDao.observeHasAdmin()

    fun observeRestaurantById(restaurantId: Long): Flow<RestaurantEntity?> =
        restaurantDao.observeRestaurantById(restaurantId)

    fun observeMenuForRestaurant(restaurantId: Long): Flow<List<MenuItemEntity>> =
        menuItemDao.observeMenuForRestaurant(restaurantId)

    fun observeOrdersForRestaurant(restaurantId: Long): Flow<List<OrderWithItems>> =
        orderDao.observeOrdersForRestaurant(restaurantId)

    fun observeOrdersForCustomerPhone(phone: String): Flow<List<OrderWithItems>> =
        orderDao.observeOrdersForCustomerPhone(phone)

    fun observeOrderById(orderId: Long): Flow<OrderWithItems?> =
        orderDao.observeOrderById(orderId)

    suspend fun ensureSeedData() {
        if (restaurantDao.countRestaurants() > 0) return
        db.withTransaction {
            if (restaurantDao.countRestaurants() > 0) return@withTransaction

            val seededRestaurants = listOf(
                RestaurantEntity(
                    name = "Mithila Zaika",
                    cuisine = "North Indian • Bihari Thali • Paneer",
                    locality = "Mangal Bazar, Katihar",
                    rating = 4.6,
                    deliveryTimeMins = 25,
                    deliveryFee = 20,
                    minOrder = 99,
                    imageKey = "thali",
                    ownerName = "Rakesh Jha",
                    ownerEmail = "mithila@katiharfood.in",
                    ownerPhone = "9835011223",
                    approvalStatus = ApprovalStatus.APPROVED,
                    isOpen = true
                ),
                RestaurantEntity(
                    name = "Mirchaibari Biryani House",
                    cuisine = "Hyderabadi Biryani • Kebabs • Rolls",
                    locality = "Mirchaibari, Katihar",
                    rating = 4.5,
                    deliveryTimeMins = 30,
                    deliveryFee = 25,
                    minOrder = 149,
                    imageKey = "biryani",
                    ownerName = "Tariq Alam",
                    ownerEmail = "biryani@katiharfood.in",
                    ownerPhone = "9431223344",
                    approvalStatus = ApprovalStatus.APPROVED,
                    isOpen = true
                ),
                RestaurantEntity(
                    name = "Sahid Chowk Rasoi",
                    cuisine = "Pure Veg • Dal Makhani • Tandoori",
                    locality = "Sahid Chowk, Katihar",
                    rating = 4.4,
                    deliveryTimeMins = 22,
                    deliveryFee = 15,
                    minOrder = 79,
                    imageKey = "hero",
                    ownerName = "Sunita Devi",
                    ownerEmail = "rasoi@katiharfood.in",
                    ownerPhone = "9934556677",
                    approvalStatus = ApprovalStatus.APPROVED,
                    isOpen = true
                ),
                RestaurantEntity(
                    name = "Kosi Street & Momo Hub",
                    cuisine = "Momos • Chinese • Samosa & Chaat",
                    locality = "Station Road, Katihar",
                    rating = 4.3,
                    deliveryTimeMins = 20,
                    deliveryFee = 20,
                    minOrder = 69,
                    imageKey = "snacks",
                    ownerName = "Vikram Mandal",
                    ownerEmail = "kosi@katiharfood.in",
                    ownerPhone = "9708112299",
                    approvalStatus = ApprovalStatus.APPROVED,
                    isOpen = true
                ),
                RestaurantEntity(
                    name = "Binodpur Spice Junction",
                    cuisine = "Biryani • Curry • Family Combos",
                    locality = "Binodpur, Katihar",
                    rating = 4.2,
                    deliveryTimeMins = 35,
                    deliveryFee = 30,
                    minOrder = 129,
                    imageKey = "biryani",
                    ownerName = "Amit Kumar",
                    ownerEmail = "binodpur@katiharfood.in",
                    ownerPhone = "9123445566",
                    approvalStatus = ApprovalStatus.PENDING,
                    isOpen = true
                )
            )

            val ids = restaurantDao.insertRestaurants(seededRestaurants)
            val mithilaId = ids[0]
            val biryaniId = ids[1]
            val rasoiId = ids[2]
            val kosiId = ids[3]
            val binodpurId = ids[4]

            val menuItems = listOf(
                // Mithila Zaika
                MenuItemEntity(restaurantId = mithilaId, name = "Katihar Special Veg Thali", description = "Paneer masala, dal fry, jeera rice, 2 butter roti, raita & gulab jamun", category = "Thali", price = 199, isVeg = true, isBestseller = true, imageKey = "thali"),
                MenuItemEntity(restaurantId = mithilaId, name = "Paneer Butter Masala", description = "Soft malai paneer cubes simmered in rich tomato-cashew gravy", category = "Main Course", price = 210, isVeg = true, isBestseller = true, imageKey = "thali"),
                MenuItemEntity(restaurantId = mithilaId, name = "Bihari Litti Chokha Platter", description = "4 desi ghee roasted litti served with smoky baingan-aloo chokha & green chutney", category = "Bihari Special", price = 120, isVeg = true, isBestseller = true, imageKey = "snacks"),
                MenuItemEntity(restaurantId = mithilaId, name = "Butter Garlic Naan (2 Pcs)", description = "Tandoor baked soft naan brushed with butter and roasted garlic", category = "Breads", price = 75, isVeg = true, isBestseller = false, imageKey = "thali"),
                MenuItemEntity(restaurantId = mithilaId, name = "Dal Tadka & Jeera Rice Bowl", description = "Aromatic basmati jeera rice paired with yellow lentil tadka", category = "Combos", price = 149, isVeg = true, isBestseller = false, imageKey = "thali"),

                // Mirchaibari Biryani House
                MenuItemEntity(restaurantId = biryaniId, name = "Royal Chicken Dum Biryani", description = "Long-grain saffron basmati slow-cooked on dum with tender chicken, egg & raita", category = "Biryani", price = 249, isVeg = false, isBestseller = true, imageKey = "biryani"),
                MenuItemEntity(restaurantId = biryaniId, name = "Mutton Handi Biryani", description = "Katihar's favorite spiced mutton dum biryani cooked in earthen pot", category = "Biryani", price = 329, isVeg = false, isBestseller = true, imageKey = "biryani"),
                MenuItemEntity(restaurantId = biryaniId, name = "Chicken Seekh Kebab Roll", description = "Char-grilled chicken seekh wrapped in flaky laccha paratha with mint mayo", category = "Rolls", price = 139, isVeg = false, isBestseller = false, imageKey = "snacks"),
                MenuItemEntity(restaurantId = biryaniId, name = "Paneer Tikka Dum Biryani", description = "Smoky tandoori paneer layered with fragrant masala biryani rice", category = "Biryani", price = 219, isVeg = true, isBestseller = false, imageKey = "biryani"),

                // Sahid Chowk Rasoi
                MenuItemEntity(restaurantId = rasoiId, name = "Shahi Paneer & 2 Naan Combo", description = "Creamy saffron shahi paneer served with 2 hot butter naans & salad", category = "Combos", price = 189, isVeg = true, isBestseller = true, imageKey = "thali"),
                MenuItemEntity(restaurantId = rasoiId, name = "Dal Makhani Bowl", description = "Slow-simmered black lentils finished with cream and white butter", category = "Main Course", price = 169, isVeg = true, isBestseller = true, imageKey = "thali"),
                MenuItemEntity(restaurantId = rasoiId, name = "Masala Kulcha & Chole", description = "Stuffed tandoori kulcha served with Amritsari-style pindi chole", category = "Combos", price = 135, isVeg = true, isBestseller = false, imageKey = "hero"),
                MenuItemEntity(restaurantId = rasoiId, name = "Hot Gulab Jamun (2 Pcs)", description = "Melt-in-mouth khoya dumplings soaked in cardamom rose syrup", category = "Desserts", price = 60, isVeg = true, isBestseller = false, imageKey = "thali"),

                // Kosi Street & Momo Hub
                MenuItemEntity(restaurantId = kosiId, name = "Steamed Veg Momos (8 Pcs)", description = "Juicy cabbage-paneer momos served with fiery Katihar red chilli chutney", category = "Snacks & Momos", price = 99, isVeg = true, isBestseller = true, imageKey = "snacks"),
                MenuItemEntity(restaurantId = kosiId, name = "Crispy Chilli Paneer Dry", description = "Wok-tossed cottage cheese cubes with capsicum, onion & schezwan glaze", category = "Chinese", price = 179, isVeg = true, isBestseller = true, imageKey = "snacks"),
                MenuItemEntity(restaurantId = kosiId, name = "Punjabi Samosa Platter (4 Pcs)", description = "Golden flaky spiced potato samosas with tamarind and mint chutneys", category = "Snacks & Momos", price = 79, isVeg = true, isBestseller = false, imageKey = "snacks"),
                MenuItemEntity(restaurantId = kosiId, name = "Chicken Hakka Noodles", description = "Street-style smoky noodles tossed with shredded chicken and veggies", category = "Chinese", price = 165, isVeg = false, isBestseller = false, imageKey = "snacks"),

                // Binodpur Spice Junction (Pending Admin Approval)
                MenuItemEntity(restaurantId = binodpurId, name = "Egg Dum Biryani", description = "Fragrant spiced biryani rice with 2 masala roasted eggs and raita", category = "Biryani", price = 169, isVeg = false, isBestseller = true, imageKey = "biryani"),
                MenuItemEntity(restaurantId = binodpurId, name = "Kadai Paneer", description = "Paneer tossed with freshly pounded coriander and bell peppers", category = "Main Course", price = 199, isVeg = true, isBestseller = false, imageKey = "thali")
            )
            menuItemDao.insertMenuItems(menuItems)
        }
    }

    suspend fun setSelectedLocality(locality: String) {
        prefs.setSelectedLocality(locality)
    }

    suspend fun placeOrder(
        restaurant: RestaurantEntity,
        cartItems: List<CartLineItem>,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        locality: String,
        paymentMethod: String
    ): Result<OrderWithItems> {
        return try {
            require(customerName.isNotBlank()) { "Please enter your name" }
            val cleanPhone = customerPhone.filter { it.isDigit() }
            require(cleanPhone.length >= 10) { "Please enter a valid 10-digit phone number" }
            require(deliveryAddress.isNotBlank()) { "Please enter your Katihar delivery address" }
            require(cartItems.isNotEmpty()) { "Your cart is empty" }

            val existingCustomer = customerDao.getCustomerByPhone(cleanPhone)
            if (existingCustomer?.isBlocked == true) {
                return Result.failure(IllegalStateException("This phone number has been restricted by Katihar Food Admin."))
            }

            val subtotal = cartItems.sumOf { it.menuItem.price * it.quantity }
            val deliveryFee = restaurant.deliveryFee
            val totalPrice = subtotal + deliveryFee
            val now = System.currentTimeMillis()
            val orderCode = "KF-${Random.nextInt(1000, 9999)}"
            val isOnline = paymentMethod != PaymentMethod.COD
            val paymentStatus = if (isOnline) "Paid Online" else "Pay on Delivery (COD)"
            val txRef = if (isOnline) "TXN${Random.nextInt(100000, 999999)}" else ""

            var savedOrderId = 0L
            db.withTransaction {
                val order = OrderEntity(
                    orderCode = orderCode,
                    restaurantId = restaurant.id,
                    restaurantName = restaurant.name,
                    customerName = customerName.trim(),
                    customerPhone = cleanPhone,
                    deliveryAddress = deliveryAddress.trim(),
                    locality = locality.ifBlank { "Katihar City" },
                    paymentMethod = paymentMethod,
                    paymentStatus = paymentStatus,
                    transactionRef = txRef,
                    subtotal = subtotal,
                    deliveryFee = deliveryFee,
                    totalPrice = totalPrice,
                    status = OrderStatus.PLACED,
                    createdAt = now,
                    updatedAt = now
                )
                savedOrderId = orderDao.insertOrder(order)
                val orderItems = cartItems.map { line ->
                    OrderItemEntity(
                        orderId = savedOrderId,
                        menuItemId = line.menuItem.id,
                        itemName = line.menuItem.name,
                        quantity = line.quantity,
                        unitPrice = line.menuItem.price,
                        isVeg = line.menuItem.isVeg
                    )
                }
                orderDao.insertOrderItems(orderItems)

                val updatedCustomer = if (existingCustomer != null) {
                    existingCustomer.copy(
                        name = customerName.trim(),
                        address = deliveryAddress.trim(),
                        locality = locality.ifBlank { existingCustomer.locality },
                        totalOrders = existingCustomer.totalOrders + 1,
                        totalSpent = existingCustomer.totalSpent + totalPrice,
                        lastOrderAt = now
                    )
                } else {
                    CustomerRecordEntity(
                        name = customerName.trim(),
                        phone = cleanPhone,
                        address = deliveryAddress.trim(),
                        locality = locality.ifBlank { "Katihar City" },
                        totalOrders = 1,
                        totalSpent = totalPrice,
                        lastOrderAt = now,
                        createdAt = now
                    )
                }
                customerDao.upsertCustomer(updatedCustomer)
            }

            prefs.saveLastCustomerDetails(customerName.trim(), cleanPhone, deliveryAddress.trim(), locality)
            val createdOrder = orderDao.observeOrderById(savedOrderId).first()
                ?: return Result.failure(IllegalStateException("Order saved but could not be loaded"))
            Result.success(createdOrder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Restaurant Partner Auth & Operations ---
    suspend fun registerRestaurantPartner(
        name: String,
        cuisine: String,
        locality: String,
        ownerName: String,
        email: String,
        phone: String,
        password: String,
        deliveryTimeMins: Int,
        deliveryFee: Int,
        imageKey: String
    ): Result<RestaurantEntity> {
        return try {
            require(name.isNotBlank() && cuisine.isNotBlank() && locality.isNotBlank()) { "Please fill all restaurant details" }
            require(ownerName.isNotBlank() && email.contains("@") && phone.length >= 10) { "Please provide valid owner contact details" }
            require(password.length >= 4) { "Password must be at least 4 characters" }
            if (restaurantDao.getRestaurantByEmail(email.trim()) != null) {
                return Result.failure(IllegalArgumentException("A restaurant with this email already exists"))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val entity = RestaurantEntity(
                name = name.trim(),
                cuisine = cuisine.trim(),
                locality = locality.trim(),
                rating = 4.5,
                deliveryTimeMins = deliveryTimeMins.coerceIn(10, 90),
                deliveryFee = deliveryFee.coerceIn(0, 100),
                minOrder = 99,
                imageKey = imageKey,
                ownerName = ownerName.trim(),
                ownerEmail = email.trim().lowercase(),
                ownerPhone = phone.trim(),
                passwordHash = hash,
                passwordSalt = salt,
                approvalStatus = ApprovalStatus.PENDING,
                isOpen = true
            )
            val id = restaurantDao.insertRestaurant(entity)
            prefs.saveRestaurantSession(id)
            Result.success(entity.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginRestaurantPartner(email: String, password: String): Result<RestaurantEntity> {
        return try {
            val rest = restaurantDao.getRestaurantByEmail(email.trim())
                ?: return Result.failure(IllegalArgumentException("No restaurant account found for this email"))
            if (rest.passwordHash.isBlank()) {
                return Result.failure(IllegalStateException("This restaurant partner account is unclaimed. Use 'Claim Partner Access' to set its password."))
            }
            if (!PasswordHasher.verifyPassword(password, rest.passwordSalt, rest.passwordHash)) {
                return Result.failure(IllegalArgumentException("Incorrect password"))
            }
            prefs.saveRestaurantSession(rest.id)
            Result.success(rest)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimRestaurantPartnerPassword(restaurantId: Long, newPassword: String): Result<RestaurantEntity> {
        return try {
            require(newPassword.length >= 4) { "Password must be at least 4 characters" }
            val rest = restaurantDao.getRestaurantById(restaurantId)
                ?: return Result.failure(IllegalArgumentException("Restaurant not found"))
            if (rest.passwordHash.isNotBlank()) {
                return Result.failure(IllegalStateException("Partner password is already claimed. Please sign in."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(newPassword, salt)
            restaurantDao.updatePassword(restaurantId, hash, salt)
            prefs.saveRestaurantSession(restaurantId)
            Result.success(rest.copy(passwordHash = hash, passwordSalt = salt))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logoutRestaurantPartner() {
        prefs.clearRestaurantSession()
    }

    suspend fun updateRestaurantOpenStatus(restaurantId: Long, isOpen: Boolean) {
        restaurantDao.updateOpenStatus(restaurantId, isOpen)
    }

    suspend fun updateOrderStatusByRestaurant(
        orderId: Long,
        restaurantId: Long,
        newStatus: String,
        rejectionReason: String = ""
    ) {
        orderDao.updateRestaurantOrderStatus(orderId, restaurantId, newStatus, rejectionReason)
    }

    suspend fun saveMenuItem(
        restaurantId: Long,
        itemId: Long?,
        name: String,
        description: String,
        category: String,
        price: Int,
        isVeg: Boolean,
        isAvailable: Boolean,
        isBestseller: Boolean,
        imageKey: String
    ): Result<Unit> {
        return try {
            require(name.isNotBlank()) { "Dish name is required" }
            require(price > 0) { "Price must be greater than ₹0" }
            val entity = MenuItemEntity(
                id = itemId ?: 0L,
                restaurantId = restaurantId,
                name = name.trim(),
                description = description.trim().ifBlank { "Freshly prepared at our Katihar kitchen" },
                category = category.trim().ifBlank { "Main Course" },
                price = price,
                isVeg = isVeg,
                isAvailable = isAvailable,
                isBestseller = isBestseller,
                imageKey = imageKey
            )
            if (itemId != null && itemId > 0L) {
                menuItemDao.updateMenuItem(entity)
            } else {
                menuItemDao.insertMenuItem(entity)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleMenuItemAvailability(itemId: Long, restaurantId: Long, available: Boolean) {
        menuItemDao.updateAvailability(itemId, restaurantId, available)
    }

    suspend fun deleteMenuItem(itemId: Long, restaurantId: Long) {
        menuItemDao.deleteMenuItem(itemId, restaurantId)
    }

    // --- Admin Auth & Operations ---
    suspend fun claimAdminAccount(name: String, email: String, password: String): Result<AdminAccountEntity> {
        return try {
            require(name.isNotBlank() && email.contains("@")) { "Enter valid admin name and email" }
            require(password.length >= 6) { "Admin password must be at least 6 characters" }
            if (adminDao.countAdmins() > 0) {
                return Result.failure(IllegalStateException("Admin account is already claimed. Please sign in."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val admin = AdminAccountEntity(
                name = name.trim(),
                email = email.trim().lowercase(),
                passwordHash = hash,
                passwordSalt = salt
            )
            val id = adminDao.insertAdmin(admin)
            prefs.saveAdminSession(admin.email)
            Result.success(admin.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAdmin(email: String, password: String): Result<AdminAccountEntity> {
        return try {
            val admin = adminDao.getAdminByEmail(email.trim())
                ?: return Result.failure(IllegalArgumentException("Invalid admin credentials"))
            if (!PasswordHasher.verifyPassword(password, admin.passwordSalt, admin.passwordHash)) {
                return Result.failure(IllegalArgumentException("Incorrect admin password"))
            }
            prefs.saveAdminSession(admin.email)
            Result.success(admin)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logoutAdmin() {
        prefs.clearAdminSession()
    }

    suspend fun updateRestaurantApproval(restaurantId: Long, status: String) {
        restaurantDao.updateApprovalStatus(restaurantId, status)
    }

    suspend fun updateOrderStatusByAdmin(orderId: Long, status: String, reason: String = "") {
        orderDao.updateOrderStatus(orderId, status, reason)
    }

    suspend fun setCustomerBlocked(customerId: Long, blocked: Boolean) {
        customerDao.setCustomerBlocked(customerId, blocked)
    }

    suspend fun clearGuestCheckoutProfile() {
        prefs.clearLastCustomerDetails()
    }

    suspend fun logoutAllSessions() {
        prefs.clearAllSessions()
    }

    suspend fun saveHostedApkUrl(url: String) {
        prefs.setHostedApkUrl(url)
    }
}
