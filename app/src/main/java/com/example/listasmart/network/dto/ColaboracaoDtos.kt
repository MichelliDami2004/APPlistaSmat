package com.example.listasmart.network.dto

data class ResumoColaboracaoDto(
    val pontuacao: Int,
    val precosContribuidos: Int,
    val produtosSolicitados: Int,
    val nivel: String,
)

data class ContribuicaoDto(
    val produto: String,
    val mercado: String,
    val preco: Double,
    val data: String,
)

data class RankingItemDto(
    val posicao: Int,
    val nome: String,
    val pontuacao: Int,
)
