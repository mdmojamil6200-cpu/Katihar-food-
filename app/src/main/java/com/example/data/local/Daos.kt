package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants ORDER BY createdAt ASC")
    fun observeAllRestaurants(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE approvalStatus = 'APPROVED' ORDER BY rating DESC")
    fun observeApprovedRestaurants(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    fun observeRestaurantById(restaurantId: Long): Flow<RestaurantEntity?>

    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    suspend fun getRestaurantById(restaurantId: Long): RestaurantEntity?

    @Query("SELECT * FROM restaurants WHERE LOWER(ownerEmail) = LOWER(:email) LIMIT 1")
    suspend fun getRestaurantByEmail(email: String): RestaurantEntity?

    @Query("SELECT COUNT(*) FROM restaurants")
    suspend fun countRestaurants(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRestaurant(restaurant: RestaurantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurants(restaurants: List<RestaurantEntity>): List<Long>

    @Update
    suspend fun updateRestaurant(restaurant: RestaurantEntity)

    @Query("UPDATE restaurants SET approvalStatus = :status WHERE id = :restaurantId")
    suspend fun updateApprovalStatus(restaurantId: Long, status: String)

    @Query("UPDATE restaurants SET isOpen = :isOpen WHERE id = :restaurantId")
    suspend fun updateOpenStatus(restaurantId: Long, isOpen: Boolean)

    @Query("UPDATE restaurants SET passwordHash = :hash, passwordSalt = :salt WHERE id = :restaurantId")
    suspend fun updatePassword(restaurantId: Long, hash: String, salt: String)
}

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY isBestseller DESC, category ASC, name ASC")
    fun observeAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM menu_items WHERE restaurantId = :restaurantId ORDER BY isBestseller DESC, category ASC, name ASC")
    fun observeMenuForRestaurant(restaurantId: Long): Flow<List<MenuItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Query("UPDATE menu_items SET isAvailable = :available WHERE id = :itemId AND restaurantId = :restaurantId")
    suspend fun updateAvailability(itemId: Long, restaurantId: Long, available: Boolean)

    @Query("DELETE FROM menu_items WHERE id = :itemId AND restaurantId = :restaurantId")
    suspend fun deleteMenuItem(itemId: Long, restaurantId: Long)
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrdersWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE restaurantId = :restaurantId ORDER BY createdAt DESC")
    fun observeOrdersForRestaurant(restaurantId: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE customerPhone = :phone ORDER BY createdAt DESC")
    fun observeOrdersForCustomerPhone(phone: String): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: Long): Flow<OrderWithItems?>

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET status = :status, rejectionReason = :reason, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, reason: String = "", updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE orders SET status = :status, rejectionReason = :reason, updatedAt = :updatedAt WHERE id = :orderId AND restaurantId = :restaurantId")
    suspend fun updateRestaurantOrderStatus(orderId: Long, restaurantId: Long, status: String, reason: String = "", updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY lastOrderAt DESC")
    fun observeAllCustomers(): Flow<List<CustomerRecordEntity>>

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): CustomerRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(customer: CustomerRecordEntity): Long

    @Query("UPDATE customers SET isBlocked = :blocked WHERE id = :customerId")
    suspend fun setCustomerBlocked(customerId: Long, blocked: Boolean)
}

@Dao
interface AdminDao {
    @Query("SELECT COUNT(*) FROM admin_accounts")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) > 0 FROM admin_accounts")
    fun observeHasAdmin(): Flow<Boolean>

    @Query("SELECT * FROM admin_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getAdminByEmail(email: String): AdminAccountEntity?

    @Query("SELECT * FROM admin_accounts LIMIT 1")
    suspend fun getFirstAdmin(): AdminAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAdmin(admin: AdminAccountEntity): Long
}
