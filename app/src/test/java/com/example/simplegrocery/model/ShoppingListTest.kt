package com.example.simplegrocery.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingListTest {
    private val onion = 1L
    private val rice = 2L
    private val tomato = 3L

    private val omelette = Dish(1, "Tortilla", listOf(DishProduct(onion, 1)))
    private val stew = Dish(2, "Guiso", listOf(DishProduct(onion, 1)))
    private val tomatoRice = Dish(
        3, "Arroz con tomate", listOf(DishProduct(rice, 1), DishProduct(tomato, 2)),
    )

    private fun pending(
        menu: List<Dish>,
        productId: Long,
        vararg entries: ShoppingEntry,
    ): Int = calculateShoppingList(menu, entries.toList())
        .firstOrNull { it.productId == productId }?.pending ?: 0

    @Test
    fun `sums units of a product shared by two dishes`() {
        assertEquals(2, pending(listOf(omelette, stew), onion))
    }

    @Test
    fun `counts a dish twice when it is planned twice`() {
        assertEquals(2, pending(listOf(omelette, omelette), onion))
    }

    @Test
    fun `adds manual units to dish units`() {
        assertEquals(3, pending(listOf(omelette, stew), onion, ShoppingEntry(onion, manual = 1)))
    }

    @Test
    fun `keeps manual units when no dish needs the product`() {
        assertEquals(1, pending(emptyList(), onion, ShoppingEntry(onion, manual = 1)))
    }

    @Test
    fun `subtracts what is already at home`() {
        val atHome = arrayOf(ShoppingEntry(rice, atHome = 1), ShoppingEntry(tomato, atHome = 1))
        assertEquals(0, pending(listOf(tomatoRice), rice, *atHome))
        assertEquals(1, pending(listOf(tomatoRice), tomato, *atHome))
    }

    @Test
    fun `asks only for the missing units after buying`() {
        assertEquals(
            1, pending(listOf(omelette, stew, omelette), onion, ShoppingEntry(onion, bought = 2)),
        )
    }

    @Test
    fun `pending is never negative`() {
        assertEquals(0, pending(listOf(omelette), onion, ShoppingEntry(onion, bought = 3)))
    }

    @Test
    fun `leaves out products nobody needs`() {
        val list = calculateShoppingList(emptyList(), listOf(ShoppingEntry(onion, atHome = 2)))
        assertEquals(emptyList<ShoppingLine>(), list)
    }

    @Test
    fun `keeps bought products in the list with nothing pending`() {
        val entry = ShoppingEntry(onion, bought = 1)
        val list = calculateShoppingList(listOf(omelette), listOf(entry))
        assertEquals(listOf(ShoppingLine(onion, 1, 0)), list)
    }
}