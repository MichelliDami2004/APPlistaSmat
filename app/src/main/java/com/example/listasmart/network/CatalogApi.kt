package com.example.listasmart.network

import com.example.listasmart.network.dto.ComparacaoProdutoDto
import com.example.listasmart.network.dto.CompararListaRequest
import com.example.listasmart.network.dto.CompararListaResponseDto
import com.example.listasmart.network.dto.ContribuirPrecoRequest
import com.example.listasmart.network.dto.MercadoDto
import com.example.listasmart.network.dto.PrecoDto
import com.example.listasmart.network.dto.ProdutoDto
import com.example.listasmart.network.dto.SolicitacaoDto
import com.example.listasmart.network.dto.SolicitarProdutoRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogApi {

    @GET("api/produtos")
    suspend fun buscarProdutos(@Query("nome") nome: String?): List<ProdutoDto>

    @GET("api/produtos/{id}")
    suspend fun produtoPorId(@Path("id") id: String): ProdutoDto

    @GET("api/produtos/codigo-barras/{codigo}")
    suspend fun produtoPorCodigoBarras(@Path("codigo") codigo: String): ProdutoDto

    @GET("api/precos/produto/{produtoId}")
    suspend fun precosDoProduto(@Path("produtoId") produtoId: String): List<PrecoDto>

    @GET("api/mercados")
    suspend fun mercados(): List<MercadoDto>

    @POST("api/precos")
    suspend fun contribuirPreco(
        @Header("X-Usuario-Id") usuarioId: String,
        @Body req: ContribuirPrecoRequest,
    ): PrecoDto

    @POST("api/produtos/solicitar")
    suspend fun solicitarProduto(
        @Header("X-Usuario-Id") usuarioId: String,
        @Body req: SolicitarProdutoRequest,
    ): SolicitacaoDto

    @POST("api/comparacao/lista")
    suspend fun compararLista(@Body req: CompararListaRequest): CompararListaResponseDto

    @GET("api/comparacao/produto/{produtoId}")
    suspend fun compararProduto(@Path("produtoId") produtoId: String): List<ComparacaoProdutoDto>
}
