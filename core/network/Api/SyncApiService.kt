package com.finpulse.core.network

import com.finpulse.core.network.dto.AuthResponse
import com.finpulse.core.network.dto.LoginRequest
import com.finpulse.core.network.dto.RegisterRequest
import com.finpulse.core.network.dto.SyncRequest
import com.finpulse.core.network.dto.SyncResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface SyncApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("sync")
    suspend fun sync(@Body request: SyncRequest): SyncResponse
}
