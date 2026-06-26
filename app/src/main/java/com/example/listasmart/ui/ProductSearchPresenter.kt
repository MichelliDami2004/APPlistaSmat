package com.example.listasmart.ui

import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.ProductSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

interface ProductSearchView {

    fun showResults(results: List<ProductSummary>)

    fun showEmpty(query: String)

    fun showError()
}

class ProductSearchPresenter(
    private val catalog: CatalogSource,
    private val view: ProductSearchView,
    private val scope: CoroutineScope,
) {

    private var searchJob: Job? = null

    fun search(rawQuery: String) {
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(DEBOUNCE_MS)
            try {
                val results = catalog.searchCatalog(rawQuery)
                if (results.isEmpty()) {
                    view.showEmpty(rawQuery.trim())
                } else {
                    view.showResults(results)
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showError()
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 300L
    }
}
