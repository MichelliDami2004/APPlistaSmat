package com.example.listasmart.network.dto

data class AdicionarFavoritoRequestDto(
    val tipo: String,
    val alvoId: String,
)

data class FavoritoResponseDto(
    val id: String,
    val tipo: String,
    val alvoId: String,
)

data class FavoritosResponseDto(
    val produtos: List<ProdutoDto>,
    val mercados: List<MercadoDto>,
)
