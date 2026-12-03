package com.group8.domnok_kafe.data.repository

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderItem
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.model.PaymentStatuses
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Manages order placement, KHQR payment confirmation, and real-time order streams.
 */
class OrderRepository(
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private val ordersRef = db.collection("orders")

    /** Places a customer order in Firestore with recomputed USD line and order totals. */
    suspend fun placeOrder(order: Order): Result<Order> = runCatching {
        require(order.items.isNotEmpty()) { "Order must contain at least one item" }

        val docRef = ordersRef.document()
        val computedItems = recomputeItems(order.items)
        val computedTotal = roundUsd(computedItems.sumOf { it.lineTotalUsd })
        val orderCode = order.orderCode.ifBlank { "APL-${(1044..9999).random()}" }

        val finalOrder = order.copy(
            id = docRef.id,
            orderCode = orderCode,
            items = computedItems,
            totalUsd = computedTotal,
            paymentStatus = PaymentStatuses.UNPAID,
            orderStatus = OrderStatuses.PLACED,
            createdAt = Timestamp.now()
        )
        docRef.set(finalOrder).await()
        finalOrder
    }

    /** Confirms KHQR payment and transitions the order from PLACED to PREPARING. */
    suspend fun confirmKhqrPayment(orderId: String): Result<Unit> = runCatching {
        val reference = "KHQR-${UUID.randomUUID().toString().take(8).uppercase()}"
        ordersRef.document(orderId).update(
            mapOf(
                "paymentStatus" to PaymentStatuses.PAID,
                "khqrReference" to reference,
                "orderStatus" to OrderStatuses.PREPARING,
                "preparingAt" to Timestamp.now()
            )
        ).await()
    }

    /** Live list of orders belonging to a specific customer, newest first. */
    fun observeMyOrders(userId: String): Flow<List<Order>> = callbackFlow {
        val listener = ordersRef
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snap?.toObjects(Order::class.java).orEmpty())
            }
        awaitClose { listener.remove() }
    }

    /** Live stream of a single order for the 4-stage tracking screen. */
    fun observeOrderById(orderId: String): Flow<Order?> = callbackFlow {
        val listener = ordersRef.document(orderId)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snap?.toObject(Order::class.java))
            }
        awaitClose { listener.remove() }
    }

    /** Admin: live queue of all customer orders, newest first. */
    fun observeAllOrders(): Flow<List<Order>> = callbackFlow {
        val listener = ordersRef
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snap?.toObjects(Order::class.java).orEmpty())
            }
        awaitClose { listener.remove() }
    }

    /** Admin: marks a counter-payment order as paid. */
    suspend fun markOrderPaid(orderId: String): Result<Unit> = runCatching {
        ordersRef.document(orderId).update("paymentStatus", PaymentStatuses.PAID).await()
    }

    /** Admin: updates order fulfillment stage and records stage timestamps. */
    suspend fun updateOrderStatus(orderId: String, nextStatus: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val updates = mutableMapOf<String, Any>("orderStatus" to nextStatus)
        when (nextStatus) {
            OrderStatuses.PREPARING -> updates["preparingAt"] = now
            OrderStatuses.READY -> updates["readyAt"] = now
            OrderStatuses.PICKED_UP -> {
                updates["pickedUpAt"] = now
                updates["paymentStatus"] = PaymentStatuses.PAID
            }
        }
        ordersRef.document(orderId).update(updates).await()
    }

    companion object {
        fun recomputeItems(items: List<OrderItem>): List<OrderItem> =
            items.map { item ->
                val safeQty = item.quantity.coerceIn(1, 20)
                item.copy(
                    quantity = safeQty,
                    lineTotalUsd = roundUsd(item.unitPriceUsd * safeQty)
                )
            }

        fun roundUsd(amount: Double): Double = (amount * 100.0).roundToInt() / 100.0
    }
}
