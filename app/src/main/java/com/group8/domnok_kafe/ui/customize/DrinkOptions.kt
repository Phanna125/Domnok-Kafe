package com.group8.domnok_kafe.ui.customize

/** Customization choices. Labels are stored as Strings so they map 1:1 to Firestore OrderItem fields. */
enum class DrinkSize(val label: String, val extraUsd: Double) {
    SMALL("Small", 0.0),
    MEDIUM("Medium", 0.50),
    LARGE("Large", 1.00)
}

enum class DrinkTemperature(val label: String) {
    HOT("Hot"),
    ICED("Iced"),
    BLENDED("Blended")
}

object SugarLevels {
    val all = listOf("0%", "25%", "50%", "75%", "100%")
    const val DEFAULT = "50%"
}

object IceLevels {
    const val NONE = "No ice"
    val all = listOf(NONE, "Less ice", "Normal ice", "Extra ice")
    const val DEFAULT = "Normal ice"
}
