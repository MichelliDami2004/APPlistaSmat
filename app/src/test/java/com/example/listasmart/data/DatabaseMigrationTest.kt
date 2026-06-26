package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.sql.Connection
import java.sql.DriverManager

class DatabaseMigrationTest {

    private lateinit var connection: Connection

    @Before
    fun setUp() {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:")

        connection.createStatement().use { stmt ->
            stmt.execute(
                "CREATE TABLE ${DatabaseContract.Users.TABLE_NAME} (" +
                    "${DatabaseContract.Users.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "${DatabaseContract.Users.COLUMN_EMAIL} TEXT NOT NULL UNIQUE, " +
                    "${DatabaseContract.Users.COLUMN_PASSWORD_HASH} TEXT NOT NULL, " +
                    "${DatabaseContract.Users.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0" +
                    ")",
            )
            stmt.execute(
                "INSERT INTO ${DatabaseContract.Users.TABLE_NAME} " +
                    "(${DatabaseContract.Users.COLUMN_EMAIL}, " +
                    "${DatabaseContract.Users.COLUMN_PASSWORD_HASH}) " +
                    "VALUES ('ana@exemplo.com', 'hash')",
            )
        }
    }

    @After
    fun tearDown() {
        connection.close()
    }

    @Test
    fun `migracao v4 adiciona a coluna name preservando as contas`() {
        connection.createStatement().use { stmt ->
            stmt.execute(DatabaseContract.SQL_MIGRATE_USERS_ADD_NAME)
        }

        val columns = mutableSetOf<String>()
        connection.createStatement().use { stmt ->
            stmt.executeQuery("PRAGMA table_info(${DatabaseContract.Users.TABLE_NAME})").use { rs ->
                while (rs.next()) columns.add(rs.getString("name"))
            }
        }
        assertTrue(columns.contains(DatabaseContract.Users.COLUMN_NAME))

        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT ${DatabaseContract.Users.COLUMN_NAME}, " +
                    "${DatabaseContract.Users.COLUMN_EMAIL} " +
                    "FROM ${DatabaseContract.Users.TABLE_NAME}",
            ).use { rs ->
                assertTrue(rs.next())
                assertEquals("", rs.getString(DatabaseContract.Users.COLUMN_NAME))
                assertEquals("ana@exemplo.com", rs.getString(DatabaseContract.Users.COLUMN_EMAIL))
            }
        }
    }

    @Test
    fun `migracao v5 adiciona a coluna brand preservando os produtos`() {

        connection.createStatement().use { stmt ->
            stmt.execute(
                "CREATE TABLE ${DatabaseContract.Products.TABLE_NAME} (" +
                    "${DatabaseContract.Products.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "${DatabaseContract.Products.COLUMN_NAME} TEXT NOT NULL, " +
                    "${DatabaseContract.Products.COLUMN_NAME_NORMALIZED} TEXT NOT NULL UNIQUE, " +
                    "${DatabaseContract.Products.COLUMN_CATEGORY} TEXT, " +
                    "${DatabaseContract.Products.COLUMN_BARCODE} TEXT, " +
                    "${DatabaseContract.Products.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0" +
                    ")",
            )
            stmt.execute(
                "INSERT INTO ${DatabaseContract.Products.TABLE_NAME} " +
                    "(${DatabaseContract.Products.COLUMN_NAME}, " +
                    "${DatabaseContract.Products.COLUMN_NAME_NORMALIZED}) " +
                    "VALUES ('Arroz', 'arroz')",
            )
            stmt.execute(DatabaseContract.SQL_MIGRATE_PRODUCTS_ADD_BRAND)
        }

        val columns = mutableSetOf<String>()
        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "PRAGMA table_info(${DatabaseContract.Products.TABLE_NAME})",
            ).use { rs ->
                while (rs.next()) columns.add(rs.getString("name"))
            }
        }
        assertTrue(columns.contains(DatabaseContract.Products.COLUMN_BRAND))

        connection.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT ${DatabaseContract.Products.COLUMN_NAME}, " +
                    "${DatabaseContract.Products.COLUMN_BRAND} " +
                    "FROM ${DatabaseContract.Products.TABLE_NAME}",
            ).use { rs ->
                assertTrue(rs.next())
                assertEquals("Arroz", rs.getString(DatabaseContract.Products.COLUMN_NAME))
                assertEquals(null, rs.getString(DatabaseContract.Products.COLUMN_BRAND))
            }
        }

        connection.createStatement().use { stmt ->
            stmt.execute(DatabaseContract.SQL_MIGRATE_PRODUCTS_ADD_FAVORITE)
            stmt.executeQuery(
                "SELECT ${DatabaseContract.Products.COLUMN_FAVORITE} " +
                    "FROM ${DatabaseContract.Products.TABLE_NAME}",
            ).use { rs ->
                assertTrue(rs.next())
                assertEquals(0, rs.getInt(DatabaseContract.Products.COLUMN_FAVORITE))
            }
        }
    }
}
