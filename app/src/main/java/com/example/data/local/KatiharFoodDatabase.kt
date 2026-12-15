package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RestaurantEntity::class,
        MenuItemEntity::class,
        CustomerRecordEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        AdminAccountEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KatiharFoodDatabase : RoomDatabase() {
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun orderDao(): OrderDao
    abstract fun customerDao(): CustomerDao
    abstract fun adminDao(): AdminDao

    companion object {
        @Volatile
        private var INSTANCE: KatiharFoodDatabase? = null

        fun getInstance(context: Context): KatiharFoodDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KatiharFoodDatabase::class.java,
                    "katihar_food_permanent.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
