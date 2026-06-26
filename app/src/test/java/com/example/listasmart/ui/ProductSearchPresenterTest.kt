package com.example.listasmart.ui

import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.ProductDetail
import com.example.listasmart.data.ProductSummary
import com.example.listasmart.model.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductSearchPresenterTest {

    private class RecordingView : ProductSearchView {
        var results: List<ProductSummary>? = null
        var emptyQuery: String? = null
        var errorShown = false

        override fun showResults(results: List<ProductSummary>) { this.results = results }
        override fun showEmpty(query: String) { emptyQuery = query }
        override fun showError() { errorShown = true }
    }

    private class FakeCatalog(
        private val catalog: List<ProductSummary>,
        private val fail: Boolean = false,
    ) : CatalogSource {
        var lastQuery: String? = null

        override suspend fun searchCatalog(query: String): List<ProductSummary> {
            lastQuery = query
            if (fail) throw RuntimeException("falha simulada de rede")
            return catalog
        }

        override suspend fun productDetail(apiId: String): ProductDetail? = null
        override suspend fun productDetailByName(name: String): ProductDetail? = null
        override suspend fun productByBarcode(barcode: String): ProductSummary? = null
    }

    private val view = RecordingView()

    @Test
    fun `resultados sao propagados a view`() = runTest {
        val summary = ProductSummary(Product(1, "Arroz Tio João 5kg"), 1890L)
        val repo = FakeCatalog(listOf(summary))

        ProductSearchPresenter(repo, view, this).search("arroz")
        advanceUntilIdle()

        assertEquals(listOf(summary), view.results)
        assertNull(view.emptyQuery)
        assertFalse(view.errorShown)
        assertEquals("arroz", repo.lastQuery)
    }

    @Test
    fun `sem resultados mostra estado vazio com a consulta aparada`() = runTest {
        ProductSearchPresenter(FakeCatalog(emptyList()), view, this).search("  abacate  ")
        advanceUntilIdle()

        assertEquals("abacate", view.emptyQuery)
        assertNull(view.results)
    }

    @Test
    fun `falha na API aciona o estado de erro`() = runTest {
        ProductSearchPresenter(FakeCatalog(emptyList(), fail = true), view, this).search("arroz")
        advanceUntilIdle()

        assertTrue(view.errorShown)
        assertNull(view.results)
        assertNull(view.emptyQuery)
    }
}
