package com.example.listasmart.model

data class ListSaving(
    val listName: String,
    val cheapestMarketName: String?,
    val cheapestTotalCents: Long,
    val savingsCents: Long,
    val createdAtMillis: Long = 0L,
)

data class MarketRank(
    val marketName: String,
    val timesCheapest: Int,
)

data class PriceTrend(
    val productName: String,
    val marketName: String,
    val currentCents: Long,
    val previousCents: Long,
    val points: List<Long> = emptyList(),
) {
    val deltaCents: Long get() = currentCents - previousCents

    val percent: Double get() = if (previousCents > 0L) deltaCents * 100.0 / previousCents else 0.0
}

data class DashboardData(
    val listCount: Int,
    val totalEstimatedCents: Long,
    val averagePerListCents: Long,
    val totalSavingsCents: Long,
    val comparedListCount: Int,
    val listSavings: List<ListSaving>,
    val cheapestMarkets: List<MarketRank>,
    val priceTrends: List<PriceTrend>,
)
