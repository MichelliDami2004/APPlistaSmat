package com.example.listasmart.data

import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.SolicitarProdutoRequest
import retrofit2.HttpException

sealed interface RequestProductResult {
    data class Success(val productName: String) : RequestProductResult
    data object NotLoggedIn : RequestProductResult
    data object Conflict : RequestProductResult
    data object NetworkError : RequestProductResult
}

interface ProductRequestSource {
    suspend fun request(
        name: String,
        brand: String?,
        category: String?,
        barcode: String?,
        userId: String?,
    ): RequestProductResult
}

class ApiProductRequestRepository(
    private val api: CatalogApi = ApiClient.catalog,
) : ProductRequestSource {

    override suspend fun request(
        name: String,
        brand: String?,
        category: String?,
        barcode: String?,
        userId: String?,
    ): RequestProductResult {
        if (userId.isNullOrBlank()) return RequestProductResult.NotLoggedIn
        return try {
            val solicitacao = api.solicitarProduto(
                usuarioId = userId,
                req = SolicitarProdutoRequest(
                    codigoBarras = barcode,
                    nome = name,
                    marca = brand,
                    categoria = category,
                ),
            )
            RequestProductResult.Success(solicitacao.nome)
        } catch (e: HttpException) {
            when (e.code()) {
                401 -> RequestProductResult.NotLoggedIn
                409 -> RequestProductResult.Conflict
                else -> RequestProductResult.NetworkError
            }
        } catch (e: Exception) {
            RequestProductResult.NetworkError
        }
    }
}
