package com.example.baseproject2025.data.remote

import com.example.baseproject2025.data.models.RefreshTokenRequest
import com.example.baseproject2025.data.models.RefreshTokenResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): RefreshTokenResponse

}