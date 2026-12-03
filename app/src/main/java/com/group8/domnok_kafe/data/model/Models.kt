package com.group8.domnok_kafe.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

object UserRoles {
    const val CUSTOMER = "CUSTOMER"
    const val ADMIN = "ADMIN"
}

object DrinkCategories {
    const val COFFEE = "Coffee"
    const val TEA = "Tea"
    const val FRAPPE = "Frappe"
    const val MORE = "More"

    val ALL = listOf(COFFEE, TEA, FRAPPE, MORE)
}

object OrderStatuses {
    const val PLACED = "PLACED"
    const val PREPARING = "PREPARING"
    const val READY = "READY"
    const val PICKED_UP = "PICKED_UP"
    const val CANCELLED = "CANCELLED"

    fun isActive(status: String): Boolean =
        status == PLACED || status == PREPARING || status == READY

    fun labelOf(status: String): String = when (status) {
        PLACED -> "Order placed"
        PREPARING -> "Preparing"
        READY -> "Ready for pickup"
        PICKED_UP -> "Completed"
        CANCELLED -> "Cancelled"
        else -> status
    }
}

object PaymentMethods {
    const val KHQR = "KHQR"
    const val COUNTER = "COUNTER"

    fun labelOf(method: String): String = when (method) {
        KHQR -> "KHQR"
        COUNTER -> "Pay at counter"
        else -> method
    }
}

object PaymentStatuses {
    const val UNPAID = "UNPAID"
    const val PAID = "PAID"

    fun labelOf(status: String): String = when (status) {
        PAID -> "Paid"
        UNPAID -> "Payment due"
        else -> status
    }
}

data class User(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = UserRoles.CUSTOMER
)

data class Drink(
    @DocumentId val id: String = "",
    val slug: String = "",
    val name: String = "",
    val subtitle: String = "",
    val description: String = "",
    val category: String = DrinkCategories.COFFEE,
    val priceSmall: Double = 0.0,
    val priceMedium: Double = 0.0,
    val priceLarge: Double = 0.0,
    val supportsHot: Boolean = true,
    val supportsIced: Boolean = true,
    val favorite: Boolean = false,
    val imageKey: String = "iced_latte",
    val inStock: Boolean = true
) {
    fun priceForSize(size: String): Double = when (size.trim().uppercase()) {
        "SMALL" -> priceSmall
        "LARGE" -> priceLarge
        else -> priceMedium
    }
}

data class OrderItem(
    val drinkId: String = "",
    val drinkName: String = "",
    val imageKey: String = "",
    val size: String = "Medium",
    val temperature: String = "Iced",
    val sugarLevel: String = "50% sugar",
    val iceLevel: String = "regular ice",
    val quantity: Int = 1,
    val unitPriceUsd: Double = 0.0,
    val lineTotalUsd: Double = 0.0
) {
    @get:Exclude
    val preferenceSummary: String
        get() = if (
            temperature.equals("Hot", ignoreCase = true) ||
            iceLevel.equals("no ice", ignoreCase = true)
        ) {
            "$size · $temperature · $sugarLevel"
        } else {
            "$size · $temperature · $sugarLevel · $iceLevel"
        }

    fun sameConfigAs(other: OrderItem): Boolean =
        drinkId == other.drinkId &&
            size == other.size &&
            temperature == other.temperature &&
            sugarLevel == other.sugarLevel &&
            iceLevel == other.iceLevel
}

data class Order(
    @DocumentId val id: String = "",
    val orderCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val contactPhone: String = "",
    val branch: String = "APL · BKK1, Phnom Penh",
    val pickupTiming: String = "As soon as possible",
    val items: List<OrderItem> = emptyList(),
    val totalUsd: Double = 0.0,
    val paymentMethod: String = PaymentMethods.COUNTER,
    val paymentStatus: String = PaymentStatuses.UNPAID,
    val khqrReference: String = "",
    val orderStatus: String = OrderStatuses.PLACED,
    val baristaNote: String = "",
    val createdAt: Timestamp? = null,
    val preparingAt: Timestamp? = null,
    val readyAt: Timestamp? = null,
    val pickedUpAt: Timestamp? = null
)
