package com.example.listasmart.data

import android.content.Context
import com.example.listasmart.model.ListPriceComparison
import com.example.listasmart.model.Market
import com.example.listasmart.model.MarketPrice
import com.example.listasmart.model.MarketTotal
import com.example.listasmart.model.Product
import com.example.listasmart.model.ProductDemand

data class RegisteredPrice(
    val product: Product,
    val market: Market,
    val priceCents: Long,
)

data class ProductSummary(
    val product: Product,
    val minPriceCents: Long?,
)

interface PriceComparisonRepository {

    fun registerPrice(
        productName: String,
        marketName: String,
        priceCents: Long,
        category: String? = null,
        barcode: String? = null,
        recordedAt: Long? = null,
    ): RegisteredPrice

    fun markets(): List<Market>

    fun pricesForProduct(productName: String): List<MarketPrice>

    fun compareList(demands: List<ProductDemand>): ListPriceComparison

    fun searchCatalog(query: String): List<ProductSummary>

    fun productByBarcode(barcode: String): Product?

    fun productByName(name: String): Product?

    fun setProductFavorite(productId: Long, favorite: Boolean): Boolean

    fun registerProduct(
        name: String,
        brand: String? = null,
        category: String? = null,
        barcode: String? = null,
    ): Product
}

class SqlitePriceComparisonRepository(
    private val database: Database,
    private val clock: () -> Long = System::currentTimeMillis,
) : PriceComparisonRepository {

    override fun registerPrice(
        productName: String,
        marketName: String,
        priceCents: Long,
        category: String?,
        barcode: String?,
        recordedAt: Long?,
    ): RegisteredPrice {
        val product = findOrCreateProduct(productName, category, barcode)
        val market = findOrCreateMarket(marketName)
        PriceRecordDao.insert(database, product.id, market.id, priceCents, recordedAt ?: clock())
        return RegisteredPrice(product, market, priceCents)
    }

    override fun markets(): List<Market> = MarketDao.selectAll(database)

    override fun pricesForProduct(productName: String): List<MarketPrice> {
        val product = ProductDao.findByNormalizedName(database, normalize(productName))
            ?: return emptyList()
        val latest = latestPerProductMarket(PriceRecordDao.selectForProducts(database, listOf(product.id)))
        return latest.values
            .map { MarketPrice(it.marketId, it.marketName, it.priceCents, it.recordedAt) }
            .sortedBy { it.priceCents }
    }

    override fun compareList(demands: List<ProductDemand>): ListPriceComparison {
        val quantityByName: Map<String, Int> = demands
            .filter { it.productName.isNotBlank() }
            .groupBy { normalize(it.productName) }
            .mapValues { (_, group) -> group.sumOf { it.quantity } }

        val totalProducts = quantityByName.size
        if (totalProducts == 0) return ListPriceComparison(0, emptyList(), null)

        val quantityByProductId = HashMap<Long, Int>()
        for ((name, quantity) in quantityByName) {
            val product = ProductDao.findByNormalizedName(database, name) ?: continue
            quantityByProductId[product.id] = quantity
        }

        val latest = latestPerProductMarket(
            PriceRecordDao.selectForProducts(database, quantityByProductId.keys.toList()),
        )

        data class Acc(val name: String, var total: Long = 0L, var covered: Int = 0)
        val byMarket = LinkedHashMap<Long, Acc>()
        for ((key, row) in latest) {
            val quantity = quantityByProductId[key.productId] ?: continue
            val acc = byMarket.getOrPut(row.marketId) { Acc(row.marketName) }
            acc.total += row.priceCents * quantity
            acc.covered += 1
        }

        val markets = byMarket.entries
            .map { (marketId, acc) ->
                MarketTotal(
                    marketId = marketId,
                    marketName = acc.name,
                    totalCents = acc.total,
                    coveredProducts = acc.covered,
                    totalProducts = totalProducts,
                )
            }
            .sortedWith(compareByDescending<MarketTotal> { it.coveredProducts }.thenBy { it.totalCents })

        return ListPriceComparison(
            totalProducts = totalProducts,
            markets = markets,
            cheapest = markets.firstOrNull(),
        )
    }

    override fun searchCatalog(query: String): List<ProductSummary> {
        val normalized = normalize(query)
        val products =
            if (normalized.isEmpty()) ProductDao.selectAll(database)
            else ProductDao.search(database, normalized)
        if (products.isEmpty()) return emptyList()

        val latest = latestPerProductMarket(
            PriceRecordDao.selectForProducts(database, products.map { it.id }),
        )
        val minByProduct = HashMap<Long, Long>()
        for ((key, row) in latest) {
            val current = minByProduct[key.productId]
            if (current == null || row.priceCents < current) {
                minByProduct[key.productId] = row.priceCents
            }
        }
        return products.map { ProductSummary(it, minByProduct[it.id]) }
    }

    override fun productByBarcode(barcode: String): Product? {
        val trimmed = barcode.trim()
        if (trimmed.isEmpty()) return null
        return ProductDao.findByBarcode(database, trimmed)
    }

    override fun productByName(name: String): Product? {
        val normalized = normalize(name)
        if (normalized.isEmpty()) return null
        return ProductDao.findByNormalizedName(database, normalized)
    }

    override fun setProductFavorite(productId: Long, favorite: Boolean): Boolean =
        ProductDao.setFavorite(database, productId, favorite)

    override fun registerProduct(
        name: String,
        brand: String?,
        category: String?,
        barcode: String?,
    ): Product = findOrCreateProduct(name, category, barcode, brand)

    private data class ProductMarketKey(val productId: Long, val marketId: Long)

    private fun latestPerProductMarket(rows: List<PriceRow>): Map<ProductMarketKey, PriceRow> {
        val latest = HashMap<ProductMarketKey, PriceRow>()
        for (row in rows) {
            val key = ProductMarketKey(row.productId, row.marketId)
            val current = latest[key]
            if (current == null || row.recordedAt >= current.recordedAt) {
                latest[key] = row
            }
        }
        return latest
    }

    private fun findOrCreateProduct(
        name: String,
        category: String?,
        barcode: String?,
        brand: String? = null,
    ): Product {
        val normalized = normalize(name)
        ProductDao.findByNormalizedName(database, normalized)?.let { return it }
        val displayName = name.trim()
        val cleanCategory = category?.trim()?.ifBlank { null }
        val cleanBarcode = barcode?.trim()?.ifBlank { null }
        val cleanBrand = brand?.trim()?.ifBlank { null }
        val id = ProductDao.insert(
            db = database,
            name = displayName,
            normalizedName = normalized,
            category = cleanCategory,
            barcode = cleanBarcode,
            createdAt = clock(),
            brand = cleanBrand,
        )
        return Product(id, displayName, cleanCategory, cleanBarcode, clock(), cleanBrand)
    }

    private fun findOrCreateMarket(name: String): Market {
        val normalized = normalize(name)
        MarketDao.findByNormalizedName(database, normalized)?.let { return it }
        val displayName = name.trim()
        val id = MarketDao.insert(database, displayName, normalized, clock())
        return Market(id, displayName, clock())
    }

    private fun normalize(value: String): String = value.trim().lowercase()

    companion object {
        fun create(context: Context): SqlitePriceComparisonRepository =
            SqlitePriceComparisonRepository(
                AndroidDatabase(DatabaseHelper(context.applicationContext).writableDatabase),
            )
    }
}
