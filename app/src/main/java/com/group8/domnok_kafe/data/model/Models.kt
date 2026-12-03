package com.group8.domnok_kafe.data.model

import com.google.firebase.Timestamp

data class OrderItem(
    val drinkId: String = "",
    val drinkName: String = "",
    val size: String = "",
    val temperature: String = "",
    val sugar: String = "",
    val ice: String = "",
    val quantity: Int = 1,
    val priceUsd: Double = 0.0
)

data class Order(
    val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val branch: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalUsd: Double = 0.0,
    val paymentMethod: String = "",
    val paymentStatus: String = "UNPAID",
    val orderStatus: String = OrderStatuses.PLACED,
    val baristaNote: String = "",
    val createdAt: Timestamp? = null
)

object OrderStatuses {
    const val PLACED = "PLACED"
    const val PREPARING = "PREPARING"
    const val READY = "READY"
    const val PICKED_UP = "PICKED_UP"

    fun isActive(status: String): Boolean {
        return status == PLACED ||
                status == PREPARING ||
                status == READY
    }

    fun isPast(status: String): Boolean {
        return status == PICKED_UP
    }
}
