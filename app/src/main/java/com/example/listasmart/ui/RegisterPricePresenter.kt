package com.example.listasmart.ui

import com.example.listasmart.data.CatalogOption
import com.example.listasmart.data.ContributeResult
import com.example.listasmart.data.PriceContributionSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface RegisterPriceView {

    fun showOptions(
        productNames: List<String>,
        marketNames: List<String>,
        brandByProduct: Map<String, String?>,
    )

    fun showProductImages(imageByProduct: Map<String, String?>) {}

    fun clearErrors()

    fun showProductError()

    fun showMarketError()

    fun showPriceError()

    fun showPriceOutOfRange(referenceCents: Long, sameMarket: Boolean)

    fun showNotLoggedIn()

    fun showError()

    fun onPriceSaved(productName: String, marketName: String, priceCents: Long)
}

class RegisterPricePresenter(
    private val source: PriceContributionSource,
    private val view: RegisterPriceView,
    private val scope: CoroutineScope,
    private val userIdProvider: () -> String?,
) {

    private var productsByName: Map<String, CatalogOption> = emptyMap()
    private var marketsByName: Map<String, CatalogOption> = emptyMap()

    fun loadOptions() {
        scope.launch {
            val options = try {
                source.loadOptions()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showError()
                return@launch
            }
            productsByName = options.products.associateBy { key(it.name) }
            marketsByName = options.markets.associateBy { key(it.name) }
            view.showOptions(
                productNames = options.products.map { it.name },
                marketNames = options.markets.map { it.name },
                brandByProduct = options.products.associate { it.name to it.brand },
            )
            view.showProductImages(options.products.associate { it.name to it.imageUrl })
        }
    }

    fun save(rawProduct: String, rawMarket: String, rawPrice: String, recordedAt: Long) {
        view.clearErrors()

        val product = productsByName[key(rawProduct)]
        val market = marketsByName[key(rawMarket)]
        val priceCents = MoneyInput.parseCentsOrNull(rawPrice)

        var valid = true
        if (product == null) {
            view.showProductError()
            valid = false
        }
        if (market == null) {
            view.showMarketError()
            valid = false
        }
        if (priceCents == null || priceCents <= 0L) {
            view.showPriceError()
            valid = false
        }
        if (!valid) return

        scope.launch {
            val references = try {
                source.latestPrices(product!!.id)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                emptyList()
            }
            when (val coherence = PriceCoherence.check(priceCents!!, market!!.id, references)) {
                is PriceCoherence.Result.Blocked -> {
                    view.showPriceOutOfRange(coherence.referenceCents, coherence.sameMarket)
                    return@launch
                }
                PriceCoherence.Result.Ok -> Unit
            }

            val result = try {
                source.contribute(product!!.id, market!!.id, priceCents!!, userIdProvider())
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                ContributeResult.NetworkError
            }
            when (result) {
                ContributeResult.Success -> view.onPriceSaved(product!!.name, market!!.name, priceCents!!)
                ContributeResult.NotLoggedIn -> view.showNotLoggedIn()
                else -> view.showError()
            }
        }
    }

    private fun key(value: String): String = value.trim().lowercase()
}
