package com.example.listasmart.data

import com.example.listasmart.model.ListItem

internal object ListItemDao {

    private val T = DatabaseContract.ListItems

    fun insert(db: Database, item: ListItem): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} (" +
                "${T.COLUMN_LIST_ID}, ${T.COLUMN_NAME}, ${T.COLUMN_QUANTITY}, " +
                "${T.COLUMN_UNIT_PRICE_CENTS}, ${T.COLUMN_SUPERMARKET}, " +
                "${T.COLUMN_FAVORITE}, ${T.COLUMN_PURCHASED}) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(
                item.listId,
                item.name,
                item.quantity,
                item.unitPriceCents,
                item.supermarket,
                item.favorite,
                item.purchased,
            ),
        )

    fun update(db: Database, item: ListItem): Int =
        db.modify(
            "UPDATE ${T.TABLE_NAME} SET " +
                "${T.COLUMN_LIST_ID} = ?, ${T.COLUMN_NAME} = ?, ${T.COLUMN_QUANTITY} = ?, " +
                "${T.COLUMN_UNIT_PRICE_CENTS} = ?, ${T.COLUMN_SUPERMARKET} = ?, " +
                "${T.COLUMN_FAVORITE} = ?, ${T.COLUMN_PURCHASED} = ? " +
                "WHERE ${T.COLUMN_ID} = ?",
            arrayOf(
                item.listId,
                item.name,
                item.quantity,
                item.unitPriceCents,
                item.supermarket,
                item.favorite,
                item.purchased,
                item.id,
            ),
        )

    fun delete(db: Database, itemId: Long): Int =
        db.modify(
            "DELETE FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_ID} = ?",
            arrayOf(itemId),
        )

    fun selectByList(db: Database, listId: Long): List<ListItem> =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_LIST_ID} = ? " +
                "ORDER BY ${T.COLUMN_ID} ASC",
            arrayOf(listId.toString()),
            ::map,
        )

    fun totalEstimatedCents(db: Database, listId: Long): Long =
        db.query(
            "SELECT COALESCE(SUM(${T.COLUMN_QUANTITY} * ${T.COLUMN_UNIT_PRICE_CENTS}), 0) AS total " +
                "FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_LIST_ID} = ?",
            arrayOf(listId.toString()),
        ) { row -> row.getLong("total") }.first()

    private fun map(row: Row): ListItem =
        ListItem(
            id = row.getLong(T.COLUMN_ID),
            listId = row.getLong(T.COLUMN_LIST_ID),
            name = row.getString(T.COLUMN_NAME).orEmpty(),
            quantity = row.getInt(T.COLUMN_QUANTITY),
            unitPriceCents = row.getLong(T.COLUMN_UNIT_PRICE_CENTS),
            supermarket = row.getString(T.COLUMN_SUPERMARKET),
            favorite = row.getBoolean(T.COLUMN_FAVORITE),
            purchased = row.getBoolean(T.COLUMN_PURCHASED),
        )
}
