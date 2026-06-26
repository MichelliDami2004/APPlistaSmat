package com.example.listasmart.data

import com.example.listasmart.model.ShoppingList

internal object ShoppingListDao {

    private val T = DatabaseContract.ShoppingLists

    fun insert(db: Database, name: String, createdAt: Long, updatedAt: Long): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} " +
                "(${T.COLUMN_NAME}, ${T.COLUMN_CREATED_AT}, ${T.COLUMN_UPDATED_AT}) " +
                "VALUES (?, ?, ?)",
            arrayOf(name, createdAt, updatedAt),
        )

    fun updateName(db: Database, listId: Long, name: String, updatedAt: Long): Int =
        db.modify(
            "UPDATE ${T.TABLE_NAME} SET ${T.COLUMN_NAME} = ?, ${T.COLUMN_UPDATED_AT} = ? " +
                "WHERE ${T.COLUMN_ID} = ?",
            arrayOf(name, updatedAt, listId),
        )

    fun delete(db: Database, listId: Long): Int =
        db.modify(
            "DELETE FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_ID} = ?",
            arrayOf(listId),
        )

    fun selectAll(db: Database): List<ShoppingList> =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} " +
                "ORDER BY ${T.COLUMN_UPDATED_AT} DESC, ${T.COLUMN_ID} DESC",
            emptyArray(),
            ::map,
        )

    fun selectById(db: Database, listId: Long): ShoppingList? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_ID} = ?",
            arrayOf(listId.toString()),
            ::map,
        ).firstOrNull()

    private fun map(row: Row): ShoppingList =
        ShoppingList(
            id = row.getLong(T.COLUMN_ID),
            name = row.getString(T.COLUMN_NAME).orEmpty(),
            createdAt = row.getLong(T.COLUMN_CREATED_AT),
            updatedAt = row.getLong(T.COLUMN_UPDATED_AT),
        )
}
