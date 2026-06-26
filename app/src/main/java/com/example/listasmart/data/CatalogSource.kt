package com.example.listasmart.data

import com.example.listasmart.model.MarketPrice
import com.example.listasmart.model.Product
import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.PrecoDto
import com.example.listasmart.network.dto.ProdutoDto
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

data class ProductDetail(
    val product: Product,
    val prices: List<MarketPrice>,
)

interface CatalogSource {

    suspend fun searchCatalog(query: String): List<ProductSummary>

    suspend fun productDetail(apiId: String): ProductDetail?

    suspend fun productDetailByName(name: String): ProductDetail?

    suspend fun productByBarcode(barcode: String): ProductSummary?
}

class ApiCatalogRepository(
    private val api: CatalogApi = ApiClient.catalog,
) : CatalogSource {

    override suspend fun searchCatalog(query: String): List<ProductSummary> {
        val termo = query.trim().ifBlank { null }
        return api.buscarProdutos(termo).map { it.toSummary() }
    }

    override suspend fun productDetail(apiId: String): ProductDetail? {
        val produto = try {
            api.produtoPorId(apiId)
        } catch (e: HttpException) {
            if (e.code() == 404) return null else throw e
        }
        return ProductDetail(produto.toProduct(), latestPricesByMarket(api.precosDoProduto(apiId)))
    }

    override suspend fun productByBarcode(barcode: String): ProductSummary? {
        val codigo = barcode.trim()
        if (codigo.isEmpty()) return null
        return try {
            api.produtoPorCodigoBarras(codigo).toSummary()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
    }

    override suspend fun productDetailByName(name: String): ProductDetail? {
        val alvo = name.trim()
        if (alvo.isEmpty()) return null
        val resultados = api.buscarProdutos(alvo)
        val match = resultados.firstOrNull { it.nome.equals(alvo, ignoreCase = true) }
            ?: resultados.firstOrNull()
            ?: return null
        return productDetail(match.id)
    }

    private fun ProdutoDto.toSummary(): ProductSummary =
        ProductSummary(
            product = toProduct(),
            minPriceCents = menorPreco?.toCents(),
        )

    private fun ProdutoDto.toProduct(): Product =
        Product(
            id = 0L,
            name = nome,
            category = categoria,
            barcode = codigoBarras,
            brand = marca,
            apiId = id,
            imageUrl = urlImagem,
        )

    private fun latestPricesByMarket(precos: List<PrecoDto>): List<MarketPrice> =
        precos
            .groupBy { it.mercadoId }
            .map { (_, grupo) -> grupo.maxBy { it.dataCadastro } }
            .map {
                MarketPrice(
                    marketId = 0L,
                    marketName = it.mercado,
                    priceCents = it.preco.toCents(),
                    recordedAt = parseEpochMs(it.dataCadastro),
                )
            }
            .sortedBy { it.priceCents }

    private fun Double.toCents(): Long = (this * 100).roundToLong()

    private fun parseEpochMs(iso: String): Long =
        try {
            DATE_FORMAT.parse(iso.take(10))?.time ?: 0L
        } catch (e: Exception) {
            0L
        }

    private companion object {
        val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
}
