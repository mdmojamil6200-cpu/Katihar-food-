package com.example

import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.RestaurantEntity
import com.example.data.repository.CartLineItem
import com.example.ui.viewmodel.CartState
import com.example.util.QrCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `qr code generator builds valid matrices for apk urls`() {
        val localUrl = "http://192.168.1.5:8765/KatiharFood-v1.0.apk"
        val grid = QrCodeGenerator.encode(localUrl)
        assertNotNull(grid)
        val n = grid!!.size
        assertTrue(n in listOf(21, 25, 29, 33, 37, 41))
        // Top-left, top-right, bottom-left finder corners must be dark
        assertTrue(grid[0][0])
        assertTrue(grid[0][n - 1])
        assertTrue(grid[n - 1][0])
        // Timing separator around top-left finder must be white
        assertFalse(grid[7][0])
    }

    @Test
    fun `cart totals and order status helpers are accurate`() {
        val restaurant = RestaurantEntity(
            id = 1L,
            name = "Mithila Zaika",
            cuisine = "North Indian",
            locality = "Mangal Bazar, Katihar",
            deliveryFee = 20,
            ownerName = "Rakesh",
            ownerEmail = "mithila@katiharfood.in",
            ownerPhone = "9835011223"
        )
        val item1 = MenuItemEntity(
            id = 10L,
            restaurantId = 1L,
            name = "Veg Thali",
            description = "Full meal",
            category = "Thali",
            price = 199
        )
        val item2 = MenuItemEntity(
            id = 11L,
            restaurantId = 1L,
            name = "Garlic Naan",
            description = "2 pcs",
            category = "Breads",
            price = 75
        )
        val cart = CartState(
            restaurant = restaurant,
            items = mapOf(
                10L to CartLineItem(item1, 2),
                11L to CartLineItem(item2, 1)
            )
        )
        assertEquals(3, cart.totalCount)
        assertEquals(473, cart.subtotal)
        assertEquals(20, cart.deliveryFee)
        assertEquals(493, cart.grandTotal)

        assertFalse(OrderStatus.isTerminal(OrderStatus.PLACED))
        assertFalse(OrderStatus.isTerminal(OrderStatus.OUT_FOR_DELIVERY))
        assertTrue(OrderStatus.isTerminal(OrderStatus.DELIVERED))
        assertTrue(OrderStatus.isTerminal(OrderStatus.REJECTED))

        assertEquals(0, OrderStatus.stepIndex(OrderStatus.PLACED))
        assertEquals(2, OrderStatus.stepIndex(OrderStatus.PREPARING))
        assertEquals(3, OrderStatus.stepIndex(OrderStatus.OUT_FOR_DELIVERY))
        assertEquals(4, OrderStatus.stepIndex(OrderStatus.DELIVERED))
        assertEquals(-1, OrderStatus.stepIndex(OrderStatus.REJECTED))

        assertTrue(
            OrderStatus.progressFraction(OrderStatus.PLACED) <
                OrderStatus.progressFraction(OrderStatus.ACCEPTED)
        )
        assertTrue(
            OrderStatus.progressFraction(OrderStatus.ACCEPTED) <
                OrderStatus.progressFraction(OrderStatus.PREPARING)
        )
        assertTrue(
            OrderStatus.progressFraction(OrderStatus.PREPARING) <
                OrderStatus.progressFraction(OrderStatus.OUT_FOR_DELIVERY)
        )
        assertTrue(
            OrderStatus.progressFraction(OrderStatus.OUT_FOR_DELIVERY) <
                OrderStatus.progressFraction(OrderStatus.DELIVERED)
        )
        assertEquals(1.0f, OrderStatus.progressFraction(OrderStatus.DELIVERED), 0.001f)
    }
}
