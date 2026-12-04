package com.group8.domnok_kafe.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Manages live café menu streams, admin CRUD operations, and one-time catalog seeding.
 */
class MenuRepository(
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private val drinksRef = db.collection("drinks")

    /** Live customer catalog containing only drinks currently in stock. */
    fun observeAvailableDrinks(): Flow<List<Drink>> = callbackFlow {
        val listener = drinksRef.whereEqualTo("inStock", true)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snap?.toObjects(Drink::class.java).orEmpty()
                    .sortedWith(compareByDescending<Drink> { it.favorite }.thenBy { it.name })
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    /** Live admin catalog including hidden/out-of-stock items. */
    fun observeAllDrinks(): Flow<List<Drink>> = callbackFlow {
        val listener = drinksRef.addSnapshotListener { snap, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snap?.toObjects(Drink::class.java).orEmpty()
                .sortedWith(compareByDescending<Drink> { it.favorite }.thenBy { it.name })
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun getDrinkById(drinkId: String): Result<Drink> = runCatching {
        drinksRef.document(drinkId).get().await().toObject(Drink::class.java)
            ?: error("Drink not found")
    }

    /** Admin: creates a new drink document (avoiding slug collisions) or updates an existing one. */
    suspend fun saveDrink(drink: Drink): Result<Unit> = runCatching {
        val slug = drink.slug.ifBlank { buildSlug(drink.name) }
        val docId = if (drink.id.isBlank()) {
            val slugExists = drinksRef.document(slug).get().await().exists()
            resolveDocumentId(slug = slug, existingId = "", slugExists = slugExists)
        } else {
            drink.id
        }
        val docRef = drinksRef.document(docId)
        docRef.set(drink.copy(id = docRef.id, slug = slug)).await()
    }

    /** Admin: deletes a drink document from the menu catalog. */
    suspend fun deleteDrink(drinkId: String): Result<Unit> = runCatching {
        require(drinkId.isNotBlank()) { "Missing drink ID" }
        drinksRef.document(drinkId).delete().await()
    }

    /** Admin: toggles whether customers can currently order a drink. */
    suspend fun toggleInStock(drinkId: String, nextInStock: Boolean): Result<Unit> = runCatching {
        drinksRef.document(drinkId).update("inStock", nextInStock).await()
    }

    /** Seeds the 13 reference café drinks once if the Firestore collection is empty. */
    suspend fun seedSampleDrinksIfEmpty(): Result<Boolean> = runCatching {
        val existing = drinksRef.limit(1).get().await()
        if (!existing.isEmpty) return@runCatching false

        val batch = db.batch()
        sampleCatalog().forEach { drink ->
            val ref = drinksRef.document(drink.slug)
            batch.set(ref, drink.copy(id = ref.id))
        }
        batch.commit().await()
        true
    }

    private fun sampleCatalog(): List<Drink> = listOf(
        Drink(
            slug = "iced-latte",
            name = "Iced latte",
            subtitle = "Espresso, milk, a little bliss",
            description = "Rich espresso over ice with silky milk. A smooth little pause in your day.",
            category = DrinkCategories.COFFEE,
            priceSmall = 3.00,
            priceMedium = 3.50,
            priceLarge = 4.00,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "iced_latte"
        ),
        Drink(
            slug = "iced-americano",
            name = "Iced americano",
            subtitle = "Smooth, bold & refreshing",
            description = "Double-shot artisan espresso poured over chilled filtered water and ice.",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "iced_americano"
        ),
        Drink(
            slug = "cappuccino",
            name = "Cappuccino",
            subtitle = "Rich espresso, velvety foam",
            description = "Balanced double espresso topped with steamed milk and thick velvety microfoam.",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.75,
            priceMedium = 3.25,
            priceLarge = 3.75,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "cappuccino"
        ),
        Drink(
            slug = "flat-white",
            name = "Flat white",
            subtitle = "A little milk, a bold little moment",
            description = "Velvety microfoam poured over double ristretto espresso for a rich, smooth cup.",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.75,
            priceMedium = 3.25,
            priceLarge = 3.75,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "flat_white"
        ),
        Drink(
            slug = "mocha",
            name = "Mocha",
            subtitle = "Espresso with a cocoa cuddle",
            description = "Signature espresso blended with dark chocolate and silky steamed milk.",
            category = DrinkCategories.COFFEE,
            priceSmall = 3.25,
            priceMedium = 3.75,
            priceLarge = 4.25,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "mocha"
        ),
        Drink(
            slug = "caramel-macchiato",
            name = "Caramel macchiato",
            subtitle = "Espresso, vanilla milk & caramel",
            description = "Layered espresso with creamy milk and warm golden caramel drizzle.",
            category = DrinkCategories.COFFEE,
            priceSmall = 3.25,
            priceMedium = 3.75,
            priceLarge = 4.25,
            supportsHot = true,
            supportsIced = true,
            favorite = false,
            imageKey = "caramel_macchiato"
        ),
        Drink(
            slug = "iced-matcha-latte",
            name = "Iced matcha latte",
            subtitle = "Ceremonial matcha & silky milk",
            description = "Stone-ground green tea whisked smooth and served over creamy chilled milk.",
            category = DrinkCategories.TEA,
            priceSmall = 3.25,
            priceMedium = 3.75,
            priceLarge = 4.25,
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            imageKey = "matcha_latte"
        ),
        Drink(
            slug = "thai-milk-tea",
            name = "Thai milk tea",
            subtitle = "Spiced black tea & creamy milk",
            description = "Fragrant brewed Ceylon tea sweetened lightly and finished with condensed milk.",
            category = DrinkCategories.TEA,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50,
            supportsHot = false,
            supportsIced = true,
            favorite = false,
            imageKey = "thai_milk_tea"
        ),
        Drink(
            slug = "peach-iced-tea",
            name = "Peach iced tea",
            subtitle = "Brewed black tea & sweet peach",
            description = "Crisp cold-brewed black tea infused with orchard peach nectar over ice.",
            category = DrinkCategories.TEA,
            priceSmall = 2.25,
            priceMedium = 2.75,
            priceLarge = 3.25,
            supportsHot = false,
            supportsIced = true,
            favorite = false,
            imageKey = "peach_tea"
        ),
        Drink(
            slug = "mocha-java-frappe",
            name = "Mocha java frappe",
            subtitle = "Blended espresso, cocoa & cream",
            description = "Ice-blended double espresso swirled with dark Dutch cocoa and light cream.",
            category = DrinkCategories.FRAPPE,
            priceSmall = 3.50,
            priceMedium = 4.00,
            priceLarge = 4.50,
            supportsHot = false,
            supportsIced = true,
            favorite = true,
            imageKey = "mocha_frappe"
        ),
        Drink(
            slug = "caramel-cream-frappe",
            name = "Caramel cream frappe",
            subtitle = "Silky vanilla blend & caramel",
            description = "Frosty caramel milk blend finished with toasted caramel ribbon.",
            category = DrinkCategories.FRAPPE,
            priceSmall = 3.50,
            priceMedium = 4.00,
            priceLarge = 4.50,
            supportsHot = false,
            supportsIced = true,
            favorite = false,
            imageKey = "caramel_frappe"
        ),
        Drink(
            slug = "butter-croissant",
            name = "Butter croissant",
            subtitle = "Flaky French pastry baked fresh",
            description = "Golden laminated butter croissant with crisp layers and soft crumb.",
            category = DrinkCategories.MORE,
            priceSmall = 2.25,
            priceMedium = 2.25,
            priceLarge = 2.25,
            supportsHot = true,
            supportsIced = false,
            favorite = false,
            imageKey = "butter_croissant"
        ),
        Drink(
            slug = "chocolate-muffin",
            name = "Chocolate muffin",
            subtitle = "Rich dark cocoa bakery treat",
            description = "Warm bakery muffin studded with dark chocolate chunks.",
            category = DrinkCategories.MORE,
            priceSmall = 2.50,
            priceMedium = 2.50,
            priceLarge = 2.50,
            supportsHot = true,
            supportsIced = false,
            favorite = false,
            imageKey = "chocolate_muffin"
        )
    )

    companion object {
        internal fun buildSlug(name: String, fallbackSuffix: String = UUID.randomUUID().toString().take(6)): String =
            name.lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifBlank { "drink-$fallbackSuffix" }

        internal fun resolveDocumentId(
            slug: String,
            existingId: String,
            slugExists: Boolean,
            collisionSuffix: String = UUID.randomUUID().toString().take(4)
        ): String = when {
            existingId.isNotBlank() -> existingId
            slugExists -> "$slug-$collisionSuffix"
            else -> slug
        }
    }
}
