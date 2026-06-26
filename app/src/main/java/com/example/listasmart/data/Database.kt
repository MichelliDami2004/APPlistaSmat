package com.example.listasmart.data

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

interface Database {

    fun execSQL(sql: String)

    fun insert(sql: String, bindArgs: Array<Any?>): Long

    fun modify(sql: String, bindArgs: Array<Any?>): Int

    fun <T> query(sql: String, selectionArgs: Array<String>, mapper: (Row) -> T): List<T>
}

interface Row {
    fun getLong(column: String): Long
    fun getInt(column: String): Int

    fun getString(column: String): String?

    fun getBoolean(column: String): Boolean
}

class AndroidDatabase(private val db: SQLiteDatabase) : Database {

    override fun execSQL(sql: String) = db.execSQL(sql)

    override fun insert(sql: String, bindArgs: Array<Any?>): Long =
        db.compileStatement(sql).use { stmt ->
            bindAll(stmt, bindArgs)
            stmt.executeInsert()
        }

    override fun modify(sql: String, bindArgs: Array<Any?>): Int =
        db.compileStatement(sql).use { stmt ->
            bindAll(stmt, bindArgs)
            stmt.executeUpdateDelete()
        }

    override fun <T> query(sql: String, selectionArgs: Array<String>, mapper: (Row) -> T): List<T> =
        db.rawQuery(sql, selectionArgs).use { cursor ->
            val result = ArrayList<T>(cursor.count)
            val row = CursorRow(cursor)
            while (cursor.moveToNext()) {
                result.add(mapper(row))
            }
            result
        }

    private fun bindAll(stmt: android.database.sqlite.SQLiteStatement, bindArgs: Array<Any?>) {
        bindArgs.forEachIndexed { index, arg ->
            val position = index + 1
            when (arg) {
                null -> stmt.bindNull(position)
                is Long -> stmt.bindLong(position, arg)
                is Int -> stmt.bindLong(position, arg.toLong())
                is Boolean -> stmt.bindLong(position, if (arg) 1L else 0L)
                is String -> stmt.bindString(position, arg)
                else -> stmt.bindString(position, arg.toString())
            }
        }
    }

    private class CursorRow(private val cursor: Cursor) : Row {
        override fun getLong(column: String): Long =
            cursor.getLong(cursor.getColumnIndexOrThrow(column))

        override fun getInt(column: String): Int =
            cursor.getInt(cursor.getColumnIndexOrThrow(column))

        override fun getString(column: String): String? {
            val index = cursor.getColumnIndexOrThrow(column)
            return if (cursor.isNull(index)) null else cursor.getString(index)
        }

        override fun getBoolean(column: String): Boolean =
            cursor.getInt(cursor.getColumnIndexOrThrow(column)) != 0
    }
}
