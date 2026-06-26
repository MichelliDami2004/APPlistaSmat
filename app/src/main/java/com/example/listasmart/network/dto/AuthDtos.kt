package com.example.listasmart.network.dto

data class LoginRequest(
    val email: String,
    val senha: String,
)

data class RegisterRequest(
    val nome: String,
    val email: String,
    val senha: String,
)

data class UsuarioDto(
    val id: String,
    val nome: String,
    val email: String,
    val pontuacao: Int,
)
