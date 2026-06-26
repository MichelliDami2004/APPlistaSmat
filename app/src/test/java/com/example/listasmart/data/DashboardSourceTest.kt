package com.example.listasmart.data

import com.example.listasmart.model.MarketRank
import com.example.listasmart.model.ProductDemand
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.ComparacaoProdutoDto
import com.example.listasmart.network.dto.CompararListaRequest
import com.example.listasmart.network.dto.CompararListaResponseDto
import com.example.listasmart.network.dto.ContribuirPrecoRequest
import com.example.listasmart.network.dto.MercadoDto
import com.example.listasmart.network.dto.PrecoDto
import com.example.listasmart.network.dto.ProdutoDto
import com.example.listasmart.network.dto.SolicitacaoDto
import com.example.listasmart.network.dto.SolicitarProdutoRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardSourceTest {

    private fun produto(id: String, nome: String) =
        ProdutoDto(id, "000$id", nome, "Marca", "Categoria", null, "Aprovado", null)

    private fun preco(mercadoId: String, mercado: String, preco: Double, data: String) =
        PrecoDto(mercadoId, mercado, preco, data)

    private val comparison = object : ComparisonSource {
        override suspend fun compareList(demands: List<ProductDemand>): ListComparisonData =
            ListComparisonData(
                markets = listOf(MarketBreakdown("Giassi", 1000L, 1, 1, emptyList())),
                savingsCents = 300L,
                perProductCheapest = emptyList(),
                requestedProductCount = demands.size,
            )
    }

    private val api = object : CatalogApi {
        override suspend fun buscarProdutos(nome: String?): List<ProdutoDto> =
            listOf(produto("p1", "Arroz"))

        override suspend fun precosDoProduto(produtoId: String): List<PrecoDto> =
            listOf(
                preco("m1", "Giassi", 9.0, "2026-02-01T00:00:00Z"),
                preco("m1", "Giassi", 10.0, "2026-01-01T00:00:00Z"),
            )

        override suspend fun produtoPorId(id: String): ProdutoDto = error("não usado")
        override suspend fun produtoPorCodigoBarras(codigo: String): ProdutoDto = error("não usado")
        override suspend fun mercados(): List<MercadoDto> = error("não usado")
        override suspend fun contribuirPreco(usuarioId: String, req: ContribuirPrecoRequest): PrecoDto = error("não usado")
        override suspend fun solicitarProduto(usuarioId: String, req: SolicitarProdutoRequest): SolicitacaoDto = error("não usado")
        override suspend fun compararLista(req: CompararListaRequest): CompararListaResponseDto = error("não usado")
        override suspend fun compararProduto(produtoId: String): List<ComparacaoProdutoDto> = error("não usado")
    }

    @Test
    fun `agrega economia, ranking e variacao`() = runTest {
        val repo = ApiDashboardRepository(comparison, api)
        val lists = listOf(
            DashboardListInput("Lista 1", listOf(ProductDemand("Arroz", 1)), 1000L),
            DashboardListInput("Lista 2", listOf(ProductDemand("Arroz", 1)), 1000L),
        )

        val data = repo.load(lists)

        assertEquals(2, data.listCount)
        assertEquals(2000L, data.totalEstimatedCents)
        assertEquals(1000L, data.averagePerListCents)
        assertEquals(600L, data.totalSavingsCents)
        assertEquals(2, data.comparedListCount)
        assertEquals(listOf(MarketRank("Giassi", 2)), data.cheapestMarkets)

        assertEquals(1, data.priceTrends.size)
        val trend = data.priceTrends.first()
        assertEquals("Arroz", trend.productName)
        assertEquals("Giassi", trend.marketName)
        assertEquals(900L, trend.currentCents)
        assertEquals(1000L, trend.previousCents)
        assertEquals(-100L, trend.deltaCents)
    }

    @Test
    fun `lista sem itens nao quebra e fica sem economia`() = runTest {
        val repo = ApiDashboardRepository(comparison, api)
        val data = repo.load(listOf(DashboardListInput("Vazia", emptyList(), 0L)))

        assertEquals(1, data.listCount)
        assertEquals(0L, data.totalSavingsCents)
        assertEquals(0, data.comparedListCount)
        assertEquals(emptyList<MarketRank>(), data.cheapestMarkets)
    }
}
