package com.example.listasmart.data

import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.AuthApi
import com.example.listasmart.network.dto.LoginRequest
import com.example.listasmart.network.dto.RegisterRequest
import retrofit2.HttpException

sealed interface AuthOutcome {
    data class Success(val userId: String, val name: String) : AuthOutcome
    data object InvalidCredentials : AuthOutcome
    data object EmailTaken : AuthOutcome
    data object NetworkError : AuthOutcome
}

data class UserProfile(
    val name: String,
    val email: String,
    val points: Int,
)

interface AuthSource {
    suspend fun login(email: String, password: String): AuthOutcome
    suspend fun register(name: String, email: String, password: String): AuthOutcome

    suspend fun profile(userId: String): UserProfile?
}

class AuthApiRepository(
    private val api: AuthApi = ApiClient.auth,
) : AuthSource {

    override suspend fun login(email: String, password: String): AuthOutcome =
        try {
            val user = api.login(LoginRequest(email = email.trim(), senha = password))
            AuthOutcome.Success(user.id, user.nome)
        } catch (e: HttpException) {
            if (e.code() == 401) AuthOutcome.InvalidCredentials else AuthOutcome.NetworkError
        } catch (e: Exception) {
            AuthOutcome.NetworkError
        }

    override suspend fun register(name: String, email: String, password: String): AuthOutcome =
        try {
            val user = api.register(RegisterRequest(nome = name.trim(), email = email.trim(), senha = password))
            AuthOutcome.Success(user.id, user.nome)
        } catch (e: HttpException) {
            if (e.code() == 409) AuthOutcome.EmailTaken else AuthOutcome.NetworkError
        } catch (e: Exception) {
            AuthOutcome.NetworkError
        }

    override suspend fun profile(userId: String): UserProfile? {
        if (userId.isBlank()) return null
        return try {
            val user = api.me(userId)
            UserProfile(user.nome, user.email, user.pontuacao)
        } catch (e: Exception) {
            null
        }
    }
}
