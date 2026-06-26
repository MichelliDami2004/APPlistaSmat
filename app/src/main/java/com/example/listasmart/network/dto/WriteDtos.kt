package com.example.listasmart.network.dto

data class ContribuirPrecoRequest(
    val produtoId: String,
    val mercadoId: String,
    val preco: Double,
)

data class SolicitarProdutoRequest(
    val codigoBarras: String?,
    val nome: String,
    val marca: String?,
    val categoria: String?,
    val imagem: String? = null,
)

data class SolicitacaoDto(
    val id: String,
    val nome: String,
    val status: String,
)
