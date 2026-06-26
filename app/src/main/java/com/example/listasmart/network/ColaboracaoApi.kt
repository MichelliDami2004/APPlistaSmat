package com.example.listasmart.network

import com.example.listasmart.network.dto.ContribuicaoDto
import com.example.listasmart.network.dto.RankingItemDto
import com.example.listasmart.network.dto.ResumoColaboracaoDto
import retrofit2.http.GET
import retrofit2.http.Header

interface ColaboracaoApi {

    @GET("api/colaboracao/resumo")
    suspend fun resumo(@Header("X-Usuario-Id") usuarioId: String): ResumoColaboracaoDto

    @GET("api/colaboracao/contribuicoes")
    suspend fun contribuicoes(@Header("X-Usuario-Id") usuarioId: String): List<ContribuicaoDto>

    @GET("api/colaboracao/ranking")
    suspend fun ranking(): List<RankingItemDto>
}
