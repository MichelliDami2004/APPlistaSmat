package com.example.listasmart.ui

import com.example.listasmart.data.CatalogOption
import com.example.listasmart.data.ContributeResult
import com.example.listasmart.data.ContributionOptions
import com.example.listasmart.data.MarketPriceRef
import com.example.listasmart.data.PriceContributionSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterPricePresenterTest {

    private class RecordingView : RegisterPriceView {
        var products: List<String>? = null
        var markets: List<String>? = null
        var brands: Map<String, String?>? = null
        var clearedErrors = false
        var productError = false
        var marketError = false
        var priceError = false
        var notLoggedIn = false
        var errorShown = false
        var outOfRange: Pair<Long, Boolean>? = null
        var saved: Triple<String, String, Long>? = null

        override fun showOptions(
            productNames: List<String>,
            marketNames: List<String>,
            brandByProduct: Map<String, String?>,
        ) {
            products = productNames
            markets = marketNames
            brands = brandByProduct
        }
        override fun clearErrors() { clearedErrors = true }
        override fun showProductError() { productError = true }
        override fun showMarketError() { marketError = true }
        override fun showPriceError() { priceError = true }
        override fun showPriceOutOfRange(referenceCents: Long, sameMarket: Boolean) {
            outOfRange = referenceCents to sameMarket
        }
        override fun showNotLoggedIn() { notLoggedIn = true }
        override fun showError() { errorShown = true }
        override fun onPriceSaved(productName: String, marketName: String, priceCents: Long) {
            saved = Triple(productName, marketName, priceCents)
        }
    }

    private class FakeSource(
        private val result: ContributeResult = ContributeResult.Success,
        private val references: List<MarketPriceRef> = emptyList(),
    ) : PriceContributionSource {
        var contributeCalls = 0
        var lastProductId: String? = null
        var lastMarketId: String? = null
        var lastPriceCents: Long? = null
        var lastUserId: String? = null

        override suspend fun loadOptions(): ContributionOptions =
            ContributionOptions(
                products = listOf(CatalogOption("p1", "Arroz Tio João 5kg", "Tio João")),
                markets = listOf(
                    CatalogOption("m1", "Giassi Supermercados"),
                    CatalogOption("m2", "Bistek Supermercados"),
                ),
            )

        override suspend fun latestPrices(productId: String): List<MarketPriceRef> = references

        override suspend fun contribute(
            productId: String,
            marketId: String,
            priceCents: Long,
            userId: String?,
        ): ContributeResult {
            contributeCalls++
            lastProductId = productId
            lastMarketId = marketId
            lastPriceCents = priceCents
            lastUserId = userId
            return result
        }
    }

    private val view = RecordingView()

    @Test
    fun `loadOptions popula produtos, mercados e marcas`() = runTest {
        RegisterPricePresenter(FakeSource(), view, this) { "u1" }.loadOptions()
        advanceUntilIdle()

        assertEquals(listOf("Arroz Tio João 5kg"), view.products)
        assertEquals(listOf("Giassi Supermercados", "Bistek Supermercados"), view.markets)
        assertEquals("Tio João", view.brands?.get("Arroz Tio João 5kg"))
    }

    @Test
    fun `salvar valido resolve ids e grava`() = runTest {
        val source = FakeSource()
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "18,90", recordedAt = 123L)
        advanceUntilIdle()

        assertTrue(view.clearedErrors)
        assertEquals("p1", source.lastProductId)
        assertEquals("m1", source.lastMarketId)
        assertEquals(1890L, source.lastPriceCents)
        assertEquals("u1", source.lastUserId)
        assertEquals(Triple("Arroz Tio João 5kg", "Giassi Supermercados", 1890L), view.saved)
    }

    @Test
    fun `produto fora do catalogo nao grava`() = runTest {
        val source = FakeSource()
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Inexistente", "Giassi Supermercados", "18,90", 1L)
        advanceUntilIdle()

        assertTrue(view.productError)
        assertEquals(0, source.contributeCalls)
        assertNull(view.saved)
    }

    @Test
    fun `mercado fora do catalogo nao grava`() = runTest {
        val source = FakeSource()
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Outro", "18,90", 1L)
        advanceUntilIdle()

        assertTrue(view.marketError)
        assertEquals(0, source.contributeCalls)
    }

    @Test
    fun `preco invalido nao grava`() = runTest {
        val source = FakeSource()
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "abc", 1L)
        advanceUntilIdle()

        assertTrue(view.priceError)
        assertEquals(0, source.contributeCalls)
    }

    @Test
    fun `sem login aciona o aviso de login`() = runTest {
        val source = FakeSource(result = ContributeResult.NotLoggedIn)
        val presenter = RegisterPricePresenter(source, view, this) { null }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "18,90", 1L)
        advanceUntilIdle()

        assertTrue(view.notLoggedIn)
        assertNull(view.saved)
    }

    @Test
    fun `preco coerente com o mesmo mercado grava`() = runTest {

        val source = FakeSource(references = listOf(MarketPriceRef("m1", 1800L)))
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "18,90", 1L)
        advanceUntilIdle()

        assertNull(view.outOfRange)
        assertEquals(1, source.contributeCalls)
        assertEquals(1890L, source.lastPriceCents)
    }

    @Test
    fun `preco absurdo no mesmo mercado bloqueia`() = runTest {

        val source = FakeSource(references = listOf(MarketPriceRef("m1", 1800L)))
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "189,00", 1L)
        advanceUntilIdle()

        assertEquals(1800L to true, view.outOfRange)
        assertEquals(0, source.contributeCalls)
        assertNull(view.saved)
    }

    @Test
    fun `sem preco no mercado usa media dos outros e bloqueia fora da margem`() = runTest {

        val source = FakeSource(references = listOf(MarketPriceRef("m2", 2000L)))
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "5,00", 1L)
        advanceUntilIdle()

        assertEquals(2000L to false, view.outOfRange)
        assertEquals(0, source.contributeCalls)
    }

    @Test
    fun `primeiro preco do produto grava sem referencia`() = runTest {

        val source = FakeSource(references = emptyList())
        val presenter = RegisterPricePresenter(source, view, this) { "u1" }
        presenter.loadOptions()
        advanceUntilIdle()

        presenter.save("Arroz Tio João 5kg", "Giassi Supermercados", "18,90", 1L)
        advanceUntilIdle()

        assertNull(view.outOfRange)
        assertEquals(1, source.contributeCalls)
    }
}
