package com.example.listasmart.ui

import com.example.listasmart.data.ComparisonSource
import com.example.listasmart.data.MarketBreakdown
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ProductDemand
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class BestSplitEntry(
    val productName: String,
    val quantity: Int,
    val marketName: String,
    val totalCents: Long,
)

interface ComparisonView {

    fun showListName(name: String)

    fun showComparison(markets: List<MarketBreakdown>, cheapestMarketName: String?, savingsCents: Long)

    fun showBestSplit(
        entries: List<BestSplitEntry>,
        totalCents: Long,
        savingsVsSingleCents: Long,
        uncoveredProducts: Int,
    )

    fun showNoPrices()

    fun showEmptyList()

    fun showListNotFound()

    fun showError()
}

class ComparisonPresenter(
    private val listRepository: ShoppingListRepository,
    private val comparisonSource: ComparisonSource,
    private val view: ComparisonView,
    private val listId: Long,
    private val scope: CoroutineScope,
) {

    fun load() {
        val detail = listRepository.getListWithItems(listId)
        if (detail == null) {
            view.showListNotFound()
            return
        }
        view.showListName(detail.shoppingList.name)

        if (detail.items.isEmpty()) {
            view.showEmptyList()
            return
        }

        val demands = detail.items.map { ProductDemand(it.name, it.quantity) }
        scope.launch {
            val data = try {
                comparisonSource.compareList(demands)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showError()
                return@launch
            }

            if (data.markets.isEmpty()) {
                view.showNoPrices()
                return@launch
            }

            view.showComparison(data.markets, data.cheapestMarketName, data.savingsCents)

            val cheapestTotal = data.markets.first().totalCents
            val entries = data.perProductCheapest.map {
                BestSplitEntry(it.productName, it.quantity, it.marketName, it.unitPriceCents * it.quantity)
            }
            val splitTotal = entries.sumOf { it.totalCents }
            view.showBestSplit(
                entries = entries,
                totalCents = splitTotal,
                savingsVsSingleCents = (cheapestTotal - splitTotal).coerceAtLeast(0L),
                uncoveredProducts = data.requestedProductCount - entries.size,
            )
        }
    }

    fun swapProduct(oldName: String, newName: String) {
        val replacement = newName.trim()
        if (replacement.isEmpty()) return
        val detail = listRepository.getListWithItems(listId) ?: return
        val item = detail.items.firstOrNull { it.name.equals(oldName, ignoreCase = true) } ?: return
        if (listRepository.updateItem(item.copy(name = replacement))) {
            load()
        }
    }
}
