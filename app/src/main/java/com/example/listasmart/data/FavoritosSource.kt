package com.example.listasmart.data

import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.FavoritosApi
import com.example.listasmart.network.dto.AdicionarFavoritoRequestDto
import kotlin.math.roundToLong

data class FavoriteProduct(
    val apiId: String,
    val name: String,
    val brand: String?,
    val priceCents: Long?,
    val imageUrl: String?,
)

data class FavoriteMarket(
    val id: String,
    val name: String,
    val address: String?,
)

data class Favorites(
    val products: List<FavoriteProduct>,
    val markets: List<FavoriteMarket>,
) {
    val isEmpty: Boolean get() = products.isEmpty() && markets.isEmpty()
}

interface FavoritosSource {
    suspend fun list(userId: String): Favorites

    suspend fun isProductFavorite(userId: String, productApiId: String): Boolean

    suspend fun setProductFavorite(userId: String, productApiId: String, favorite: Boolean): Boolean

    suspend fun setMarketFavorite(userId: String, marketId: String, favorite: Boolean): Boolean
}

class ApiFavoritosRepository(
    private val api: FavoritosApi = ApiClient.favoritos,
) : FavoritosSource {

    override suspend fun list(userId: String): Favorites {
        if (userId.isBlank()) return EMPTY
        return try {
            val dto = api.listar(userId)
            Favorites(
                products = dto.produtos.map {
                    FavoriteProduct(it.id, it.nome, it.marca, it.menorPreco?.toCents(), it.urlImagem)
                },
                markets = dto.mercados.map {
                    FavoriteMarket(it.id, it.nome, it.endereco)
                },
            )
        } catch (e: Exception) {
            EMPTY
        }
    }

    override suspend fun isProductFavorite(userId: String, productApiId: String): Boolean {
        if (userId.isBlank() || productApiId.isBlank()) return false
        return list(userId).products.any { it.apiId == productApiId }
    }

    override suspend fun setProductFavorite(
        userId: String,
        productApiId: String,
        favorite: Boolean,
    ): Boolean = setFavorite(userId, TYPE_PRODUCT, productApiId, favorite)

    override suspend fun setMarketFavorite(
        userId: String,
        marketId: String,
        favorite: Boolean,
    ): Boolean = setFavorite(userId, TYPE_MARKET, marketId, favorite)

    private suspend fun setFavorite(
        userId: String,
        tipo: String,
        alvoId: String,
        favorite: Boolean,
    ): Boolean {
        if (userId.isBlank() || alvoId.isBlank()) return false
        return try {
            if (favorite) {
                api.adicionar(userId, AdicionarFavoritoRequestDto(tipo, alvoId))
            } else {
                api.remover(userId, tipo, alvoId)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun Double.toCents(): Long = (this * 100).roundToLong()

    private companion object {
        const val TYPE_PRODUCT = "Produto"
        const val TYPE_MARKET = "Mercado"
        val EMPTY = Favorites(emptyList(), emptyList())
    }
}
