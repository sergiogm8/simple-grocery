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
): List<ShoppingLine> = TODO("Te toca")