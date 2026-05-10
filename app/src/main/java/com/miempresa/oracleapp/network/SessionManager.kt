package com.miempresa.oracleapp.network

import android.content.Context
import android.content.SharedPreferences

object SessionManager {

    private const val PREF_NAME = "oracle_app_session"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_NOMBRE = "user_nombre"
    private const val KEY_ROL = "user_rol"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun guardarSesion(token: String, nombre: String, rol: String) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_NOMBRE, nombre)
            putString(KEY_ROL, rol)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getNombre(): String? = prefs.getString(KEY_NOMBRE, null)

    fun getRol(): String? = prefs.getString(KEY_ROL, null)

    fun estaLogueado(): Boolean = getToken() != null

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}