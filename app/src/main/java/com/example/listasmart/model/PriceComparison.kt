package com.example.listasmart.model

data class MarketPrice(
    val marketId: Long,
    val marketName: String,
    val priceCents: Long,
    val recordedAt: Long = 0L,
)

data class ProductDemand(
    val productName: String,
    val quantity: Int = 1,
)

data class MarketTotal(
    val marketId: Long,
    val marketName: String,
    val totalCents: Long,
    val coveredProducts: Int,
    val totalProducts: Int,
) {
    val isComplete: Boolean get() = coveredProducts == totalProducts
}

data class ListPriceComparison(
    val totalProducts: Int,
    val markets: List<MarketTotal>,
    val cheapest: MarketTotal?,
)
