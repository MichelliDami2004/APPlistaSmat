package com.example.listasmart.data

import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.ColaboracaoApi
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

data class ColaboracaoResumo(
    val points: Int,
    val prices: Int,
    val products: Int,
    val level: String,
)

data class Contribuicao(
    val product: String,
    val market: String,
    val priceCents: Long,
    val date: String,
)

data class RankingItem(
    val position: Int,
    val name: String,
    val points: Int,
)

interface ColaboracaoSource {
    suspend fun resumo(userId: String): ColaboracaoResumo?
    suspend fun contribuicoes(userId: String): List<Contribuicao>
    suspend fun ranking(): List<RankingItem>
}

class ApiColaboracaoRepository(
    private val api: ColaboracaoApi = ApiClient.colaboracao,
) : ColaboracaoSource {

    override suspend fun resumo(userId: String): ColaboracaoResumo? {
        if (userId.isBlank()) return null
        return try {
            val r = api.resumo(userId)
            ColaboracaoResumo(r.pontuacao, r.precosContribuidos, r.produtosSolicitados, r.nivel)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun contribuicoes(userId: String): List<Contribuicao> {
        if (userId.isBlank()) return emptyList()
        return try {
            api.contribuicoes(userId).map {
                Contribuicao(
                    product = it.produto,
                    market = it.mercado,
                    priceCents = (it.preco * 100).roundToLong(),
                    date = formatDate(it.data),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun ranking(): List<RankingItem> =
        try {
            api.ranking().map { RankingItem(it.posicao, it.nome, it.pontuacao) }
        } catch (e: Exception) {
            emptyList()
        }

    private fun formatDate(iso: String): String =
        try {
            val date = ISO.parse(iso.take(10))
            if (date != null) BR.format(date) else iso.take(10)
        } catch (e: Exception) {
            iso.take(10)
        }

    private companion object {
        val ISO = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val BR = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    }
}
