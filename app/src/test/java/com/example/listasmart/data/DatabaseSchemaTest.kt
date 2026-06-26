package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DatabaseSchemaTest {

    private lateinit var db: JdbcDatabase

    @Before
    fun setUp() {
        db = JdbcDatabase.emptyInMemory()
        DatabaseSchema.create(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `create gera as duas tabelas esperadas`() {
        val tables = db.query(
            "SELECT name FROM sqlite_master WHERE type = 'table'",
            emptyArray(),
        ) { row -> row.getString("name") }

        assertTrue(tables.contains(DatabaseContract.ShoppingLists.TABLE_NAME))
        assertTrue(tables.contains(DatabaseContract.ListItems.TABLE_NAME))
    }

    @Test
    fun `tabela shopping_lists possui as colunas esperadas`() {
        assertEquals(
            setOf(
                DatabaseContract.ShoppingLists.COLUMN_ID,
                DatabaseContract.ShoppingLists.COLUMN_NAME,
                DatabaseContract.ShoppingLists.COLUMN_CREATED_AT,
                DatabaseContract.ShoppingLists.COLUMN_UPDATED_AT,
            ),
            columnsOf(DatabaseContract.ShoppingLists.TABLE_NAME),
        )
    }

    @Test
    fun `tabela list_items possui as colunas esperadas`() {
        assertEquals(
            setOf(
                DatabaseContract.ListItems.COLUMN_ID,
                DatabaseContract.ListItems.COLUMN_LIST_ID,
                DatabaseContract.ListItems.COLUMN_NAME,
                DatabaseContract.ListItems.COLUMN_QUANTITY,
                DatabaseContract.ListItems.COLUMN_UNIT_PRICE_CENTS,
                DatabaseContract.ListItems.COLUMN_SUPERMARKET,
                DatabaseContract.ListItems.COLUMN_FAVORITE,
                DatabaseContract.ListItems.COLUMN_PURCHASED,
            ),
            columnsOf(DatabaseContract.ListItems.TABLE_NAME),
        )
    }

    @Test
    fun `drop remove as duas tabelas`() {
        DatabaseSchema.drop(db)

        val tables = db.query(
            "SELECT name FROM sqlite_master WHERE type = 'table'",
            emptyArray(),
        ) { row -> row.getString("name") }

        assertTrue(tables.none { it == DatabaseContract.ShoppingLists.TABLE_NAME })
        assertTrue(tables.none { it == DatabaseContract.ListItems.TABLE_NAME })
    }

    private fun columnsOf(table: String): Set<String> =
        db.query("PRAGMA table_info($table)", emptyArray()) { row -> row.getString("name").orEmpty() }
            .toSet()
}
