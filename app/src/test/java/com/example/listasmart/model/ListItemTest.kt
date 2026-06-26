package com.example.listasmart.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ListItemTest {

    @Test
    fun `valores padrao do item`() {
        val item = ListItem(listId = 1L, name = "Arroz")

        assertEquals(ListItem.UNSAVED_ID, item.id)
        assertEquals(0L, item.id)
        assertEquals(1, item.quantity)
        assertEquals(0L, item.unitPriceCents)
        assertNull(item.supermarket)
        assertFalse(item.favorite)
        assertFalse(item.purchased)
    }

    @Test
    fun `item referencia a lista pai`() {
        val item = ListItem(listId = 42L, name = "Feijão")

        assertEquals(42L, item.listId)
    }

    @Test
    fun `mapeia todos os campos informados`() {
        val item = ListItem(
            id = 3L,
            listId = 9L,
            name = "Leite",
            quantity = 6,
            unitPriceCents = 459L,
            supermarket = "Atacadão",
            favorite = true,
            purchased = true,
        )

        assertEquals(3L, item.id)
        assertEquals(9L, item.listId)
        assertEquals("Leite", item.name)
        assertEquals(6, item.quantity)
        assertEquals(459L, item.unitPriceCents)
        assertEquals("Atacadão", item.supermarket)
        assertEquals(true, item.favorite)
        assertEquals(true, item.purchased)
    }

    @Test
    fun `totalPriceCents multiplica preco unitario pela quantidade`() {
        val item = ListItem(listId = 1L, name = "Refrigerante", quantity = 3, unitPriceCents = 750L)

        assertEquals(2250L, item.totalPriceCents)
    }

    @Test
    fun `totalPriceCents usa quantidade padrao quando nao informada`() {
        val item = ListItem(listId = 1L, name = "Pão", unitPriceCents = 500L)

        assertEquals(500L, item.totalPriceCents)
    }
}
