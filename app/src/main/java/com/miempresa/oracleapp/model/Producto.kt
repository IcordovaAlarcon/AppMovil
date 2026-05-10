package com.miempresa.oracleapp.model

import com.google.gson.annotations.SerializedName

data class Producto(
    @SerializedName("productoId")
    val productoId: Int,

    @SerializedName("referencia")
    val referencia: String,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("descripcion")
    val descripcion: String?,

    @SerializedName("tipoMueble")
    val tipoMueble: String?,

    @SerializedName("material")
    val material: String?,

    @SerializedName("dimAltoCm")
    val dimAltoCm: Double,

    @SerializedName("dimAnchoCm")
    val dimAnchoCm: Double,

    @SerializedName("dimProfCm")
    val dimProfCm: Double,

    @SerializedName("color")
    val color: String?,

    @SerializedName("pesoGramos")
    val pesoGramos: Int,

    @SerializedName("fotoUrl")
    val fotoUrl: String?,

    @SerializedName("precio")
    val precio: Double,

    @SerializedName("activo")
    val activo: String
)