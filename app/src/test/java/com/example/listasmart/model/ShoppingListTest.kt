package com.example.listasmart.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ShoppingListTest {

    @Test
    fun `valores padrao indicam lista nao persistida`() {
        val list = ShoppingList(name = "Compras da semana")

        assertEquals(ShoppingList.UNSAVED_ID, list.id)
        assertEquals(0L, list.id)
        assertEquals(0L, list.createdAt)
        assertEquals(0L, list.updatedAt)
    }

    @Test
    fun `mapeia todos os campos informados`() {
        val list = ShoppingList(
            id = 7L,
            name = "Mercado",
            createdAt = 1000L,
            updatedAt = 2000L,
        )

        assertEquals(7L, list.id)
        assertEquals("Mercado", list.name)
        assertEquals(1000L, list.createdAt)
        assertEquals(2000L, list.updatedAt)
    }

    @Test
    fun `copy altera apenas o campo informado`() {
        val original = ShoppingList(id = 1L, name = "Antigo", createdAt = 10L, updatedAt = 10L)

        val renamed = original.copy(name = "Novo", updatedAt = 20L)

        assertEquals("Novo", renamed.name)
        assertEquals(20L, renamed.updatedAt)
        assertEquals(original.id, renamed.id)
        assertEquals(original.createdAt, renamed.createdAt)
        assertNotEquals(original, renamed)
    }

    @Test
    fun `igualdade de data class considera todos os campos`() {
        val a = ShoppingList(id = 1L, name = "X", createdAt = 5L, updatedAt = 6L)
        val b = ShoppingList(id = 1L, name = "X", createdAt = 5L, updatedAt = 6L)

        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }
}
