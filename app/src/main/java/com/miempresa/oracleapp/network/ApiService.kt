package com.miempresa.oracleapp.network

import com.miempresa.oracleapp.model.LoginRequest
import com.miempresa.oracleapp.model.LoginResponse
import com.miempresa.oracleapp.model.Producto
import com.miempresa.oracleapp.model.RegistroRequest
import com.miempresa.oracleapp.model.RegistroResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): Response<RegistroResponse>

    @GET("productos")
    suspend fun getProductos(): Response<List<Producto>>

    @GET("productos/{id}")
    suspend fun getProductoById(@Path("id") id: Int): Response<Producto>
}