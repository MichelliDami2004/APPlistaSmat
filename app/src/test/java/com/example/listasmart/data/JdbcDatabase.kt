package com.example.listasmart.data

import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet

internal class JdbcDatabase private constructor(private val connection: Connection) : Database {

    override fun execSQL(sql: String) {
        connection.createStatement().use { it.execute(sql) }
    }

    override fun insert(sql: String, bindArgs: Array<Any?>): Long {
        connection.prepareStatement(sql).use { ps ->
            bindAll(ps, bindArgs)
            ps.executeUpdate()
        }
        connection.createStatement().use { stmt ->
            stmt.executeQuery("SELECT last_insert_rowid()").use { rs ->
                rs.next()
                return rs.getLong(1)
            }
        }
    }

    override fun modify(sql: String, bindArgs: Array<Any?>): Int =
        connection.prepareStatement(sql).use { ps ->
            bindAll(ps, bindArgs)
            ps.executeUpdate()
        }

    override fun <T> query(sql: String, selectionArgs: Array<String>, mapper: (Row) -> T): List<T> =
        connection.prepareStatement(sql).use { ps ->
            selectionArgs.forEachIndexed { index, arg -> ps.setString(index + 1, arg) }
            ps.executeQuery().use { rs ->
                val result = ArrayList<T>()
                val row = ResultSetRow(rs)
                while (rs.next()) {
                    result.add(mapper(row))
                }
                result
            }
        }

    fun close() = connection.close()

    private fun bindAll(ps: PreparedStatement, bindArgs: Array<Any?>) {
        bindArgs.forEachIndexed { index, arg ->
            val position = index + 1
            when (arg) {
                null -> ps.setNull(position, java.sql.Types.NULL)
                is Long -> ps.setLong(position, arg)
                is Int -> ps.setInt(position, arg)
                is Boolean -> ps.setInt(position, if (arg) 1 else 0)
                is String -> ps.setString(position, arg)
                else -> ps.setString(position, arg.toString())
            }
        }
    }

    private class ResultSetRow(private val rs: ResultSet) : Row {
        override fun getLong(column: String): Long = rs.getLong(column)
        override fun getInt(column: String): Int = rs.getInt(column)
        override fun getString(column: String): String? = rs.getString(column)
        override fun getBoolean(column: String): Boolean = rs.getInt(column) != 0
    }

    companion object {

        fun inMemoryWithSchema(): JdbcDatabase {
            val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
            connection.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
            val db = JdbcDatabase(connection)
            DatabaseSchema.create(db)
            return db
        }

        fun emptyInMemory(): JdbcDatabase =
            JdbcDatabase(DriverManager.getConnection("jdbc:sqlite::memory:"))

        fun onFile(path: String, createSchema: Boolean): JdbcDatabase {
            val connection = DriverManager.getConnection("jdbc:sqlite:$path")
            connection.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
            val db = JdbcDatabase(connection)
            if (createSchema) DatabaseSchema.create(db)
            return db
        }
    }
}
