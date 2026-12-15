package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

object ApprovalStatus {
    const val APPROVED = "APPROVED"
    const val PENDING = "PENDING"
    const val REJECTED = "REJECTED"
}

object OrderStatus {
    const val PLACED = "PLACED"
    const val ACCEPTED = "ACCEPTED"
    const val PREPARING = "PREPARING"
    const val OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY"
    const val DELIVERED = "DELIVERED"
    const val REJECTED = "REJECTED"

    val allStatuses = listOf(PLACED, ACCEPTED, PREPARING, OUT_FOR_DELIVERY, DELIVERED, REJECTED)

    fun label(status: String): String = when (status) {
        PLACED -> "Order Placed"
        ACCEPTED -> "Accepted"
        PREPARING -> "Preparing"
        OUT_FOR_DELIVERY -> "Out for Delivery"
        DELIVERED -> "Delivered"
        REJECTED -> "Rejected"
        else -> status
    }

    fun isTerminal(status: String): Boolean = status == DELIVERED || status == REJECTED

    fun stepIndex(status: String): Int = when (status) {
        PLACED -> 0
        ACCEPTED -> 1
        PREPARING -> 2
        OUT_FOR_DELIVERY -> 3
        DELIVERED -> 4
        REJECTED -> -1
        else -> 0
    }

    fun progressFraction(status: String): Float = when (status) {
        PLACED -> 0.18f
        ACCEPTED -> 0.40f
        PREPARING -> 0.65f
        OUT_FOR_DELIVERY -> 0.88f
        DELIVERED -> 1.0f
        REJECTED -> 1.0f
        else -> 0.15f
    }

    fun trackingHeadline(status: String): String = when (status) {
        PLACED -> "Waiting for kitchen confirmation"
        ACCEPTED -> "Kitchen accepted your order"
        PREPARING -> "Freshly cooking your order"
        OUT_FOR_DELIVERY -> "Delivery partner is on the way"
        DELIVERED -> "Order delivered! Enjoy your meal"
        REJECTED -> "Order could not be fulfilled"
        else -> "Updating order status"
    }
}

object PaymentMethod {
    const val COD = "Cash on Delivery"
    const val UPI = "UPI Online"
    const val CARD = "Debit/Credit Card"
}

@Entity(
    tableName = "restaurants",
    indices = [Index(value = ["ownerEmail"], unique = true)]
)
data class RestaurantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val cuisine: String,
    val locality: String,
    val rating: Double = 4.3,
    val deliveryTimeMins: Int = 30,
    val deliveryFee: Int = 25,
    val minOrder: Int = 99,
    val imageKey: String = "thali",
    val ownerName: String,
    val ownerEmail: String,
    val ownerPhone: String,
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val approvalStatus: String = ApprovalStatus.PENDING,
    val isOpen: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "menu_items",
    foreignKeys = [
        ForeignKey(
            entity = RestaurantEntity::class,
            parentColumns = ["id"],
            childColumns = ["restaurantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("restaurantId")]
)
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val restaurantId: Long,
    val name: String,
    val description: String,
    val category: String,
    val price: Int,
    val isVeg: Boolean = true,
    val isAvailable: Boolean = true,
    val isBestseller: Boolean = false,
    val imageKey: String = "thali"
)

@Entity(
    tableName = "customers",
    indices = [Index(value = ["phone"], unique = true)]
)
data class CustomerRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val phone: String,
    val address: String,
    val locality: String,
    val isBlocked: Boolean = false,
    val totalOrders: Int = 0,
    val totalSpent: Int = 0,
    val lastOrderAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "orders",
    indices = [Index("restaurantId"), Index("customerPhone"), Index("createdAt")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderCode: String,
    val restaurantId: Long,
    val restaurantName: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val locality: String,
    val paymentMethod: String,
    val paymentStatus: String,
    val transactionRef: String = "",
    val subtotal: Int,
    val deliveryFee: Int,
    val totalPrice: Int,
    val status: String = OrderStatus.PLACED,
    val rejectionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: Long,
    val menuItemId: Long,
    val itemName: String,
    val quantity: Int,
    val unitPrice: Int,
    val isVeg: Boolean
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)

@Entity(
    tableName = "admin_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class AdminAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val createdAt: Long = System.currentTimeMillis()
)
