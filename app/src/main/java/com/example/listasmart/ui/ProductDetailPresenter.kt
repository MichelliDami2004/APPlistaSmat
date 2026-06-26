package com.example.listasmart.ui

import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.FavoritosSource
import com.example.listasmart.data.ProductDetail
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.MarketPrice
import com.example.listasmart.model.Product
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface ProductDetailView {

    fun showProduct(name: String, brand: String?)

    fun showProductImage(imageUrl: String?) {}

    fun showFavorite(favorite: Boolean)

    fun showCheapest(marketName: String, priceCents: Long, daysAgo: Int)

    fun showPrices(prices: List<MarketPrice>)

    fun showNoPrices()

    fun showAddedToList(listName: String)

    fun closeNotFound()

    fun showError()
}

class ProductDetailPresenter(
    private val catalog: CatalogSource,
    private val listRepository: ShoppingListRepository,
    private val view: ProductDetailView,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val favorites: FavoritosSource? = null,
    private val userId: String? = null,
) {

    private val canPersistFavorite: Boolean
        get() = favorites != null && !userId.isNullOrBlank() && !product?.apiId.isNullOrBlank()

    private var product: Product? = null
    private var prices: List<MarketPrice> = emptyList()

    fun load(apiId: String) = loadWith { catalog.productDetail(apiId) }

    fun loadByName(productName: String) = loadWith { catalog.productDetailByName(productName) }

    private fun loadWith(fetch: suspend () -> ProductDetail?) {
        scope.launch {
            val detail = try {
                fetch()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showError()
                return@launch
            }
            if (detail == null) {
                view.closeNotFound()
                return@launch
            }

            product = detail.product
            prices = detail.prices
            view.showProduct(detail.product.name, detail.product.brand)
            view.showProductImage(detail.product.imageUrl)
            view.showFavorite(detail.product.favorite)

            if (canPersistFavorite) {
                val apiId = detail.product.apiId!!
                val isFavorite = try {
                    favorites!!.isProductFavorite(userId!!, apiId)
                } catch (cancel: CancellationException) {
                    throw cancel
                } catch (error: Exception) {
                    detail.product.favorite
                }
                product = product?.copy(favorite = isFavorite)
                view.showFavorite(isFavorite)
            }

            if (prices.isEmpty()) {
                view.showNoPrices()
                return@launch
            }
            val cheapest = prices.first()
            val daysAgo = ((clock() - cheapest.recordedAt) / DAY_MS).coerceAtLeast(0L).toInt()
            view.showCheapest(cheapest.marketName, cheapest.priceCents, daysAgo)
            view.showPrices(prices)
        }
    }

    fun toggleFavorite() {
        val current = product ?: return
        val target = !current.favorite

        product = current.copy(favorite = target)
        view.showFavorite(target)

        if (!canPersistFavorite) return

        val apiId = current.apiId!!
        scope.launch {
            val ok = try {
                favorites!!.setProductFavorite(userId!!, apiId, target)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                false
            }
            if (!ok) {
                product = product?.copy(favorite = !target)
                view.showFavorite(!target)
            }
        }
    }

    fun addToList(defaultListName: String) {
        val current = product ?: return
        val cheapest = prices.firstOrNull()

        val existing = listRepository.getAllLists().firstOrNull()
        val listId = existing?.id ?: listRepository.createList(defaultListName)
        val listName = existing?.name ?: defaultListName

        listRepository.addItem(
            ListItem(
                listId = listId,
                name = current.name,
                quantity = 1,
                unitPriceCents = cheapest?.priceCents ?: 0L,
                supermarket = cheapest?.marketName,
            ),
        )
        view.showAddedToList(listName)
    }

    private companion object {
        const val DAY_MS: Long = 24L * 60L * 60L * 1000L
    }
}
