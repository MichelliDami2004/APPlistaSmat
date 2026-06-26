package com.example.listasmart.data

internal data class PriceRow(
    val productId: Long,
    val marketId: Long,
    val marketName: String,
    val priceCents: Long,
    val recordedAt: Long,
)

internal object PriceRecordDao {

    private val T = DatabaseContract.PriceRecords
    private val M = DatabaseContract.Markets

    fun insert(
        db: Database,
        productId: Long,
        marketId: Long,
        priceCents: Long,
        recordedAt: Long,
    ): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} " +
                "(${T.COLUMN_PRODUCT_ID}, ${T.COLUMN_MARKET_ID}, " +
                "${T.COLUMN_PRICE_CENTS}, ${T.COLUMN_RECORDED_AT}) " +
                "VALUES (?, ?, ?, ?)",
            arrayOf(productId, marketId, priceCents, recordedAt),
        )

    fun selectForProducts(db: Database, productIds: List<Long>): List<PriceRow> {
        if (productIds.isEmpty()) return emptyList()
        val placeholders = productIds.joinToString(",") { "?" }
        return db.query(
            "SELECT pr.${T.COLUMN_PRODUCT_ID} AS product_id, " +
                "pr.${T.COLUMN_MARKET_ID} AS market_id, " +
                "m.${M.COLUMN_NAME} AS market_name, " +
                "pr.${T.COLUMN_PRICE_CENTS} AS price_cents, " +
                "pr.${T.COLUMN_RECORDED_AT} AS recorded_at " +
                "FROM ${T.TABLE_NAME} pr " +
                "JOIN ${M.TABLE_NAME} m ON m.${M.COLUMN_ID} = pr.${T.COLUMN_MARKET_ID} " +
                "WHERE pr.${T.COLUMN_PRODUCT_ID} IN ($placeholders)",
            productIds.map { it.toString() }.toTypedArray(),
        ) { row ->
            PriceRow(
                productId = row.getLong("product_id"),
                marketId = row.getLong("market_id"),
                marketName = row.getString("market_name").orEmpty(),
                priceCents = row.getLong("price_cents"),
                recordedAt = row.getLong("recorded_at"),
            )
        }
    }
}
