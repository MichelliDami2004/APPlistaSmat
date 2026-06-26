package com.example.listasmart.network

import com.example.listasmart.network.dto.LoginRequest
import com.example.listasmart.network.dto.RegisterRequest
import com.example.listasmart.network.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): UsuarioDto

    @POST("api/auth/register")
    suspend fun register(@Body req: RegisterRequest): UsuarioDto

    @GET("api/auth/me")
    suspend fun me(@Header("X-Usuario-Id") usuarioId: String): UsuarioDto
}
