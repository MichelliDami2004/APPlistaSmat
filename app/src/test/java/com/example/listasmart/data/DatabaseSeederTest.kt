package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DatabaseSeederTest {

    private lateinit var db: JdbcDatabase

    @Before
    fun setUp() {
        db = JdbcDatabase.inMemoryWithSchema()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `popula catalogo de demonstracao em banco vazio`() {
        val seeded = DatabaseSeeder.seedIfEmpty(db) { 1_000L }

        assertTrue(seeded)
        assertEquals(7, ProductDao.selectAll(db).size)
        assertEquals(4, MarketDao.selectAll(db).size)
    }

    @Test
    fun `seed e idempotente - segunda chamada nao insere nada`() {
        DatabaseSeeder.seedIfEmpty(db) { 1_000L }

        val seededAgain = DatabaseSeeder.seedIfEmpty(db) { 2_000L }

        assertFalse(seededAgain)
        assertEquals(7, ProductDao.selectAll(db).size)
    }

    @Test
    fun `nao popula quando ja existe qualquer produto`() {
        ProductDao.insert(db, "Sabão", "sabão", null, null, 1L)

        val seeded = DatabaseSeeder.seedIfEmpty(db) { 1_000L }

        assertFalse(seeded)
        assertEquals(1, ProductDao.selectAll(db).size)
    }

    @Test
    fun `precos do mockup - arroz 5kg mais barato no Giassi por 18,90`() {
        DatabaseSeeder.seedIfEmpty(db) { 1_000L }

        val repository = SqlitePriceComparisonRepository(db)
        val prices = repository.pricesForProduct("Arroz Tio João 5kg")

        assertTrue(prices.isNotEmpty())
        assertEquals("Giassi Supermercados", prices.first().marketName)
        assertEquals(1890L, prices.first().priceCents)
    }

    @Test
    fun `produto do seed e encontrado pelo codigo de barras do mockup`() {
        DatabaseSeeder.seedIfEmpty(db) { 1_000L }

        val product = ProductDao.findByBarcode(db, "7891234567893")

        assertNotNull(product)
        assertEquals("Arroz Tio João 5kg", product?.name)
        assertEquals("Tio João", product?.brand)
    }
}
