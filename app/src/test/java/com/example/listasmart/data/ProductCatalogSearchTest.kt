package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductCatalogSearchTest {

    private lateinit var db: JdbcDatabase
    private lateinit var repository: SqlitePriceComparisonRepository

    private var tick = 1_000L
    private val clock: () -> Long = { ++tick }

    @Before
    fun setUp() {
        db = JdbcDatabase.inMemoryWithSchema()
        repository = SqlitePriceComparisonRepository(db, clock)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `consulta em branco devolve o catalogo inteiro com menor preco`() {
        repository.registerPrice("Arroz 5kg", "Giassi", 1890L)
        repository.registerPrice("Arroz 5kg", "Bistek", 1990L)
        repository.registerPrice("Feijão 1kg", "Giassi", 899L)

        val results = repository.searchCatalog("")

        assertEquals(2, results.size)
        val arroz = results.first { it.product.name == "Arroz 5kg" }
        assertEquals(1890L, arroz.minPriceCents)
    }

    @Test
    fun `pesquisa filtra por trecho do nome ignorando caixa`() {
        repository.registerPrice("Arroz Tio João 5kg", "Giassi", 1890L)
        repository.registerPrice("Feijão Camil 1kg", "Giassi", 899L)

        val results = repository.searchCatalog("  ARROZ tio  ")

        assertEquals(1, results.size)
        assertEquals("Arroz Tio João 5kg", results.first().product.name)
    }

    @Test
    fun `menor preco considera apenas o registro mais recente de cada mercado`() {

        repository.registerPrice("Café 500g", "Giassi", 1500L)
        repository.registerPrice("Café 500g", "Giassi", 1890L)
        repository.registerPrice("Café 500g", "Bistek", 1990L)

        val results = repository.searchCatalog("café")

        assertEquals(1890L, results.first().minPriceCents)
    }

    @Test
    fun `produto sem preco aparece com minPriceCents nulo`() {
        ProductDao.insert(db, "Novo Produto", "novo produto", null, null, clock())

        val results = repository.searchCatalog("novo")

        assertEquals(1, results.size)
        assertNull(results.first().minPriceCents)
    }

    @Test
    fun `pesquisa sem correspondencia devolve lista vazia`() {
        repository.registerPrice("Arroz 5kg", "Giassi", 1890L)

        assertTrue(repository.searchCatalog("abacate").isEmpty())
    }

    @Test
    fun `registerProduct cadastra sem preco e aparece na busca`() {
        repository.registerProduct("Arroz Premium 5kg", "Premium", "Alimentos", "7891234567890")

        val results = repository.searchCatalog("premium")

        assertEquals(1, results.size)
        assertEquals("Premium", results.first().product.brand)
        assertNull(results.first().minPriceCents)
        assertEquals("Arroz Premium 5kg", repository.productByBarcode("7891234567890")?.name)
    }

    @Test
    fun `registerProduct deduplica pelo nome devolvendo o existente`() {
        val first = repository.registerProduct("Arroz Premium 5kg", "Premium", "Alimentos", null)

        val second = repository.registerProduct("  ARROZ premium 5KG ", null, null, null)

        assertEquals(first.id, second.id)
        assertEquals(1, repository.searchCatalog("premium").size)
    }

    @Test
    fun `productByBarcode encontra pelo codigo exato e devolve nulo para desconhecido`() {
        repository.registerPrice("Arroz 5kg", "Giassi", 1890L, barcode = "7891234567893")

        assertEquals("Arroz 5kg", repository.productByBarcode(" 7891234567893 ")?.name)
        assertNull(repository.productByBarcode("0000000000000"))
        assertNull(repository.productByBarcode("   "))
    }
}
