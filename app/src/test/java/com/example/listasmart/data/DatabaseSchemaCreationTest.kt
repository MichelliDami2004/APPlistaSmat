package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.sql.Connection
import java.sql.DriverManager

class DatabaseSchemaCreationTest {

    private lateinit var connection: Connection

    @Before
    fun setUp() {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { stmt ->
            stmt.execute("PRAGMA foreign_keys = ON")
            stmt.execute(DatabaseContract.SQL_CREATE_SHOPPING_LISTS)
            stmt.execute(DatabaseContract.SQL_CREATE_LIST_ITEMS)
        }
    }

    @After
    fun tearDown() {
        connection.close()
    }

    @Test
    fun `esquema cria as duas tabelas esperadas`() {
        val tables = mutableSetOf<String>()
        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table'",
            ).use { rs ->
                while (rs.next()) {
                    tables.add(rs.getString("name"))
                }
            }
        }

        assertTrue(tables.contains(DatabaseContract.ShoppingLists.TABLE_NAME))
        assertTrue(tables.contains(DatabaseContract.ListItems.TABLE_NAME))
    }

    @Test
    fun `insere lista e item respeitando o relacionamento`() {
        val listId = insertList("Compras do mês")
        insertItem(listId, "Arroz", quantity = 2, unitPriceCents = 599L)

        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT ${DatabaseContract.ListItems.COLUMN_LIST_ID}, " +
                    "${DatabaseContract.ListItems.COLUMN_QUANTITY} " +
                    "FROM ${DatabaseContract.ListItems.TABLE_NAME}",
            ).use { rs ->
                assertTrue(rs.next())
                assertEquals(listId, rs.getLong(DatabaseContract.ListItems.COLUMN_LIST_ID))
                assertEquals(2, rs.getInt(DatabaseContract.ListItems.COLUMN_QUANTITY))
            }
        }
    }

    @Test
    fun `excluir a lista remove os itens em cascata`() {
        val listId = insertList("Temporária")
        insertItem(listId, "Item 1")
        insertItem(listId, "Item 2")

        connection.createStatement().use { stmt ->
            stmt.execute(
                "DELETE FROM ${DatabaseContract.ShoppingLists.TABLE_NAME} " +
                    "WHERE ${DatabaseContract.ShoppingLists.COLUMN_ID} = $listId",
            )
        }

        assertEquals(0, countItems())
    }

    private fun insertList(name: String): Long {
        connection.prepareStatement(
            "INSERT INTO ${DatabaseContract.ShoppingLists.TABLE_NAME} " +
                "(${DatabaseContract.ShoppingLists.COLUMN_NAME}) VALUES (?)",
        ).use { ps ->
            ps.setString(1, name)
            ps.executeUpdate()
        }
        connection.createStatement().use { stmt ->
            stmt.executeQuery("SELECT last_insert_rowid()").use { rs ->
                rs.next()
                return rs.getLong(1)
            }
        }
    }

    private fun insertItem(listId: Long, name: String, quantity: Int = 1, unitPriceCents: Long = 0L) {
        connection.prepareStatement(
            "INSERT INTO ${DatabaseContract.ListItems.TABLE_NAME} (" +
                "${DatabaseContract.ListItems.COLUMN_LIST_ID}, " +
                "${DatabaseContract.ListItems.COLUMN_NAME}, " +
                "${DatabaseContract.ListItems.COLUMN_QUANTITY}, " +
                "${DatabaseContract.ListItems.COLUMN_UNIT_PRICE_CENTS}) VALUES (?, ?, ?, ?)",
        ).use { ps ->
            ps.setLong(1, listId)
            ps.setString(2, name)
            ps.setInt(3, quantity)
            ps.setLong(4, unitPriceCents)
            ps.executeUpdate()
        }
    }

    private fun countItems(): Int {
        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT COUNT(*) FROM ${DatabaseContract.ListItems.TABLE_NAME}",
            ).use { rs ->
                rs.next()
                return rs.getInt(1)
            }
        }
    }
}
