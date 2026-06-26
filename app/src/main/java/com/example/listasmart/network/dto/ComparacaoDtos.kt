package com.example.listasmart.network.dto

data class ItemComparacaoDto(
    val produtoId: String,
    val quantidade: Int,
)

data class CompararListaRequest(
    val itens: List<ItemComparacaoDto>,
)

data class MercadoTotalDto(
    val mercadoId: String,
    val mercado: String,
    val total: Double,
    val produtosCobertos: Int,
    val totalProdutos: Int,
)

data class EconomiaMaximaDto(
    val total: Double,
    val economia: Double,
)

data class CompararListaResponseDto(
    val mercadoUnico: List<MercadoTotalDto>,
    val economiaMaxima: EconomiaMaximaDto?,
)

data class ComparacaoProdutoDto(
    val mercado: String,
    val preco: Double,
)
