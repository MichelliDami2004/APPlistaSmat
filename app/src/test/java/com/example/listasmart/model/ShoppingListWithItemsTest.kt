package com.example.listasmart.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListWithItemsTest {

    private val list = ShoppingList(id = 1L, name = "Mercado")

    @Test
    fun `lista de itens padrao e vazia e total zero`() {
        val aggregate = ShoppingListWithItems(shoppingList = list)

        assertTrue(aggregate.items.isEmpty())
        assertEquals(0L, aggregate.totalEstimatedCents)
    }

    @Test
    fun `total estimado e calculado a partir dos itens por padrao`() {
        val items = listOf(
            ListItem(listId = 1L, name = "Arroz", quantity = 2, unitPriceCents = 500L),
            ListItem(listId = 1L, name = "Feijão", quantity = 1, unitPriceCents = 899L),
        )

        val aggregate = ShoppingListWithItems(shoppingList = list, items = items)

        assertEquals(1899L, aggregate.totalEstimatedCents)
    }

    @Test
    fun `total estimado pode ser informado explicitamente`() {
        val items = listOf(ListItem(listId = 1L, name = "Arroz", quantity = 2, unitPriceCents = 500L))

        val aggregate = ShoppingListWithItems(
            shoppingList = list,
            items = items,
            totalEstimatedCents = 99L,
        )

        assertEquals(99L, aggregate.totalEstimatedCents)
    }

    @Test
    fun `mantem referencia a lista pai e seus itens`() {
        val items = listOf(ListItem(listId = 1L, name = "Açúcar"))

        val aggregate = ShoppingListWithItems(shoppingList = list, items = items)

        assertEquals(list, aggregate.shoppingList)
        assertEquals(1, aggregate.items.size)
        assertEquals(list.id, aggregate.items.first().listId)
    }
}
