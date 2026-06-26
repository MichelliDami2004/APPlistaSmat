package com.example.listasmart.data

object DatabaseSeeder {

    private data class SeedProduct(
        val name: String,
        val brand: String,
        val category: String,
        val barcode: String,
        val pricesCents: List<Long?>,
    )

    private val MARKET_NAMES = listOf(
        "Giassi Supermercados",
        "Angeloni Supermercados",
        "Bistek Supermercados",
        "Fort Atacadista",
    )

    private val PRODUCTS = listOf(
        SeedProduct(
            "Arroz Tio João 5kg", "Tio João", "Alimentos", "7891234567893",
            listOf(1890L, 2050L, 1990L, 2180L),
        ),
        SeedProduct(
            "Arroz Tio João 1kg", "Tio João", "Alimentos", "7891234567015",
            listOf(489L, 535L, 519L, 549L),
        ),
        SeedProduct(
            "Arroz Tio João Integral 1kg", "Tio João", "Alimentos", "7891234567022",
            listOf(549L, 599L, 569L, 619L),
        ),
        SeedProduct(
            "Arroz Tio João Parboilizado 5kg", "Tio João", "Alimentos", "7891234567039",
            listOf(1990L, 2150L, 2090L, 2280L),
        ),
        SeedProduct(
            "Leite Tirol Integral 1L", "Tirol", "Laticínios", "7891234500011",
            listOf(579L, 599L, 619L, 639L),
        ),
        SeedProduct(
            "Café Pilão 500g", "Pilão", "Mercearia", "7891234500028",
            listOf(1890L, 1990L, 2090L, 2190L),
        ),
        SeedProduct(
            "Feijão Camil 1kg", "Camil", "Alimentos", "7891234500035",
            listOf(899L, 999L, 949L, 1049L),
        ),
    )

    fun seedIfEmpty(db: Database, clock: () -> Long = System::currentTimeMillis): Boolean {
        val total = db.query(
            "SELECT COUNT(*) AS total FROM ${DatabaseContract.Products.TABLE_NAME}",
            emptyArray(),
        ) { row -> row.getLong("total") }.first()
        if (total > 0L) return false

        val now = clock()
        val marketIds = MARKET_NAMES.map { name ->
            MarketDao.findByNormalizedName(db, normalize(name))?.id
                ?: MarketDao.insert(db, name, normalize(name), now)
        }
        for (product in PRODUCTS) {
            val productId = ProductDao.insert(
                db = db,
                name = product.name,
                normalizedName = normalize(product.name),
                category = product.category,
                barcode = product.barcode,
                createdAt = now,
                brand = product.brand,
            )
            product.pricesCents.forEachIndexed { index, priceCents ->
                if (priceCents != null) {
                    PriceRecordDao.insert(db, productId, marketIds[index], priceCents, now)
                }
            }
        }
        return true
    }

    private fun normalize(value: String): String = value.trim().lowercase()
}
