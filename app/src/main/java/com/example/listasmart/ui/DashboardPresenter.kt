package com.example.listasmart.ui

import com.example.listasmart.data.DashboardListInput
import com.example.listasmart.data.DashboardSource
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.DashboardData
import com.example.listasmart.model.ProductDemand
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface DashboardView {
    fun showLoading()
    fun showData(data: DashboardData)
    fun showError()
}

class DashboardPresenter(
    private val lists: ShoppingListRepository,
    private val source: DashboardSource,
    private val view: DashboardView,
    private val scope: CoroutineScope,
) {

    fun load() {
        view.showLoading()
        scope.launch {
            val inputs = lists.getAllLists().map { list ->
                val detail = lists.getListWithItems(list.id)
                val demands = detail?.items.orEmpty().map { ProductDemand(it.name, it.quantity) }
                DashboardListInput(
                    name = list.name,
                    demands = demands,
                    localTotalCents = detail?.totalEstimatedCents ?: 0L,
                    createdAtMillis = if (list.createdAt > 0L) list.createdAt else list.updatedAt,
                )
            }
            val data = try {
                source.load(inputs)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showError()
                return@launch
            }
            view.showData(data)
        }
    }
}
