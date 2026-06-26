package com.example.listasmart.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DatabaseContractTest {

    @Test
    fun `nome e versao do banco`() {
        assertEquals("lista_smart.db", DatabaseContract.DATABASE_NAME)

        assertEquals(6, DatabaseContract.DATABASE_VERSION)
    }

    @Test
    fun `DDL de price_records referencia produto e mercado com cascata`() {
        val ddl = DatabaseContract.SQL_CREATE_PRICE_RECORDS

        assertTrue(ddl.contains("CREATE TABLE price_records"))
        assertTrue(ddl.contains("product_id INTEGER NOT NULL"))
        assertTrue(ddl.contains("market_id INTEGER NOT NULL"))
        assertTrue(ddl.contains("price_cents INTEGER NOT NULL"))
        assertTrue(
            ddl.contains("FOREIGN KEY(product_id) REFERENCES products(_id) ON DELETE CASCADE"),
        )
        assertTrue(
            ddl.contains("FOREIGN KEY(market_id) REFERENCES markets(_id) ON DELETE CASCADE"),
        )
    }

    @Test
    fun `DDL de products e markets deduplicam pelo nome normalizado`() {
        assertTrue(DatabaseContract.SQL_CREATE_PRODUCTS.contains("name_normalized TEXT NOT NULL UNIQUE"))
        assertTrue(DatabaseContract.SQL_CREATE_MARKETS.contains("name_normalized TEXT NOT NULL UNIQUE"))
    }

    @Test
    fun `nomes da tabela e colunas de users`() {
        assertEquals("users", DatabaseContract.Users.TABLE_NAME)
        assertEquals("_id", DatabaseContract.Users.COLUMN_ID)
        assertEquals("email", DatabaseContract.Users.COLUMN_EMAIL)
        assertEquals("password_hash", DatabaseContract.Users.COLUMN_PASSWORD_HASH)
        assertEquals("created_at", DatabaseContract.Users.COLUMN_CREATED_AT)
    }

    @Test
    fun `DDL de users cria a tabela com e-mail unico e senha obrigatoria`() {
        val ddl = DatabaseContract.SQL_CREATE_USERS

        assertTrue(ddl.contains("CREATE TABLE users"))
        assertTrue(ddl.contains("_id INTEGER PRIMARY KEY AUTOINCREMENT"))
        assertTrue(ddl.contains("email TEXT NOT NULL UNIQUE"))
        assertTrue(ddl.contains("password_hash TEXT NOT NULL"))
    }

    @Test
    fun `nomes da tabela e colunas de shopping_lists`() {
        assertEquals("shopping_lists", DatabaseContract.ShoppingLists.TABLE_NAME)
        assertEquals("_id", DatabaseContract.ShoppingLists.COLUMN_ID)
        assertEquals("name", DatabaseContract.ShoppingLists.COLUMN_NAME)
        assertEquals("created_at", DatabaseContract.ShoppingLists.COLUMN_CREATED_AT)
        assertEquals("updated_at", DatabaseContract.ShoppingLists.COLUMN_UPDATED_AT)
    }

    @Test
    fun `nomes da tabela e colunas de list_items`() {
        assertEquals("list_items", DatabaseContract.ListItems.TABLE_NAME)
        assertEquals("_id", DatabaseContract.ListItems.COLUMN_ID)
        assertEquals("list_id", DatabaseContract.ListItems.COLUMN_LIST_ID)
        assertEquals("name", DatabaseContract.ListItems.COLUMN_NAME)
        assertEquals("quantity", DatabaseContract.ListItems.COLUMN_QUANTITY)
        assertEquals("unit_price_cents", DatabaseContract.ListItems.COLUMN_UNIT_PRICE_CENTS)
        assertEquals("supermarket", DatabaseContract.ListItems.COLUMN_SUPERMARKET)
        assertEquals("favorite", DatabaseContract.ListItems.COLUMN_FAVORITE)
        assertEquals("purchased", DatabaseContract.ListItems.COLUMN_PURCHASED)
    }

    @Test
    fun `DDL de shopping_lists cria a tabela com chave primaria e nome obrigatorio`() {
        val ddl = DatabaseContract.SQL_CREATE_SHOPPING_LISTS

        assertTrue(ddl.contains("CREATE TABLE shopping_lists"))
        assertTrue(ddl.contains("_id INTEGER PRIMARY KEY AUTOINCREMENT"))
        assertTrue(ddl.contains("name TEXT NOT NULL"))
    }

    @Test
    fun `DDL de list_items declara chave estrangeira para shopping_lists`() {
        val ddl = DatabaseContract.SQL_CREATE_LIST_ITEMS

        assertTrue(ddl.contains("CREATE TABLE list_items"))
        assertTrue(ddl.contains("list_id INTEGER NOT NULL"))

        assertTrue(
            ddl.contains("FOREIGN KEY(list_id) REFERENCES shopping_lists(_id) ON DELETE CASCADE"),
        )
    }

    @Test
    fun `DDL de drop existe para ambas as tabelas`() {
        assertTrue(DatabaseContract.SQL_DROP_LIST_ITEMS.contains("DROP TABLE IF EXISTS list_items"))
        assertTrue(
            DatabaseContract.SQL_DROP_SHOPPING_LISTS.contains("DROP TABLE IF EXISTS shopping_lists"),
        )
    }
}
