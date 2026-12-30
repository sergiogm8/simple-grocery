package com.example.simplegrocery.model

data class DishProduct(val productId: Long, val units: Int)

data class Dish(val id: Long, val name: String, val products: List<DishProduct>)

data class ShoppingEntry(
    val productId: Long,
    val manual: Int = 0,
    val atHome: Int = 0,
    val bought: Int = 0,
)

data class ShoppingLine(val productId: Long, val required: Int, val pending: Int)

// required = platos + a mano. Sin líneas para lo que nadie necesita.
fun calculateShoppingList(
    menu: List<Dish>,
    entries: List<ShoppingEntry>,
): List<ShoppingLine> {
    val dishUnits = menu
        .flatMap { it.products }
        .groupBy { dishProduct -> dishProduct.productId }
        .mapValues { it.value.sumOf { dishProduct -> dishProduct.units } }
    val entriesByProduct = entries.associateBy { it.productId }
    val productIds = dishUnits.keys + entriesByProduct.keys
    return productIds
        .map { id ->
            val entry = entriesByProduct[id]
            val required = (dishUnits[id] ?: 0) + (entry?.manual ?: 0)
            val pending = (required - (entry?.atHome ?: 0) - (entry?.bought ?: 0)).coerceAtLeast(0)
            ShoppingLine(id, required, pending)
        }
        .filter { it.required > 0 }
}