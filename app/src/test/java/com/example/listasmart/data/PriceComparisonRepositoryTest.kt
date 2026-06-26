package com.example.listasmart.data

import com.example.listasmart.model.ProductDemand
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PriceComparisonRepositoryTest {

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
    fun `registerPrice cria produto e mercado e os reaproveita ignorando caixa e espacos`() {
        repository.registerPrice("Arroz", "Mercado A", 2490)
        repository.registerPrice("  arroz ", "  mercado a ", 2300)

        val prices = repository.pricesForProduct("Arroz")
        assertEquals(1, prices.size)
        assertEquals("Mercado A", prices[0].marketName)
        assertEquals(2300L, prices[0].priceCents)
    }

    @Test
    fun `pricesForProduct lista mercados do mais barato ao mais caro`() {
        repository.registerPrice("Arroz", "Mercado A", 2490)
        repository.registerPrice("Arroz", "Mercado B", 2250)
        repository.registerPrice("Arroz", "Mercado C", 2600)

        val prices = repository.pricesForProduct("Arroz")

        assertEquals(listOf("Mercado B", "Mercado A", "Mercado C"), prices.map { it.marketName })
        assertEquals(listOf(2250L, 2490L, 2600L), prices.map { it.priceCents })
    }

    @Test
    fun `pricesForProduct usa o preco mais recente de cada mercado`() {
        repository.registerPrice("Leite", "Mercado A", 500)
        repository.registerPrice("Leite", "Mercado A", 450)

        val prices = repository.pricesForProduct("Leite")

        assertEquals(1, prices.size)
        assertEquals(450L, prices[0].priceCents)
    }

    @Test
    fun `pricesForProduct retorna vazio para produto sem precos`() {
        assertTrue(repository.pricesForProduct("Inexistente").isEmpty())
    }

    @Test
    fun `compareList sugere o mercado mais barato com cobertura total`() {
        repository.registerPrice("Arroz", "Mercado A", 2490)
        repository.registerPrice("Arroz", "Mercado B", 2250)
        repository.registerPrice("Feijao", "Mercado A", 800)
        repository.registerPrice("Feijao", "Mercado B", 900)

        val result = repository.compareList(
            listOf(ProductDemand("Arroz"), ProductDemand("Feijao")),
        )

        assertEquals(2, result.totalProducts)
        assertEquals("Mercado B", result.cheapest?.marketName)
        assertEquals(3150L, result.cheapest?.totalCents)
        assertTrue(result.cheapest!!.isComplete)
    }

    @Test
    fun `compareList multiplica preco pela quantidade`() {
        repository.registerPrice("Arroz", "Mercado A", 1000)
        repository.registerPrice("Arroz", "Mercado B", 1200)

        val result = repository.compareList(listOf(ProductDemand("Arroz", quantity = 3)))

        assertEquals("Mercado A", result.cheapest?.marketName)
        assertEquals(3000L, result.cheapest?.totalCents)
    }

    @Test
    fun `compareList prioriza maior cobertura sobre menor total`() {

        repository.registerPrice("Arroz", "Mercado A", 2490)
        repository.registerPrice("Feijao", "Mercado A", 800)
        repository.registerPrice("Arroz", "Mercado B", 1000)

        val result = repository.compareList(
            listOf(ProductDemand("Arroz"), ProductDemand("Feijao")),
        )

        assertEquals("Mercado A", result.cheapest?.marketName)
        assertEquals(2, result.cheapest?.coveredProducts)
        val mercadoB = result.markets.first { it.marketName == "Mercado B" }
        assertEquals(1, mercadoB.coveredProducts)
        assertTrue(!mercadoB.isComplete)
    }

    @Test
    fun `compareList conta produtos sem preco no total mas nao na cobertura`() {
        repository.registerPrice("Arroz", "Mercado A", 2490)

        val result = repository.compareList(
            listOf(ProductDemand("Arroz"), ProductDemand("ProdutoSemPreco")),
        )

        assertEquals(2, result.totalProducts)
        assertEquals(1, result.cheapest?.coveredProducts)
        assertTrue(!result.cheapest!!.isComplete)
    }

    @Test
    fun `compareList retorna vazio quando nenhum produto tem preco`() {
        val result = repository.compareList(listOf(ProductDemand("Arroz")))

        assertEquals(1, result.totalProducts)
        assertTrue(result.markets.isEmpty())
        assertNull(result.cheapest)
    }

    @Test
    fun `compareList sem itens retorna comparacao vazia`() {
        val result = repository.compareList(emptyList())

        assertEquals(0, result.totalProducts)
        assertNull(result.cheapest)
    }
}
