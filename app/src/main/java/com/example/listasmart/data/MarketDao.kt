package com.example.listasmart.data

import com.example.listasmart.model.Market

internal object MarketDao {

    private val T = DatabaseContract.Markets

    fun insert(db: Database, name: String, normalizedName: String, createdAt: Long): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} " +
                "(${T.COLUMN_NAME}, ${T.COLUMN_NAME_NORMALIZED}, ${T.COLUMN_CREATED_AT}) " +
                "VALUES (?, ?, ?)",
            arrayOf(name, normalizedName, createdAt),
        )

    fun findByNormalizedName(db: Database, normalizedName: String): Market? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_NAME_NORMALIZED} = ?",
            arrayOf(normalizedName),
            ::map,
        ).firstOrNull()

    fun selectAll(db: Database): List<Market> =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} ORDER BY ${T.COLUMN_NAME} COLLATE NOCASE ASC",
            emptyArray(),
            ::map,
        )

    private fun map(row: Row): Market =
        Market(
            id = row.getLong(T.COLUMN_ID),
            name = row.getString(T.COLUMN_NAME).orEmpty(),
            createdAt = row.getLong(T.COLUMN_CREATED_AT),
        )
}
