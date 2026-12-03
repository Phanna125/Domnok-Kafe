package com.group8.domnok_kafe.ui.cart

import java.util.UUID

/** One line in the local cart. Same drink with different options = different lines. */
data class CartItem(
    val lineId: String = UUID.randomUUID().toString(),
    val drinkId: String = "",
    val drinkName: String = "",
    val imageUrl: String = "",
    val size: String = "",
    val temperature: String = "",
    val sugar: String = "",
    val ice: String = "",
    val quantity: Int = 1,
    val unitPriceUsd: Double = 0.0   // price of ONE cup including size surcharge
) {
    val lineTotalUsd: Double get() = round2(unitPriceUsd * quantity)

    /** Lines merge when drink and every option match. */
    fun sameConfigAs(o: CartItem) =
        drinkId == o.drinkId && size == o.size && temperature == o.temperature &&
                sugar == o.sugar && ice == o.ice

    val optionsSummary: String get() = "$size · $temperature · Sugar $sugar · $ice"
}

internal fun round2(v: Double): Double = Math.round(v * 100.0) / 100.0
