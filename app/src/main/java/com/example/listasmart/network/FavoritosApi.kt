package com.example.listasmart.network

import com.example.listasmart.network.dto.AdicionarFavoritoRequestDto
import com.example.listasmart.network.dto.FavoritoResponseDto
import com.example.listasmart.network.dto.FavoritosResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface FavoritosApi {

    @GET("api/favoritos")
    suspend fun listar(@Header("X-Usuario-Id") usuarioId: String): FavoritosResponseDto

    @POST("api/favoritos")
    suspend fun adicionar(
        @Header("X-Usuario-Id") usuarioId: String,
        @Body req: AdicionarFavoritoRequestDto,
    ): FavoritoResponseDto

    @DELETE("api/favoritos/{tipo}/{alvoId}")
    suspend fun remover(
        @Header("X-Usuario-Id") usuarioId: String,
        @Path("tipo") tipo: String,
        @Path("alvoId") alvoId: String,
    )
}
