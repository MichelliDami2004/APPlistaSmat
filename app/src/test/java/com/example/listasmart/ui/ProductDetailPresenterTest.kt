package com.example.listasmart.ui

import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.FavoriteMarket
import com.example.listasmart.data.FavoriteProduct
import com.example.listasmart.data.Favorites
import com.example.listasmart.data.FavoritosSource
import com.example.listasmart.data.ProductDetail
import com.example.listasmart.data.ProductSummary
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.MarketPrice
import com.example.listasmart.model.Product
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailPresenterTest {

    private class RecordingView : ProductDetailView {
        var productName: String? = null
        var productBrand: String? = null
        var favorite: Boolean? = null
        var cheapestMarket: String? = null
        var cheapestPrice: Long? = null
        var cheapestDaysAgo: Int? = null
        var prices: List<MarketPrice>? = null
        var noPrices = false
        var addedToList: String? = null
        var closed = false
        var errorShown = false

        override fun showProduct(name: String, brand: String?) {
            productName = name
            productBrand = brand
        }
        override fun showFavorite(favorite: Boolean) { this.favorite = favorite }
        override fun showCheapest(marketName: String, priceCents: Long, daysAgo: Int) {
            cheapestMarket = marketName
            cheapestPrice = priceCents
            cheapestDaysAgo = daysAgo
        }
        override fun showPrices(prices: List<MarketPrice>) { this.prices = prices }
        override fun showNoPrices() { noPrices = true }
        override fun showAddedToList(listName: String) { addedToList = listName }
        override fun closeNotFound() { closed = true }
        override fun showError() { errorShown = true }
    }

    private class FakeCatalog(
        private val detail: ProductDetail?,
        private val fail: Boolean = false,
    ) : CatalogSource {
        override suspend fun searchCatalog(query: String): List<ProductSummary> = emptyList()
        override suspend fun productDetail(apiId: String): ProductDetail? {
            if (fail) throw RuntimeException("falha simulada de rede")
            return detail
        }
        override suspend fun productDetailByName(name: String): ProductDetail? {
            if (fail) throw RuntimeException("falha simulada de rede")
            return detail
        }
        override suspend fun productByBarcode(barcode: String): ProductSummary? = null
    }

    private class FakeListRepository(
        private val lists: List<ShoppingList> = emptyList(),
    ) : ShoppingListRepository {
        var createdListName: String? = null
        var addedItem: ListItem? = null

        override fun getAllLists(): List<ShoppingList> = lists
        override fun getListWithItems(listId: Long): ShoppingListWithItems? = null
        override fun createList(name: String): Long {
            createdListName = name
            return 77L
        }
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = false
        override fun addItem(item: ListItem): Long {
            addedItem = item
            return 1L
        }
        override fun updateItem(item: ListItem): Boolean = false
        override fun deleteItem(itemId: Long): Boolean = false
    }

    private class FakeFavorites(
        private val initiallyFavorite: Boolean = false,
        private val failWrite: Boolean = false,
    ) : FavoritosSource {
        var lastSetProductId: String? = null
        var lastSetProductValue: Boolean? = null

        override suspend fun list(userId: String): Favorites =
            Favorites(emptyList(), emptyList())

        override suspend fun isProductFavorite(userId: String, productApiId: String): Boolean =
            initiallyFavorite

        override suspend fun setProductFavorite(
            userId: String,
            productApiId: String,
            favorite: Boolean,
        ): Boolean {
            lastSetProductId = productApiId
            lastSetProductValue = favorite
            return !failWrite
        }

        override suspend fun setMarketFavorite(
            userId: String,
            marketId: String,
            favorite: Boolean,
        ): Boolean = !failWrite
    }

    private val view = RecordingView()

    private val arroz = Product(
        id = 0,
        name = "Arroz Tio João 5kg",
        brand = "Tio João",
        favorite = false,
        apiId = "0000000000000000000000b1",
    )

    private fun TestScope.presenter(
        catalog: FakeCatalog,
        listRepo: FakeListRepository = FakeListRepository(),
        nowMs: Long = DAY * 10,
    ) = ProductDetailPresenter(catalog, listRepo, view, this, clock = { nowMs })

    private fun TestScope.presenterWithFavorites(
        catalog: FakeCatalog,
        favorites: FakeFavorites,
        userId: String? = "user-1",
    ) = ProductDetailPresenter(
        catalog, FakeListRepository(), view, this, { DAY * 10 }, favorites, userId,
    )

    @Test
    fun `carrega produto com menor preco em destaque e recencia em dias`() = runTest {
        val prices = listOf(
            MarketPrice(0, "Giassi Supermercados", 1890L, recordedAt = DAY * 10),
            MarketPrice(0, "Bistek Supermercados", 1990L, recordedAt = DAY * 9),
        )
        presenter(FakeCatalog(ProductDetail(arroz, prices))).load(arroz.apiId!!)
        advanceUntilIdle()

        assertEquals("Arroz Tio João 5kg", view.productName)
        assertEquals("Tio João", view.productBrand)
        assertEquals(false, view.favorite)
        assertEquals("Giassi Supermercados", view.cheapestMarket)
        assertEquals(1890L, view.cheapestPrice)
        assertEquals(0, view.cheapestDaysAgo)
        assertEquals(prices, view.prices)
        assertFalse(view.noPrices)
    }

    @Test
    fun `recencia de ontem e calculada como 1 dia`() = runTest {
        val prices = listOf(MarketPrice(0, "Giassi", 1890L, recordedAt = DAY * 9))
        presenter(FakeCatalog(ProductDetail(arroz, prices)), nowMs = DAY * 10).load(arroz.apiId!!)
        advanceUntilIdle()

        assertEquals(1, view.cheapestDaysAgo)
    }

    @Test
    fun `produto inexistente fecha a tela`() = runTest {
        presenter(FakeCatalog(detail = null)).load("inexistente")
        advanceUntilIdle()

        assertTrue(view.closed)
        assertNull(view.productName)
    }

    @Test
    fun `falha de rede aciona o estado de erro`() = runTest {
        presenter(FakeCatalog(detail = null, fail = true)).load(arroz.apiId!!)
        advanceUntilIdle()

        assertTrue(view.errorShown)
        assertNull(view.productName)
    }

    @Test
    fun `produto sem precos mostra estado vazio`() = runTest {
        presenter(FakeCatalog(ProductDetail(arroz, emptyList()))).load(arroz.apiId!!)
        advanceUntilIdle()

        assertTrue(view.noPrices)
        assertNull(view.cheapestMarket)
    }

    @Test
    fun `alternar favorito reflete na view (estado de sessao)`() = runTest {
        val presenter = presenter(FakeCatalog(ProductDetail(arroz, emptyList())))
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        presenter.toggleFavorite()
        assertEquals(true, view.favorite)

        presenter.toggleFavorite()
        assertEquals(false, view.favorite)
    }

    @Test
    fun `adicionar a lista usa a lista mais recente com menor preco e mercado`() = runTest {
        val prices = listOf(MarketPrice(0, "Giassi Supermercados", 1890L, recordedAt = DAY))
        val listRepo = FakeListRepository(
            lists = listOf(ShoppingList(id = 3, name = "Compras da Semana", createdAt = 0, updatedAt = 0)),
        )
        val presenter = presenter(FakeCatalog(ProductDetail(arroz, prices)), listRepo)
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        presenter.addToList("Minha lista")

        assertNull(listRepo.createdListName)
        assertEquals(3L, listRepo.addedItem?.listId)
        assertEquals("Arroz Tio João 5kg", listRepo.addedItem?.name)
        assertEquals(1890L, listRepo.addedItem?.unitPriceCents)
        assertEquals("Giassi Supermercados", listRepo.addedItem?.supermarket)
        assertEquals("Compras da Semana", view.addedToList)
    }

    @Test
    fun `adicionar a lista cria a lista padrao quando nao ha nenhuma`() = runTest {
        val listRepo = FakeListRepository(lists = emptyList())
        val presenter = presenter(FakeCatalog(ProductDetail(arroz, emptyList())), listRepo)
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        presenter.addToList("Minha lista")

        assertEquals("Minha lista", listRepo.createdListName)
        assertEquals(77L, listRepo.addedItem?.listId)
        assertEquals(0L, listRepo.addedItem?.unitPriceCents)
        assertEquals("Minha lista", view.addedToList)
    }

    @Test
    fun `carga reflete favorito persistido na API`() = runTest {
        val presenter = presenterWithFavorites(
            FakeCatalog(ProductDetail(arroz, emptyList())),
            FakeFavorites(initiallyFavorite = true),
        )
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        assertEquals(true, view.favorite)
    }

    @Test
    fun `favoritar persiste na API`() = runTest {
        val favorites = FakeFavorites(initiallyFavorite = false)
        val presenter = presenterWithFavorites(FakeCatalog(ProductDetail(arroz, emptyList())), favorites)
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        presenter.toggleFavorite()
        advanceUntilIdle()

        assertEquals(true, view.favorite)
        assertEquals(arroz.apiId, favorites.lastSetProductId)
        assertEquals(true, favorites.lastSetProductValue)
    }

    @Test
    fun `falha ao favoritar reverte o coracao`() = runTest {
        val favorites = FakeFavorites(initiallyFavorite = false, failWrite = true)
        val presenter = presenterWithFavorites(FakeCatalog(ProductDetail(arroz, emptyList())), favorites)
        presenter.load(arroz.apiId!!)
        advanceUntilIdle()

        presenter.toggleFavorite()
        assertEquals(true, view.favorite)
        advanceUntilIdle()
        assertEquals(false, view.favorite)
    }

    private companion object {
        const val DAY: Long = 24L * 60L * 60L * 1000L
    }
}
