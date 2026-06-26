package com.example.listasmart.data

import com.example.listasmart.model.ListItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ShoppingListRepositoryTest {

    private lateinit var db: JdbcDatabase
    private lateinit var repository: SqliteShoppingListRepository

    private var tick = 1_000L
    private val clock: () -> Long = { ++tick }

    @Before
    fun setUp() {
        db = JdbcDatabase.inMemoryWithSchema()
        repository = SqliteShoppingListRepository(db, clock)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `createList persiste e retorna id valido com timestamps`() {
        val id = repository.createList("Compras do mês")

        assertTrue(id > 0)
        val saved = repository.getListWithItems(id)!!.shoppingList
        assertEquals("Compras do mês", saved.name)
        assertEquals(id, saved.id)
        assertTrue(saved.createdAt > 0)
        assertEquals(saved.createdAt, saved.updatedAt)
    }

    @Test
    fun `getAllLists retorna listas das mais recentes para as mais antigas`() {
        val first = repository.createList("Primeira")
        val second = repository.createList("Segunda")
        val third = repository.createList("Terceira")

        val ids = repository.getAllLists().map { it.id }

        assertEquals(listOf(third, second, first), ids)
    }

    @Test
    fun `getAllLists retorna vazio quando nao ha listas`() {
        assertTrue(repository.getAllLists().isEmpty())
    }

    @Test
    fun `updateListName altera o nome e atualiza updatedAt`() {
        val id = repository.createList("Nome antigo")
        val before = repository.getListWithItems(id)!!.shoppingList

        val updated = repository.updateListName(id, "Nome novo")

        assertTrue(updated)
        val after = repository.getListWithItems(id)!!.shoppingList
        assertEquals("Nome novo", after.name)
        assertEquals(before.createdAt, after.createdAt)
        assertTrue(after.updatedAt > before.updatedAt)
    }

    @Test
    fun `updateListName retorna false para lista inexistente`() {
        assertFalse(repository.updateListName(999L, "Qualquer"))
    }

    @Test
    fun `deleteList remove a lista`() {
        val id = repository.createList("Temporária")

        assertTrue(repository.deleteList(id))
        assertNull(repository.getListWithItems(id))
        assertTrue(repository.getAllLists().isEmpty())
    }

    @Test
    fun `deleteList retorna false para lista inexistente`() {
        assertFalse(repository.deleteList(999L))
    }

    @Test
    fun `getListWithItems retorna null para lista inexistente`() {
        assertNull(repository.getListWithItems(999L))
    }

    @Test
    fun `addItem persiste o item e o associa a lista`() {
        val listId = repository.createList("Lista")
        val itemId = repository.addItem(
            ListItem(listId = listId, name = "Arroz", quantity = 2, unitPriceCents = 599L),
        )

        assertTrue(itemId > 0)
        val items = repository.getListWithItems(listId)!!.items
        assertEquals(1, items.size)
        assertEquals(itemId, items[0].id)
        assertEquals("Arroz", items[0].name)
        assertEquals(listId, items[0].listId)
    }

    @Test
    fun `addItem mapeia corretamente campos nulos e booleanos`() {
        val listId = repository.createList("Lista")
        val itemId = repository.addItem(
            ListItem(
                listId = listId,
                name = "Café",
                quantity = 3,
                unitPriceCents = 1299L,
                supermarket = null,
                favorite = true,
                purchased = false,
            ),
        )

        val item = repository.getListWithItems(listId)!!.items.first { it.id == itemId }
        assertNull(item.supermarket)
        assertTrue(item.favorite)
        assertFalse(item.purchased)
        assertEquals(3, item.quantity)
        assertEquals(1299L, item.unitPriceCents)
    }

    @Test
    fun `updateItem altera as propriedades do item`() {
        val listId = repository.createList("Lista")
        val itemId = repository.addItem(ListItem(listId = listId, name = "Leite"))

        val updated = repository.updateItem(
            ListItem(
                id = itemId,
                listId = listId,
                name = "Leite integral",
                quantity = 4,
                unitPriceCents = 450L,
                supermarket = "Mercado X",
                favorite = true,
                purchased = true,
            ),
        )

        assertTrue(updated)
        val item = repository.getListWithItems(listId)!!.items.first { it.id == itemId }
        assertEquals("Leite integral", item.name)
        assertEquals(4, item.quantity)
        assertEquals(450L, item.unitPriceCents)
        assertEquals("Mercado X", item.supermarket)
        assertTrue(item.favorite)
        assertTrue(item.purchased)
    }

    @Test
    fun `updateItem retorna false para item inexistente`() {
        val listId = repository.createList("Lista")
        assertFalse(repository.updateItem(ListItem(id = 999L, listId = listId, name = "X")))
    }

    @Test
    fun `deleteItem remove apenas o item alvo`() {
        val listId = repository.createList("Lista")
        val keep = repository.addItem(ListItem(listId = listId, name = "Manter"))
        val remove = repository.addItem(ListItem(listId = listId, name = "Remover"))

        assertTrue(repository.deleteItem(remove))

        val items = repository.getListWithItems(listId)!!.items
        assertEquals(listOf(keep), items.map { it.id })
    }

    @Test
    fun `deleteItem retorna false para item inexistente`() {
        assertFalse(repository.deleteItem(999L))
    }

    @Test
    fun `getListWithItems calcula o total estimado somando quantidade x preco unitario`() {
        val listId = repository.createList("Lista")
        repository.addItem(ListItem(listId = listId, name = "Arroz", quantity = 2, unitPriceCents = 599L))
        repository.addItem(ListItem(listId = listId, name = "Feijão", quantity = 3, unitPriceCents = 850L))

        val detail = repository.getListWithItems(listId)!!

        assertEquals(3748L, detail.totalEstimatedCents)
        assertEquals(detail.items.sumOf { it.totalPriceCents }, detail.totalEstimatedCents)
    }

    @Test
    fun `total estimado e zero para lista sem itens`() {
        val listId = repository.createList("Vazia")
        assertEquals(0L, repository.getListWithItems(listId)!!.totalEstimatedCents)
    }

    @Test
    fun `deleteList remove os itens associados em cascata`() {
        val listId = repository.createList("Lista")
        repository.addItem(ListItem(listId = listId, name = "Item 1"))
        repository.addItem(ListItem(listId = listId, name = "Item 2"))

        assertTrue(repository.deleteList(listId))

        val remaining = ListItemDao.selectByList(db, listId)
        assertTrue(remaining.isEmpty())
    }

    @Test
    fun `itens de listas diferentes ficam isolados`() {
        val listA = repository.createList("Lista A")
        val listB = repository.createList("Lista B")
        repository.addItem(ListItem(listId = listA, name = "Só da A"))
        repository.addItem(ListItem(listId = listB, name = "Só da B 1"))
        repository.addItem(ListItem(listId = listB, name = "Só da B 2"))

        assertEquals(1, repository.getListWithItems(listA)!!.items.size)
        assertEquals(2, repository.getListWithItems(listB)!!.items.size)
    }
}
