package com.example.listasmart.network.dto

data class ProdutoDto(
    val id: String,
    val codigoBarras: String?,
    val nome: String,
    val marca: String?,
    val categoria: String?,
    val urlImagem: String?,
    val status: String,
    val menorPreco: Double?,
)
