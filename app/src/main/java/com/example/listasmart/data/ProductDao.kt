package com.example.listasmart.data

import com.example.listasmart.model.Product

internal object ProductDao {

    private val T = DatabaseContract.Products

    fun insert(
        db: Database,
        name: String,
        normalizedName: String,
        category: String?,
        barcode: String?,
        createdAt: Long,
        brand: String? = null,
    ): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} " +
                "(${T.COLUMN_NAME}, ${T.COLUMN_NAME_NORMALIZED}, " +
                "${T.COLUMN_CATEGORY}, ${T.COLUMN_BRAND}, ${T.COLUMN_BARCODE}, " +
                "${T.COLUMN_CREATED_AT}) " +
                "VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf(name, normalizedName, category, brand, barcode, createdAt),
        )

    fun findByNormalizedName(db: Database, normalizedName: String): Product? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_NAME_NORMALIZED} = ?",
            arrayOf(normalizedName),
            ::map,
        ).firstOrNull()

    fun findByBarcode(db: Database, barcode: String): Product? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_BARCODE} = ?",
            arrayOf(barcode),
            ::map,
        ).firstOrNull()

    fun selectAll(db: Database): List<Product> =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} ORDER BY ${T.COLUMN_NAME} COLLATE NOCASE ASC",
            emptyArray(),
            ::map,
        )

    fun search(db: Database, normalizedQuery: String): List<Product> {
        val like = "%$normalizedQuery%"
        return db.query(
            "SELECT * FROM ${T.TABLE_NAME} " +
                "WHERE ${T.COLUMN_NAME_NORMALIZED} LIKE ? " +
                "OR LOWER(IFNULL(${T.COLUMN_BRAND}, '')) LIKE ? " +
                "OR LOWER(IFNULL(${T.COLUMN_CATEGORY}, '')) LIKE ? " +
                "OR IFNULL(${T.COLUMN_BARCODE}, '') LIKE ? " +
                "ORDER BY ${T.COLUMN_NAME} COLLATE NOCASE ASC",
            arrayOf(like, like, like, like),
            ::map,
        )
    }

    fun setFavorite(db: Database, productId: Long, favorite: Boolean): Boolean =
        db.modify(
            "UPDATE ${T.TABLE_NAME} SET ${T.COLUMN_FAVORITE} = ? WHERE ${T.COLUMN_ID} = ?",
            arrayOf(favorite, productId),
        ) > 0

    private fun map(row: Row): Product =
        Product(
            id = row.getLong(T.COLUMN_ID),
            name = row.getString(T.COLUMN_NAME).orEmpty(),
            category = row.getString(T.COLUMN_CATEGORY),
            barcode = row.getString(T.COLUMN_BARCODE),
            createdAt = row.getLong(T.COLUMN_CREATED_AT),
            brand = row.getString(T.COLUMN_BRAND),
            favorite = row.getLong(T.COLUMN_FAVORITE) != 0L,
        )
}
