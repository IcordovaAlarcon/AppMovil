package com.miempresa.oracleapp.model

import com.google.gson.annotations.SerializedName

// --- LOGIN ---
data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val nombre: String,
    val rol: String
)

// --- REGISTRO ---
data class RegistroRequest(
    val username: String,
    val password: String,
    val nombre: String
)

data class RegistroResponse(
    val message: String
)